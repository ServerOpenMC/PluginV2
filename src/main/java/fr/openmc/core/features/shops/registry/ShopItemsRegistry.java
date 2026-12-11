package fr.openmc.core.features.shops.registry;

import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.CustomItemSubRegistry;
import org.bukkit.Material;

public class ShopItemsRegistry extends CustomItemSubRegistry {
    public final CustomItem COMPANY_BOX = register("omc_shops:company_box", Material.CHEST);
    public final CustomItem CAISSE = register("omc_shops:caisse", Material.PAPER);
}
