package fr.openmc.core.features.city.sub.protections.listeners;

import fr.openmc.core.features.city.models.CityPermission;
import fr.openmc.core.features.city.registry.CityRegistry;
import fr.openmc.core.features.city.sub.protections.ProtectionsManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockProtection implements Listener {
    private final ProtectionsManager protectionsManager;

    public BlockProtection() {
        this.protectionsManager = CityRegistry.CITY_FEATURES.PROTECTIONS;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlaceBlock(BlockPlaceEvent event) {
        protectionsManager.checkPermissions(event.getPlayer(), event.getBlock().getLocation(), event, CityPermission.PLACE, true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        protectionsManager.checkPermissions(event.getPlayer(), event.getBlock().getLocation(), event, CityPermission.BREAK, false);
    }
}
