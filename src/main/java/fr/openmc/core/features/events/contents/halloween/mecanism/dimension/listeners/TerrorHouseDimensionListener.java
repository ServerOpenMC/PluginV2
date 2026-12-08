package fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.commands.utils.SpawnManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.TerrorHouseDimensionManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseEventManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.advancement.floor.Floors;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.chests.LootChestManager;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.registry.regions.CustomRegion;
import fr.openmc.core.registry.regions.events.EntityCustomRegionEnterEvent;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;

public class TerrorHouseDimensionListener implements Listener {
    private static final TerrorHouseDimensionManager terrorHouseDimensionManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_DIMENSION;
    private static final TerrorHouseEventManager terrorHouseEventManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_EVENT;
    private static final TerrorHouseManager terrorHouseManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE;
    private static final LootChestManager lootChestManager = HalloweenRegistry.HALLOWEEN_FEATURES.LOOT_CHEST;
    private static final SpawnManager spawnManager = OMCRegistry.FEATURES.SPAWN.get();


    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (player.getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
            player.teleport(spawnManager.getSpawnLocation());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getPlayer();

        if (player.getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD)) {
            player.teleport(spawnManager.getSpawnLocation());
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();

        if (terrorHouseEventManager.getTerrorHouseDB().isActive()) {
            if (event.getFrom().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
                terrorHouseManager.getWitchHouseAmbient().reset(player);

            if (player.getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
                terrorHouseManager.getWitchHouseAmbient().apply(player);
        } else {
            if (player.isOp()) return;

            if (player.getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD)) {
                player.teleport(spawnManager.getSpawnLocation());
                MessagesManager.sendMessage(player,
                        TranslationManager.translation("feature.events.halloween.festival.player_not_allow"),
                        Prefix.HALLOWEEN,
                        MessageType.INFO,
                        true
                );
            }
        }
    }

    @EventHandler
    public void onHouseRegionEnter(EntityCustomRegionEnterEvent event) {
        CustomRegion region = event.getRegion();

        if (!region.getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
            return;

        Entity entity = event.getEntity();

        Floors floors = terrorHouseManager.enabledFloors.stream()
                .filter(floor -> floor.getFloor().getRegion().equals(region))
                .findAny().orElse(null);

        if (floors == null)
            checkAndRepulse(region, entity);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();

        if (!event.getPlayer().getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
            return;

        if (block != null && block.getType().equals(Material.CHEST)) {
            lootChestManager.openChestAt(block.getLocation(), event.getPlayer());
            event.setCancelled(true);
            return;
        }

        if (event.getHand() != EquipmentSlot.HAND)
            return;

        Material item = event.getMaterial();

        if (item == Material.ENDER_PEARL || item == Material.CHORUS_FRUIT || item == Material.WIND_CHARGE) {
            event.setCancelled(true);
            MessagesManager.sendMessage(
                    event.getPlayer(),
                    TranslationManager.translation("feature.events.halloween.festival.player_not_allow"),
                    Prefix.HALLOWEEN,
                    MessageType.INFO,
                    false
            );
        }
    }

    @EventHandler
    public void onPlayerBreakBlock(BlockBreakEvent event) {
        if (!event.getPlayer().getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
            return;

        if (!event.getPlayer().isOp())
            event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerPlaceBlock(BlockPlaceEvent event) {
        if (!event.getPlayer().getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
            return;

        if (!event.getPlayer().isOp())
            event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerToggleGlide(EntityToggleGlideEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!player.getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD)) return;

        if (event.isGliding()) {
            event.setCancelled(true);
            MessagesManager.sendMessage(
                    player,
                    TranslationManager.translation("feature.events.halloween.festival.player_not_allow"),
                    Prefix.HALLOWEEN,
                    MessageType.INFO,
                    false
            );
        }
    }

    private void checkAndRepulse(CustomRegion region, Entity entity) {
        if (terrorHouseManager.useRegions.contains(region))
            if (entity instanceof Player player) {
                terrorHouseManager.repulsePlayer(region, player, -2);
                MessagesManager.sendMessage(player,
                        TranslationManager.translation("feature.events.halloween.festival.floor_lock"),
                        Prefix.HALLOWEEN,
                        MessageType.INFO,
                        true
                );
            }
    }
}
