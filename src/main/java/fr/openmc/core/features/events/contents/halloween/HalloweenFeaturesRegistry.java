package fr.openmc.core.features.events.contents.halloween;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.TerrorHouseDimensionManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseEventManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchnpc.WitchNPCS;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchshop.WitchShopManager;
import fr.openmc.core.lifecycle.registries.KeyedRegistry;
import fr.openmc.core.lifecycle.registries.SubRegistry;
import fr.openmc.core.registry.features.Feature;

public class HalloweenFeaturesRegistry extends SubRegistry<String, Feature> {

    public final WitchShopManager WITCH_SHOP = register(new WitchShopManager());
    public final WitchNPCS WITCH_NPC = register(new WitchNPCS());
    public final TerrorHouseManager TERROR_HOUSE = register(new TerrorHouseManager());
    public final TerrorHouseDimensionManager TERROR_HOUSE_DIMENSION = register(new TerrorHouseDimensionManager());
    public final TerrorHouseEventManager TERROR_HOUSE_EVENT = register(new TerrorHouseEventManager());

    @Override
    public KeyedRegistry<String, ? super Feature> getParentRegistry() {
        return OMCRegistry.FEATURES;
    }
}

