package fr.openmc.core.features.dailybonus;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.types.HasCommands;
import fr.openmc.core.bootstrap.features.types.HasDatabase;
import fr.openmc.core.bootstrap.features.types.HasListeners;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.bootstrap.listeners.ListenerFactory;
import fr.openmc.core.features.dailybonus.commands.DailyBonusCommands;
import fr.openmc.core.features.dailybonus.listeners.DailyBonusJoinListener;
import fr.openmc.core.features.dailybonus.models.DailyBonus;
import fr.openmc.core.features.dailybonus.rewards.DailyRewards;
import fr.openmc.core.utils.text.DateUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.j256.ormlite.dao.DaoManager.createDao;

public class DailyBonusManager extends Feature implements HasCommands, HasDatabase, HasListeners {

    private static Dao<DailyBonus, UUID> dao;

    public static List<DailyBonus> getTopStreaks() {
        String today = DateUtils.getLocalDateTime().toLocalDate().toString();
        String yesterday = DateUtils.getLocalDateTime().minusDays(1).toLocalDate().toString();

        try {
            return dao.queryBuilder().orderBy("streak", false).limit(10L).where().in("lastClaim", today, yesterday).query();
        } catch (SQLException e) {
            OMCLogger.error("Erreur lors de la récupération des meilleurs streaks du bonus quotidien", e);
            return List.of();
        }
    }

    public static int getStreak(OMCPlayer player) {
        try {
            DailyBonus dailyBonus = dao.queryForId(player.getUniqueId());
            if (dailyBonus == null) {
                return 0;
            }
            String today = DateUtils.getLocalDateTime().toLocalDate().toString();
            String yesterday = DateUtils.getLocalDateTime().minusDays(1).toLocalDate().toString();

            if (dailyBonus.getLastClaim().equals(today) || dailyBonus.getLastClaim().equals(yesterday)) {
                return dailyBonus.getStreak();
            }
            return 0;
        } catch (SQLException e) {
            OMCLogger.error("Erreur lors de la récupération du streak du bonus quotidien pour le joueur " + player.getUniqueId(), e);
            return 0;
        }
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(new DailyBonusCommands());
    }

    @Override
    public void initDB(ConnectionSource connectionSource) throws SQLException {
        TableUtils.createTableIfNotExists(connectionSource, DailyBonus.class);
        dao = createDao(connectionSource, DailyBonus.class);
    }

    public static void claim(OMCPlayer player) {
        String today = DateUtils.getLocalDateTime().toLocalDate().toString();
        String yesterday = DateUtils.getLocalDateTime().minusDays(1).toLocalDate().toString();

        try {
            DailyBonus dailyBonus = dao.queryForId(player.getUniqueId());
            if (dailyBonus == null) {
                dailyBonus = new DailyBonus(player.getUniqueId(), today, 1);
                dao.create(dailyBonus);
            } else if (!dailyBonus.getLastClaim().equals(today)) {
                if (dailyBonus.getLastClaim().equals(yesterday)) {
                    dailyBonus.setStreak(dailyBonus.getStreak() + 1);
                } else {
                    dailyBonus.setStreak(1);
                }
                dailyBonus.setLastClaim(today);
                dao.update(dailyBonus);
            } else {
                player.message().sendError(TranslationManager.translation("feature.dailybonus.alreadyclaimed"));
                return;
            } if (dailyBonus.getStreak() > 1) {
                player.message().sendSuccess(TranslationManager.translation("feature.dailybonus.reward.streak", Component.text(String.valueOf(dailyBonus.getStreak()))));
            } else {
                player.message().sendSuccess(TranslationManager.translation("feature.dailybonus.claimed"));
            }
            DailyRewards.forStreak(dailyBonus.getStreak()).give(player);
        } catch (SQLException e) {
            OMCLogger.error("Erreur lors de la réclamation du bonus quotidien pour le joueur " + player.getUniqueId(), e);
            player.message().sendError(TranslationManager.translation("feature.dailybonus.error"));
        }
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(DailyBonusJoinListener::new);
    }

    public static boolean hasClaimedToday(OMCPlayer player) {
        try {
            DailyBonus dailyBonus = dao.queryForId(player.getUniqueId());
            if (dailyBonus == null) {
                return false;
            }
            String today = DateUtils.getLocalDateTime().toLocalDate().toString();
            return dailyBonus.getLastClaim().equals(today);
        } catch (SQLException e) {
            OMCLogger.error("Erreur lors de la vérification du bonus quotidien pour le joueur " + player.getUniqueId(), e);
            return true;
        }
    }
}
