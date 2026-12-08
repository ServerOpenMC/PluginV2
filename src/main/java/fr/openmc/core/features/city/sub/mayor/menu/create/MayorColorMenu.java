package fr.openmc.core.features.city.sub.mayor.menu.create;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import fr.openmc.api.menulib.Menu;
import fr.openmc.api.menulib.template.ConfirmMenuTemplate;
import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.city.registry.CityRegistry;
import fr.openmc.core.features.city.sub.mayor.ElectionType;
import fr.openmc.core.features.city.sub.mayor.managers.MayorManager;
import fr.openmc.core.features.city.sub.mayor.models.MayorCandidate;
import fr.openmc.core.features.city.sub.mayor.perks.Perks;
import fr.openmc.core.utils.cache.CacheOfflinePlayer;
import fr.openmc.core.utils.text.ColorUtils;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class MayorColorMenu extends Menu {
    private final String type;
    private final Perks perk1;
    private final Perks perk2;
    private final Perks perk3;
    private final MenuType menuType;

    private static final Map<NamedTextColor, Integer> COLOR_SLOT = new HashMap<>();
    static {
        COLOR_SLOT.put(NamedTextColor.RED, 12);
        COLOR_SLOT.put(NamedTextColor.GOLD, 13);
        COLOR_SLOT.put(NamedTextColor.YELLOW, 14);
        COLOR_SLOT.put(NamedTextColor.GREEN, 21);
        COLOR_SLOT.put(NamedTextColor.DARK_GREEN, 22);
        COLOR_SLOT.put(NamedTextColor.BLUE, 23);
        COLOR_SLOT.put(NamedTextColor.AQUA, 30);
        COLOR_SLOT.put(NamedTextColor.DARK_BLUE, 31);
        COLOR_SLOT.put(NamedTextColor.DARK_PURPLE, 32);
        COLOR_SLOT.put(NamedTextColor.LIGHT_PURPLE, 39);
        COLOR_SLOT.put(NamedTextColor.WHITE, 40);
        COLOR_SLOT.put(NamedTextColor.GRAY, 41);
        COLOR_SLOT.put(NamedTextColor.DARK_GRAY, 49);
    }

    public MayorColorMenu(Player owner, Perks perk1, Perks perk2, Perks perk3, String type, MenuType menuType) {
        super(owner);
        this.type = type;
        this.perk1 = perk1;
        this.perk2 = perk2;
        this.perk3 = perk3;
        this.menuType = menuType;
    }

    @Override
    public @NotNull Component getName() {
        return TranslationManager.translation("feature.city.mayor.menu.color.name");
    }

    @Override
    public String getTexture() {
        return FontImageWrapper.replaceFontImages("§r§f:offset_-38::mayor:");
    }

    @Override
    public @NotNull InventorySize getInventorySize() {
        return InventorySize.LARGEST;
    }

    @Override
    public void onInventoryClick(InventoryClickEvent click) {
        //empty
    }

    @Override
    public void onClose(InventoryCloseEvent event) {

    }

    @Override
    public @NotNull Map<Integer, ItemMenuBuilder> getContent() {
        Map<Integer, ItemMenuBuilder> inventory = new HashMap<>();
        Player player = getOwner();
        MayorManager mayorManager = CityRegistry.CITY_FEATURES.MAYOR;

        City city = City.ofPlayer(player);

        COLOR_SLOT.forEach((color, slot) -> {
            List<Component> loreColor = TranslationManager.translationLore(
                    "feature.city.mayor.menu.color.option.lore",
                    ColorUtils.getNameFromColor(color).color(color)
            );
            inventory.put(slot, new ItemMenuBuilder(this, ColorUtils.getMaterialFromColor(color), itemMeta -> {
                itemMeta.displayName(TranslationManager.translation(
                        "feature.city.mayor.menu.color.option.name",
                        ColorUtils.getNameFromColor(color).color(color)
                ));
                itemMeta.lore(loreColor);
            }).setOnClick(inventoryClickEvent -> {
                if (type.equals("create")) {
                    List<Component> loreAccept = new ArrayList<>(List.of(
                            TranslationManager.translation(
                                    "feature.city.mayor.menu.color.confirm.lore",
                                    Component.text(city.getName()).color(NamedTextColor.LIGHT_PURPLE)
                            )
                    ));
                    loreAccept.add(Component.empty());
                    loreAccept.add(TranslationManager.translation("feature.city.mayor.menu.vote.mayor.title", Component.text(player.getName()))
                            .color(color).decoration(TextDecoration.ITALIC, false));
                    if (perk1 != null) {
                        loreAccept.add(TranslationManager.translation(perk1.getNameKey()));
                        loreAccept.addAll(TranslationManager.translationLore(perk1.getLoreKey()));
                        loreAccept.add(Component.empty());
                    }
                    loreAccept.add(TranslationManager.translation(perk2.getNameKey()));
                    loreAccept.addAll(TranslationManager.translationLore(perk2.getLoreKey()));
                    loreAccept.add(Component.empty());
                    loreAccept.add(TranslationManager.translation(perk3.getNameKey()));
                    loreAccept.addAll(TranslationManager.translationLore(perk3.getLoreKey()));
                    loreAccept.add(Component.empty());
                    loreAccept.add(TranslationManager.translation("feature.city.mayor.menu.color.confirm.final"));


                    ConfirmMenuTemplate menu = new ConfirmMenuTemplate(player,
                            () -> {
                                try {
                                    if (menuType == MenuType.CANDIDATE) {
                                        MayorCandidate candidate = new MayorCandidate(city.getUniqueId(), player.getName(), player.getUniqueId(), color, perk2.getId(), perk3.getId(), 0);
                                        mayorManager.createCandidate(city, candidate);

                                        for (UUID uuid : city.getMembers()) {
                                            OfflinePlayer playerMember = CacheOfflinePlayer.getOfflinePlayer(uuid);
                                            assert playerMember != null;
                                            if (playerMember == player) continue;
                                            if (playerMember.isOnline()) {
                                                MessagesManager.sendMessage(playerMember.getPlayer(), TranslationManager.translation(
                                                        "feature.city.mayor.menu.color.candidate.announce",
                                                        Component.text(player.getName()).color(color).decoration(TextDecoration.ITALIC, false)
                                                ), Prefix.MAYOR, MessageType.ERROR, false);
                                            }
                                        }
                                    } else { // donc si c MenuType.OWNER
                                        mayorManager.createMayor(player.getName(), player.getUniqueId(), city, perk1, perk2, perk3, color, city.getElectionType());
                                    }
                                    MessagesManager.sendMessage(player, TranslationManager.translation("feature.city.mayor.menu.color.candidate.success"), Prefix.MAYOR, MessageType.ERROR, false);
                                    player.closeInventory();
                                } catch (Exception e) {
                                    throw new RuntimeException(e);
                                }
                            },
                            player::closeInventory,
                            loreAccept,
                            List.of(
                                    TranslationManager.translation(
                                            "feature.city.mayor.menu.color.confirm.cancel",
                                            Component.text(city.getName()).color(NamedTextColor.LIGHT_PURPLE)
                                    )
                            )
                    );
                    menu.open();
                } else if (type.equals("change")) {
                    if (city.getElectionType() == ElectionType.OWNER_CHOOSE) {
                        if (city.getMayor() == null) {
                            MessagesManager.sendMessage(player, TranslationManager.translation("feature.city.mayor.menu.color.error.no_mayor"), Prefix.MAYOR, MessageType.ERROR, false);
                            return;
                        }
                        NamedTextColor thisColor = city.getMayor().getMayorColor();
                        Component fromColor = TranslationManager.translation("feature.city.mayor.label.color")
                                .decoration(TextDecoration.ITALIC, false).color(thisColor);
                        Component toColor = TranslationManager.translation("feature.city.mayor.label.this_one")
                                .decoration(TextDecoration.ITALIC, false).color(color);
                        ConfirmMenuTemplate menu = new ConfirmMenuTemplate(player,
                                () -> {
                                    city.getMayor().setMayorColor(color);
                                    MessagesManager.sendMessage(player, TranslationManager.translation(
                                            "feature.city.mayor.menu.color.change.success",
                                            fromColor,
                                            toColor
                                    ), Prefix.MAYOR, MessageType.SUCCESS, false);
                                    player.closeInventory();
                                },
                                player::closeInventory,
                                List.of(
                                        TranslationManager.translation("feature.city.mayor.menu.color.change.confirm", fromColor, toColor)
                                ),
                                List.of(
                                        TranslationManager.translation("feature.city.mayor.menu.color.change.cancel", fromColor, toColor)
                                )
                        );
                        menu.open();
                    } else {
                        MayorCandidate mayorCandidate = mayorManager.getCandidate(player.getUniqueId());
                        NamedTextColor thisColor = mayorCandidate.getCandidateColor();
                        Component fromColor = TranslationManager.translation("feature.city.mayor.label.color")
                                .decoration(TextDecoration.ITALIC, false).color(thisColor);
                        Component toColor = TranslationManager.translation("feature.city.mayor.label.this_one")
                                .decoration(TextDecoration.ITALIC, false).color(color);
                        ConfirmMenuTemplate menu = new ConfirmMenuTemplate(player,
                                () -> {
                                    mayorCandidate.setCandidateColor(color);
                                    MessagesManager.sendMessage(player, TranslationManager.translation(
                                            "feature.city.mayor.menu.color.change.success",
                                            fromColor,
                                            toColor
                                    ), Prefix.CITY, MessageType.SUCCESS, false);
                                    player.closeInventory();
                                },
                                player::closeInventory,
                                List.of(
                                        TranslationManager.translation("feature.city.mayor.menu.color.change.confirm", fromColor, toColor)
                                ),
                                List.of(
                                        TranslationManager.translation("feature.city.mayor.menu.color.change.cancel", fromColor, toColor)
                                )
                        );
                        menu.open();
                    }
                }
            }));
        });

        return inventory;
    }

    @Override
    public List<Integer> getTakableSlot() {
        return List.of();
    }
}
