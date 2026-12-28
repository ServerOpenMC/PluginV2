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
 * Gère les amitiés et les demandes d'amitié.
 * Les liens d'amitié sont mis en cache en mémoire et persistés via {@link FriendSQLManager}.
 */
@Credit(developers = {"Axeno"})
public class FriendManager extends Feature implements HasDatabase, HasCommands {

    private static final long REQUEST_TIMEOUT_TICKS = 6000L;
    private static final Map<FriendRequest, BukkitTask> requestTasks = new HashMap<>();

    private static Map<UUID, Map<UUID, Friend>> friends;

    @Getter
    public static final List<FriendRequest> friendsRequests = new ArrayList<>();

    /**
     * Initialise le manager en chargeant les amitiés en cache.
     */
    @Override
    public void init() {
        loadCache();
    }

    /**
     * Libère les tâches et demandes en attente à l'arrêt du serveur.
     */
    @Override
    protected void save() {
        requestTasks.values().forEach(BukkitTask::cancel);
        requestTasks.clear();
        friendsRequests.clear();
    }

    /**
     * Charge tous les liens d'amitié depuis la base de données et reconstruit l'index mémoire.
     */
    static void loadCache() {
        List<Friend> loadedFriendships;
        try {
            loadedFriendships = FriendSQLManager.loadAll();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load friendships", e);
        }
        friends = new HashMap<>();

        for (Friend friendship : loadedFriendships) {
            indexFriendshipForPlayer(friendship.getPlayerUUID(), friendship.getFriendUUID(), friendship);
            indexFriendshipForPlayer(friendship.getFriendUUID(), friendship.getPlayerUUID(), friendship);
        }
    }

    /**
     * Ajoute une amitié dans le cache du joueur donné.
     *
     * @param playerUUID UUID du joueur propriétaire de l'entrée
     * @param friendUUID UUID de l'ami associé
     * @param friendship l'amitié à mettre en cache
     */
    private static void indexFriendshipForPlayer(UUID playerUUID, UUID friendUUID, Friend friendship) {
        friends.computeIfAbsent(playerUUID, _ -> new HashMap<>()).put(friendUUID, friendship);
    }

