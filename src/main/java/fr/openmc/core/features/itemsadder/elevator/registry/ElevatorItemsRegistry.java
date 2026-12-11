package fr.openmc.core.features.itemsadder.elevator.registry;

import fr.openmc.core.features.itemsadder.elevator.ElevatorBlock;
import fr.openmc.core.features.itemsadder.elevator.ElevatorColor;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.CustomItemSubRegistry;

public class ElevatorItemsRegistry extends CustomItemSubRegistry {
    public final CustomItem ELEVATOR_GRAY = register(new ElevatorBlock(ElevatorColor.GRAY));
    public final CustomItem ELEVATOR_RED = register(new ElevatorBlock(ElevatorColor.RED));
    public final CustomItem ELEVATOR_YELLOW = register(new ElevatorBlock(ElevatorColor.YELLOW));
    public final CustomItem ELEVATOR_ORANGE = register(new ElevatorBlock(ElevatorColor.ORANGE));
    public final CustomItem ELEVATOR_LIME = register(new ElevatorBlock(ElevatorColor.LIME));
    public final CustomItem ELEVATOR_GREEN = register(new ElevatorBlock(ElevatorColor.GREEN));
    public final CustomItem ELEVATOR_LIGHT_BLUE = register(new ElevatorBlock(ElevatorColor.LIGHT_BLUE));
    public final CustomItem ELEVATOR_BLUE = register(new ElevatorBlock(ElevatorColor.BLUE));
    public final CustomItem ELEVATOR_PURPLE = register(new ElevatorBlock(ElevatorColor.PURPLE));
    public final CustomItem ELEVATOR_PINK = register(new ElevatorBlock(ElevatorColor.PINK));
}
