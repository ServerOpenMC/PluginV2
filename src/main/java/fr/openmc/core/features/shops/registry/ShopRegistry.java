package fr.openmc.core.features.shops.registry;

import fr.openmc.core.features.shops.ShopFeaturesRegistry;
import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ShopRegistry extends SubRegistryLoader {
    public static ShopFeaturesRegistry SHOP_FEATURES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new ShopFeaturesRegistry(),
                r -> ShopRegistry.SHOP_FEATURES = r)
        ));
    }
}

