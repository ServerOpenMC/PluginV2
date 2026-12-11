package fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bloodytypes;

import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.registry.BloodyNightRegistry;
import fr.openmc.core.registry.mobs.CustomMob;
import fr.openmc.core.utils.bukkit.EntityUtils;
import fr.openmc.core.utils.bukkit.ParticleUtils;
import fr.openmc.core.utils.nms.entity.EntityGlowNMS;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.minecraft.world.scores.TeamColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Monster;

import java.util.concurrent.ThreadLocalRandom;

public class CursedMonster extends CustomMob<Monster> {
    private static final AttributeModifier HEALTH_MODIFIER = new AttributeModifier(
            new NamespacedKey("omc_daily_events", "cursed_health"),
            3,
            AttributeModifier.Operation.ADD_SCALAR
    );

    private static final AttributeModifier ATTACK_MODIFIER = new AttributeModifier(
            new NamespacedKey("omc_daily_events", "cursed_attack"),
            0.90,
            AttributeModifier.Operation.ADD_SCALAR
    );

    private static final AttributeModifier SPEED_MODIFIER = new AttributeModifier(
            new NamespacedKey("omc_daily_events", "cursed_speed"),
            -0.10,
            AttributeModifier.Operation.ADD_SCALAR
    );

    private static final AttributeModifier FOLLOW_MODIFIER = new AttributeModifier(
            new NamespacedKey("omc_daily_events", "cursed_follow"),
            0.70,
            AttributeModifier.Operation.ADD_SCALAR
    );

    private static final AttributeModifier SCALE_MODIFIER = new AttributeModifier(
            new NamespacedKey("omc_daily_events", "cursed_scale"),
            1,
            AttributeModifier.Operation.ADD_SCALAR
    );

    public CursedMonster(String id) {
        super(id,
                TranslationManager.translation("feature.dailyevents.bloody_night.mob.cursed_monster"),
                Monster.class,
                1d,
                1d,
                BloodyNightRegistry.LOOT_TABLES.CURSED_MOB
        );
    }

    @Override
    public void apply(Monster entity) {
        registerAsCustomMob(entity);

        entity.setCustomNameVisible(false);

        EntityUtils.addModifierIfPresent(entity, Attribute.MAX_HEALTH, HEALTH_MODIFIER);
        AttributeInstance attrInst = entity.getAttribute(Attribute.MAX_HEALTH);
        if (attrInst == null) return;
        entity.setHealth(attrInst.getValue());

        EntityUtils.addModifierIfPresent(entity, Attribute.ATTACK_DAMAGE, ATTACK_MODIFIER);
        EntityUtils.addModifierIfPresent(entity, Attribute.MOVEMENT_SPEED, SPEED_MODIFIER);
        EntityUtils.addModifierIfPresent(entity, Attribute.FOLLOW_RANGE, FOLLOW_MODIFIER);
        EntityUtils.addModifierIfPresent(entity, Attribute.SCALE, SCALE_MODIFIER);

        if (ThreadLocalRandom.current().nextBoolean() && entity instanceof Creeper)
            entity.getWorld().strikeLightningEffect(entity.getLocation());

        // * SFX
        ParticleUtils.spawnDispersingParticles(entity.getLocation(),
                Particle.REVERSE_PORTAL,
                10, 35, 0.1D, null);
        EntityGlowNMS.setGlowingColor(entity, TeamColor.DARK_PURPLE);
    }

    public void resetToDefault(Monster entity) {
        unregisterAsCustomMob(entity);

        entity.setCustomNameVisible(true);

        EntityUtils.removeModifierIfPresent(entity, Attribute.MAX_HEALTH, HEALTH_MODIFIER);
        AttributeInstance attrInst = entity.getAttribute(Attribute.MAX_HEALTH);
        if (attrInst == null) return;
        entity.setHealth(attrInst.getValue());

        EntityUtils.removeModifierIfPresent(entity, Attribute.ATTACK_DAMAGE, ATTACK_MODIFIER);
        EntityUtils.removeModifierIfPresent(entity, Attribute.MOVEMENT_SPEED, SPEED_MODIFIER);
        EntityUtils.removeModifierIfPresent(entity, Attribute.FOLLOW_RANGE, FOLLOW_MODIFIER);
        EntityUtils.removeModifierIfPresent(entity, Attribute.SCALE, SCALE_MODIFIER);

        EntityGlowNMS.removeGlowing(entity);
    }
}
