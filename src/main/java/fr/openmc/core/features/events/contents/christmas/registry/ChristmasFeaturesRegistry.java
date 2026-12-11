package fr.openmc.core.features.events.contents.christmas.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.christmas.mecanism.advent.AdventManager;
import fr.openmc.core.features.events.contents.christmas.mecanism.dimension.ChristmasDimensionManager;
import fr.openmc.core.features.events.contents.christmas.mecanism.gift.GiftManager;
import fr.openmc.core.features.events.contents.christmas.mecanism.rift.RiftManager;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.features.Feature;

public class ChristmasFeaturesRegistry extends SubRegistry<String, Feature> {

    public GiftManager GIFT;
    public RiftManager RIFT;
    public ChristmasDimensionManager CHRISTMAS_DIMENSION;
    public AdventManager ADVENT;

    @Override
    public void build() {
        GIFT = register(new GiftManager());
        RIFT = register(new RiftManager());
        CHRISTMAS_DIMENSION = register(new ChristmasDimensionManager());
        ADVENT = register(new AdventManager());
    }

    @Override
    public Registry<String, ? super Feature> getParentRegistry() {
        return OMCRegistry.FEATURES;
    }
}
