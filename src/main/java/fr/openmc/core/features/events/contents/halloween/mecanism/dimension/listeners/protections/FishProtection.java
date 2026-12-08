package fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners.protections;

import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.TerrorHouseDimensionManager;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

// dupli
public class FishProtection implements Listener {
    private static final TerrorHouseDimensionManager terrorHouseDimensionManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_DIMENSION;

    @EventHandler(ignoreCancelled = true)
    void onFish(PlayerFishEvent event) {
        if (!event.getPlayer().getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
            return;

        if (!event.getPlayer().isOp())
            event.setCancelled(true);
    }
}
