package fr.openmc.core.features.reports;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.annotations.Credit;
import fr.openmc.core.bootstrap.features.types.HasCommands;
import fr.openmc.core.bootstrap.features.types.HasDatabase;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.features.reports.commands.ReportCommand;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Credit(developers = {"ElitGaimix"})
public class ReportsManager extends Feature implements HasCommands, HasDatabase {

    private static Dao<Report, String> reportDao;

    public static List<Report> currentReports = new ArrayList<>();

    @Override
    public Set<Object> getCommands() {
        return Set.of(new ReportCommand());
    }

    @Override
    public void initDB(ConnectionSource connectionSource) throws SQLException {
        TableUtils.createTableIfNotExists(connectionSource, Report.class);
        reportDao = DaoManager.createDao(connectionSource, Report.class);
    }

    @Override
    public void init(){
        try{
            QueryBuilder<Report, String> query = reportDao.queryBuilder();
            Where<Report, String> where = query.where();
            where.or(where.eq("state", ReportState.OPEN),
                    where.eq("state", ReportState.INPROGRESS));

            currentReports = reportDao.query(query.prepare());
        }catch (SQLException e) {
            OMCLogger.error(e.getMessage());
        }
    }

    public static void createReport(Player player, OMCOfflinePlayer target, String description, ReportType type) throws SQLException {
        Report report = new Report(player.getUniqueId(),target.getUniqueId(),description, type);
        currentReports.add(report);
        reportDao.create(report);
        //TODO : Notify
    }
    
    public static void openMenu(Player player){
        //TODO
        player.sendMessage("Ouverture menu");
        for (Report r : currentReports){
            player.sendMessage(" Report : " + r.getId() + " description : " + r.getDescription() + " State : " + r.getState());
        }
    }

}
