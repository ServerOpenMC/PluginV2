package fr.openmc.core.features.city.sub.protections.listeners;

import fr.openmc.core.features.city.registry.CityRegistry;
import fr.openmc.core.features.city.sub.protections.ProtectionsManager;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class TramplingProtection implements Listener {
    private final ProtectionsManager protectionsManager;

    public TramplingProtection() {
        this.protectionsManager = CityRegistry.CITY_FEATURES.PROTECTIONS;
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityInteract(EntityInteractEvent event) {
        Block block = event.getBlock();
        if (block.getType() == Material.FARMLAND) {
            protectionsManager.verify(event.getEntity(), event, block.getLocation());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerTrampling(PlayerInteractEvent event) {
        if (event.useInteractedBlock() == Event.Result.DENY) return;
        if (event.getAction() == Action.PHYSICAL) {
            if (event.getClickedBlock() == null) return;
            if (event.getClickedBlock().getType() == Material.FARMLAND) {
                protectionsManager.verify(event.getPlayer(), event, event.getClickedBlock().getLocation());
            }
        }
    }
}
