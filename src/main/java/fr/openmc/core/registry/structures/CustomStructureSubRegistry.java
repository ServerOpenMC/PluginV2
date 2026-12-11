package fr.openmc.core.registry.structures;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.io.File;

import static fr.openmc.core.registry.structures.model.CustomStructureManager.STRUCTURE_FOLDER;

public abstract class CustomStructureSubRegistry extends SubRegistry<String, CustomStructure> {
    @Override
    public CustomStructureRegistry getParentRegistry() {
        return OMCRegistry.CUSTOM_STRUCTURES;
    }

    protected CustomStructure register(String name, String fileName) {
        return register(name, new File(STRUCTURE_FOLDER, fileName));
    }

    protected CustomStructure register(String name, File file) {
        if (name == null || file == null) {
            throw new IllegalArgumentException("Structure name and file must not be null.");
        }
        if (!file.isFile()) {
            throw new IllegalArgumentException("Structure file not found: " + file.getAbsolutePath());
        }

        getParentRegistry();
        return this.register(new CustomStructure(getParentRegistry().feature(), CustomStructureRegistry.STRUCTURE_KEY + name, file));
    }
}
