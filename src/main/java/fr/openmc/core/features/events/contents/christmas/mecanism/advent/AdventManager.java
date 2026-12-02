package fr.openmc.core.features.events.contents.christmas.mecanism.advent;

import com.j256.ormlite.table.TableUtils;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.events.contents.christmas.mecanism.advent.commands.AdventCalendarCommands;
import fr.openmc.core.features.events.contents.christmas.mecanism.advent.models.AdventProgression;
import fr.openmc.core.lifecycle.integration.DatabaseManager;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.db.DBTable;
import fr.openmc.core.lifecycle.interfaces.db.HasDatabase;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class AdventManager extends Feature implements HasDatabase, HasCommands {
    private final Map<UUID, Set<Integer>> playerProgressionCalendar = new HashMap<>();
    private final DBTable<AdventProgression, UUID> adventCalendarProgressionTable = DBTable.of(AdventProgression.class);

    @Override
    public void onEnable() {
        loadPlayerProgression();
        preventPlayersTask();
    }

    @Override
    public void onDisable() {
        savePlayerProgression();
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new AdventCalendarCommands()
        );
    }

    @Override
    public List<DBTable<?, ?>> getTables() {
        return List.of(adventCalendarProgressionTable);
    }

    private void loadPlayerProgression() {
        playerProgressionCalendar.clear();
        playerProgressionCalendar.putAll(adventCalendarProgressionTable.loadMap(
                AdventProgression::getPlayerUUID,
                (Function<AdventProgression, Set<Integer>>) a -> Arrays.stream(a.getClaimed())
                .boxed()
                .collect(Collectors.toCollection(HashSet::new))
        ));
    }

    private void savePlayerProgression() {
        try {
            TableUtils.clearTable(DatabaseManager.getConnectionSource(), AdventProgression.class);
            playerProgressionCalendar.forEach((uuid, claimed) ->
            {
                try {
                    adventCalendarProgressionTable.create(new AdventProgression(uuid, claimed.stream().mapToInt(Integer::intValue).toArray()));
                } catch (SQLException e) {
                    throw new RuntimeException("Erreur de sauvegarde des Progressions des joueurs sur le calendrier de l'avent", e);
                }
            });
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de sauvegarde des Progressions des joueurs sur le calendrier de l'avent", e);
        }
    }

    public void claimReward(Player player, Integer day) {
        playerProgressionCalendar.computeIfAbsent(player.getUniqueId(), _ -> new HashSet<>()).add(day);
    }

    public boolean hasClaimReward(Player player, Integer day) {
        return playerProgressionCalendar.getOrDefault(player.getUniqueId(), Set.of()).contains(day);
    }

    public boolean hasClaimAllCaseAvailable(Player player) {
        for (AdventCalendar adventCalendar : AdventCalendar.values()) {
            if (adventCalendar.isCaseOpened() && !hasClaimReward(player, adventCalendar.getDay()))
                return false;
        }
        return true;
    }

    private void preventPlayersTask() {
        Bukkit.getScheduler().runTaskTimer(OMCPlugin.getInstance(), () -> {
            if (!AdventCalendar.isCalendarActive()) return;

            for (Player player : Bukkit.getOnlinePlayers()) {
                if (hasClaimAllCaseAvailable(player)) continue;

                MessagesManager.sendMessage(player,
                        TranslationManager.translation("feature.events.christmas.advent_calendar.case")
                                .clickEvent(ClickEvent.runCommand("/christmas calendar")),
                        Prefix.CHRISTMAS, MessageType.INFO, false);
            }
        }, 20L * 60L, 20L * 60L * 30L);
    }
}
