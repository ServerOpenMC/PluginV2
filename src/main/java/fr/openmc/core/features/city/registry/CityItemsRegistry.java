package fr.openmc.core.features.city.registry;

import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.CustomItemSubRegistry;
import org.bukkit.Material;

public class CityItemsRegistry extends CustomItemSubRegistry {
    public final CustomItem MASCOT_STICK = register("omc_items:mascot_stick", Material.STICK);
    public final CustomItem WARP_STICK = register("omc_items:warp_stick", Material.STICK);
    public final CustomItem SUIT_HELMET = register("omc_items:suit_helmet", Material.IRON_HELMET);
    public final CustomItem SUIT_CHESTPLATE = register("omc_items:suit_chestplate", Material.IRON_CHESTPLATE);
    public final CustomItem SUIT_LEGGINGS = register("omc_items:suit_leggings", Material.IRON_LEGGINGS);
    public final CustomItem SUIT_BOOTS = register("omc_items:suit_boots", Material.IRON_BOOTS);
    public final CustomItem URNE = register("omc_blocks:urne", Material.GLASS);
}
