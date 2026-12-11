package fr.openmc.core.features.events.contents.dailyevents.listeners;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.DailyEventsManager;
import fr.openmc.core.features.events.contents.dailyevents.models.dailyevent.DailyEvent;
import fr.openmc.core.features.events.contents.dailyevents.models.dailyevent.HasBroadcast;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Set;

public class PlayerJoinListener implements Listener {
    private static final DailyEventsManager dailyEventsManager = OMCRegistry.FEATURES.DAILY_EVENTS.get();

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!dailyEventsManager.isActiveDailyEvent()) return;

        DailyEvent active = dailyEventsManager.getActiveDailyEvent();

        if (active instanceof HasBroadcast hasBroadcast)
            hasBroadcast.sendStartBroadcast(Set.of(event.getPlayer()));
    }
}
