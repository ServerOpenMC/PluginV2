package fr.openmc.core.features.events.contents.halloween;

import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.lifecycle.interfaces.HasRegistries;
import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.registry.features.Feature;

public class HalloweenManager extends Feature implements HasRegistries {
    @Override
    public SubRegistryLoader getRegistryLoader() {
        return new HalloweenRegistry();
    }
}
