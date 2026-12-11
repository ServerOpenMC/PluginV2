package fr.openmc.core.features.bits.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.bits.contents.lootboxes.KitchenLootbox;
import fr.openmc.core.features.bits.contents.lootboxes.MedievalLootbox;
import fr.openmc.core.features.bits.contents.lootboxes.ModernLootbox;
import fr.openmc.core.features.bits.contents.lootboxes.OfficeLootbox;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.lootboxes.CustomLootbox;

public class BitsLootboxRegistry extends SubRegistry<String, CustomLootbox> {
    public final CustomLootbox MODERN_BOX = register(new ModernLootbox());
    public final CustomLootbox OFFICE_BOX = register(new OfficeLootbox());
    public final CustomLootbox MEDIEVAL_BOX = register(new MedievalLootbox());
    public final CustomLootbox KITCHEN_BOX = register(new KitchenLootbox());

    @Override
    public Registry<String, ? super CustomLootbox> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOTBOXES;
    }
}
