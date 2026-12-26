package fr.openmc.core.features.displays.bossbar;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class BossbarListener implements Listener {
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        BossbarManager.removePlayer(event.getPlayer());
    }
}
