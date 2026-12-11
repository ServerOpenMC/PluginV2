package fr.openmc.core.features.mainmenu.listeners;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.mainmenu.MainMenu;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class MainMenuListener implements Listener {
    private static final MainMenu MAIN_MENU = OMCRegistry.FEATURES.MAIN_MENU.get();

    @EventHandler
    void onPlayerJoin(PlayerJoinEvent event) {
        Player bukkitPlayer = event.getPlayer();
        ServerGamePacketListenerImpl connection =
                OMCPlayer.unwrapCraftPlayer(bukkitPlayer).getHandle().connection;

        MAIN_MENU.inject(bukkitPlayer.getUniqueId(), connection);
    }

    @EventHandler
    void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        MAIN_MENU.removeInject(uuid);
    }
}