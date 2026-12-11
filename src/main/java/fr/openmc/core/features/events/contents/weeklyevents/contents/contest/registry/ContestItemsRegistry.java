package fr.openmc.core.features.events.contents.weeklyevents.contents.contest.registry;

import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.CustomItemSubRegistry;
import org.bukkit.Material;

public class ContestItemsRegistry extends CustomItemSubRegistry {
    public final CustomItem CONTEST_SHELL = register("omc_contest:contest_shell", Material.NAUTILUS_SHELL);
}
