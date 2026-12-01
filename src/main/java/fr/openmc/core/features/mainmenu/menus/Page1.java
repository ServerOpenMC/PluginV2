package fr.openmc.core.features.mainmenu.menus;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.api.packetmenulib.PacketMenuLib;
import fr.openmc.api.packetmenulib.events.VirtualInventoryClickEvent;
import fr.openmc.api.packetmenulib.events.VirtualInventoryCloseEvent;
import fr.openmc.api.packetmenulib.menu.ClickType;
import fr.openmc.api.packetmenulib.menu.InventoryType;
import fr.openmc.api.packetmenulib.menu.Menu;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.adminshop.AdminShopManager;
import fr.openmc.core.features.city.commands.CityCommands;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.dream.DreamUtils;
import fr.openmc.core.features.events.contents.weeklyevents.WeeklyEventsManager;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.Contest;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.ContestPhase;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.commands.ContestCommand;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.managers.ContestManager;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.models.ContestData;
import fr.openmc.core.features.homes.command.TpHomeCommand;
import fr.openmc.core.features.mailboxes.commands.MailboxCommand;
import fr.openmc.core.features.mainmenu.listeners.MainMenuListener;
import fr.openmc.core.features.milestones.menus.MainMilestonesMenu;
import fr.openmc.core.features.profile.menu.ProfileMenu;
import fr.openmc.core.features.quests.command.QuestCommand;
import fr.openmc.core.features.settings.command.SettingsCommand;
import fr.openmc.core.utils.text.DateUtils;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.features.mainmenu.menus.buttons.*;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Page1 implements Menu {
    private final List<ButtonMenu> buttons = List.of(
            new CityButton(), new QuestsButton(), new MilestonesButton(),
            new ProfileButton(), new EventsButton(),
            new SettingsButton(), new BitsButton(), new MailboxButton(), new AdvancementsButton(), new NextPageButton()
    );

    private final Map<Integer, ItemStack> content = new HashMap<>();

    private final AdminShopManager adminShopManager;
    private final WeeklyEventsManager weeklyEventsManager;
    private final ContestManager contestManager;

    public Page1(OMCPlayer player) {
        for (ButtonMenu button : buttons) {
            for (int slot : button.slots()) {
                content.put(slot, button.itemAt(player, slot));
            }
        }
    }

    @Override
    public Component getTitle(OMCPlayer player) {
        return Component.text(FontImageWrapper.replaceFontImages(
                ":offset_-19::omc_main_menu_page_1:"
        ));
    }

    @Override
    public InventoryType getInventoryType() {
        return InventoryType.GENERIC_9X6;
    }

    @Override
    public Map<Integer, ItemStack> getContent() {
        return content;
    }

    @Override
    public void onInventoryClick(VirtualInventoryClickEvent event) {
        OMCPlayer player = OMCPlayer.of(event.player());
        if (event.clickType() == ClickType.CLICK_OUTSIDE) {
            PacketMenuLib.closeMenu(player);
            return;
        }

        if (event.clickType() != ClickType.LEFT_CLICK) return;

        if (DreamUtils.isInDreamWorld(player.getPlayer())) {
            PacketMenuLib.closeMenu(player);
            player.message().sendError(
                    TranslationManager.translation("feature.mainmenu.message.dream_world")
                            .color(NamedTextColor.RED)
            );
            return;
        }

        buttons.stream()
                .filter(btn -> btn.slots().contains(event.slot()))
                .findFirst()
                .ifPresent(btn -> {
                    if (btn.closesMenu()) PacketMenuLib.closeMenu(player);

                    if (btn.runNextTick()) {
                        Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () -> btn.open(player));
                    } else {
                        btn.open(player);
                    }
                });
    }

    @Override
    public void onInventoryClose(VirtualInventoryCloseEvent event) {
    }

    @Override
    public boolean isCursorItemEnabled() {
        return false;
    }
}
