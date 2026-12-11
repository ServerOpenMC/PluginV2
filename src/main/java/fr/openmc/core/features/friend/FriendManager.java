package fr.openmc.core.features.friend;

import com.j256.ormlite.support.ConnectionSource;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.annotations.Credit;
import fr.openmc.core.bootstrap.features.types.HasCommands;
import fr.openmc.core.bootstrap.features.types.HasDatabase;
import fr.openmc.core.features.friend.commands.FriendCommand;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Credit(developers = {"Axeno"})
public class FriendManager extends Feature implements HasDatabase, HasCommands {

    private static final long REQUEST_TIMEOUT_TICKS = 6000L;
    private static final Map<FriendRequest, BukkitTask> requestTasks = new HashMap<>();

    @Getter
    public static final List<FriendRequest> friendsRequests = new ArrayList<>();

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new FriendCommand()
        );
    }

    @Override
    public void initDB(ConnectionSource connectionSource) throws SQLException {
        FriendSQLManager.initDB(connectionSource);
    }

    public static CompletableFuture<List<UUID>> getFriendsAsync(UUID playerUUID) {
        return FriendSQLManager.getAllFriendsAsync(playerUUID);
    }

    public static void addFriend(UUID playerUUID, UUID friendUUID) {
        if (areFriends(playerUUID, friendUUID)) return;
        FriendSQLManager.addInDatabase(playerUUID, friendUUID);

        removeRequest(getRequestFromTo(playerUUID, friendUUID));
        removeRequest(getRequestFromTo(friendUUID, playerUUID));
    }

    public static boolean removeFriend(UUID playerUUID, UUID friendUUID) {
        return FriendSQLManager.removeInDatabase(playerUUID, friendUUID);
    }

    public static boolean areFriends(UUID playerUUID, UUID friendUUID) {
        return FriendSQLManager.areFriends(playerUUID, friendUUID);
    }

    public static Timestamp getTimestamp(UUID playerUUID, UUID friendUUID) {
        return FriendSQLManager.getTimestamp(playerUUID, friendUUID);
    }

    public static void addRequest(UUID senderUUID, UUID receiverUUID) {
        if (isRequestPending(senderUUID)) {
            return;
        }

        FriendRequest request = new FriendRequest(senderUUID, receiverUUID);
        friendsRequests.add(request);

        BukkitTask task = Bukkit.getScheduler().runTaskLater(
                OMCPlugin.getInstance(),
                () -> expireRequest(request),
                REQUEST_TIMEOUT_TICKS
        );
        requestTasks.put(request, task);
    }

    public static void removeRequest(FriendRequest request) {
        if (request == null) return;
        BukkitTask task = requestTasks.remove(request);
        if (task != null) task.cancel();

        friendsRequests.remove(request);
    }

    private static void expireRequest(FriendRequest request) {
        if (!friendsRequests.contains(request)) return;

        sendExpiryMessage(request.getSenderUUID());
        sendExpiryMessage(request.getReceiverUUID());
        removeRequest(request);
    }

    private static void sendExpiryMessage(UUID playerUUID) {
        Player player = Bukkit.getPlayer(playerUUID);
        if (player == null) return;
        MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.request.expired"), Prefix.FRIEND, MessageType.INFO, true);
    }

    public static FriendRequest getRequestFromTo(UUID senderUUID, UUID receiverUUID) {
        for (FriendRequest request : friendsRequests) {
            if (request.getSenderUUID().equals(senderUUID) && request.getReceiverUUID().equals(receiverUUID)) {
                return request;
            }
        }
        return null;
    }

    public static boolean hasRequestBetween(UUID senderUUID, UUID receiverUUID) {
        return friendsRequests.stream().anyMatch(request ->
                (request.getSenderUUID().equals(senderUUID) && request.getReceiverUUID().equals(receiverUUID)) ||
                        (request.getSenderUUID().equals(receiverUUID) && request.getReceiverUUID().equals(senderUUID))
        );
    }

    public static boolean hasReceivedRequestFrom(UUID receiverUUID, UUID senderUUID) {
        return friendsRequests.stream().anyMatch(request ->
                request.getSenderUUID().equals(senderUUID) && request.getReceiverUUID().equals(receiverUUID)
        );
    }

    public static boolean isRequestPending(UUID uuid) {
        return friendsRequests.stream().anyMatch(request -> request.containsUUID(uuid));
    }

    @Override
    protected void save() {
        requestTasks.values().forEach(BukkitTask::cancel);
        requestTasks.clear();
        friendsRequests.clear();
    }
}
