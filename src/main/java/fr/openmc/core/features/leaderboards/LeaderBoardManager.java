package fr.openmc.core.features.leaderboards;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.annotations.Credit;
import fr.openmc.core.bootstrap.features.types.HasCommands;
import fr.openmc.core.bootstrap.features.types.LoadAfterItemsAdder;
import fr.openmc.core.bootstrap.features.types.NotLoadInUnitTest;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.features.events.contents.deposit.DepositEvent;
import fr.openmc.core.features.leaderboards.commands.LeaderBoardCommands;
import fr.openmc.core.features.leaderboards.leaderboards.*;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.NotLoadInUnitTest;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.features.annotations.Credit;
import fr.openmc.core.utils.text.DateUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

@Credit(developers = {"ElitGaimix"})
public class LeaderBoardManager extends Feature implements NotLoadInUnitTest, HasCommands {

    public CityMoneyLeaderBoard CITY_MONEY_LEADERBOARD;
    public ContributorsLeaderBoard CONTRIBUTORS_LEADERBOARD;
    public MoneyLeaderBoard MONEY_LEADERBOARD;
    public StatsLeaderBoard PLAYTIME_LEADERBOARD;
    public StatsLeaderBoard DEATH_COUNT_LEADERBOARD;

    private final List<LeaderBoard> enabledLeaderBoards = new ArrayList<>();

    private File leaderBoardConfig = null;

    private BukkitTask viewerTimer;

    @Override
    public void onEnable() {
        CITY_MONEY_LEADERBOARD = new CityMoneyLeaderBoard();
        CONTRIBUTORS_LEADERBOARD = new ContributorsLeaderBoard();
        MONEY_LEADERBOARD = new MoneyLeaderBoard();
        PLAYTIME_LEADERBOARD = new StatsLeaderBoard("playtime", Statistic.PLAY_ONE_MINUTE,
                TranslationManager.translation("feature.leaderboards.header.playtime"),
                ((player, valueStats, rank) -> {
                    String time = DateUtils.convertTime(valueStats);

                    return TranslationManager.translation(
                            "feature.leaderboards.line.playtime",
                            rank,
                            player.getNameWithHead().color(NamedTextColor.LIGHT_PURPLE),
                            Component.text(time).color(NamedTextColor.WHITE));
                }));
        DEATH_COUNT_LEADERBOARD = new StatsLeaderBoard(Statistic.DEATHS,
                TranslationManager.translation("feature.leaderboards.header.deaths"),
                ((player, deaths, rank) ->
                        TranslationManager.translation(
                                "feature.leaderboards.line.deaths",
                                rank,
                                player.getNameWithHead().color(NamedTextColor.LIGHT_PURPLE),
                                Component.text(deaths).color(NamedTextColor.WHITE)
                        )));
        start();
    }

    public Stream<String> getLeaderBoards() {
        return enabledLeaderBoards.stream().map(LeaderBoard::getId);
    }

    public Optional<LeaderBoard> getLeaderBoard(String id) {
        return enabledLeaderBoards.stream().filter(lb -> lb.getId().equalsIgnoreCase(id)).findAny();
    }

    public void stop() {
        enabledLeaderBoards.forEach(LeaderBoard::remove);
        enabledLeaderBoards.clear();
        if (viewerTimer != null) {
            viewerTimer.cancel();
            viewerTimer = null;
        }
    }

    public void start() {
        registerLeaderBoard(CITY_MONEY_LEADERBOARD);
        registerLeaderBoard(CONTRIBUTORS_LEADERBOARD);
        registerLeaderBoard(MONEY_LEADERBOARD);
        registerLeaderBoard(PLAYTIME_LEADERBOARD);
        registerLeaderBoard(DEATH_COUNT_LEADERBOARD);

        for (DepositEvent e : OMCRegistry.DEPOSIT_EVENTS.values()) {
            registerLeaderBoard(new DepositLeaderBoard(e));
        }

        viewerTimer = new BukkitRunnable() {
            @Override
            public void run() {
                updateViewers();
            }
        }.runTaskTimer(OMCPlugin.getInstance(), 0L, 20L);
    }

    public void reload() {
        stop();
        start();
    }

    public void update() {
        enabledLeaderBoards.forEach(LeaderBoard::update);
    }

    public void updateViewers() {
        enabledLeaderBoards.forEach(LeaderBoard::updateViewers);
    }

    public void refreshViewer(Player player) {
        enabledLeaderBoards.forEach(leaderBoard -> leaderBoard.refreshViewer(player));
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new LeaderBoardCommands()
        );
    }

    public File getLeaderBoardFile() {
        if (leaderBoardConfig == null) {
            OMCPlugin plugin = OMCPlugin.getInstance();
            if (plugin == null) throw new IllegalStateException("OMCPlugin instance not initialized");
            leaderBoardConfig = new File(plugin.getDataFolder(), "data/leaderboards.yml");
        }
        if (!leaderBoardConfig.exists()) {
            if (!leaderBoardConfig.getParentFile().exists() && !leaderBoardConfig.getParentFile().mkdirs())
                OMCLogger.error("Can't create folder : " + leaderBoardConfig.getParentFile());
            try {
                if (!leaderBoardConfig.createNewFile())
                    OMCLogger.error("Can't create leaderboard config : " + leaderBoardConfig);
            } catch (IOException e) {
                throw new IllegalStateException("Can't create leaderboard config : " + leaderBoardConfig, e);
            }
        }
        return leaderBoardConfig;
    }

    public void registerLeaderBoard(LeaderBoard leaderBoard) {
        if (enabledLeaderBoards.stream().noneMatch(existing -> existing.getId().equals(leaderBoard.getId()))) {
            enabledLeaderBoards.add(leaderBoard);
            leaderBoard.start();
        }
    }

    public void unregisterLeaderBoard(LeaderBoard leaderBoard) {
        if (enabledLeaderBoards.remove(leaderBoard))
            leaderBoard.remove();
    }

}