package fr.openmc.core.features.friend;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;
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
    public static List<Friend> loadAll() throws SQLException {
        return friendsDao.queryForAll();
    }

    /**
     * Persists a new friendship.
     */
    public static void create(Friend friend) throws SQLException {
        friendsDao.create(friend);
    }

    /**
     * Deletes a friendship.
     */
    public static void delete(Friend friend) throws SQLException {
        friendsDao.delete(friend);
    }

    /**
     * Updates a friendship.
     */
    public static void update(Friend friend) throws SQLException {
        friendsDao.update(friend);
    }
}
