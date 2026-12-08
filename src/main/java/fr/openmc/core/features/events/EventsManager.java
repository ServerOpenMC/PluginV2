package fr.openmc.core.features.events;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.commands.CalendarCommand;
import fr.openmc.core.features.events.commands.EventCommand;
import fr.openmc.core.features.events.contents.dailyevents.DailyEventsManager;
import fr.openmc.core.features.events.contents.dailyevents.models.ScheduleDailyEvent;
import fr.openmc.core.features.events.contents.dailyevents.models.dailyevent.DailyEvent;
import fr.openmc.core.features.events.contents.dailyevents.registry.DailyEventsRegistryLoader;
import fr.openmc.core.features.events.contents.weeklyevents.WeeklyEventsManager;
import fr.openmc.core.features.events.contents.weeklyevents.models.WeeklyEvent;
import fr.openmc.core.features.events.contents.weeklyevents.models.WeeklyEventPhase;
import fr.openmc.core.features.events.contents.weeklyevents.registry.WeeklyEventsRegistryLoader;
import fr.openmc.core.features.events.models.Event;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.utils.text.DateUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class EventsManager extends Feature implements HasCommands {
    private final WeeklyEventsManager weeklyEventsManager = OMCRegistry.FEATURES.WEEKLY_EVENTS.get();
    private final DailyEventsManager dailyEventsManager = OMCRegistry.FEATURES.DAILY_EVENTS.get();

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new CalendarCommand(),
                new EventCommand()
        );
    }

    public List<Event> getUpcomingEvents(int slots) {
        List<Event> events = new ArrayList<>(dailyEventsManager.getIncomingEvents());
        events.add(weeklyEventsManager.getCurrentEvent());

        events.sort((e1, e2) -> {
            LocalDateTime d1 = getEventStartDate(e1);
            LocalDateTime d2 = getEventStartDate(e2);
            if (d1 == null && d2 == null) return 0;
            if (d1 == null) return 1;
            if (d2 == null) return -1;
            return d1.compareTo(d2);
        });

        if (events.getLast() instanceof WeeklyEvent we) {
            for (int i = events.size(); i <= slots; i++) {
                int weekOffset = i;

                events.add(new WeeklyEvent() {

                    @Override
                    public int getWeekOffset() {
                        return weekOffset;
                    }

                    @Override
                    public String getId() {
                        return "omc_weekly_event:unknown_event_" + weekOffset;
                    }

                    @Override
                    public List<WeeklyEventPhase> getPhases() {
                        return List.of(new WeeklyEventPhase() {
                            @Override
                            public String getId() {
                                return "unknown_phase";
                            }

                            @Override
                            public Component getName() {
                                return TranslationManager.translation("feature.events.calendar.unknown_phase");
                            }

                            @Override
                            public List<Component> getDescription() {
                                return List.of();
                            }

                            @Override
                            public DayOfWeek getStartDay() {
                                return we.getPhases().getFirst().getStartDay();
                            }

                            @Override
                            public int getStartHour() {
                                return 0;
                            }

                            @Override
                            public int getStartMinutes() {
                                return 0;
                            }

                            @Override
                            public Runnable runAction() {
                                return null;
                            }
                        });
                    }

                    @Override
                    public Component getName() {
                        return TranslationManager.translation("feature.events.calendar.weekend_event_name");
                    }

                    @Override
                    public List<Component> getDescription() {
                        return List.of();
                    }

                    @Override
                    public ItemStack getIcon() {
                        return ItemStack.of(Material.GOLD_BLOCK);
                    }
                });
            }
        }

        return events;
    }

    private LocalDateTime getEventStartDate(Event event) {
        if (event instanceof ScheduleDailyEvent sde) {
            return sde.getScheduledStartDate();
        } else if (event instanceof WeeklyEvent we) {
            WeeklyEventPhase firstPhase = we.getPhases().getFirst();
            LocalDateTime now = DateUtils.getLocalDateTime();
            return now.toLocalDate()
                    .with(TemporalAdjusters.nextOrSame(firstPhase.getStartDay()))
                    .plusWeeks(we.getWeekOffset())
                    .atTime(firstPhase.getStartHour(), firstPhase.getStartMinutes());
        }
        return null;
    }

    public List<Event> getAllEventsRegistred() {
        List<Event> events = new ArrayList<>(DailyEventsRegistryLoader.DAILY_EVENTS.values());
        events.addAll(WeeklyEventsRegistryLoader.WEEKLY_EVENTS.values());
        return events;
    }

    public Component getEventTypeName(Event event) {
        if (event instanceof ScheduleDailyEvent || event instanceof DailyEvent) {
            return TranslationManager.translation("feature.events.calendar.daily_event_name");
        } else if (event instanceof WeeklyEvent) {
            return TranslationManager.translation("feature.events.calendar.weekend_event_name");
        }
        return TranslationManager.translation("feature.events.calendar.unknown_name");
    }
}
