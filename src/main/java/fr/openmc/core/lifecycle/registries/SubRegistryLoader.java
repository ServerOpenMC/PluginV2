package fr.openmc.core.lifecycle.registries;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.registries.models.context.RegistryContext;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;

import java.util.List;
import java.util.function.Supplier;

public abstract class SubRegistryLoader {
    protected abstract List<Supplier<LifecycleRegistry>> getRegistries();

    public final RegistryLoader parentRegistry = new OMCRegistry();

    public void boot() {
        for (Supplier<LifecycleRegistry> registrySupplier : getRegistries()) {
            RegistryContext emptyCtx = new RegistryContext(registrySupplier);

            parentRegistry.initRegistry(emptyCtx, false);
            parentRegistry.postInitRegistry(emptyCtx, false);
            OMCLogger.successFormatted("Registre {} chargé", emptyCtx.get().getClass().getSimpleName());
        }
    }
}
