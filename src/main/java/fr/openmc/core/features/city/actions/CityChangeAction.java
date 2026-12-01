package fr.openmc.core.features.city.actions;

import fr.openmc.api.cooldown.DynamicCooldownManager;
import fr.openmc.api.menulib.template.ConfirmMenu;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCRegistry;
import fr.openmc.api.menulib.template.ConfirmMenuTemplate;
import fr.openmc.core.features.city.City;
import fr.openmc.core.features.city.CityManager;
import fr.openmc.core.features.city.CityType;
import fr.openmc.core.features.city.conditions.CityTypeConditions;
import fr.openmc.core.features.city.models.CityType;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.city.sub.mascots.models.Mascot;
import fr.openmc.core.features.city.sub.mascots.models.MascotsLevels;
import fr.openmc.core.features.city.sub.milestone.rewards.FeaturesRewards;
import fr.openmc.core.utils.text.DateUtils;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

public class CityChangeAction {
    private CityChangeAction() {}

    private static final DynamicCooldownManager dynamicCooldownManager = OMCRegistry.FEATURES.DYNAMIC_COOLDOWN.get();

    private static final long COOLDOWN_CHANGE_TYPE = 2 * 24 * 60 * 60 * 1000L; // 2 jours
    private static final NamespacedKey MAX_HEALTH_KEY = NamespacedKey.fromString("openmc:mascot_max_health");

    public static void beginChangeCity(OMCPlayer player, CityType typeChange) {
        City city = player.city().getCity();

        if (!CityTypeConditions.canCityChangeType(city, player, typeChange)) return;

        if (typeChange.equals(CityType.WAR) && !FeaturesRewards.hasUnlockFeature(city, FeaturesRewards.Feature.TYPE_WAR)) {
	        player.message().sendError(TranslationManager.translation("messages.city.havent_unlocked_feature",
                            Component.text(FeaturesRewards.getFeatureUnlockLevel(FeaturesRewards.Feature.TYPE_WAR))),
                    Prefix.CITY, false);
            return;
        }

        Component inPeace = TranslationManager.translation("feature.city.type.in_peace").color(NamedTextColor.GREEN);
        Component inWar = TranslationManager.translation("feature.city.type.in_war").color(NamedTextColor.RED);
        Component cityTypeActuel = city.getType() == CityType.WAR ? inWar : inPeace;
        Component cityTypeAfter = city.getType() == CityType.WAR ? inPeace : inWar;

        List<Component> confirmLore = new ArrayList<>();
        confirmLore.add(TranslationManager.translation("feature.city.type.confirm_change"));
        confirmLore.add(TranslationManager.translation("feature.city.type.change_type_to_type", cityTypeActuel, cityTypeAfter));
        if (typeChange == CityType.WAR) {
            confirmLore.add(Component.empty());
	        confirmLore.add(TranslationManager.translation("feature.city.type.warning_war"));
        }
        confirmLore.add(Component.empty());
	    confirmLore.add(TranslationManager.translation("feature.city.type.mascot_losing_level"));

        ConfirmMenuTemplate menu = new ConfirmMenuTemplate(
                player,
                () -> {
                    finishChange(player);
                    player.closeInventory();
                },
                player::closeInventory,
                confirmLore,
                List.of(
		                TranslationManager.translation("feature.city.type.not_change_type")
                )
        );
        menu.open();
    }

    public static void finishChange(OMCPlayer sender) {
        City city = sender.city().getCity();

        if (city == null) return;

        if (!CityTypeConditions.canCityChangeType(city, sender, city.getType() == CityType.WAR ? CityType.PEACE : CityType.WAR)) {
            sender.message().sendError(TranslationManager.translation("messages.global.cannot_do_this"), Prefix.CITY, false);
            return;
        }

        Mascot mascot = city.getMascot();

        if (mascot == null) {
	        sender.message().sendError(TranslationManager.translation("feature.city.type.mascot_not_exist_change_type"), Prefix.CITY, false);
            return;
        }

        if (!mascot.isAlive()) {
	        sender.message().sendError(TranslationManager.translation("feature.city.type.mascot_must_by_alive_change_type"), Prefix.CITY, false);
            return;
        }

        if (!dynamicCooldownManager.isReady(city.getUniqueId(), "city:type")) {
	        sender.message().sendError(TranslationManager.translation("feature.city.type.must_wait_before_change_type",
                    Component.text(DateUtils.convertMillisToTime(dynamicCooldownManager.getRemaining(city.getUniqueId(), "city:type")))),
                    Prefix.CITY, false);
            return;
        }

        city.changeType();
        dynamicCooldownManager.use(city.getUniqueId(), "city:type", COOLDOWN_CHANGE_TYPE);

        LivingEntity mob = (LivingEntity) mascot.getEntity();
        MascotsLevels mascotsLevels = MascotsLevels.valueOf("LEVEL_" + mascot.getLevel());

        double lastHealth = mascotsLevels.getHealth();
        int newLevel = Integer.parseInt(String.valueOf(mascotsLevels).replaceAll("[^0-9]", "")) - 1;
        if (newLevel < 1) {
            newLevel = 1;
        }

        mascot.setLevel(newLevel);
        mascotsLevels = MascotsLevels.valueOf("LEVEL_" + mascot.getLevel());

        try {
            double maxHealth = mascotsLevels.getHealth();
            AttributeInstance maxHealthInst = mob.getAttribute(Attribute.MAX_HEALTH);
            if (maxHealthInst == null) return;
            maxHealthInst.removeModifier(MAX_HEALTH_KEY);
            maxHealthInst.addModifier(new AttributeModifier(MAX_HEALTH_KEY, maxHealth, AttributeModifier.Operation.ADD_NUMBER));
            if (mob.getHealth() >= lastHealth) {
                mob.setHealth(maxHealth);
            }

            mob.customName(OMCRegistry.CITY_FEATURES.MASCOTS.getAliveMascotName(
                    city.getName(),
                    mob.getHealth(),
                    maxHealth
            ));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Component inPeace = TranslationManager.translation("feature.city.type.in_peace").color(NamedTextColor.GREEN);
        Component inWar = TranslationManager.translation("feature.city.type.in_war").color(NamedTextColor.RED);
        Component cityTypeActuel = city.getType() == CityType.WAR ? inPeace : inWar;
        Component cityTypeAfter = city.getType() == CityType.WAR ? inWar : inPeace;

        sender.message().sendSuccess(TranslationManager.translation("feature.city.type.change_type_success",
                        cityTypeActuel, cityTypeAfter),
                Prefix.CITY, false);
    }
}