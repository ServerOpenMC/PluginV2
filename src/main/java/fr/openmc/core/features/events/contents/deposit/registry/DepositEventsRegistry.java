package fr.openmc.core.features.events.contents.deposit.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class DepositEventsRegistry extends SubRegistryLoader {
    public static DepositEventsContentRegistry DEPOSIT_EVENT;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> DepositEventsRegistry.DEPOSIT_EVENT = new DepositEventsContentRegistry()
        ));
    }
}

