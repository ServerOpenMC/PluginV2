package fr.openmc.core.features.events.contents.deposit;

import de.oliver.fancynpcs.api.FancyNpcsPlugin;
import de.oliver.fancynpcs.api.Npc;
import de.oliver.fancynpcs.api.NpcManager;
import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.events.contents.deposit.commands.DepositEventAdminCommands;
import fr.openmc.core.features.events.contents.deposit.listener.DepositListener;
import fr.openmc.core.features.events.contents.deposit.models.DepositDataModel;
import fr.openmc.core.features.events.contents.deposit.models.DepositEvent;
import fr.openmc.core.features.events.contents.deposit.models.DepositEventModel;
import fr.openmc.core.features.events.contents.deposit.registry.DepositEventsRegistryLoader;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.HasRegistries;
import fr.openmc.core.lifecycle.interfaces.db.DBTable;
import fr.openmc.core.lifecycle.interfaces.db.HasDatabase;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.utils.scheduler.OMCScheduler;
import fr.openmc.core.utils.scheduler.OMCTask;
import fr.openmc.core.utils.text.DateUtils;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DepositEventManager extends Feature implements HasDatabase, HasCommands, HasListeners, HasRegistries {

    private final Map<String, Map<UUID, DepositDataModel>> depositData = new ConcurrentHashMap<>();
    private final Map<String, DepositEventModel> eventInfo = new ConcurrentHashMap<>();
    private final Map<String, OMCTask> endTasks = new ConcurrentHashMap<>();

    private final DBTable<DepositDataModel, String> depositDataTable = DBTable.of(DepositDataModel.class);
    private final DBTable<DepositEventModel, String> eventInfoTable = DBTable.of(DepositEventModel.class);

    @Override
    public void onEnable() {
        loadAll();

        for (DepositEvent event : DepositEventsRegistryLoader.DEPOSIT_EVENT.values()) {
            syncWithEventDates(event);
            scheduleEnd(event);
        }
    }

    @Override
    public List<DBTable<?, ?>> getTables() {
        return List.of(depositDataTable, eventInfoTable);
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(new DepositEventAdminCommands());
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(DepositListener::new);
    }

    @Override
    public SubRegistryLoader getRegistryLoader() {
        return new DepositEventsRegistryLoader();
    }

    public void loadAll() {
        try {
            for (DepositDataModel data : depositDataTable.queryForAll()) {
                depositData.computeIfAbsent(data.getEventId(), k -> new ConcurrentHashMap<>())
                        .putAll(depositData.get(data.getEventId()));
            }
            for (DepositEventModel info : eventInfoTable.queryForAll()) {
                eventInfo.put(info.getEventId(), info);
            }
        } catch (SQLException e) {
            OMCLogger.error("Failed to load deposit data from database", e);
        }
    }

    public Optional<DepositEventModel> getInfo(DepositEvent event) {
        return Optional.ofNullable(eventInfo.get(event.getId()));
    }

    public boolean isActive(DepositEvent event) {
        DepositEventModel info = eventInfo.get(event.getId());
        if (info == null) return false;
        return info.isActive();
    }

    public Optional<String> getTimeLeft(DepositEvent event) {
        DepositEventModel info = eventInfo.get(event.getId());
        if (info == null || !info.isActive()) return Optional.empty();
        return Optional.of(DateUtils.convertSecondToTime(DateUtils.getDelayBetweenNow(info.getEndDate())));
    }

    private void syncWithEventDates(DepositEvent event) {
        LocalDateTime start = event.getStartDate();
        LocalDateTime end = event.getEndDate();
        DepositEventModel info = eventInfo.get(event.getId());

        if (info == null) {
            if (!end.isAfter(DateUtils.getLocalDateTime())) return;
            info = new DepositEventModel(event.getId(), start, end);
            eventInfo.put(event.getId(), info);
            saveInfo(info);
        } else if (!info.isEnded() && (!info.getStartDate().equals(start) || !info.getEndDate().equals(end))) {
            info.setStartAt(start);
            info.setEndAt(end);

            if (info.isEnded() && end.isAfter(DateUtils.getLocalDateTime()))
                info.reopen();
            saveInfo(info);
        }
    }

    public void start(DepositEvent event, Duration duration) {
        LocalDateTime now = DateUtils.getLocalDateTime();
        DepositEventModel info = new DepositEventModel(event.getId(), now, now.plus(duration));
        eventInfo.put(event.getId(), info);
        saveInfo(info);
        scheduleEnd(event);
    }

    public void setEnabled(DepositEvent event, boolean enabled) {
        DepositEventModel info = eventInfo.get(event.getId());
        if (info == null) return;
        info.setEnabled(enabled);
        saveInfo(info);
    }

    private void scheduleEnd(DepositEvent event) {
        cancelEndTask(event);

        DepositEventModel info = eventInfo.get(event.getId());
        if (info == null || info.isEnded()) return;

        if (info.shouldEnd(DateUtils.getLocalDateTime())) {
            Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () -> end(event));
            return;
        }

        endTasks.put(event.getId(), OMCScheduler.runAt(info.getEndDate(), () -> end(event)));
    }

    private void cancelEndTask(DepositEvent event) {
        OMCTask task = endTasks.remove(event.getId());
        if (task != null) task.cancel();
    }

    private void saveInfo(DepositEventModel info) {
        Bukkit.getScheduler().runTaskAsynchronously(OMCPlugin.getInstance(), () -> {
            try {
                eventInfoTable.createOrUpdate(info);
            } catch (SQLException e) {
                OMCLogger.error("Failed to save deposit event info {}", info.getEventId(), e);
            }
        });
    }

    private Map<UUID, DepositDataModel> dataOf(DepositEvent event) {
        return depositData.computeIfAbsent(event.getId(), k -> new ConcurrentHashMap<>());
    }

    public int getCount(DepositEvent event, UUID player) {
        DepositDataModel data = dataOf(event).get(player);
        return data == null ? 0 : data.getCount();
    }

    public void deposit(DepositEvent event, UUID player, int amount) {
        DepositDataModel data = dataOf(event).computeIfAbsent(player, u -> new DepositDataModel(event.getId(), u));
        data.deposit(amount);
        Bukkit.getScheduler().runTaskAsynchronously(OMCPlugin.getInstance(), () -> save(data));
    }

    private void save(DepositDataModel data) {
        try {
            depositDataTable.createOrUpdate(data);
        } catch (SQLException e) {
            OMCLogger.error("Failed to save deposit data {}", data.getEventId(), e);
        }
    }

    public void end(DepositEvent event) {
        cancelEndTask(event);

        DepositEventModel info = eventInfo.get(event.getId());
        if (info != null && info.isEnded()) return;

        List<DepositDataModel> top = dataOf(event).values().stream()
                .filter(d -> d.getCount() > 0)
                .sorted(Comparator.comparingInt(DepositDataModel::getCount).reversed())
                .limit(event.getLeaderboardSize())
                .toList();

        int rank = 1;
        for (DepositDataModel d : top) {
            OMCOfflinePlayer player = OMCOfflinePlayer.of(d.getPlayerUUID());
            CustomLootTable reward = event.getReward(rank++);
            if (reward == null) continue;

            reward.rollLoots(player);
        }

        removeNpc(event);

        if (info != null) {
            info.markEnded();
            saveInfo(info);
        }

        MessagesManager.broadcastMessage(
                TranslationManager.translation(event.key("event.end.broadcast.line1")).color(TextColor.color(event.getMainColor()))
                        .append(TranslationManager.translation(event.key("event.end.broadcast.line2")).color(TextColor.color(event.getMainColor())))
                        .append(TranslationManager.translation(event.key("event.end.broadcast.line3")).color(TextColor.color(event.getMainColor()))),
                event.getPrefix(), MessageType.NONE
        );
    }

    public void reset(DepositEvent event) {
        try {
            cancelEndTask(event);

            for (DepositDataModel d : depositDataTable.queryForEq("event_id", event.getId()))
                depositDataTable.delete(d);
            dataOf(event).clear();

            eventInfoTable.deleteById(event.getId());
            eventInfo.remove(event.getId());

            removeNpc(event);
        } catch (SQLException e) {
            OMCLogger.error("failed to reset deposit data for {}", event.getId(), e);
        }
    }

    public void removeNpc(DepositEvent event) {
        NpcManager npcManager = FancyNpcsPlugin.get().getNpcManager();
        if (npcManager == null) return;
        Npc npc = npcManager.getNpc(event.getNpcId());
        if (npc == null) return;
        npc.removeForAll();
        npcManager.removeNpc(npc);
    }

    public List<DepositDataModel> getTop(DepositEvent event, int limit) {
        return dataOf(event).values().stream()
                .filter(d -> d.getCount() > 0)
                .sorted(Comparator.comparingDouble(DepositDataModel::getCount).reversed())
                .limit(limit)
                .toList();
    }
}