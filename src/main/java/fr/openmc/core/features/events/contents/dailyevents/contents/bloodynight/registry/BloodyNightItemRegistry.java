package fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.registry;

import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.CustomItemSubRegistry;
import org.bukkit.Material;

public class BloodyNightItemRegistry extends CustomItemSubRegistry {
    public final CustomItem VAMPIRE_HEAD = register("omc_daily_events:vampire_head", Material.PLAYER_HEAD);
}