    /**
     * Retourne les commandes fournies par la fonctionnalité d'amitié.
     *
     * @return l'ensemble des commandes enregistrées
     */
    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new FriendCommand()
        );
    }

    /**
     * Initialise la base de données des amitiés.
     *
     * @param connectionSource connexion à la base de données
     * @throws SQLException en cas d'erreur lors de l'initialisation
     */
    @Override
    public void initDB(ConnectionSource connectionSource) throws SQLException {
        FriendSQLManager.initDB(connectionSource);
    }

    /**
     * Retourne la liste dédupliquée de toutes les amitiés en cache.
     *
     * @return la liste de toutes les amitiés, ou une liste vide si aucune n'est en cache
     */
    public static List<Friend> getFriendships() {
        if (friends == null) return List.of();

        return friends.values().stream()
                .flatMap(playerFriends -> playerFriends.values().stream())
                .distinct()
                .toList();
    }

    /**
     * Retourne la liste des UUID des amis d'un joueur.
     *
     * @param playerUUID UUID du joueur
     * @return la liste des UUID de ses amis, ou une liste vide s'il n'en a pas
     */
    public static List<UUID> getFriends(UUID playerUUID) {
        if (friends == null) return List.of();

        Map<UUID, Friend> playerFriends = friends.get(playerUUID);
        if (playerFriends == null) return List.of();

        return List.copyOf(playerFriends.keySet());
    }

    /**
     * Ajoute une amitié entre deux joueurs.
     * L'amitié est persistée en base puis ajoutée au cache, et les demandes en attente
     * entre les deux joueurs sont supprimées.
     *
     * @param playerUUID UUID du premier joueur
     * @param friendUUID UUID du second joueur
     * @return true si l'amitié a été ajoutée, false si elle existait déjà ou en cas d'erreur SQL
     */
    public static boolean addFriend(UUID playerUUID, UUID friendUUID) {
        if (friends == null) return false;
        if (areFriends(playerUUID, friendUUID)) return false;

        Friend friendship = new Friend(playerUUID, friendUUID, new Timestamp(System.currentTimeMillis()));

        try {
            FriendSQLManager.create(friendship);
        } catch (SQLException e) {
            OMCLogger.error("Failed to add friendship {} <-> {}", playerUUID, friendUUID, e);
            return false;
        }

        indexFriendshipForPlayer(playerUUID, friendUUID, friendship);
        indexFriendshipForPlayer(friendUUID, playerUUID, friendship);

        removeRequest(getRequestFromTo(playerUUID, friendUUID));
        removeRequest(getRequestFromTo(friendUUID, playerUUID));
        return true;
    }

    /**
     * Supprime l'amitié entre deux joueurs de la base de données et du cache.
     *
     * @param playerUUID UUID du premier joueur
     * @param friendUUID UUID du second joueur
     * @return true si l'amitié a été supprimée, false si elle n'existait pas ou en cas d'erreur SQL
     */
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

        return true;
    }

    /**
     * Vérifie si deux joueurs sont amis.
     *
     * @param playerUUID UUID du premier joueur
     * @param friendUUID UUID du second joueur
     * @return true s'ils sont amis, false sinon
     */
    public static boolean areFriends(UUID playerUUID, UUID friendUUID) {
        if (friends == null) return false;

        Map<UUID, Friend> playerFriends = friends.get(playerUUID);
        return playerFriends != null && playerFriends.containsKey(friendUUID);
    }

    /**
     * Retourne la date de début de l'amitié entre deux joueurs.
     *
     * @param playerUUID UUID du premier joueur
     * @param friendUUID UUID du second joueur
     * @return la date de l'amitié, ou null s'ils ne sont pas amis
     */
    public static Timestamp getTimestamp(UUID playerUUID, UUID friendUUID) {
        if (friends == null) return null;

        Map<UUID, Friend> playerFriends = friends.get(playerUUID);
        if (playerFriends == null) return null;

        Friend friendship = playerFriends.get(friendUUID);
        return friendship == null ? null : friendship.getSince();
    }

    /**
     * Crée une demande d'amitié entre deux joueurs et programme son expiration.
     *
     * @param senderUUID UUID de l'expéditeur
     * @param receiverUUID UUID du destinataire
     * @return true si la demande a été créée, false si une demande existe déjà entre eux
     */
    public static boolean addRequest(UUID senderUUID, UUID receiverUUID) {
        if (hasRequestBetween(senderUUID, receiverUUID)) {
            return false;
        }

        FriendRequest request = new FriendRequest(senderUUID, receiverUUID);
        friendsRequests.add(request);

        BukkitTask task = Bukkit.getScheduler().runTaskLater(
                OMCPlugin.getInstance(),
                () -> expireRequest(request),
                REQUEST_TIMEOUT_TICKS
        );
        requestTasks.put(request, task);
        return true;
    }

    /**
     * Annule et supprime une demande d'amitié ainsi que sa tâche d'expiration.
     *
     * @param request la demande à supprimer, peut être null
     */
    public static void removeRequest(FriendRequest request) {
        if (request == null) return;
        BukkitTask task = requestTasks.remove(request);
        if (task != null) task.cancel();

        friendsRequests.remove(request);
    }

    /**
     * Expire une demande d'amitié, prévient les joueurs concernés puis la supprime.
     */
    private static void expireRequest(FriendRequest request) {
        if (!friendsRequests.contains(request)) return;

        sendExpiryMessage(request.senderUUID());
        sendExpiryMessage(request.receiverUUID());
        removeRequest(request);
    }

    /**
     * Envoie le message d'expiration d'une demande d'amitié à un joueur s'il est en ligne.
     */
    private static void sendExpiryMessage(UUID playerUUID) {
        Player player = Bukkit.getPlayer(playerUUID);
        if (player == null) return;
        MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.request.expired"), Prefix.FRIEND, MessageType.INFO, true);
    }

    /**
     * Recherche une demande d'amitié envoyée par un joueur à un autre.
     *
     * @param senderUUID UUID de l'expéditeur
     * @param receiverUUID UUID du destinataire
     * @return la demande correspondante, ou null si elle n'existe pas
     */
    public static FriendRequest getRequestFromTo(UUID senderUUID, UUID receiverUUID) {
        for (FriendRequest request : friendsRequests) {
            if (request.senderUUID().equals(senderUUID) && request.receiverUUID().equals(receiverUUID)) {
                return request;
            }
        }
        return null;
    }

    /**
     * Vérifie si une demande d'amitié existe entre deux joueurs, peu importe le sens.
     *
     * @param senderUUID UUID du premier joueur
     * @param receiverUUID UUID du second joueur
     * @return true si une demande existe entre eux, false sinon
     */
    public static boolean hasRequestBetween(UUID senderUUID, UUID receiverUUID) {
        return friendsRequests.stream().anyMatch(request ->
                (request.senderUUID().equals(senderUUID) && request.receiverUUID().equals(receiverUUID)) ||
                        (request.senderUUID().equals(receiverUUID) && request.receiverUUID().equals(senderUUID))
        );
    }

    /**
     * Vérifie si un joueur a reçu une demande d'amitié d'un autre joueur.
     *
     * @param receiverUUID UUID du destinataire
     * @param senderUUID UUID de l'expéditeur
     * @return true si la demande a été reçue, false sinon
     */
    public static boolean hasReceivedRequestFrom(UUID receiverUUID, UUID senderUUID) {
        return friendsRequests.stream().anyMatch(request ->
                request.senderUUID().equals(senderUUID) && request.receiverUUID().equals(receiverUUID)
        );
    }
}
