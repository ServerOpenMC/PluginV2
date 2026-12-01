package fr.openmc.core.features.city.menu;

import fr.openmc.api.menulib.MenuLib;
import fr.openmc.api.menulib.PaginatedMenu;
import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.api.menulib.utils.MenuUtils;
import fr.openmc.api.menulib.utils.StaticSlots;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.commands.utils.Restart;
import fr.openmc.core.features.city.actions.CityChestAction;
import fr.openmc.core.features.city.models.CityPermission;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.city.sub.milestone.rewards.ChestPageLimitRewards;
import fr.openmc.core.features.economy.EconomyManager;
import fr.openmc.core.utils.text.messages.TranslationManager;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static fr.openmc.core.features.city.conditions.CityChestConditions.*;

public class CityChestMenu extends PaginatedMenu {

    private final City city;
    @Getter
    private final int page;

    private final EconomyManager economyManager = OMCRegistry.FEATURES.ECONOMY.get();

    public CityChestMenu(Player owner, City city, int page) {
        super(owner);
        this.city = city;
        this.page = page;

        if (this.page < 1) {
            throw new IllegalArgumentException("Page must be greater than 0");
        }

        if (this.page > this.city.getChestPages()) {
            throw new IllegalArgumentException("Page must be less than or equal to " + this.city.getChestPages());
        }

        city.setChestWatcher(getOwner().getUniqueId());
    }

    @Override
    public @Nullable Material getBorderMaterial() {
        return Material.AIR;
    }

    @Override
    public @NotNull List<Integer> getStaticSlots() {
        return StaticSlots.getBottomSlots(getInventorySize());
    }

    @Override
    public List<ItemStack> getItems() {
        ItemStack[] contents = city.getChestContent(this.page);

        if (contents == null) {
            return Collections.emptyList();
        }

        for (int i = 0; i < contents.length; i++) {
            if (contents[i] == null) {
                contents[i] = new ItemStack(Material.AIR);
            }
        }

        return Arrays.asList(contents);
    }

    private static final List<Integer> CITY_MENU_ITEM_SLOTS =
            IntStream.rangeClosed(0, 44)
                    .boxed()
                    .toList();

    @Override
    public List<Integer> getTakableSlot() {
        return Stream.concat(
                CITY_MENU_ITEM_SLOTS.stream(),
                MenuUtils.getInventoryItemSlots(this.getInventorySize().getSize()).stream()
        ).toList();
    }

