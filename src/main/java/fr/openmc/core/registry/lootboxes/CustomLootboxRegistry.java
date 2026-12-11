package fr.openmc.core.registry.lootboxes;

import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.registry.lootboxes.listener.DesactivateFireworkDamageListener;

import java.util.Set;

public class CustomLootboxRegistry extends Registry<String, CustomLootbox>
        implements HasListeners {

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(DesactivateFireworkDamageListener::new);
    }

    @Override
    public String key(CustomLootbox registryObject) {
        return registryObject.getNamespace();
    }
}
