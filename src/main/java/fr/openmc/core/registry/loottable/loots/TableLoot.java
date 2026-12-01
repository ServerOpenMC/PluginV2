package fr.openmc.core.registry.loottable.loots;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.LootReward;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;

@Getter
public class TableLoot implements CustomLoot, RepresentedItem {
    @Setter
    private double chance;
    private final ItemStack item;
    private final CustomLootTable lootTable;
    private final boolean giveRewards;

    public TableLoot(CustomLootTable lootTable, boolean giveRewards) {
        this(lootTable, 1, giveRewards);
    }

    public TableLoot(CustomLootTable lootTable, double chance, boolean giveRewards) {
        this.chance = chance;
        this.lootTable = lootTable;
        this.giveRewards = giveRewards;
        this.item = null;
    }

    public TableLoot(CustomLootTable lootTable, Material item, double chance, boolean giveRewards) {
        this(lootTable, ItemStack.of(item), chance, giveRewards);
    }

    public TableLoot(CustomLootTable lootTable, Material item, boolean giveRewards) {
        this(lootTable, ItemStack.of(item), 1, giveRewards);
    }

    public TableLoot(CustomLootTable lootTable, ItemStack item, double chance, boolean giveRewards) {
        this.chance = chance;
        this.lootTable = lootTable;
        this.giveRewards = giveRewards;
        this.item = item;
    }

    public TableLoot(CustomLootTable lootTable, ItemStack item, boolean giveRewards) {
        this(lootTable, item, 1, giveRewards);
    }

    public TableLoot(CustomLootTable lootTable, CustomItem item, double chance, boolean giveRewards) {
        this(lootTable, item.getBest(), chance, giveRewards);
    }

    public TableLoot(CustomLootTable lootTable, CustomItem item, boolean giveRewards) {
        this(lootTable, item.getBest(), 1, giveRewards);
    }

    @Override
    public ItemStack getRepresentativeItem() {
        return item;
    }

    @Override
    public Component getDisplayText() {
        return lootTable.getName();
    }

    @Override
    public LootReward run(OfflinePlayer receiver) {
        if (this.giveRewards)
            return lootTable.rollLoots(receiver).copy();
        else
            return lootTable.rollLoots().copy();
    }
}