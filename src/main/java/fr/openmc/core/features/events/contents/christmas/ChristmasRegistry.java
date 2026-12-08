package fr.openmc.core.features.events.contents.christmas;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ChristmasRegistry extends SubRegistryLoader {
    public static ChristmasFeaturesRegistry CHRISTMAS_FEATURES;
    public static ChristmasDailyEventsRegistry CHRISTMAS_DAILY_EVENT;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new ChristmasFeaturesRegistry(),
                        r -> ChristmasRegistry.CHRISTMAS_FEATURES = r),
                () -> SubRegistry.boot(new ChristmasDailyEventsRegistry(),
                        r -> ChristmasRegistry.CHRISTMAS_DAILY_EVENT = r)
        ));
    }
}
