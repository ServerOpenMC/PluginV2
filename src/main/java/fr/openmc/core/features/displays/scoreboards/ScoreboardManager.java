package fr.openmc.core.features.displays.scoreboards;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.api.scoreboard.SternalBoard;
import fr.openmc.api.scoreboard.repository.ObjectCacheRepository;
import fr.openmc.api.scoreboard.repository.impl.ObjectCacheRepositoryImpl;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.displays.scoreboards.sb.CityWarScoreboard;
import fr.openmc.core.features.displays.scoreboards.sb.MainScoreboard;
import fr.openmc.core.features.displays.scoreboards.sb.RestartScoreboard;
import fr.openmc.core.features.dream.displays.DreamScoreboard;
import fr.openmc.core.hooks.LuckPermsHook;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.Feature;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.util.*;

public class ScoreboardManager extends Feature implements Listener, HasListeners {
    private LuckPermsHook luckPermsHook;
    public final ObjectCacheRepository<SternalBoard> boardCache = new ObjectCacheRepositoryImpl();
    private final List<BaseScoreboard> scoreboards = new ArrayList<>();
    private GlobalTeamManager globalTeamManager;

    private final Map<UUID, Map<BaseScoreboard, Long>> lastUpdate = new HashMap<>();

    @Override
    public void onEnable() {
        luckPermsHook = OMCRegistry.HOOKS.LUCK_PERMS;

        registerScoreboard(
                new MainScoreboard(OMCRegistry.FEATURES.CORPSE.get()),
                new RestartScoreboard(),
                new CityWarScoreboard(),
                new DreamScoreboard(OMCRegistry.FEATURES.DREAM.get())
        );

        Bukkit.getScheduler().runTaskTimer(
                OMCPlugin.getInstance(),
                this::updateAllBoards,
                0L,
                20L // every second
        );

        if (luckPermsHook.isEnable())
            globalTeamManager = new GlobalTeamManager(boardCache, luckPermsHook);
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(() -> new ScoreboardListener(this));
    }

    public void updateAllBoards() {
        long now = System.currentTimeMillis();

        Bukkit.getOnlinePlayers().forEach(player -> {
            OMCPlayer omcPlayer = OMCPlayer.of(player);
            BaseScoreboard active = null;
            for (BaseScoreboard sb : scoreboards) {
                if (sb.shouldDisplay(omcPlayer)) {
                    active = sb;
                    break;
                }
            }

            if (active == null) return;

            Map<BaseScoreboard, Long> playerUpdates = lastUpdate.computeIfAbsent(
                    player.getUniqueId(),
                    _ -> new HashMap<>()
            );

            long last = playerUpdates.getOrDefault(active, 0L);
            if (now - last < active.updateInterval(omcPlayer) * 1000L) return;


            SternalBoard board = boardCache.find(player.getUniqueId()) == null ? createNewBoard(omcPlayer) : boardCache.find(player.getUniqueId());

            active.updateTitle(omcPlayer, board);
            active.update(omcPlayer, board);
            playerUpdates.put(active, now);

            if (luckPermsHook.isEnable() && globalTeamManager != null) {
                globalTeamManager.updatePlayerTeam(omcPlayer);
            }
        });
    }

    public SternalBoard createNewBoard(OMCPlayer player) {
        SternalBoard board = new SternalBoard(player.getPlayer()); // getPlayer obligatoire afin d'éviter un pb d'instance
        updateBoard(player, board);
        boardCache.create(board);
        return board;
    }

    public void updateBoard(OMCPlayer player, SternalBoard board) {
        for (BaseScoreboard scoreboard : scoreboards) {
            if (scoreboard.shouldDisplay(player)) {
                scoreboard.init(player, board);
                break;
            }
        }

        if (luckPermsHook.isEnable() && globalTeamManager != null) {
            globalTeamManager.updatePlayerTeam(player);
        }
    }

    public void registerScoreboard(BaseScoreboard... scoreboard) {
        scoreboards.addAll(Arrays.asList(scoreboard));
        scoreboards.sort(Comparator.comparingInt(BaseScoreboard::priority).reversed());
    }

    public void cleanupPlayer(Player player) {
        UUID uuid = player.getUniqueId();
        lastUpdate.remove(uuid);
        boardCache.delete(uuid);
        if (globalTeamManager !=null) globalTeamManager.handlePlayerQuit(player);
    }
}