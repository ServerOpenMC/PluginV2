package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.items;

import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.MiraculousFishingRegistry;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.options.LootboxBlock;
import fr.openmc.core.registry.lootboxes.CustomLootbox;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class FishingFurnitureLootbox extends CustomItem implements LootboxBlock {
    public FishingFurnitureLootbox(String id) {
        super(id);
    }

    @Override
    public ItemStack getVanilla() {
        return new ItemStack(Material.GLASS);
    }

    @Override
    public CustomLootbox getLootbox() {
        return MiraculousFishingRegistry.LOOTBOXES.FISHING_FURNITURE;
    }
}
