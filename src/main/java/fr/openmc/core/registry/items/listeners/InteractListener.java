package fr.openmc.core.registry.items.listeners;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.options.LootboxBlock;
import fr.openmc.core.registry.items.options.UsableItem;
import fr.openmc.core.utils.bukkit.ItemUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

public class InteractListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        OMCPlayer player = OMCPlayer.of(event.getPlayer());

        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        Optional<CustomItem> item = OMCRegistry.CUSTOM_ITEMS.get(itemInHand);

        if (item.isEmpty()) return;

        if (item.get() instanceof UsableItem usable) {
            Action action = event.getAction();

            if (player.isSneaking()) usable.onSneakClick(player, event);
            else if (action.isLeftClick()) usable.onLeftClick(player, event);
            else if (action.isRightClick()) usable.onRightClick(player, event);
        } else if (item.get() instanceof LootboxBlock lootbox
                && event.getAction() == Action.RIGHT_CLICK_AIR) {
            ItemUtils.removeItemInHand(player, item.get().getBest());
            lootbox.getLootbox().open(player);
        }
    }

    @EventHandler
    public void onClickOnEntity(PlayerInteractAtEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        OMCPlayer player = OMCPlayer.of(event.getPlayer());
        if (player.isSneaking()) return;

        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        Optional<CustomItem> item = OMCRegistry.CUSTOM_ITEMS.get(itemInHand);

        if (item.isEmpty()) return;

        if (item.get() instanceof UsableItem usable) {
            usable.onClickOnEntity(player, event);
        }
    }
}
