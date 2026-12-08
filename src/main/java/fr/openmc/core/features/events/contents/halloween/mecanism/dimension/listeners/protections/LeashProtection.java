package fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners.protections;

import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.TerrorHouseDimensionManager;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import org.bukkit.event.player.PlayerUnleashEntityEvent;

// dupli
public class LeashProtection implements Listener {
    private static final TerrorHouseDimensionManager terrorHouseDimensionManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_DIMENSION;

    @EventHandler(ignoreCancelled = true)
    void onLeash(PlayerLeashEntityEvent event) {
        if (!event.getPlayer().getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
            return;

        if (!event.getPlayer().isOp())
            event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    void onUnleash(PlayerUnleashEntityEvent event) {
        if (!event.getPlayer().getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
            return;

        if (!event.getPlayer().isOp())
            event.setCancelled(true);
    }

}
