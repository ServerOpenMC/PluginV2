package fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners.protections;

import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.TerrorHouseDimensionManager;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityMountEvent;

import java.util.UUID;

// dupli
public class MountProtection implements Listener {
    private static final TerrorHouseDimensionManager terrorHouseDimensionManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_DIMENSION;

    @EventHandler(ignoreCancelled = true)
    public void onEntityMount(EntityMountEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        Entity mount = event.getMount();

        if (mount instanceof Tameable tameable) {
            if (!tameable.isTamed()) return;

            UUID ownerUUID = tameable.getOwnerUniqueId();

            if (ownerUUID == null) return;

            if (!player.getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
                return;

            if (!player.isOp())
                event.setCancelled(true);
        } else {
            if (!player.getWorld().equals(terrorHouseDimensionManager.HALLOWEEN_WORLD))
                return;

            if (!player.isOp())
                event.setCancelled(true);
        }
    }
}
