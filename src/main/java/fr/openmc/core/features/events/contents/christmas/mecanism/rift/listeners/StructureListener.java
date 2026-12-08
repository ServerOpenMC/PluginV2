package fr.openmc.core.features.events.contents.christmas.mecanism.rift.listeners;

import fr.openmc.core.features.events.contents.christmas.ChristmasRegistry;
import fr.openmc.core.features.events.contents.christmas.mecanism.rift.RiftManager;
import fr.openmc.core.registry.structures.events.CustomStructurePlaceEvent;
import fr.openmc.core.registry.structures.events.CustomStructureRemoveEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class StructureListener implements Listener {
    private static final RiftManager RIFT_MANAGER = ChristmasRegistry.CHRISTMAS_FEATURES.RIFT;

    @EventHandler
    public void onStructurePlace(CustomStructurePlaceEvent event) {
        if (RIFT_MANAGER.getRifts().contains(event.getPlacementId())) {
            RIFT_MANAGER.registerRegion(event.getPlacementId(), event.getWorld(),
                    event.getMin(), event.getMax());
        }
    }

    @EventHandler
    public void onStructureRemove(CustomStructureRemoveEvent event) {
        if (RIFT_MANAGER.getRifts().contains(event.getPlacementId())) {
            RIFT_MANAGER.unregisterRegion(event.getPlacementId());
        }
    }
}
