package fr.openmc.core.features.events.contents.dailyevents.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.BloodyNightEvent;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.GoldenHarvestEvent;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.MiraculousFishingEvent;
import fr.openmc.core.features.events.contents.dailyevents.models.dailyevent.DailyEvent;
import fr.openmc.core.lifecycle.interfaces.HasFeature;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;

public class DailyEventsContentRegistry extends Registry<String, DailyEvent> {

    public final MiraculousFishingEvent MIRACULOUS_FISHING = register(new MiraculousFishingEvent());
    public final GoldenHarvestEvent GOLDEN_HARVEST = register(new GoldenHarvestEvent());
    public final BloodyNightEvent BLOODY_NIGHT = register(new BloodyNightEvent());

    @Override
    public void registerValue(DailyEvent value) {
        if (!(value instanceof HasFeature hasFeature)) return;
        OMCRegistry.FEATURES.register(hasFeature.featureEntry());
    }

    @Override
    public String key(DailyEvent registryObject) {
        return registryObject.getEventId();
    }
}