    @Override
    public Map<Integer, ItemMenuBuilder> getButtons() {
        Player player = getOwner();

        Map<Integer, ItemMenuBuilder> map = new HashMap<>();
        if (Restart.isRestarting) return map;

        Player player = getOwner();

        map.put(45, new ItemMenuBuilder(this, Material.ARROW, true)
                .setOnClick(_ -> exit(city, getInventory())));

        map.put(49, new ItemMenuBuilder(this, OMCRegistry.CUSTOM_ITEMS.ICON_CANCEL, itemMeta ->
                itemMeta.displayName(TranslationManager.translation("messages.menus.close")))
        .setOnClick(_ -> {
            exit(city, getInventory());
            player.closeInventory();
        }));

        if (hasPreviousPage()) {
            map.put(48, new ItemMenuBuilder(this, OMCRegistry.CUSTOM_ITEMS.ICON_BACK_ORANGE, itemMeta -> {
                itemMeta.displayName(TranslationManager.translation("messages.menus.previous_page"));
            }).setOnClick(inventoryClickEvent -> {
                if (hasPreviousPage()) {
                    Inventory inv = inventoryClickEvent.getInventory();

                    exit(city, inv);

                    new CityChestMenu(player, city, this.getPage() - 1).open();
                    city.setChestWatcher(getOwner().getUniqueId());
                }
            }));
        }
        if (hasNextPage()) {
            map.put(50, new ItemMenuBuilder(this, OMCRegistry.CUSTOM_ITEMS.ICON_NEXT_ORANGE, itemMeta -> {
                itemMeta.displayName(TranslationManager.translation("messages.menus.next_page"));
            }).setOnClick(inventoryClickEvent -> {
                if (hasNextPage()) {
                    Inventory inv = inventoryClickEvent.getInventory();

                    exit(city, inv);

                    new CityChestMenu(player, city, this.getPage() + 1).open();
                    city.setChestWatcher(getOwner().getUniqueId());
                }
            }));
        }

        List<Component> loreUpgrade;
        Component moneyValue = Component.text(city.getChestPages() * UPGRADE_PER_MONEY).color(NamedTextColor.GOLD);
        Component moneyIcon = Component.text(economyManager.getEconomyIcon()).color(NamedTextColor.GOLD);
        Component ayweniteValue = Component.text(city.getChestPages() * UPGRADE_PER_AYWENITE).color(NamedTextColor.LIGHT_PURPLE);
        if (city.getChestPages() >= ChestPageLimitRewards.getChestPageLimit(city.getLevel())) {
            loreUpgrade = TranslationManager.translationLore(
                    "feature.city.menus.chest.upgrade.lore.max",
                    moneyValue,
                    moneyIcon,
                    ayweniteValue,
                    OMCRegistry.CUSTOM_ITEMS.AYWENITE.getSprite()
            );
        } else {
            loreUpgrade = TranslationManager.translationLore(
                    "feature.city.menus.chest.upgrade.lore.click",
                    moneyValue,
                    moneyIcon,
                    ayweniteValue,
                    OMCRegistry.CUSTOM_ITEMS.AYWENITE.getSprite()
            );
        }

        if (city.hasPermission(getOwner().getUniqueId(), CityPermission.UPGRADE_CHEST) && city.getChestPages() < ChestPageLimitRewards.getChestPageLimit(city.getLevel())) {
            map.put(47, new ItemMenuBuilder(this, Material.ENDER_CHEST, itemMeta -> {
                itemMeta.displayName(TranslationManager.translation("feature.city.menus.chest.upgrade.title"));
                itemMeta.lore(loreUpgrade);
            }).setOnClick(inventoryClickEvent -> {
                if (!canCityChestUpgrade(city, player)) return;

                CityChestAction.upgradeChest(player, city);
                exit(city, getInventory());
                player.closeInventory();
            }));
        }
        return map;
    }

    @Override
    public @NotNull Component getName() {
	    return TranslationManager.translation("feature.city.menus.chest.name", Component.text(this.city.getName()), Component.text(this.page));
    }

    @Override
    public String getTexture() {
        return "§r§f:offset_-48::city_template6x9:";
    }

    @Override
    public void onInventoryClick(InventoryClickEvent inventoryClickEvent) {}

    @Override
    public @NotNull InventorySize getInventorySize() {
        return InventorySize.LARGEST;
    }

    @Override
    public int getSizeOfItems() {
        return getItems().size();
    }

    @Override
    public void onClose(InventoryCloseEvent event) {
        if (Restart.isRestarting) return;
        HumanEntity humanEntity = event.getPlayer();
        if (!(humanEntity instanceof Player player)) return;

        City city = City.ofPlayer(player);
        if (city == null) return;

        Inventory inv = event.getInventory();
        exit(city, inv);
        // fixes #1007
        Bukkit.getScheduler().runTaskLater(OMCPlugin.getInstance(), ()-> MenuLib.updateMenu(player), 5L);
    }

    private void exit(City city, Inventory inv) {
        for (int i = 45; i < 54; i++) {
            inv.clear(i);
        }

        city.saveChestContent(this.getPage(), inv.getContents());
        city.setChestWatcher(null);
    }

    public boolean hasNextPage() {
        return this.page < this.city.getChestPages();
    }

    public boolean hasPreviousPage() {
        return this.page > 1;
    }
}
