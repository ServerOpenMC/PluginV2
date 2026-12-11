package fr.openmc.core.features.tickets.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.lootboxes.CustomLootbox;
import fr.openmc.core.registry.lootboxes.contents.MachineBallLootbox;

public class TicketLootboxRegistry extends SubRegistry<String, CustomLootbox> {
    public final CustomLootbox MACHINE_BALL = register(new MachineBallLootbox());

    @Override
    public Registry<String, ? super CustomLootbox> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOTBOXES;
    }
}
