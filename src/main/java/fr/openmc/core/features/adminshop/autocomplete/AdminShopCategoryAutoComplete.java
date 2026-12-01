package fr.openmc.core.features.adminshop.autocomplete;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.adminshop.AdminShopManager;
import fr.openmc.core.features.adminshop.ShopCategory;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.node.ExecutionContext;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Suggère les catégories de l'adminshop, dans le même ordre que le menu principal.
 */
public class AdminShopCategoryAutoComplete implements SuggestionProvider<BukkitCommandActor> {
    private static final AdminShopManager adminShopManager = OMCRegistry.FEATURES.ADMIN_SHOP.get();

    @Override
    public @NotNull List<String> getSuggestions(@NotNull ExecutionContext<BukkitCommandActor> context) {
        return adminShopManager.getCategories().stream()
                .sorted(Comparator.comparingInt(ShopCategory::position))
                .map(shopCategory -> shopCategory.id().toLowerCase(Locale.ROOT))
                .toList();
    }
}
