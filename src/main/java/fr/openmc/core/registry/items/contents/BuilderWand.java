package fr.openmc.core.registry.items.contents;

import dev.lone.itemsadder.api.CustomStack;
import fr.openmc.core.features.city.ProtectionsManager;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.options.UsableItem;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class BuilderWand extends CustomItem implements UsableItem {

    private static final int RADIUS = 2;

    public BuilderWand(String namespaceId) {
        super(namespaceId);
    }

    @Override
    public @NotNull ItemStack getVanilla() {
        return ItemStack.of(Material.PAPER);
    }

    @Override
    public void onLeftClick(Player player, PlayerInteractEvent event) {
        event.setCancelled(true);
        Block origin = event.getClickedBlock();
        if (origin == null) return;

        BlockFace face = event.getBlockFace();
        Material type = origin.getType();
        if (type.isAir()) return;

        ItemStack wand = player.getInventory().getItemInMainHand();
        CustomStack cs = CustomStack.byItemStack(wand);
        if (cs == null) return;

        for (int a = -RADIUS; a <= RADIUS; a++) {
            for (int b = -RADIUS; b <= RADIUS; b++) {

                Block base;
                switch (face) {
                    case UP, DOWN -> base = origin.getRelative(a, 0, b);
                    case NORTH, SOUTH -> base = origin.getRelative(a, b, 0);
                    case EAST, WEST -> base = origin.getRelative(0, b, a);
                    default -> base = null;
                }

                if (base == null) continue;

                Block toPlace = base.getRelative(face);

                if (base.getType() != type) continue;
                if (!toPlace.getType().isAir()) continue;
                if (!ProtectionsManager.canInteract(player, toPlace.getLocation())) continue;
                if (player.getGameMode() != GameMode.CREATIVE && !player.getInventory().contains(type))
                    continue;

                toPlace.setType(type, false);

                if (player.getGameMode() != GameMode.CREATIVE) {
                    for (ItemStack item : player.getInventory().getContents()) {
                        if (item == null)
                            continue;
                        if (item.getType() != type)
                            continue;

                        item.setAmount(item.getAmount() - 1);
                        break;
                    }
                }
            }
        }
    }
}
