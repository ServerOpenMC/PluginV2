package fr.openmc.core.lifecycle.registries.models.registry;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;

import java.io.IOException;

@SuppressWarnings("UnstableApiUsage")
public interface LifecycleRegistry {
    default void bootstrap(BootstrapContext context) throws IOException {}
    default void init() {}
    void onStart();
    default void postInit() {}

    default void stop() {}
}
