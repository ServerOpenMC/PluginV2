package fr.openmc.core.registry.lootboxes.contents;

import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.core.features.tickets.registry.TicketsRegistry;
import fr.openmc.core.registry.lootboxes.CustomLootbox;
import fr.openmc.core.registry.lootboxes.LootboxOptions;
import fr.openmc.core.utils.text.messages.TranslationManager;

import java.util.stream.IntStream;

public class MachineBallLootbox extends CustomLootbox {
    public MachineBallLootbox() {
        super("omc:machine_ball",
                TranslationManager.translation("feature.tickets.machine.title"),
                TicketsRegistry.LOOT_TABLES.MACHINE_BALL,
                new LootboxOptions(
                        InventorySize.NORMAL,
                        60,
                        IntStream.range(10, 17).boxed().toList(),
                        13
                )
        );
    }
}
