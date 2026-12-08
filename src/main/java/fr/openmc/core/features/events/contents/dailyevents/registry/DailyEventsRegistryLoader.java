package fr.openmc.core.features.events.contents.dailyevents.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class DailyEventsRegistryLoader extends SubRegistryLoader {
    public static DailyEventsRegistry DAILY_EVENTS;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> DailyEventsRegistryLoader.DAILY_EVENTS = new DailyEventsRegistry()
        ));
    }
}

