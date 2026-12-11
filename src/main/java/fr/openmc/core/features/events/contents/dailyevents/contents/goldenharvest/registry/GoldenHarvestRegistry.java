package fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class GoldenHarvestRegistry extends SubRegistryLoader {
    public static GoldenHarvestItemsRegistry ITEMS;
    public static GoldenHarvestLootTableRegistry LOOT_TABLES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new GoldenHarvestItemsRegistry(),
                        registry -> GoldenHarvestRegistry.ITEMS = registry),
                () -> SubRegistry.boot(new GoldenHarvestLootTableRegistry(),
                        registry -> GoldenHarvestRegistry.LOOT_TABLES = registry)
        ));
    }
}
