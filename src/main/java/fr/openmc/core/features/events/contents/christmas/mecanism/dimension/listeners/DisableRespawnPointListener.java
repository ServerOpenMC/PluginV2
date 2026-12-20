package fr.openmc.core.features.events.contents.christmas.mecanism.dimension.listeners;

import fr.openmc.core.features.events.contents.christmas.mecanism.dimension.ChristmasWorldUtils;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class DisableRespawnPointListener implements Listener {

    @EventHandler
    public void onBedEnter(PlayerBedEnterEvent event) {
        if (ChristmasWorldUtils.isInChristmasWorld(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onRespawnAnchorInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) return;
        if (event.getClickedBlock().getType() != Material.RESPAWN_ANCHOR) return;
        if (ChristmasWorldUtils.isChristmasWorld(event.getClickedBlock().getWorld())) {
            event.setCancelled(true);
        }
    }
}
