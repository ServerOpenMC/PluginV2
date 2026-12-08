package fr.openmc.core.features.quests.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class QuestsRegistry extends SubRegistryLoader {
    public static QuestsFeatureRegistry QUESTS_FEATURES;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new QuestsFeatureRegistry(),
                r -> QuestsRegistry.QUESTS_FEATURES = r)
        ));
    }
}

