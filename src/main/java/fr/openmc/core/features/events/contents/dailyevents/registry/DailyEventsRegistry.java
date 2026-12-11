package fr.openmc.core.features.events.contents.dailyevents.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class DailyEventsRegistry extends SubRegistryLoader {
    public static DailyEventsContentRegistry DAILY_EVENTS;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> DailyEventsRegistry.DAILY_EVENTS = new DailyEventsContentRegistry()
        ));
    }
}
