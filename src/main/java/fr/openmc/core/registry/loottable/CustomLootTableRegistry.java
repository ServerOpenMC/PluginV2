package fr.openmc.core.registry.loottable;

import fr.openmc.core.lifecycle.registries.models.registry.Registry;

public class CustomLootTableRegistry extends Registry<String, CustomLootTable> {
    @Override
    public String key(CustomLootTable registryObject) {
        return registryObject.getNamespace();
    }
}