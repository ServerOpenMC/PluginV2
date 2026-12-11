package fr.openmc.core.features.events.contents.halloween.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.contents.loottable.LootChestLootTable;
import fr.openmc.core.features.events.contents.halloween.contents.loottable.PumpkinDepositRankLootTable;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.types.rank.RankLootTable;

public class HalloweenLootTableRegistry extends SubRegistry<String, CustomLootTable> {
    public final CustomLootTable TERROR_HOUSE_CHEST = register(new LootChestLootTable());
    public final RankLootTable PUMPKIN_DEPOSIT = register(new PumpkinDepositRankLootTable());

    @Override
    public Registry<String, ? super CustomLootTable> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOT_TABLES;
    }
}
