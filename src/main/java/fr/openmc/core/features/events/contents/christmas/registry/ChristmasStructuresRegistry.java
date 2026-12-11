package fr.openmc.core.features.events.contents.christmas.registry;

import fr.openmc.core.registry.structures.CustomStructure;
import fr.openmc.core.registry.structures.CustomStructureSubRegistry;

public class ChristmasStructuresRegistry extends CustomStructureSubRegistry {
    public final CustomStructure CHRISTMAS_RIFT = register(
            "christmas rift",
            "christmas_rift.schem"
    );
}
