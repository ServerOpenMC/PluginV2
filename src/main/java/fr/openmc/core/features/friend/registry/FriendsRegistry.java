package fr.openmc.core.features.friend.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class FriendsRegistry extends SubRegistryLoader {
    public static FriendsFeaturesRegistry FRIENDS_FEATURES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new FriendsFeaturesRegistry(),
                r -> FriendsRegistry.FRIENDS_FEATURES = r)
        ));
    }
}

