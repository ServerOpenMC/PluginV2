package fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners.protections;


import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.TerrorHouseDimensionManager;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockIgniteEvent;

// dupli
public class FireProtection implements Listener {
    private static final TerrorHouseDimensionManager terrorHouseDimensionManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_DIMENSION;

    @EventHandler(ignoreCancelled = true)
    public void onFireIgnite(BlockIgniteEvent event) {
        Location loc = event.getBlock().getLocation();

        if (!loc.getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
            return;

        event.setCancelled(true);
    }
}
