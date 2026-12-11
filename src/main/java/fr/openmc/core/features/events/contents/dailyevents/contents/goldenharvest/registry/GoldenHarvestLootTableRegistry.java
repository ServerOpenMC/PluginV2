package fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.contents.loottables.CropBreakLootTable;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;

public class GoldenHarvestLootTableRegistry extends SubRegistry<String, CustomLootTable> {
    public final CustomLootTable CROPS = register(new CropBreakLootTable());

    @Override
    public Registry<String, ? super CustomLootTable> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOT_TABLES;
    }
}
