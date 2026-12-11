package fr.openmc.core.features.tickets.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class TicketsRegistry extends SubRegistryLoader {
    public static TicketLootboxRegistry LOOTBOXES;
    public static TicketLootTableRegistry LOOT_TABLES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new TicketLootTableRegistry(),
                        r -> TicketsRegistry.LOOT_TABLES = r),
                () -> SubRegistry.boot(new TicketLootboxRegistry(),
                r -> TicketsRegistry.LOOTBOXES = r)
        ));
    }
}

