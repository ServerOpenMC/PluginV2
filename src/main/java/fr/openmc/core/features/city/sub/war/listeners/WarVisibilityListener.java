package fr.openmc.core.features.city.sub.war.listeners;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.city.sub.war.War;
import fr.openmc.core.features.city.sub.war.WarManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class WarVisibilityListener implements Listener {
    private static final WarManager warManager = OMCRegistry.CITY_FEATURES.WAR;

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        for (War war : warManager.getWarsByAttacker().values()) {
            WarManager.updateWarVisibility(war);
        }
    }
}
