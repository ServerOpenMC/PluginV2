package fr.openmc.core.features.playerwarp;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/**
 * Gère la persistance des warps joueurs en base de données via ORMLite.
 */
public class PlayerWarpSQLManager {

    private static Dao<PlayerWarp, UUID> warpDao;

    /**
     * Initialise la table des warps joueurs si elle n'existe pas et crée le DAO associé.
     *
     * @param connectionSource connexion à la base de données
     * @throws SQLException en cas d'erreur lors de l'initialisation
     */
    public static void initDB(ConnectionSource connectionSource) throws SQLException {
        TableUtils.createTableIfNotExists(connectionSource, PlayerWarp.class);
        warpDao = DaoManager.createDao(connectionSource, PlayerWarp.class);
    }

    /**
     * Charge tous les warps joueurs depuis la base de données.
     *
     * @return la liste de tous les warps joueurs
     * @throws SQLException en cas d'erreur lors de la lecture
     */
    public static List<PlayerWarp> findAll() throws SQLException {
        return warpDao.queryForAll();
    }

    /**
     * Enregistre ou met à jour un warp joueur en base de données.
     *
     * @param warp le warp à enregistrer
     * @throws SQLException en cas d'erreur lors de l'écriture
     */
    public static void upsert(PlayerWarp warp) throws SQLException {
        warpDao.createOrUpdate(warp);
    }

    /**
     * Supprime le warp d'un joueur de la base de données.
     *
     * @param ownerUUID UUID du propriétaire du warp à supprimer
     * @throws SQLException en cas d'erreur lors de la suppression
     */
    public static void delete(UUID ownerUUID) throws SQLException {
        warpDao.deleteById(ownerUUID);
    }
}
