package fr.openmc.core.listeners;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Pas de panique, uniquement un listener pour simplifier la vie des premiers rédemarrages.
 */
public class DevOpListener implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!OMCPlugin.isDevVersion()) return;
        if (!Bukkit.getOperators().isEmpty()) return;

        Player player = event.getPlayer();
        player.setOp(true);
        OMCLogger.infoFormatted("DEV : {} est op (premier joueur connecté)", player.getName());
        MessagesManager.sendMessage(player, TranslationManager.translation("core.player.op.dev_env"), Prefix.OPENMC, MessageType.INFO, true);
    }
}
