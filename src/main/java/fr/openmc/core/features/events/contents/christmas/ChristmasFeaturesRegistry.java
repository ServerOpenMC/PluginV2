package fr.openmc.core.features.events.contents.christmas;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.christmas.mecanism.advent.AdventManager;
import fr.openmc.core.features.events.contents.christmas.mecanism.dimension.ChristmasDimensionManager;
import fr.openmc.core.features.events.contents.christmas.mecanism.gift.GiftManager;
import fr.openmc.core.features.events.contents.christmas.mecanism.rift.RiftManager;
import fr.openmc.core.lifecycle.registries.KeyedRegistry;
import fr.openmc.core.lifecycle.registries.SubRegistry;
import fr.openmc.core.registry.features.Feature;

public class ChristmasFeaturesRegistry extends SubRegistry<String, Feature> {

    public final GiftManager GIFT = register(new GiftManager());
    public final RiftManager RIFT = register(new RiftManager());
    public final ChristmasDimensionManager CHRISTMAS_DIMENSION = register(new ChristmasDimensionManager());
    public final AdventManager ADVENT = register(new AdventManager());

    @Override
    public KeyedRegistry<String, ? super Feature> getParentRegistry() {
        return OMCRegistry.FEATURES;
    }
}
