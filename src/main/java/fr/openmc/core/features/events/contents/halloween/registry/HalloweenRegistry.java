package fr.openmc.core.features.events.contents.halloween.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class HalloweenRegistry extends SubRegistryLoader {
    public static HalloweenMobsRegistry MOBS;
    public static HalloweenItemsRegistry ITEMS;
    public static HalloweenLootTableRegistry LOOT_TABLES;
    public static HalloweenFeaturesRegistry FEATURES;
    public static HalloweenRegionsRegistry REGIONS;
    public static HalloweenStructuresRegistry STRUCTURES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new HalloweenItemsRegistry(),
                        r -> HalloweenRegistry.ITEMS = r),
                () -> SubRegistry.boot(new HalloweenRegionsRegistry(),
                        r -> HalloweenRegistry.REGIONS = r),
                () -> SubRegistry.boot(new HalloweenStructuresRegistry(),
                        r -> HalloweenRegistry.STRUCTURES = r),
                () -> SubRegistry.boot(new HalloweenMobsRegistry(),
                        r -> HalloweenRegistry.MOBS = r),
                () -> SubRegistry.boot(new HalloweenLootTableRegistry(),
                        r -> HalloweenRegistry.LOOT_TABLES = r),
                () -> SubRegistry.boot(new HalloweenFeaturesRegistry(),
                        r -> HalloweenRegistry.FEATURES = r)
        ));
    }
}

