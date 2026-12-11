package fr.openmc.core.features.shops;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.shops.managers.PlayerShopManager;
import fr.openmc.core.features.shops.managers.ShopDatabaseManager;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.features.Feature;

public class ShopFeaturesRegistry extends SubRegistry<String, Feature> {

    public final ShopDatabaseManager SHOP_DB = register(new ShopDatabaseManager());
    public final PlayerShopManager PLAYER_SHOP = register(new PlayerShopManager());

    @Override
    public Registry<String, ? super Feature> getParentRegistry() {
        return OMCRegistry.FEATURES;
    }
}
