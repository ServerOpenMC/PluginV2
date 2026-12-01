package fr.openmc.core.features.events.contents.christmas;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.christmas.commands.AdminChristmasCommands;
import fr.openmc.core.features.events.contents.christmas.listeners.GingerbreadListener;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.HasRegistries;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.SubRegistry;
import fr.openmc.core.registry.features.Feature;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class ChristmasManager extends Feature implements HasListeners, HasCommands, HasRegistries {
    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new AdminChristmasCommands()
        );
    }

    @Override
    public List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new ChristmasFeaturesRegistry(),
                        r -> OMCRegistry.CHRISTMAS_FEATURES = r)
        ));
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                GingerbreadListener::new
        );
    }
}
