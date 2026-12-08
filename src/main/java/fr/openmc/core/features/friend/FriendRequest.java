package fr.openmc.core.features.friend;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.utils.cache.CacheOfflinePlayer;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FriendRequest extends BukkitRunnable {

    private static final FriendManager FRIEND_MANAGER = OMCRegistry.FEATURES.FRIENDS.get();
    private final List<UUID> uuids = new ArrayList<>();

    public FriendRequest(UUID firstUUID, UUID secondUUID) {
        this.uuids.add(firstUUID);
        this.uuids.add(secondUUID);
    }

    public UUID getSenderUUID() {
        return uuids.getFirst();
    }

    public UUID getReceiverUUID() {
        return uuids.get(1);
    }

    public boolean containsUUID(UUID uuid) {
        return uuids.contains(uuid);
    }

    public void sendRequest() {
        this.runTaskLater(OMCPlugin.getInstance(), 6000L);
    }

    public void removeRequest() {
        sendExpiryMessage(uuids.get(0));
        sendExpiryMessage(uuids.get(1));
        OMCOfflinePlayer.of(uuids.getFirst()).friends().removeRequest(this);
        uuids.clear();
    }

    private void sendExpiryMessage(UUID playerUUID) {
        if (isPlayerOnline(playerUUID)) {
            Player player = Bukkit.getPlayer(playerUUID);
            if (player != null) {
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.request.expired"), Prefix.FRIEND, MessageType.INFO, true);
            }
        }
    }

    @Override
    public void run() {
        if (!FRIEND_MANAGER.getFriendsRequests().contains(this)) return;
        removeRequest();
    }

    private boolean isPlayerOnline(UUID playerUUID) {
        return CacheOfflinePlayer.getOfflinePlayer(playerUUID).isOnline();
    }
}
