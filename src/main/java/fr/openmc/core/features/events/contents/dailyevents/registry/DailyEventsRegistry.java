package fr.openmc.core.features.events.contents.dailyevents.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.BloodyNightEvent;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.GoldenHarvestEvent;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.MiraculousFishingEvent;
import fr.openmc.core.features.events.contents.dailyevents.models.dailyevent.DailyEvent;
import fr.openmc.core.lifecycle.interfaces.HasFeature;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.registry.features.loading.FeatureEntry;

public class DailyEventsRegistry extends Registry<String, DailyEvent> {

    public final MiraculousFishingEvent MIRACULOUS_FISHING = register(new MiraculousFishingEvent());
    public final GoldenHarvestEvent GOLDEN_HARVEST = register(new GoldenHarvestEvent());
    public final BloodyNightEvent BLOODY_NIGHT = register(new BloodyNightEvent());

    @Override
    public void registerValue(DailyEvent value) {
        if (!(value instanceof HasFeature hasFeature)) return;
        System.out.println("register Val " + value.getClass().getSimpleName() );
        OMCRegistry.FEATURES.register(FeatureEntry.of(hasFeature::feature));
    }

    @Override
    public String key(DailyEvent registryObject) {
        return registryObject.getEventId();
    }
}
