package fr.openmc.core.features.dailybonus.listeners;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.dailybonus.DailyBonusManager;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class DailyBonusJoinListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        OMCPlayer player = OMCPlayer.of(event.getPlayer());
        if (DailyBonusManager.hasClaimedToday(player)) return;
        player.message().sendInfo(TranslationManager.translation("feature.dailybonus.join"));
    }
}
