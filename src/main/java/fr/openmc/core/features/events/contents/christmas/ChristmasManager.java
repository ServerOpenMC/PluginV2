package fr.openmc.core.features.events.contents.christmas;

import fr.openmc.core.features.events.contents.christmas.commands.AdminChristmasCommands;
import fr.openmc.core.features.events.contents.christmas.listeners.GingerbreadListener;
import fr.openmc.core.features.events.contents.christmas.registry.ChristmasRegistry;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.HasRegistries;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.registry.features.Feature;

import java.util.Set;

public class ChristmasManager extends Feature implements HasListeners, HasCommands, HasRegistries {
    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new AdminChristmasCommands()
        );
    }

    @Override
    public SubRegistryLoader getRegistryLoader() {
        return new ChristmasRegistry();
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                GingerbreadListener::new
        );
    }
}
