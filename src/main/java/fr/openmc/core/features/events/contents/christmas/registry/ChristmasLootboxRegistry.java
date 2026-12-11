package fr.openmc.core.features.events.contents.christmas.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.christmas.contents.lootbox.ChristmasFurnitureLootbox;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.lootboxes.CustomLootbox;

public class ChristmasLootboxRegistry extends SubRegistry<String, CustomLootbox> {
    public final CustomLootbox CHRISTMAS_FURNITURE = register(new ChristmasFurnitureLootbox());

    @Override
    public Registry<String, ? super CustomLootbox> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOTBOXES;
    }
}
