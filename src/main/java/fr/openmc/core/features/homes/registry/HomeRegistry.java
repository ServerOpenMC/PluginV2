package fr.openmc.core.features.homes.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class HomeRegistry extends SubRegistryLoader {
    public static HomeFeaturesRegistry HOME_FEATURES;
    public static HomeItemsRegistry ITEMS;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new HomeFeaturesRegistry(),
                r -> HomeRegistry.HOME_FEATURES = r),
                () -> SubRegistry.boot(new HomeItemsRegistry(),
                r -> HomeRegistry.ITEMS = r)
        ));
    }
}

