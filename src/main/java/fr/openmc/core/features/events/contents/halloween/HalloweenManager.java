package fr.openmc.core.features.events.contents.halloween;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.lifecycle.interfaces.HasRegistries;
import fr.openmc.core.lifecycle.registries.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.SubRegistry;
import fr.openmc.core.registry.features.Feature;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class HalloweenManager extends Feature implements HasRegistries {
    @Override
    public List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new HalloweenFeaturesRegistry(),
                        r -> OMCRegistry.HALLOWEEN_FEATURES = r)
        ));
    }
}
