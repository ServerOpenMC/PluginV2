package fr.openmc.core.features.dream.contents.mobs;

import fr.openmc.core.features.dream.DreamDimensionManager;
import fr.openmc.core.features.dream.models.registry.DreamMob;
import fr.openmc.core.features.dream.registry.DreamRegistry;
import fr.openmc.core.utils.RandomUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntitySnapshot;
import org.bukkit.entity.Phantom;

@SuppressWarnings("UnstableApiUsage")
public class DreamPhantom extends DreamMob<Phantom> {
    private static DreamDimensionManager dreamDimensionManager;

    public DreamPhantom(String id) {
        super(id,
                TranslationManager.translation("feature.dream.mob.dream_phantom"),
                Phantom.class,
                10.0,
                3L,
                0.4,
                RandomUtils.randomBetween(0.4, 0.8)
        );
        dreamDimensionManager = DreamRegistry.DREAM_FEATURES.DREAM_DIMENSION;
    }

    @Override
    public EntitySnapshot getMobSnapshot(Object... args) {
        World world = dreamDimensionManager.WORLD;
        if (world == null) return null;
        Phantom phantom = world.createEntity(new Location(world, 0, 0, 0), Phantom.class);

        applyStats(phantom);

        phantom.setAnchorLocation((Location) args[0]);
        phantom.setGlowing(true);
        phantom.setLootTable(null);

        return phantom.createSnapshot();
    }
}