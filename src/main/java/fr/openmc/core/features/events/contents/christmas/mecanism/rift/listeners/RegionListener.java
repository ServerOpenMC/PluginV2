package fr.openmc.core.features.events.contents.christmas.mecanism.rift.listeners;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.events.contents.christmas.ChristmasRegistry;
import fr.openmc.core.features.events.contents.christmas.mecanism.dimension.ChristmasDimensionManager;
import fr.openmc.core.features.events.contents.christmas.mecanism.rift.RiftManager;
import fr.openmc.core.registry.regions.events.EntityCustomRegionEnterEvent;
import fr.openmc.core.utils.bukkit.PlayerUtils;
import fr.openmc.core.utils.world.LocationUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.UUID;

public class RegionListener implements Listener {
    private static final RiftManager RIFT_MANAGER = ChristmasRegistry.CHRISTMAS_FEATURES.RIFT;
    private static final ChristmasDimensionManager CHRISTMAS_DIMENSION_MANAGER = ChristmasRegistry.CHRISTMAS_FEATURES.CHRISTMAS_DIMENSION;

    @EventHandler
    public void onRiftEnter(EntityCustomRegionEnterEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!RIFT_MANAGER.getRifts().contains(UUID.fromString(event.getRegion().getKey()))) return;

        OMCPlayer omcPlayer = OMCPlayer.of(player);
        Location spawnLoc = player.getLocation().clone();
        spawnLoc.setWorld(CHRISTMAS_DIMENSION_MANAGER.CHRISTMAS_WORLD);

        PlayerUtils.sendFadeTitleTeleport(omcPlayer,
                LocationUtils.findSafeSpawnLocation(CHRISTMAS_DIMENSION_MANAGER.CHRISTMAS_WORLD,
                        spawnLoc,
                        0,
                        100,
                        20).add(0, 1, 0));
    }
}
