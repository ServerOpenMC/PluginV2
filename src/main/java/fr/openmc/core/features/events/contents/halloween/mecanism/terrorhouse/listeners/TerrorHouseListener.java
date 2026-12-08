package fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.listeners;

import fr.openmc.api.cooldown.CooldownEndEvent;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseEventManager;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class TerrorHouseListener implements Listener {
    private static final TerrorHouseEventManager terrorHouseEventManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_EVENT;

    @EventHandler
    public void onEventEnd(CooldownEndEvent event) {
        if (!event.getGroup().equals(TerrorHouseEventManager.EVENT_GROUP)) return;

        terrorHouseEventManager.stopEvent();
    }
}
