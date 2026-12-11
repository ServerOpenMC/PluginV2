package fr.openmc.core.features.dream.contents.mobs;

import fr.openmc.core.features.dream.DreamDimensionManager;
import fr.openmc.core.features.dream.models.registry.DreamMob;
import fr.openmc.core.features.dream.registry.DreamRegistry;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntitySnapshot;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Stray;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;

public class DreamStray extends DreamMob<Stray> {
    private static DreamDimensionManager dreamDimensionManager;

    public DreamStray(String id) {
        super(id,
                TranslationManager.translation("feature.dream.mob.dream_stray"),
                Stray.class,
                9.0,
                3L,
                0.2,
                1.2
        );
        dreamDimensionManager = DreamRegistry.DREAM_FEATURES.DREAM_DIMENSION;
    }

    @Override
    public EntitySnapshot getMobSnapshot() {
        World world = dreamDimensionManager.WORLD;
        if (world == null) return null;
        LivingEntity stray = world.createEntity(new Location(world, 0, 0, 0), Stray.class);

        applyStats(stray);

        stray.setGlowing(true);
        EntityEquipment equipment = stray.getEquipment();
        if (stray.canUseEquipmentSlot(EquipmentSlot.FEET)) {
            equipment.setBoots(DreamRegistry.DREAM_ITEM.CLOUD_BOOTS.getBest());
            equipment.setBootsDropChance(0.0f);
        }

        return stray.createSnapshot();
    }
}