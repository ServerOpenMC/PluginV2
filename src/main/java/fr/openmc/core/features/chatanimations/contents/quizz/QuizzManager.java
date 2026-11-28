package fr.openmc.core.features.chatanimations.contents.quizz;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.types.HasDatabase;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import org.bukkit.Bukkit;

import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class QuizzManager extends Feature implements HasDatabase {

    private final static Map <UUID, DBQuizzCount> cacheQuiz = new ConcurrentHashMap<>();

    private static Dao<DBQuizzCount, UUID> dao;

    @Override
    public void initDB(ConnectionSource connectionSource) throws SQLException {
        TableUtils.createTableIfNotExists(connectionSource, DBQuizzCount.class);
        dao = DaoManager.createDao(connectionSource, DBQuizzCount.class);
    }

    @Override
    protected void init() {
        try {
            for (DBQuizzCount data: dao.queryForAll()) {
                cacheQuiz.put(data.getUuid(), data);
                System.out.println(data);
            }
        } catch (SQLException e) {
            OMCLogger.error("Failed to load Quiz Data");
        }
    }

    @Override
    protected void save() {
        try {
            for (DBQuizzCount data : cacheQuiz.values()) {
                dao.createOrUpdate(data);
            }
        }catch (SQLException e) {
            OMCLogger.error("Failed to save Quizz data ");
        }
    }

    public static int getCorrectAnswers(UUID uuid) {
        DBQuizzCount data =cacheQuiz.get(uuid);
        return data == null ? 0 : data.getCorrectAnswers();
    }

    public static void addCorrectAnswer(UUID uuid) {
        DBQuizzCount data = cacheQuiz.computeIfAbsent(uuid, DBQuizzCount::new);
        data.increaseCount();
        Bukkit.getScheduler().runTaskAsynchronously(OMCPlugin.getInstance(), () -> {
            try {
                dao.createOrUpdate(data);
            } catch (SQLException e) {
                OMCLogger.error("Failed to add quiz count for {}", uuid, e);
            }
        });
    }

    private static void requireInitialized() {
        if (dao == null) {
            throw new IllegalStateException("QuizzManager database has not been initialized");
        }
    }
}


