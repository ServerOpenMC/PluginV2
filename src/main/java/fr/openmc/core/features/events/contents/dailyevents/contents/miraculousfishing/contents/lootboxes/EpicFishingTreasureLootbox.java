package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.lootboxes;

import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.MiraculousFishingRegistry;
import fr.openmc.core.registry.lootboxes.CustomLootbox;
import fr.openmc.core.registry.lootboxes.LootboxOptions;
import fr.openmc.core.utils.text.messages.TranslationManager;

import java.util.stream.IntStream;

public class EpicFishingTreasureLootbox extends CustomLootbox {
    public EpicFishingTreasureLootbox() {
        super(
                MiraculousFishingRegistry.ITEMS.EPIC_FISHING_TREASURE,
                "omc_daily_events:epic_fishing_treasure",
                TranslationManager.translation("feature.dailyevents.miraculousfishing.lootbox.epic_fishing_treasure.name"),
                MiraculousFishingRegistry.LOOT_TABLES.EPIC_FISHING_TREASURE,
                new LootboxOptions(
                        InventorySize.NORMAL,
                        40,
                        IntStream.range(10, 17).boxed().toList(),
                        13
                )
        );
    }
}

