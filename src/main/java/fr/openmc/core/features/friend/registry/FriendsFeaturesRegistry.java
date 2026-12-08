package fr.openmc.core.features.friend.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.friend.FriendSQLManager;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.features.Feature;

public class FriendsFeaturesRegistry extends SubRegistry<String, Feature> {
    public final FriendSQLManager FRIEND_DB = register(new FriendSQLManager());

    @Override
    public Registry<String, ? super Feature> getParentRegistry() {
        return OMCRegistry.FEATURES;
    }
}
