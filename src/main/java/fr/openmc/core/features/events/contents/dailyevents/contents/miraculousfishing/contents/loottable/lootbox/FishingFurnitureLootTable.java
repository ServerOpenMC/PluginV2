package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.loottable.lootbox;

import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.MiraculousFishingRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.loots.CustomLoot;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class FishingFurnitureLootTable extends CustomLootTable {
    @Override
    public @NonNull Component getName() {
        return MiraculousFishingRegistry.LOOTBOXES.FISHING_FURNITURE.getName();
    }

    @Override
    public String getNamespace() {
        return "omc_daily_events:fishing_furniture";
    }

    @Override
    public Set<CustomLoot> getLoots() {
        return new LinkedHashSet<>(List.of(
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_BLUE_FISH,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_CYAN_FISH,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_ORANGE_FISH,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_RED_FISH,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_BOAT,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_CHAIR,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_FISH_BOX,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_FISH_RACK,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_FISHING_POLE,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_FISHINGPOLE_RACK,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_FLOATIE,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_HANGING_FISH,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_LANDING_NET,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_LARGE_FISHNET,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_LOBSTER_TRAP,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_STAND,
                        0.2,
                        1
                ),
                new ItemLoot(
                        MiraculousFishingRegistry.ITEMS.FISHERMAN_TABLE,
                        0.2,
                        1
                )
        ));
    }
}