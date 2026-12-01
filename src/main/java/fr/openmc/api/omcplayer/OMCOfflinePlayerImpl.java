package fr.openmc.api.omcplayer;

import fr.openmc.api.omcplayer.sub.OMCPlayerEconomy;
import fr.openmc.api.omcplayer.sub.OMCPlayerHome;
import fr.openmc.api.omcplayer.sub.*;
import fr.openmc.core.utils.cache.CachePlayerName;
import lombok.experimental.Delegate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.object.ObjectContents;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings({"unused", "removal", "deprecation"})
public class OMCOfflinePlayerImpl implements OMCOfflinePlayer {

    @Delegate(types = OfflinePlayer.class)
    private final OfflinePlayer player;

    private final OMCPlayerHome home;
    private final OMCPlayerEconomy economy;
    private final OMCPlayerCity city;
    private final OMCPlayerMessage message;
    private final OMCPlayerCooldown cooldown;
    private final OMCPlayerSettings settings;
    private final OMCPlayerMailbox mailbox;
    private final OMCPlayerBits bits;
    private final OMCPlayerFriends friends;

    OMCOfflinePlayerImpl(OfflinePlayer player) {
        this.player = player;
        this.home = new OMCPlayerHome(player);
        this.economy = new OMCPlayerEconomy(player);
        this.city = new OMCPlayerCity(player);
        this.message = new OMCPlayerMessage(player);
        this.cooldown = new OMCPlayerCooldown(player);
        this.settings = new OMCPlayerSettings(player);
        this.mailbox = new OMCPlayerMailbox(player);
        this.bits = new OMCPlayerBits(player);
        this.friends = new OMCPlayerFriends(player);
    }

    @Override
    public Component getNameWithHead() {
        if (player == null)
            return CachePlayerName.name(null);

        String playerName = player.getName();

        if (playerName == null)
            playerName = CachePlayerName.getName(player.getUniqueId());

        return Component.textOfChildren(
                Component.object(ObjectContents.playerHead(player.getUniqueId())).color(NamedTextColor.WHITE),
                Component.space()
        ).append(Component.text(playerName));
    }

    @Override
    public OMCPlayerMessage message() {
        return message;
    }

    @Override
    public OMCPlayerSettings settings() {
        return settings;
    }

    @Override
    public @NotNull OfflinePlayer getOfflinePlayer() {
        return player;
    }

    @Override
    public OMCPlayerHome home() {
        return home;
    }

    @Override
    public OMCPlayerEconomy economy() {
        return this.economy;
    }

    @Override
    public OMCPlayerCity city() {
        return city;
    }

    @Override
    public OMCPlayerCooldown cooldown() {
        return cooldown;
    }

    @Override
    public OMCPlayerMailbox mailbox() {
        return mailbox;
    }

    @Override
    public OMCPlayerBits bits() {
        return bits;
    }

    @Override
    public OMCPlayerFriends friends() {
        return friends;
    }
}
