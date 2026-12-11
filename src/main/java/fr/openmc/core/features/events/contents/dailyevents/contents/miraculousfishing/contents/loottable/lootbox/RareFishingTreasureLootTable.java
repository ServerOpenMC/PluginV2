package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.loottable.lootbox;

import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.MiraculousFishingRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.loots.CustomLoot;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.jspecify.annotations.NonNull;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RareFishingTreasureLootTable extends CustomLootTable {
    @Override
    public @NonNull Component getName() {
        return MiraculousFishingRegistry.LOOTBOXES.RARE_FISHING_TREASURE.getName();
    }

    @Override
    public String getNamespace() {
        return "omc_daily_events:rare_fishing_treasure";
    }

    @Override
    public Set<CustomLoot> getLoots() {
        return new LinkedHashSet<>(List.of(
                new ItemLoot(Material.COD, 0.4, 32, 64),
                new ItemLoot(Material.SALMON, 0.4, 32, 64),
                new ItemLoot(Material.TROPICAL_FISH, 0.4, 32, 64),
                new ItemLoot(Material.PUFFERFISH, 0.4, 15, 32),
                new ItemLoot(Material.NAUTILUS_SHELL,0.25, 2, 4),
                new ItemLoot(MiraculousFishingRegistry.ITEMS.EPIC_FISHING_TREASURE, 0.3, 1)

        ));
    }
}