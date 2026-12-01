package fr.openmc.core.features.events.contents.dailyevents;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.commands.DailyEventCommand;
import fr.openmc.core.features.events.contents.dailyevents.listeners.DailyEventAmbientListeners;
import fr.openmc.core.features.events.contents.dailyevents.listeners.PlayerJoinListener;
import fr.openmc.core.features.events.contents.dailyevents.models.IncomingEventsDB;
import fr.openmc.core.features.events.contents.dailyevents.models.ScheduleDailyEvent;
import fr.openmc.core.features.events.contents.dailyevents.models.SlotDailyEvent;
import fr.openmc.core.features.events.contents.dailyevents.models.dailyevent.DailyEvent;
import fr.openmc.core.features.events.contents.dailyevents.tasks.NextEventTask;
import fr.openmc.core.features.events.contents.dailyevents.tasks.ShowBeginningEventTask;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.HasRegistries;
import fr.openmc.core.lifecycle.interfaces.db.DBTable;
import fr.openmc.core.lifecycle.interfaces.db.HasDatabase;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.LifecycleRegistry;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.features.annotations.Credit;
import fr.openmc.core.utils.RandomUtils;
import fr.openmc.core.utils.nms.toast.ToastUtils;
import fr.openmc.core.utils.scheduler.OMCScheduler;
import fr.openmc.core.utils.scheduler.OMCTask;
import fr.openmc.core.utils.text.DateUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import fr.openmc.core.utils.world.WorldUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.advancements.AdvancementType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.scheduler.BukkitTask;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Supplier;


@Credit(developers = {"iambibi_"})
public class DailyEventsManager extends Feature implements HasDatabase, HasListeners, HasCommands, HasRegistries {
    public static final int SHOW_BEGINNING_DELAY = 60; // en secondes

    // * Données à propos de la gestion des daily event
    @Getter
    @Setter
    private ScheduleDailyEvent outgoingEvent = null;
    @Getter
    @Setter
    private OMCTask endEventTask = null;
    @Getter
    @Setter
    private OMCTask nextEventTask;
    @Getter
    @Setter
    private List<ScheduleDailyEvent> incomingEvents = new ArrayList<>();

    private final DBTable<IncomingEventsDB, Integer> incomingEventsTable = DBTable.of(IncomingEventsDB.class);

    @Override
    public void onEnable() {
        incomingEvents = loadIncomingEvents();
        nextEventTask = scheduleNextEventTask();
    }

    @Override
    public void onDisable() {
        if (outgoingEvent != null) {
            outgoingEvent.getDailyEvent().end();
        }

        saveIncomingEventsDB(incomingEvents);
    }

    @Override
    public List<DBTable<?, ?>> getTables() {
        return List.of(incomingEventsTable);
    }

