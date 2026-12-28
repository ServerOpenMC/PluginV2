package fr.openmc.core.features.events.contents.christmas.mecanism.dimension.listeners;

import fr.openmc.core.commands.utils.SpawnManager;
import fr.openmc.core.features.events.contents.christmas.mecanism.dimension.ChristmasWorldUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

public class DisableRespawnListener implements Listener {
    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (ChristmasWorldUtils.isChristmasWorld(event.getRespawnLocation())) {
            event.setRespawnLocation(SpawnManager.getSpawnLocation());
        }
    }
}
