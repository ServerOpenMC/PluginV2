package fr.openmc.core.features.bits.contents.items;

import fr.openmc.core.features.bits.registry.BitsRegistry;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.options.LootboxBlock;
import fr.openmc.core.registry.lootboxes.CustomLootbox;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

public class KitchenBox extends CustomItem implements LootboxBlock {
    public KitchenBox(String id) {
        super(id);
    }

    @Override
    public @NonNull ItemStack getVanilla() {
        return new ItemStack(Material.GLASS);
    }

    @Override
    public CustomLootbox getLootbox() {
        return BitsRegistry.LOOTBOXES.KITCHEN_BOX;
    }
}