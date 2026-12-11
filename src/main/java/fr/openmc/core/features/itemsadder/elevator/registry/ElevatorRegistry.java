package fr.openmc.core.features.itemsadder.elevator.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ElevatorRegistry extends SubRegistryLoader {
    public static ElevatorItemsRegistry ITEMS;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new ElevatorItemsRegistry(),
                r -> ElevatorRegistry.ITEMS = r)
        ));
    }
}

