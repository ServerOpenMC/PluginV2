package fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class BloodyNightRegistry extends SubRegistryLoader {
    public static BloodyNightItemRegistry ITEMS;
    public static BloodyNightLootTableRegistry LOOT_TABLES;
    public static BloodyNightMobsRegistry MOBS;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new BloodyNightItemRegistry(),
                        registry -> BloodyNightRegistry.ITEMS = registry),
                () -> SubRegistry.boot(new BloodyNightLootTableRegistry(),
                        registry -> BloodyNightRegistry.LOOT_TABLES = registry),
                () -> SubRegistry.boot(new BloodyNightMobsRegistry(),
                        registry -> BloodyNightRegistry.MOBS = registry)
        ));
    }
}
