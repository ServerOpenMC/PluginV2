package fr.openmc.core.features.reports;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.annotations.Credit;
import fr.openmc.core.bootstrap.features.types.HasCommands;
import fr.openmc.core.bootstrap.features.types.HasDatabase;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.features.reports.commands.ReportCommand;
import fr.openmc.core.features.reports.menu.ReportAdminMenu;
import fr.openmc.core.features.reports.menu.ReportMenu;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Credit(developers = {"ElitGaimix"})
public class ReportsManager extends Feature implements HasCommands, HasDatabase {

    private static Dao<Report, String> reportDao;

    public static List<Report> currentReports = new ArrayList<>();

    public static List<Player> delay = new ArrayList<>();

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
                    where.eq("state", ReportState.IN_PROGRESS));

            currentReports = reportDao.query(query.prepare());
        }catch (SQLException e) {
            OMCLogger.error(e.getMessage());
        }
    }

    public static void createReport(Player player, OMCOfflinePlayer target, String description, ReportType type) {
        Report report = new Report(player.getUniqueId(),target.getUniqueId(),description, type);
        currentReports.add(report);
        Bukkit.getScheduler().runTaskAsynchronously(OMCPlugin.getInstance(), () -> {
            try {
                reportDao.create(report);
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.report.commands.report_creation_success"), Prefix.REPORT, MessageType.SUCCESS, false);
            } catch (SQLException e) {
                OMCLogger.error(e.getMessage());
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.report.commands.report_creation_failed"), Prefix.REPORT, MessageType.ERROR, true);
            }
        });
        delay.add(player);
        new BukkitRunnable() {
            @Override
            public void run(){
                delay.remove(player);
            }
        }.runTaskLater(OMCPlugin.getInstance(), 20*30); //30 secondes de cooldown
        //TODO : Notify moderators
    }

    public static boolean canCreateReport(Player p){
        return !delay.contains(p);
    }
    
    public static void openMenu(Player player){
        if (player.hasPermission("feature.reports.moderator")){
            ReportAdminMenu menu = new ReportAdminMenu(player);
            menu.open();
        }else {
            ReportMenu menu = new ReportMenu(player);
            menu.open();
        }
    }

    public static List<Report> getPlayerReports(Player player){
        return currentReports.stream().filter(report -> report.getPlayer().equals(player.getUniqueId())).toList();
    }

    public static boolean updateReport(Report report, Player p){
        try {
            reportDao.update(report);
            currentReports.removeIf(report1 -> report1.getId().equals(report.getId()));
            currentReports.add(report);
            return true;
        } catch (Exception e) {
            MessagesManager.sendMessage(p, TranslationManager.translation("feature.report.update.error"), Prefix.REPORT);
            OMCLogger.error(e.getMessage());
        }
        return false;
    }

    public static boolean deleteReport(Report report, Player p){
        try {
            reportDao.delete(report);
            currentReports.removeIf(report1 -> report1.getId().equals(report.getId()));
            return true;
        } catch (Exception e){
            MessagesManager.sendMessage(p, TranslationManager.translation("feature.report.delete.error"), Prefix.REPORT);
            OMCLogger.error(e.getMessage());
        }
        return false;
    }

}
