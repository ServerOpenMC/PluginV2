package fr.openmc.core.features.friend;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;
import java.util.List;

/**
 * Gère la persistance des amitiés en base de données via ORMLite.
 */
public class FriendSQLManager {

    private static Dao<Friend, Long> friendsDao;

    /**
     * Initialise la table des amitiés si elle n'existe pas et crée le DAO associé.
     *
     * @param connectionSource connexion à la base de données
     * @throws SQLException en cas d'erreur lors de l'initialisation
     */
    public static void initDB(ConnectionSource connectionSource) throws SQLException {
        TableUtils.createTableIfNotExists(connectionSource, Friend.class);
        friendsDao = DaoManager.createDao(connectionSource, Friend.class);
    }

    /**
     * Charge toutes les amitiés depuis la base de données.
     *
     * @return la liste de toutes les amitiés
     * @throws SQLException en cas d'erreur lors de la lecture
     */
    public static List<Friend> loadAll() throws SQLException {
        return friendsDao.queryForAll();
    }

    /**
     * Enregistre une nouvelle amitié en base de données.
     *
     * @param friend l'amitié à enregistrer
     * @throws SQLException en cas d'erreur lors de l'écriture
     */
    public static void create(Friend friend) throws SQLException {
        friendsDao.create(friend);
    }

    /**
     * Supprime une amitié de la base de données.
     *
     * @param friend l'amitié à supprimer
     * @throws SQLException en cas d'erreur lors de la suppression
     */
    public static void delete(Friend friend) throws SQLException {
        friendsDao.delete(friend);
    }

    /**
     * Met à jour une amitié existante en base de données.
     *
     * @param friend l'amitié à mettre à jour
     * @throws SQLException en cas d'erreur lors de la mise à jour
     */
    public static void update(Friend friend) throws SQLException {
        friendsDao.update(friend);
    }
}
