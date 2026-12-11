package fr.openmc.core.features.bits.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class BitsRegistry extends SubRegistryLoader {
    public static BitsItemsRegistry ITEMS;
    public static BitsLootTableRegistry LOOT_TABLES;
    public static BitsLootboxRegistry LOOTBOXES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new BitsItemsRegistry(),
                        r -> ITEMS = r),
                () -> SubRegistry.boot(new BitsLootTableRegistry(),
                        r -> LOOT_TABLES = r),
                () -> SubRegistry.boot(new BitsLootboxRegistry(),
                        r -> LOOTBOXES = r)
        ));
    }
}