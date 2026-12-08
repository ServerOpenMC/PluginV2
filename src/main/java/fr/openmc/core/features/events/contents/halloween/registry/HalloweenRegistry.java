package fr.openmc.core.features.events.contents.halloween.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class HalloweenRegistry extends SubRegistryLoader {
    public static HalloweenMobsRegistry HALLOWEEN_MOB;
    public static HalloweenFeaturesRegistry HALLOWEEN_FEATURES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new HalloweenMobsRegistry(),
                        r -> HalloweenRegistry.HALLOWEEN_MOB = r),
                () -> SubRegistry.boot(new HalloweenFeaturesRegistry(),
                        r -> HalloweenRegistry.HALLOWEEN_FEATURES = r)
        ));
    }
}

