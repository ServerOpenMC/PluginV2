package fr.openmc.api.menulib;

import fr.openmc.api.menulib.template.ConfirmMenuTemplate;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.features.adminshop.menus.confirm.ConfirmBuyMenu;
import fr.openmc.core.features.adminshop.menus.confirm.ConfirmSellMenu;
import fr.openmc.core.features.homes.menu.HomeDeleteConfirmMenu;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.utils.bukkit.ItemUtils;
import lombok.Getter;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.function.Consumer;

/**
 * Made by Xernas
 * <p>
 * {@code MenuLib} is a utility class designed to handle custom menus in a Bukkit/Spigot plugin environment.
 * It provides functionality for managing menu interactions, associating click events with specific items,
 * and handling player-menu associations.
 * <p>
 * This class is intended for use in creating interactive menus within Minecraft plugins,
 * allowing developers to define custom behavior for item clicks within menus.
 * <p>
 * The {@code MenuLib} class implements the {@link Listener} interface to handle inventory-related events.
 */
public final class MenuLib implements Listener {
    private static final Map<UUID, Deque<Menu>> menuHistory = new HashMap<>();

    private static final Set<Class<? extends Menu>> ignoredMenus = new HashSet<>();
    static {
        ignoredMenus.add(ConfirmMenuTemplate.class);
        ignoredMenus.add(ConfirmBuyMenu.class);
        ignoredMenus.add(ConfirmSellMenu.class);
        ignoredMenus.add(HomeDeleteConfirmMenu.class);
    }
    @Getter
    private static final NamespacedKey itemIdKey = new NamespacedKey(OMCPlugin.getInstance(), "itemId");

    /**
     * Constructs a new {@code MenuLib} instance and registers it as an event listener.
     * Also initializes the {@link NamespacedKey} used for item identification.
     *
     * @param plugin The {@link JavaPlugin} instance used to register events and create the {@link NamespacedKey}
     */
    private MenuLib(JavaPlugin plugin) {
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Initializes the {@code MenuLib} library for the given plugin.
     * This method sets up necessary event handling and utilities
     * required for managing custom menus.
     *
     * @param plugin The {@link JavaPlugin} instance representing the plugin
     *               that integrates the {@code MenuLib} library. This is used
     *               to register event listeners and initialize key functionality.
     */
    public static void init(JavaPlugin plugin) {
        new MenuLib(plugin);
    }

    /**
     * Associates a click event handler with a specific item in a given menu.
     * When a player clicks on the specified {@link ItemStack} in the menu,
     * the provided {@link Consumer} is executed to handle the {@link InventoryClickEvent}.
     *
     * @param menu        The {@link Menu} in which the click event will be associated.
     * @param itemBuilder The {@link ItemMenuBuilder} that will trigger the event when clicked.
     * @param e           A {@link Consumer} of {@link InventoryClickEvent} representing the event handler
     *                    to be executed when the {@link ItemStack} is clicked within the menu.
     */
    public static void setItemClickEvent(Menu menu, ItemMenuBuilder itemBuilder, Consumer<InventoryClickEvent> e) {
        menu.getItemClickEvents().put(itemBuilder, e);
    }

    public static void updateMenu(Player player) {
        if (!(player.getOpenInventory().getTopInventory().getHolder() instanceof Menu menu)) return;
        menu.update();
    }

    public static void clearHistory(Player player) {
        menuHistory.remove(player.getUniqueId());
    }

    public static void pushMenu(Player player, Menu menu) {
        menuHistory.computeIfAbsent(player.getUniqueId(), k -> new ArrayDeque<>()).push(menu);
    }

    public static Menu getCurrentLastMenu(Player player) {
        Deque<Menu> history = menuHistory.get(player.getUniqueId());

        if (history == null || history.isEmpty()) {
            return null;
        }

        return history.peek();
    }

    public static Menu getLastMenu(Player player) {
        Deque<Menu> history = menuHistory.get(player.getUniqueId());

        if (history == null || history.size() < 2) return null;

        Iterator<Menu> iterator = history.iterator();
        Menu current = iterator.next();

        while (iterator.hasNext()) {
            Menu previous = iterator.next();

            if (!ignoredMenus.contains(previous.getClass())
                    && !previous.getClass().equals(current.getClass())) {
                return previous;
            }
        }

        return null;
    }

    public static Menu popAndGetPreviousMenu(Player player) {
        UUID uuid = player.getUniqueId();
        Deque<Menu> history = menuHistory.get(uuid);

        if (history == null || history.size() < 2) return null;

        Menu current = history.pop();

        while (!history.isEmpty()) {
            Menu previous = history.peek();

            if (ignoredMenus.contains(previous.getClass()) || previous.getClass().equals(current.getClass())) {
                history.pop();
                continue;
            }

            return previous;
        }

        menuHistory.remove(uuid);
        return null;
    }

    public static boolean hasPreviousMenu(Player player) {
        Deque<Menu> history = menuHistory.get(player.getUniqueId());
        return history != null && history.size() > 1;
    }

    /**
     * Handles click events in an inventory associated with a {@link Menu}.
     * This method ensures that clicks within the menu's inventory are canceled,
     * and delegates further handling to the menu's implementation of {@code onInventoryClick}.
     * Additionally, it triggers any registered item-specific click event handlers.
     *
     * @param e The {@link InventoryClickEvent} representing the inventory interaction
     *          triggered by the player. Contains information about the clicked
     *          inventory, the clicked item, and other event details.
     */
    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof Menu menu))
            return;

        if (!menu.getTakableSlot().contains(e.getRawSlot())) {
            e.setCancelled(true);
        }

        menu.onInventoryClick(e);

        ItemMenuBuilder itemClicked = menu.getContent().get(e.getRawSlot());

        if (itemClicked != null && itemClicked.isBackButton()) {
            Player player = (Player) e.getWhoClicked();
            Menu previous = MenuLib.popAndGetPreviousMenu(player);
            if (previous != null) previous.open();
            return;
        }

        try {
            Map<ItemMenuBuilder, Consumer<InventoryClickEvent>> itemClickEvents = menu.getItemClickEvents();
            if (itemClickEvents.isEmpty())
                return;

            Consumer<InventoryClickEvent> action = itemClickEvents.get(itemClicked);
            if (action != null) {
                action.accept(e);
                return;
            }

            for (Map.Entry<ItemMenuBuilder, Consumer<InventoryClickEvent>> entry : itemClickEvents.entrySet()) {
                if (ItemUtils.isSimilarMenu(entry.getKey(), e.getCurrentItem())) {
                    entry.getValue().accept(e);
                    break;
                }
            }
        } catch (Exception ex) {
            OMCLogger.error("An error occurred while handling a click event in a menu: {}", ex.getMessage(), ex);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent e) {
        if (!(e.getInventory().getHolder() instanceof Menu menu))
            return;

        if (e.getRawSlots().stream().anyMatch(menu.getTakableSlot()::contains))
            return;
        e.setCancelled(true);
    }

    /**
     * Handles the event that occurs when a player closes an inventory associated with a {@link Menu}.
     */
    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player player)) return;

        if (e.getInventory().getHolder(false) instanceof Menu menu) {
            menu.onClose(e);
            menu.getOwner().postEffects().remove(Key.key("minecraft", "blur"));
            Bukkit.getScheduler().runTaskLater(OMCPlugin.getInstance(), () -> {
                if (!(e.getPlayer().getOpenInventory().getTopInventory().getHolder() instanceof Menu)) {
                    MenuLib.clearHistory(player);
                }
            }, 1L);
        }
    }
}
