package fr.openmc.core.features.friend;

import com.j256.ormlite.support.ConnectionSource;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.annotations.Credit;
import fr.openmc.core.bootstrap.features.types.HasCommands;
import fr.openmc.core.bootstrap.features.types.HasDatabase;
import fr.openmc.core.bootstrap.integration.OMCLogger;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Manages friendships and pending friend requests.
 * Friendships are cached in memory and persisted through {@link FriendSQLManager}.
 */
@Credit(developers = {"Axeno"})
public class FriendManager extends Feature implements HasDatabase, HasCommands {

    private static final long REQUEST_TIMEOUT_TICKS = 6000L;
    private static final Map<FriendRequest, BukkitTask> requestTasks = new HashMap<>();

    private static Map<UUID, Map<UUID, Friend>> friends;
    private static List<Friend> friendships;

    @Getter
    public static final List<FriendRequest> friendsRequests = new ArrayList<>();

    @Override
    public void init() {
        loadCache();
    }

    /**
     * Loads all friendships from the database and rebuilds the in-memory index.
     */
    static void loadCache() {
        try {
            friendships = new ArrayList<>(FriendSQLManager.loadAll());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load friendships", e);
        }
        friends = new HashMap<>();

        for (Friend friendship : friendships) {
            index(friendship.getPlayerUUID(), friendship.getFriendUUID(), friendship);
            index(friendship.getFriendUUID(), friendship.getPlayerUUID(), friendship);
        }
    }

    private static void index(UUID playerUUID, UUID friendUUID, Friend friendship) {
        friends.computeIfAbsent(playerUUID, _ -> new HashMap<>()).put(friendUUID, friendship);
    }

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

    public static List<UUID> getFriends(UUID playerUUID) {
        if (friends == null) return List.of();

        Map<UUID, Friend> playerFriends = friends.get(playerUUID);
        if (playerFriends == null) return List.of();

        return List.copyOf(playerFriends.keySet());
    }

    public static boolean addFriend(UUID playerUUID, UUID friendUUID) {
        if (friends == null || friendships == null) return false;
        if (areFriends(playerUUID, friendUUID)) return false;

        Friend friendship = new Friend(playerUUID, friendUUID, new Timestamp(System.currentTimeMillis()));

        try {
            FriendSQLManager.create(friendship);
        } catch (SQLException e) {
            OMCLogger.error("Failed to add friendship {} <-> {}", playerUUID, friendUUID, e);
            return false;
        }

        friendships.add(friendship);
        index(playerUUID, friendUUID, friendship);
        index(friendUUID, playerUUID, friendship);

        removeRequest(getRequestFromTo(playerUUID, friendUUID));
        removeRequest(getRequestFromTo(friendUUID, playerUUID));
        return true;
    }

    public static boolean removeFriend(UUID playerUUID, UUID friendUUID) {
        if (friends == null) return false;

        Map<UUID, Friend> playerFriends = friends.get(playerUUID);
        if (playerFriends == null) return false;

        Friend friendship = playerFriends.get(friendUUID);
        if (friendship == null) return false;

        try {
            FriendSQLManager.delete(friendship);
        } catch (SQLException e) {
            OMCLogger.error("Failed to remove friendship {} <-> {}", playerUUID, friendUUID, e);
            return false;
        }

        playerFriends.remove(friendUUID);

        Map<UUID, Friend> friendFriends = friends.get(friendUUID);
        if (friendFriends != null) {
            friendFriends.remove(playerUUID);
        }

        friendships.remove(friendship);
        return true;
    }

    public static boolean areFriends(UUID playerUUID, UUID friendUUID) {
        if (friends == null) return false;

        Map<UUID, Friend> playerFriends = friends.get(playerUUID);
        return playerFriends != null && playerFriends.containsKey(friendUUID);
    }

    public static Timestamp getTimestamp(UUID playerUUID, UUID friendUUID) {
        if (friends == null) return null;

        Map<UUID, Friend> playerFriends = friends.get(playerUUID);
        if (playerFriends == null) return null;

        Friend friendship = playerFriends.get(friendUUID);
        return friendship == null ? null : friendship.getSince();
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
        // request state needs to be cleaned up on shutdown.
        requestTasks.values().forEach(BukkitTask::cancel);
        requestTasks.clear();
        friendsRequests.clear();
    }
}
