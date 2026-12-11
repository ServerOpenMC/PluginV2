package fr.openmc.core.features.events.contents.weeklyevents.contents.contest.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ContestRegistry extends SubRegistryLoader {
    public static ContestFeaturesRegistry CONTEST_FEATURES;
    public static ContestItemsRegistry ITEMS;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new ContestFeaturesRegistry(),
                r -> ContestRegistry.CONTEST_FEATURES = r),
                () -> SubRegistry.boot(new ContestItemsRegistry(),
                r -> ContestRegistry.ITEMS = r)
        ));
    }
}

