package fr.openmc.core.features.bits.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.bits.contents.loottables.KitchenLootTable;
import fr.openmc.core.features.bits.contents.loottables.MedievalLootTable;
import fr.openmc.core.features.bits.contents.loottables.ModernLootTable;
import fr.openmc.core.features.bits.contents.loottables.OfficeLootTable;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;

public class BitsLootTableRegistry extends SubRegistry<String, CustomLootTable> {
    public final CustomLootTable MEDIEVAL_BOX = register(new MedievalLootTable());
    public final CustomLootTable KITCHEN_BOX = register(new KitchenLootTable());
    public final CustomLootTable OFFICE_BOX = register(new OfficeLootTable());
    public final CustomLootTable MODERN_BOX = register(new ModernLootTable());

    @Override
    public Registry<String, ? super CustomLootTable> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOT_TABLES;
    }
}
