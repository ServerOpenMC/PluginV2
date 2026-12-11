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
import org.bukkit.entity.Monster;

public class CorruptedMonster extends CustomMob<Monster> {
    private static final AttributeModifier HEALTH_MODIFIER = new AttributeModifier(
            new NamespacedKey("omc_daily_events", "corrupted_health"),
            0.75,
            AttributeModifier.Operation.ADD_SCALAR
    );

    private static final AttributeModifier ATTACK_MODIFIER = new AttributeModifier(
            new NamespacedKey("omc_daily_events", "corrupted_attack"),
            0.25,
            AttributeModifier.Operation.ADD_SCALAR
    );

    private static final AttributeModifier SPEED_MODIFIER = new AttributeModifier(
            new NamespacedKey("omc_daily_events", "corrupted_speed"),
            0.15,
            AttributeModifier.Operation.ADD_SCALAR
    );

    private static final AttributeModifier FOLLOW_MODIFIER = new AttributeModifier(
            new NamespacedKey("omc_daily_events", "corrupted_follow"),
            0.25,
            AttributeModifier.Operation.ADD_SCALAR
    );

    public CorruptedMonster(String id) {
        super(id,
                TranslationManager.translation("feature.dailyevents.bloody_night.mob.corrupted_monster"),
                Monster.class,
                1,
                1,
                BloodyNightRegistry.LOOT_TABLES.CORRUPTED_MOB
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

        // * SFX
        ParticleUtils.spawnDispersingParticles(entity.getLocation(),
                Particle.TRIAL_SPAWNER_DETECTION,
                10, 35, 0.1D, null);
        EntityGlowNMS.setGlowingColor(entity, TeamColor.DARK_RED);
    }

    public void resetToDefault(Monster entity) {
        unregisterAsCustomMob(entity);

        EntityUtils.removeModifierIfPresent(entity, Attribute.MAX_HEALTH, HEALTH_MODIFIER);
        EntityUtils.removeModifierIfPresent(entity, Attribute.ATTACK_DAMAGE, ATTACK_MODIFIER);
        EntityUtils.removeModifierIfPresent(entity, Attribute.MOVEMENT_SPEED, SPEED_MODIFIER);
        EntityUtils.removeModifierIfPresent(entity, Attribute.FOLLOW_RANGE, FOLLOW_MODIFIER);

        EntityGlowNMS.removeGlowing(entity);
    }
}
