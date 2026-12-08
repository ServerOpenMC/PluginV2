package fr.openmc.core.features.events.contents.halloween.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.TerrorHouseDimensionManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseEventManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.chests.LootChestManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchnpc.WitchNPCS;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchshop.WitchShopManager;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.features.Feature;

public class HalloweenFeaturesRegistry extends SubRegistry<String, Feature> {

    public WitchShopManager WITCH_SHOP;
    public WitchNPCS WITCH_NPC;
    public LootChestManager LOOT_CHEST;
    public TerrorHouseEventManager TERROR_HOUSE_EVENT;
    public TerrorHouseManager TERROR_HOUSE;
    public TerrorHouseDimensionManager TERROR_HOUSE_DIMENSION;

    @Override
    public void build() {
        TERROR_HOUSE_DIMENSION = register(new TerrorHouseDimensionManager());
        WITCH_SHOP = register(new WitchShopManager());
        WITCH_NPC = register(new WitchNPCS());
        TERROR_HOUSE_EVENT = register(new TerrorHouseEventManager());
        TERROR_HOUSE = register(new TerrorHouseManager());
        LOOT_CHEST = register(new LootChestManager());
    }

    @Override
    public Registry<String, ? super Feature> getParentRegistry() {
        return OMCRegistry.FEATURES;
    }
}