    @Override
    public List<Supplier<LifecycleRegistry>> getRegistries() {
        return List.of(
                () -> OMCRegistry.DAILY_EVENTS = new DailyEventsRegistry()
        );
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        Set<ListenerFactory> listeners = new HashSet<>(Set.of(
                DailyEventAmbientListeners::new,
                PlayerJoinListener::new
        ));

        for (DailyEvent event : OMCRegistry.DAILY_EVENTS.values()) {
            if (!(event instanceof HasListeners hasListeners)) continue;
            listeners.addAll(hasListeners.getListeners());
        }

        return listeners;
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new DailyEventCommand()
        );
    }

    /**
     * Charge les données de la DB, généralement pdt le démarrage
     *
     * @return les données des daily event (ordre actuel)
     */
    public IncomingEventsDB loadIncomingEventsDB() {
        try {
            IncomingEventsDB data = incomingEventsTable.queryForId(1);
            if (data == null) {
                data = new IncomingEventsDB(List.of());
                incomingEventsTable.create(data);
            }
            return data;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement de IncomingEventsDB", e);
        }
    }

    /**
     * Sauvegarde les données des Daily Event dans la DB, généralement pdt l'arrêt du serveur
     *
     * @param scheduledEvents les données des daily events
     */
    public void saveIncomingEventsDB(List<ScheduleDailyEvent> scheduledEvents) {
        try {
            dao.deleteById(1);
            dao.create(new IncomingEventsDB(scheduledEvents));
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde de IncomingEventsDB", e);
        }
    }

    /**
     * On charge les evenements à venir
     * Lors du premier chargement, on remplit directement notre liste de taille identique à nos slots horaires.
     *
     * @return la liste prévue des x prochains évenements
     */
    public List<ScheduleDailyEvent> loadIncomingEvents() {
        LocalDateTime now = DateUtils.getLocalDateTime();
        IncomingEventsDB data = loadIncomingEventsDB();
        List<DailyEvent> copyEvents = new ArrayList<>(data.getDailyEventsIncomings());

        List<ScheduleDailyEvent> scheduledEvents = new ArrayList<>();
        for (LocalDateTime slotDate : SlotDailyEvent.getSlotsBetween(now, now.plusDays(1))) {
            DailyEvent chosen = chooseDailyEvent(copyEvents, slotDate);

            if (chosen == null) {
                List<DailyEvent> available = OMCRegistry.DAILY_EVENTS.values().stream()
                        .filter(event -> event.isAvailableAt(slotDate))
                        .toList();

                if (available.isEmpty()) continue;

                copyEvents = new ArrayList<>(RandomUtils.generateRandomOrder(available));
                chosen = chooseDailyEvent(copyEvents, slotDate);
                if (chosen == null) continue;
            }

            scheduledEvents.add(new ScheduleDailyEvent(chosen, slotDate));
        }

        // * Tri chornologique des dates
        scheduledEvents.sort(Comparator.comparing(ScheduleDailyEvent::getScheduledStartDate));

        return scheduledEvents;
    }

    public ScheduleDailyEvent removeFirstIncomingEvent() {
        return incomingEvents.removeFirst();
    }

    /**
     * On schedule le prochain événement à venir.
     * - On cherche la prochaine heure, en faisant gaffe si l'heure est passée, dans ce cas on schedule pour demain
     * - Apres la prochaine heure on lance les taches associés à l'événement (tache pour avant le commencement,
     * et pour le lancement de l'événement et la planification du prochain
     *
     * @return la tache de lancement de l'événement, qui sera executé à l'heure exacte du début de l'événement
     */
    public OMCTask scheduleNextEventTask() {
        LocalDateTime now = DateUtils.getLocalDateTime();

        // si c'est null, alors on rempli la file et on schedule pour le premier horaire
        if (incomingEvents.isEmpty()) {
            incomingEvents = loadIncomingEvents();
        }

        LocalDateTime scheduleTime = SlotDailyEvent.getNextSlot(now);
        if (scheduleTime == null) return null;

        long delaySeconds = DateUtils.getDelayBetweenNow(scheduleTime);
        OMCLogger.infoFormatted("Les prochains evenement : " + incomingEvents.stream()
                .map(s -> s.getDailyEvent().getClass().getSimpleName()).toList());
        OMCLogger.infoFormatted("Prochain Evenement journalier : " + scheduleTime
                + " (dans " + DateUtils.convertSecondToTime(delaySeconds) + ")");

        // * Programation de la tâche qui s'executera peu avant le commencement
        OMCScheduler.runAt(scheduleTime.minusSeconds(SHOW_BEGINNING_DELAY), () -> {
            ScheduleDailyEvent nextEvent = DailyEventsManager.incomingEvents.getFirst();
            DailyEvent dailyEvent = nextEvent.getDailyEvent();

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                Component name;

                // ** Affichage d'un message dans le chat
                if (dailyEvent.getWorldEvent().contains(onlinePlayer.getWorld().getName())) {
                    onlinePlayer.sendMessage(
                            TranslationManager.translation("feature.dailyevents.broadcast.soon"));
                }

                // ** Affichage du Toast
                if (dailyEvent.getWorldEvent().contains(onlinePlayer.getWorld().getName())) {
                    name = TranslationManager.translation("feature.dailyevents.toast.beginning_event_in_world",
                            Component.text(DailyEventsManager.SHOW_BEGINNING_DELAY, NamedTextColor.YELLOW));
                } else {
                    name = TranslationManager.translation("feature.dailyevents.toast.beginning_event_out_world",
                            TranslationManager.translation(WorldUtils.getDisplayedWorldName(dailyEvent.getWorldEvent())),
                            Component.text(DailyEventsManager.SHOW_BEGINNING_DELAY, NamedTextColor.YELLOW));
                }

                ToastUtils.sendCustomToast(
                        onlinePlayer,
                        Material.NOTE_BLOCK,
                        name,
                        AdvancementType.TASK
                );
            }
        });

        // * Renvoie la tache qui executera le début de l'evenement
        return OMCScheduler.runAt(scheduleTime, () -> {
            // * Choix de l'evenement à lancer
            if (DailyEventsManager.incomingEvents.isEmpty()) {
                DailyEventsManager.incomingEvents = DailyEventsManager.loadIncomingEvents();
            }
            DailyEventsManager.outgoingEvent = DailyEventsManager.incomingEvents.removeFirst();

            // * Lancement de l'evenement
            DailyEventsManager.outgoingEvent.getDailyEvent().start();

            // * 10 secondes d'attente avant de schedule un autre event (evite que plusieurs events se lancent en meme temps)
            Bukkit.getScheduler().runTaskLater(OMCPlugin.getInstance(), () ->
                    DailyEventsManager.nextEventTask = DailyEventsManager.scheduleNextEventTask(), 20L * 10);
        });
    }

    public static DailyEvent chooseDailyEvent(List<DailyEvent> events, LocalDateTime date) {
        Iterator<DailyEvent> iterator = events.iterator();
        while (iterator.hasNext()) {
            DailyEvent event = iterator.next();
            if (event.isAvailableAt(date)) {
                iterator.remove();
                return event;
            }
        }

        return null;
    }

    /**
     * Méthode plus claire afin de dire s'il y a un evenement journalier actif ou non
     *
     * @return un boolean
     */
    public boolean isActiveDailyEvent() {
        return outgoingEvent != null;
    }

    /**
     * Méthode plus claire afin de dire renvoyer l'evenement journalier actif
     *
     * @return un daily event
     */
    public DailyEvent getActiveDailyEvent() {
        return outgoingEvent.getDailyEvent();
    }

    /**
     * Permet d'obtenir le temps restant d'un evenement journalier en secondes
     * @param event l'event
     * @return le temps restant en secondes
     */
    public float getRemainingTime(DailyEvent event) {
        if (!isActiveDailyEvent()) return -1;
        if (getActiveDailyEvent() != event) return -1;

        float remainingTime = DateUtils.getLocalDateTime().until(outgoingEvent.getScheduledEndDate(), ChronoUnit.SECONDS);
        return remainingTime < 0 ? 0 : remainingTime;
    }
}
