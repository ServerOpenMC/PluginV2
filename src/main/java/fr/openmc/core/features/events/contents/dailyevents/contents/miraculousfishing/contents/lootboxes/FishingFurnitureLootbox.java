package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.lootboxes;

import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.MiraculousFishingRegistry;
import fr.openmc.core.registry.lootboxes.CustomLootbox;
import fr.openmc.core.registry.lootboxes.LootboxOptions;
import fr.openmc.core.utils.text.messages.TranslationManager;

import java.util.stream.IntStream;

public class FishingFurnitureLootbox extends CustomLootbox {
    public FishingFurnitureLootbox() {
        super(
                MiraculousFishingRegistry.ITEMS.FISHING_FURNITURE_BOX,
                "omc_daily_events:fishing_furniture",
                TranslationManager.translation("feature.dailyevents.miraculousfishing.lootbox.fishing_furniture.name"),
                MiraculousFishingRegistry.LOOT_TABLES.FISHING_FURNITURE,
                new LootboxOptions(
                        InventorySize.NORMAL,
                        60,
                        IntStream.range(10, 17).boxed().toList(),
                        13
                )
        );
    }
}

