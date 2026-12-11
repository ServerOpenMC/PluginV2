package fr.openmc.core.features.city.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class CityRegistry extends SubRegistryLoader {
    public static CityFeaturesRegistry CITY_FEATURES;
    public static CityItemsRegistry ITEMS;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new CityFeaturesRegistry(),
                r -> CityRegistry.CITY_FEATURES = r),
                () -> SubRegistry.boot(new CityItemsRegistry(),
                r -> CityRegistry.ITEMS = r)
        ));
    }
}

