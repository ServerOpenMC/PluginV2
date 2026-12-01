package fr.openmc.core.features.dream.mecanism.singularity;

import fr.openmc.api.menulib.PaginatedMenu;
import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.commands.utils.Restart;
import fr.openmc.core.features.dream.DreamUtils;
import fr.openmc.core.features.dream.contents.DreamItemRegistry;
import fr.openmc.core.features.dream.events.TakeFromSingularityEvent;
import fr.openmc.core.features.dream.models.registry.items.DreamItem;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SingularityMenu extends PaginatedMenu {
    private final SingularityManager singularityManager = OMCRegistry.DREAM_FEATURES.SINGULARITY;

    public SingularityMenu(Player owner) {
        super(owner);
    }

    @Override
    public @Nullable Material getBorderMaterial() {
        return Material.AIR;
    }

    @Override
    public @NotNull List<Integer> getStaticSlots() {
        return List.of();
    }

    @Override
    public List<ItemStack> getItems() {
        SingularityContents singuContents = singularityManager.getSingularityContents(getOwner());

        if (singuContents == null) {
            return Collections.emptyList();
        }

        ItemStack[] contents = singuContents.getContent();

        for (int i = 0; i < contents.length; i++) {
            if (contents[i] == null) {
                contents[i] = new ItemStack(Material.AIR);
            }
        }

        return Arrays.asList(contents);
    }

    private static final List<Integer> SINGULARITY_ITEM_SLOTS =
            IntStream.rangeClosed(0, 26)
                    .boxed()
                    .toList();

    @Override
    public List<Integer> getTakableSlot() {
        return Stream.concat(
                SINGULARITY_ITEM_SLOTS.stream(),
                IntStream.rangeClosed(27, 62)
                        .boxed()
        ).toList();
    }

    @Override
    public Map<Integer, ItemMenuBuilder> getButtons() {
        return Collections.emptyMap();
    }

    @Override
    public @NotNull Component getName() {
        return TranslationManager.translation("feature.dream.singularity.menu.name");
    }

    @Override
    public String getTexture() {
        return null;
    }

    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        boolean inDream = DreamUtils.isInDreamWorld(player);

        ItemStack cursor = event.getCursor();
        ItemStack current = event.getCurrentItem();

        int raw = event.getRawSlot();
        int menuSize = event.getInventory().getSize();

        boolean clickInMenu = raw < menuSize;
        boolean clickInPlayerInv = raw >= menuSize;

        DreamItem cursorDream = OMCRegistry.DREAM_ITEM.getByItemStack(cursor);
        DreamItem currentDream = OMCRegistry.DREAM_ITEM.getByItemStack(current);

        if ((cursorDream != null && cursorDream.getId().equals(OMCRegistry.DREAM_ITEM.SINGULARITY.getId()))
                || (currentDream != null && currentDream.getId().equals(OMCRegistry.DREAM_ITEM.SINGULARITY.getId()))) {
            event.setCancelled(true);
            return;
        }

        // prendre
        if (current != null && current.getType() != Material.AIR) {
            if (currentDream == null) return;

            if (inDream) return;

            if (clickInPlayerInv) return;

            ItemStack replacement = currentDream.getTransferableItem();

            if (replacement == null) {
                event.setCancelled(true);
                return;
            }

            replacement.setAmount(current.getAmount());
            event.setCurrentItem(replacement);
	        Bukkit.getServer().getPluginManager().callEvent(new TakeFromSingularityEvent(player, replacement));
            return;
        }

        // déposer
        if (cursor != null && cursor.getType() != Material.AIR) {
            if (cursorDream == null) {
                event.setCancelled(true);
                return;
            }

            if (clickInMenu && !hasEnchantments(cursor)) {
                event.setCancelled(true);
                return;
            }

            if (!inDream) {
                if (clickInMenu) {
                    event.setCancelled(true);
                    return;
                }
                if (clickInPlayerInv) return;
            } else if (inDream) {
                if (!cursorDream.isTransferable()) event.setCancelled(true);
            }
        }
    }

    @Override
    public @NotNull InventorySize getInventorySize() {
        return InventorySize.NORMAL;
    }

    @Override
    public int getSizeOfItems() {
        return getItems().size();
    }

    @Override
    public void onClose(InventoryCloseEvent event) {
        if (Restart.isRestarting) return;
        HumanEntity humanEntity = event.getPlayer();
        if (!(humanEntity instanceof Player)) return;

        Inventory inv = event.getInventory();
        exit(inv);
    }

    private void exit(Inventory inv) {
        Player player = getOwner();
        ItemStack[] inventoryContents = inv.getContents();

        ItemStack[] validContents = new ItemStack[inventoryContents.length];
        List<ItemStack> toReturnToPlayer = new ArrayList<>();

        for (int i = 0; i < inventoryContents.length; i++) {
            ItemStack item = inventoryContents[i];
            if (item == null || item.getType() == Material.AIR) continue;

            DreamItem dreamItem = OMCRegistry.DREAM_ITEM.getByItemStack(item);

            if (dreamItem == null || !dreamItem.isTransferable() || hasEnchantments(item)) {
                toReturnToPlayer.add(item);
            } else {
                validContents[i] = item;
            }
        }

        for (ItemStack item : toReturnToPlayer) {
            player.getInventory().addItem(item);
        }

        SingularityContents contents = singularityManager.getSingularityContents(player);

        if (contents == null) {
            singularityManager.addSingularityContents(player, validContents);
        } else {
            contents.setContent(validContents);
        }
    }

    private boolean hasEnchantments(ItemStack item) {
        if (!item.getEnchantments().isEmpty()) return true;
        if (item.getType().equals(Material.ENCHANTED_BOOK)) return false;
        if (item.getItemMeta() instanceof EnchantmentStorageMeta meta) {
            return !meta.getStoredEnchants().isEmpty();
        }
        return false;
    }
}
