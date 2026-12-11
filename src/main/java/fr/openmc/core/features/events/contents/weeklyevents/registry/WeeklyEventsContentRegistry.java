package fr.openmc.core.features.events.contents.weeklyevents.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.Contest;
import fr.openmc.core.features.events.contents.weeklyevents.models.WeeklyEvent;
import fr.openmc.core.lifecycle.interfaces.HasFeature;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;

import java.util.List;
import java.util.Optional;

public class WeeklyEventsContentRegistry extends Registry<String, WeeklyEvent> {

    public final Contest CONTEST = register(new Contest());

    @Override
    public void registerValue(WeeklyEvent event) {
        if (!(event instanceof HasFeature hasFeature)) return;
        OMCRegistry.FEATURES.register(hasFeature.featureEntry());
    }

    @Override
    public String key(WeeklyEvent registryObject) {
        return registryObject.getId();
    }

    public WeeklyEvent getEvent(Class<? extends WeeklyEvent> eventClass) {
        return entries.values().stream()
                .filter(weeklyEvent -> weeklyEvent.getClass().equals(eventClass))
                .findFirst()
                .orElse(null);
    }

    public Optional<WeeklyEvent> getNextEvent(WeeklyEvent current) {
        List<WeeklyEvent> events = values().stream().toList();
        int index = events.indexOf(current);
        if (index == -1) return Optional.empty();
        return Optional.of(events.get((index + 1) % events.size()));
    }
}
