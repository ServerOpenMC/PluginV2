package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.lootboxes.EpicFishingTreasureLootbox;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.lootboxes.FishingFurnitureLootbox;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.lootboxes.LegendaryFishingTreasureLootbox;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.lootboxes.RareFishingTreasureLootbox;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.lootboxes.CustomLootbox;

public class MiraculousFishingLootboxRegistry extends SubRegistry<String, CustomLootbox> {
    public final CustomLootbox FISHING_FURNITURE = register(new FishingFurnitureLootbox());
    public final CustomLootbox RARE_FISHING_TREASURE = register(new RareFishingTreasureLootbox());
    public final CustomLootbox EPIC_FISHING_TREASURE = register(new EpicFishingTreasureLootbox());
    public final CustomLootbox LEGENDARY_FISHING_TREASURE = register(new LegendaryFishingTreasureLootbox());

    @Override
    public Registry<String, ? super CustomLootbox> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOTBOXES;
    }
}
