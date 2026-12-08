package fr.openmc.core.features.dream.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class DreamRegistry extends SubRegistryLoader {
    public static DreamItemRegistry DREAM_ITEM;
    public static DreamLootTableRegistry DREAM_LOOT_TABLE;
    public static DreamMobsRegistry DREAM_MOB;
    public static DreamFeaturesRegistry DREAM_FEATURES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(DREAM_ITEM != null ? DREAM_ITEM : new DreamItemRegistry(),
                        r -> DreamRegistry.DREAM_ITEM = r),
                () -> SubRegistry.boot(new DreamLootTableRegistry(),
                        r -> DreamRegistry.DREAM_LOOT_TABLE = r),
                () -> SubRegistry.boot(new DreamMobsRegistry(),
                        r -> DreamRegistry.DREAM_MOB = r),
                () -> SubRegistry.boot(new DreamFeaturesRegistry(),
                        r -> DreamRegistry.DREAM_FEATURES = r)
        ));
    }
}

