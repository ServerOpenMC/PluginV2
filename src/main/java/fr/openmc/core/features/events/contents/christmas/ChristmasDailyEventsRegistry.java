package fr.openmc.core.features.events.contents.christmas;

import fr.openmc.core.features.events.contents.christmas.contents.dailyevent.BlizzardEvent;
import fr.openmc.core.features.events.contents.dailyevents.models.dailyevent.DailyEvent;
import fr.openmc.core.features.events.contents.dailyevents.registry.DailyEventsRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

public class ChristmasDailyEventsRegistry extends SubRegistry<String, DailyEvent> {
    public BlizzardEvent BLIZZARD;

    @Override
    public void build() {
        BLIZZARD = register(new BlizzardEvent());
    }

    @Override
    public Registry<String, ? super DailyEvent> getParentRegistry() {
        return DailyEventsRegistryLoader.DAILY_EVENTS;
    }
}
