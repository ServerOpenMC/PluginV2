package fr.openmc.core.features.events.contents.weeklyevents.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class WeeklyEventsRegistry extends SubRegistryLoader {
    public static WeeklyEventsContentRegistry WEEKLY_EVENTS;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> WeeklyEventsRegistry.WEEKLY_EVENTS = new WeeklyEventsContentRegistry()
        ));
    }
}

