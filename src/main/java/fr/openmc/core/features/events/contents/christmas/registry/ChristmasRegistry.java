package fr.openmc.core.features.events.contents.christmas.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ChristmasRegistry extends SubRegistryLoader {
    public static ChristmasFeaturesRegistry FEATURES;
    public static ChristmasDailyEventsRegistry DAILY_EVENT;
    public static ChristmasLootTableRegistry LOOT_TABLES;
    public static ChristmasItemsRegistry ITEMS;
    public static ChristmasLootboxRegistry LOOTBOXES;
    public static ChristmasMobsRegistry MOBS;
    public static ChristmasStructuresRegistry STRUCTURES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new ChristmasLootTableRegistry(),
                        r -> ChristmasRegistry.LOOT_TABLES = r),
                () -> SubRegistry.boot(new ChristmasItemsRegistry(),
                        r -> ChristmasRegistry.ITEMS = r),
                () -> SubRegistry.boot(new ChristmasLootboxRegistry(),
                        r -> ChristmasRegistry.LOOTBOXES = r),
                () -> SubRegistry.boot(new ChristmasMobsRegistry(),
                        r -> ChristmasRegistry.MOBS = r),
                () -> SubRegistry.boot(new ChristmasStructuresRegistry(),
                        r -> ChristmasRegistry.STRUCTURES = r),
                () -> SubRegistry.boot(new ChristmasFeaturesRegistry(),
                        r -> ChristmasRegistry.FEATURES = r),
                () -> SubRegistry.boot(new ChristmasDailyEventsRegistry(),
                        r -> ChristmasRegistry.DAILY_EVENT = r)
        ));
    }
}
