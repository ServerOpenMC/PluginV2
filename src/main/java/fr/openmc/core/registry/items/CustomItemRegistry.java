package fr.openmc.core.registry.items;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomStack;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.hooks.itemsadder.ItemsAdderHook;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.registry.items.commands.CustomItemCommand;
import fr.openmc.core.registry.items.commands.CustomItemsDebugCommand;
import fr.openmc.core.registry.items.contents.AywenCap;
import fr.openmc.core.registry.items.contents.Hammer;
import fr.openmc.core.registry.items.listeners.BlockBreakListener;
import fr.openmc.core.registry.items.listeners.BlockPlaceListener;
import fr.openmc.core.registry.items.listeners.EquipableItemListener;
import fr.openmc.core.registry.items.listeners.InteractListener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.Set;

public class CustomItemRegistry extends Registry<String, CustomItem>
        implements HasListeners, HasCommands {
    private static final ItemsAdderHook itemsAdderHook = OMCRegistry.HOOKS.ITEMS_ADDER;

    /* Buttons */
    public final CustomItem ICON_CANCEL = register("_iainternal:icon_cancel", Material.DARK_OAK_DOOR, "Fermer");
    public final CustomItem ICON_BACK_ORANGE = register("_iainternal:icon_back_orange", Material.ARROW, "Page précédente");
    public final CustomItem ICON_NEXT_ORANGE = register("_iainternal:icon_next_orange", Material.ARROW, "Page suivante");
    public final CustomItem ICON_SEARCH = register("_iainternal:icon_search", Material.SPYGLASS, "Rechercher");
    public final CustomItem ACCEPT_BTN = register("omc_menus:accept_btn", Material.GREEN_CONCRETE, "Accepter");
    public final CustomItem REFUSE_BTN = register("omc_menus:refuse_btn", Material.RED_CONCRETE, "Refuser");
    public final CustomItem QUESTS_RIGHT_ARROW = register("omc_quests:quests_right_arrow", Material.ARROW, "Suivant");
    public final CustomItem QUESTS_LEFT_ARROW = register("omc_quests:quests_left_arrow", Material.ARROW, "Précédent");
    public final CustomItem BTN_1 = register("omc_menus:1_btn", Material.PAPER);
    public final CustomItem BTN_10 = register("omc_menus:10_btn", Material.PAPER);
    public final CustomItem BTN_64 = register("omc_menus:64_btn", Material.PAPER);
    public final CustomItem MINUS_BTN = register("omc_menus:minus_btn", Material.PAPER);
    public final CustomItem PLUS_BTN = register("omc_menus:plus_btn", Material.PAPER);
    public final CustomItem MAILBOX_ACCEPT_BTN = register("omc_menus:mailbox_accept_btn", Material.PAPER);
    public final CustomItem MAILBOX_REFUSE_BTN = register("omc_menus:mailbox_refuse_btn", Material.PAPER);
    public final CustomItem MAILBOX_CANCEL_BTN = register("omc_menus:mailbox_cancel_btn", Material.PAPER);
    public final CustomItem MAILBOX_ARROW_LEFT = register("omc_menus:mailbox_arrow_left", Material.PAPER);
    public final CustomItem MAILBOX_ARROW_RIGHT = register("omc_menus:mailbox_arrow_right", Material.PAPER);
    public final CustomItem MAILBOX_SEND = register("omc_menus:mailbox_send", Material.PAPER);
    public final CustomItem MAILBOX_HOURGLASS = register("omc_menus:mailbox_hourglass", Material.PAPER);

    /* Items */
    public final CustomItem AYWENITE = register("omc_items:aywenite", Material.AMETHYST_SHARD);
    public final CustomItem KEBAB = register("omc_foods:kebab", Material.COOKED_BEEF);
    public final CustomItem THE_MIXTURE = register("omc_foods:the_mixture", Material.HONEY_BOTTLE);
    public final CustomItem COURGETTE = register("omc_foods:courgette", Material.SEA_PICKLE);
    public final CustomItem AYWEN_CAP = register(new AywenCap("omc_items:aywen_cap"));

    /* Blocs */
    public final CustomItem AYWENITE_BLOCK = register("omc_blocks:aywenite_block", Material.AMETHYST_BLOCK);
    public final CustomItem AYWENITE_ORE = register("omc_blocks:aywenite_ore", Material.AMETHYST_BLOCK);
    public final CustomItem DEEPSLATE_AYWENITE_ORE = register("omc_blocks:deepslate_aywenite_ore", Material.AMETHYST_BLOCK);
    public final CustomItem PELUCHE_SEINYY = register("omc_plush:peluche_seinyy", Material.PAPER);
    public final CustomItem PELUCHE_AWYEN = register("omc_plush:peluche_awyen", Material.PAPER);

    /* Hammer */
    public final CustomItem IRON_HAMMER = register(new Hammer("omc_items:iron_hammer", Material.IRON_PICKAXE, 1, 0));
    public final CustomItem DIAMOND_HAMMER = register(new Hammer("omc_items:diamond_hammer", Material.DIAMOND_PICKAXE, 1, 1));
    public final CustomItem NETHERITE_HAMMER = register(new Hammer("omc_items:netherite_hammer", Material.NETHERITE_PICKAXE, 1, 2));

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                BlockBreakListener::new,
                EquipableItemListener::new,
                InteractListener::new,
                BlockPlaceListener::new
        );
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new CustomItemCommand(),
                new CustomItemsDebugCommand()
        );
    }

    @Override
    public String key(CustomItem registryObject) {
        return registryObject.getId();
    }

    @Override
    public Optional<CustomItem> get(String id) {
        if (super.get(id).isPresent()) return super.get(id);

        return values().stream()
                .filter(item -> item.getId().split(":")[1].equals(id))
                .findFirst();
    }

    public Optional<CustomItem> get(ItemStack stack) {
        if (stack == null) return Optional.empty();

        if (!itemsAdderHook.isEnable())
            throw new IllegalStateException("Impossible d'avoir un CustomItem via un Block, néccésite que ItemsAdder soit activé");

        CustomStack itemIa = CustomStack.byItemStack(stack);

        if (itemIa == null) return Optional.empty();

        return this.get(itemIa.getNamespacedID());
    }

    public Optional<CustomItem> get(Block block) {
        if (block == null) return Optional.empty();

        if (!OMCRegistry.HOOKS.ITEMS_ADDER.isEnable())
            throw new IllegalStateException("Impossible d'avoir un CustomItem via un Block, néccésite que ItemsAdder soit activé");

        CustomBlock customBlock = CustomBlock.byAlreadyPlaced(block);

        if (customBlock == null) return Optional.empty();

        return this.get(customBlock.getNamespacedID());
    }

    public CustomItem getOrThrow(ItemStack stack) {
        if (stack == null) throw new IllegalArgumentException("ItemStack cannot be null");

        if (!itemsAdderHook.isEnable())
            throw new IllegalStateException("Impossible d'avoir un CustomItem via un Block, néccésite que ItemsAdder soit activé");

        CustomStack itemIa = CustomStack.byItemStack(stack);

        return this.getOrThrow(itemIa.getNamespacedID());
    }

    public CustomItem register(String name, ItemStack item) {
        return register(name, new CustomItem(name) {
            @Override
            public @NotNull ItemStack getVanilla() {
                return item;
            }
        });
    }

    public CustomItem register(String name, Material item) {
        return register(name, new ItemStack(item));
    }

    public CustomItem register(String name, Material material, String displayName) {
        return register(new CustomItem(name) {
            @Override
            public @NotNull ItemStack getVanilla() {
                ItemStack item = new ItemStack(material);
                ItemMeta meta = item.getItemMeta();
                meta.displayName(Component.text(displayName).decoration(TextDecoration.ITALIC, false));
                item.setItemMeta(meta);
                return item;
            }
        });
    }
}
