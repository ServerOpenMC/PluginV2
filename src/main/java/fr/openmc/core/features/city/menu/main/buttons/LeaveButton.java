package fr.openmc.core.features.city.menu.main.buttons;

import fr.openmc.api.menulib.Menu;
import fr.openmc.api.menulib.template.ConfirmMenuTemplate;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.api.menulib.utils.MenuUtils;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.city.actions.CityLeaveAction;
import fr.openmc.core.features.city.conditions.CityLeaveCondition;
import fr.openmc.core.features.city.models.CityPermission;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;

import java.util.List;
import java.util.Map;

public class LeaveButton {
    private LeaveButton() {}

    private static boolean hasPermissionOwner;

    public static void init(Menu menu, Map<Integer, ItemMenuBuilder> contents, City city, int[] slots) {
        OMCPlayer player = menu.getOwner();
        hasPermissionOwner = city.hasPermission(player.getUniqueId(), CityPermission.OWNER);

        MenuUtils.createButtonItem(
                contents,
                slots,
                new ItemMenuBuilder(menu, Material.PAPER, itemMeta -> {
                    itemMeta.itemName(TranslationManager.translation("feature.city.menus.main.leave.title"));
                    itemMeta.lore(getDynamicLore(city));
                    itemMeta.setItemModel(NamespacedKey.minecraft("air"));
                }).setOnClick(_ -> {
                    if (hasPermissionOwner) return;

                    City cityCheck = player.city().getCity();
                    if (!CityLeaveCondition.canCityLeave(cityCheck, player)) return;

                    new ConfirmMenuTemplate(player,
                            () -> {
                                CityLeaveAction.startLeave(player);
                                player.closeInventory();
                            },
                            player::closeInventory,
                            List.of(TranslationManager.translation("feature.city.menus.main.leave.confirm.accept",
                                    Component.text(city.getName()).color(NamedTextColor.GRAY))),
                            List.of(TranslationManager.translation("feature.city.menus.main.leave.confirm.deny",
                                    Component.text(city.getName()).color(NamedTextColor.GRAY)))
                    ).open();
                })
        );
    }

    private static List<Component> getDynamicLore(City city) {
        List<Component> lore;
        if (!hasPermissionOwner) {
            lore = TranslationManager.translationLore(
                    "feature.city.menus.main.leave.lore.leave",
                    Component.text(city.getName()).color(NamedTextColor.GRAY)
            );
        } else {
            lore = TranslationManager.translationLore(
                    "feature.city.menus.main.leave.lore.owner_cant",
                    Component.text(city.getName()).color(NamedTextColor.GRAY)
            );
        }
        return lore;
    }
}
