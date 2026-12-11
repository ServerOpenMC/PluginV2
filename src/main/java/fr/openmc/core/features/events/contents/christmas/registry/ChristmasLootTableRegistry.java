package fr.openmc.core.features.events.contents.christmas.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.christmas.contents.loottable.GingerbreadDepositRankLootTable;
import fr.openmc.core.features.events.contents.christmas.contents.loottable.chest.LargeChristmasChestLootTable;
import fr.openmc.core.features.events.contents.christmas.contents.loottable.chest.MediumChristmasChestLootTable;
import fr.openmc.core.features.events.contents.christmas.contents.loottable.chest.SmallChristmasChestLootTable;
import fr.openmc.core.features.events.contents.christmas.contents.loottable.gift.*;
import fr.openmc.core.features.events.contents.christmas.contents.loottable.lootbox.ChristmasFurnitureLootTable;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.types.rank.RankLootTable;

public class ChristmasLootTableRegistry extends SubRegistry<String, CustomLootTable> {
    public final CustomLootTable SMALL_CHRISTMAS_CHEST = register(new SmallChristmasChestLootTable());
    public final CustomLootTable MEDIUM_CHRISTMAS_CHEST = register(new MediumChristmasChestLootTable());
    public final CustomLootTable LARGE_CHRISTMAS_CHEST = register(new LargeChristmasChestLootTable());
    public final CustomLootTable CHRISTMAS_ICE = register(new GiftIceLootTable());
    public final CustomLootTable CHRISTMAS_FURNITURE = register(new ChristmasFurnitureLootTable());
    public final CustomLootTable ONIRISM_GIFT = register(new OnirismGiftLootTable());
    public final CustomLootTable LEGENDARY_GIFT = register(new LegendaryGiftLootTable());
    public final CustomLootTable RARE_GIFT = register(new RareGiftLootTable());
    public final CustomLootTable COMMON_GIFT = register(new CommonGiftLootTable());
    public final RankLootTable GINGERBREAD_DEPOSIT = register(new GingerbreadDepositRankLootTable());

    @Override
    public Registry<String, ? super CustomLootTable> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOT_TABLES;
    }
}
