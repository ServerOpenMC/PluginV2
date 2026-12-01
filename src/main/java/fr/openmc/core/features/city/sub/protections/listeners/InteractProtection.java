package fr.openmc.core.features.city.sub.protections.listeners;

import fr.openmc.core.features.city.CityPermission;
import fr.openmc.core.features.city.ProtectionsManager;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.city.models.CityPermission;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.city.sub.mascots.utils.MascotUtils;
import fr.openmc.core.features.city.sub.protections.ProtectionsManager;
import fr.openmc.core.features.shops.managers.ShopManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Set;

public class InteractProtection implements Listener {
    private final ProtectionsManager protectionsManager;
    private final ShopManager shopManager = OMCRegistry.FEATURES.SHOP.get();

    public InteractProtection() {
        this.protectionsManager = OMCRegistry.CITY_FEATURES.PROTECTIONS;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (event.getAction() == Action.PHYSICAL) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) return;
        Location location = clickedBlock.getLocation();

        ItemStack inHand = event.getItem();
        Material itemType = inHand != null ? inHand.getType() : Material.AIR;

        boolean isMinecart = isMinecart(itemType);
        boolean isTnt = itemType == Material.TNT;

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (inHand != null && inHand.getType().isEdible()) {
                Material type = clickedBlock.getType();

                if (!type.isInteractable()) return;
            }
            
            if (shopManager.getShopAt(location) != null) return;
            
            if (Tag.SHULKER_BOXES.isTagged(clickedBlock.getType())
                    || clickedBlock.getType().name().endsWith("CHEST")
                    || clickedBlock.getType().name().endsWith("BARREL")) {
                protectionsManager.checkPermissions(player, event.getClickedBlock().getLocation(), event, CityPermission.OPEN_CHEST, true);
            } else {
                protectionsManager.checkPermissions(player, event.getClickedBlock().getLocation(), event, CityPermission.INTERACT, true);
            }
        }

        if (!isMinecart) return;
        if (isTnt) return;

        protectionsManager.verify(player, event, location);
    }

    private static final Set<EntityType> INTERACTION_REFUSED = new HashSet<>(Set.of(
            EntityType.ITEM_FRAME,
            EntityType.GLOW_ITEM_FRAME,
            EntityType.SULFUR_CUBE
    ));

    @EventHandler
    public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        
        Entity rightClicked = event.getRightClicked();
        if (rightClicked instanceof Player) return;
        
        if (!INTERACTION_REFUSED.contains(rightClicked.getType())) return;

        if (MascotUtils.canBeAMascot(rightClicked)) return;

        protectionsManager.verify(event.getPlayer(), event, rightClicked.getLocation());
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        protectionsManager.checkPermissions(event.getPlayer(), event.getBlock().getLocation(), event, CityPermission.PLACE, false);
    }

    @EventHandler
    public void onBucketFill(PlayerBucketFillEvent event) {
        protectionsManager.checkPermissions(event.getPlayer(), event.getBlock().getLocation(), event, CityPermission.BREAK, false);
    }

    private boolean isMinecart(Material type) {
        return switch (type) {
            case MINECART, CHEST_MINECART, FURNACE_MINECART, HOPPER_MINECART, TNT_MINECART, COMMAND_BLOCK_MINECART ->
                    true;
            default -> false;
        };
    }
}
