package fr.openmc.core.features.events.contents.halloween.registry;

import fr.openmc.core.registry.structures.CustomStructure;
import fr.openmc.core.registry.structures.CustomStructureSubRegistry;

public class HalloweenStructuresRegistry extends CustomStructureSubRegistry {
    public final CustomStructure TERROR_HOUSE = register("terror house", "TerrorHouse.schem");
}
