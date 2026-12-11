package fr.openmc.core.features.friend;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import fr.openmc.core.bootstrap.integration.OMCLogger;

import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

public class FriendSQLManager {

    private static Dao<Friend, Long> friendsDao;

    public static void initDB(ConnectionSource connectionSource) throws SQLException {
        TableUtils.createTableIfNotExists(connectionSource, Friend.class);
        friendsDao = DaoManager.createDao(connectionSource, Friend.class);
    }

    /**
     * Loads all friendships from the database.
     */
    public static List<Friend> loadAll() {
        try {
            return friendsDao.queryForAll();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load friendships", e);
        }
    }

    /**
     * Replaces the table content with the new friendships.
     */
    public static void saveAll(Collection<Friend> friendships) {
        try {
            TableUtils.clearTable(friendsDao.getConnectionSource(), Friend.class);
            for (Friend friend : friendships) {
                friendsDao.createOrUpdate(friend);
            }
        } catch (SQLException e) {
            OMCLogger.error("Failed to save friendships", e);
        }
    }
}
