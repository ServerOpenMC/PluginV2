package fr.openmc.core.registry.structures;

import fr.openmc.core.hooks.WorldEditHook;
import fr.openmc.core.lifecycle.interfaces.HasFeature;
import fr.openmc.core.lifecycle.interfaces.LoadIfEnable;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.registry.structures.model.CustomStructureManager;

import java.io.File;

import static fr.openmc.core.registry.structures.model.CustomStructureManager.STRUCTURE_FOLDER;

public class CustomStructureRegistry extends Registry<String, CustomStructure>
        implements LoadIfEnable<WorldEditHook>, HasFeature {

    public static final String STRUCTURE_KEY = "omc_structure";

    private final CustomStructureManager feature = new CustomStructureManager();

    public final CustomStructure TERROR_HOUSE = register("terror house", "TerrorHouse.schem");
    public final CustomStructure CHRISTMAS_RIFT = register(
            "christmas rift",
            "christmas_rift.schem"
    );

    @Override
    public CustomStructureManager feature() {
        return feature;
    }

    @Override
    public String key(CustomStructure structure) {
        return structure.getId();
    }

    public CustomStructure register(String name, String fileName) {
        return register(name, new File(STRUCTURE_FOLDER, fileName));
    }

    public CustomStructure register(String name, File file) {
        if (name == null || file == null) {
            throw new IllegalArgumentException("Structure name and file must not be null.");
        }
        if (!file.isFile()) {
            throw new IllegalArgumentException("Structure file not found: " + file.getAbsolutePath());
        }

        return this.register(new CustomStructure(feature(), STRUCTURE_KEY + name, file));
    }
}
