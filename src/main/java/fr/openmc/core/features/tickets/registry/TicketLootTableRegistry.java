package fr.openmc.core.features.tickets.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.contents.MachineBallLootTable;

public class TicketLootTableRegistry extends SubRegistry<String, CustomLootTable> {
    public final CustomLootTable MACHINE_BALL = register(new MachineBallLootTable());

    @Override
    public Registry<String, ? super CustomLootTable> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOT_TABLES;
    }
}
