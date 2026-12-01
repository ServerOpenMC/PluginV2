package fr.openmc.core.features.adminshop;

import fr.openmc.api.omcplayer.OMCPlayer;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Description;
import revxrsal.commands.bukkit.annotation.CommandPermission;


public class AdminShopCommand {
    private final AdminShopManager manager = OMCRegistry.FEATURES.ADMINSHOP.get();

    @Command("adminshop")
    @Description("Ouvrir le menu du shop admin, ou directement une de ses catégories")
    @CommandPermission("omc.commands.adminshop")
    public void openAdminShop(
            OMCPlayer player,
            @Named("category") @Optional @SuggestWith(AdminShopCategoryAutoComplete.class) String categoryName
    ) {
        if (categoryName == null || categoryName.isBlank()) {
            AdminShopManager.openMainMenu(player);
            return;
        }

        ShopCategory category = AdminShopManager.findCategory(categoryName);

        if (category == null) {
            MessagesManager.sendMessage(player,
                    TranslationManager.translation(
                            "feature.adminshop.command.category_not_found",
                            Component.text(categoryName).color(NamedTextColor.YELLOW)
                    ),
                    Prefix.ADMINSHOP, MessageType.ERROR, true);
            return;
        }

        AdminShopManager.openCategoryMenu(player, category.id());
    }
}
