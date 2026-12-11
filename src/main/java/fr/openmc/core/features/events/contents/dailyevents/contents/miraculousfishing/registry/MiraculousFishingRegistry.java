package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class MiraculousFishingRegistry extends SubRegistryLoader {
    public static MiraculousFishingItemsRegistry ITEMS;
    public static MiraculousFishingLootTableRegistry LOOT_TABLES;
    public static MiraculousFishingLootboxRegistry LOOTBOXES;
    public static MiraculousFishingMobsRegistry MOBS;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new MiraculousFishingItemsRegistry(),
                        registry -> MiraculousFishingRegistry.ITEMS = registry),
                () -> SubRegistry.boot(new MiraculousFishingLootTableRegistry(),
                        registry -> MiraculousFishingRegistry.LOOT_TABLES = registry),
                () -> SubRegistry.boot(new MiraculousFishingLootboxRegistry(),
                        registry -> MiraculousFishingRegistry.LOOTBOXES = registry),
                () -> SubRegistry.boot(new MiraculousFishingMobsRegistry(),
                        registry -> MiraculousFishingRegistry.MOBS = registry)
        ));
    }
}
