package fr.openmc.core.features.playerwarp.menu;

import fr.openmc.api.menulib.PaginatedMenu;
import fr.openmc.api.menulib.template.ItemMenuTemplate;
import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.api.menulib.utils.ItemUtils;
import fr.openmc.api.menulib.utils.StaticSlots;
import fr.openmc.core.features.playerwarp.PlayerWarp;
import fr.openmc.core.features.playerwarp.PlayerWarpManager;
import fr.openmc.core.features.playerwarp.utils.PlayerWarpUtils;
import fr.openmc.core.utils.bukkit.SkullUtils;
import fr.openmc.core.utils.cache.CachePlayerName;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerWarpMenu extends PaginatedMenu {

    private final List<PlayerWarp> warps;

    public PlayerWarpMenu(Player owner) {
        super(owner);
        this.warps = new ArrayList<>(PlayerWarpManager.getWarps().values());
        this.warps.sort(Comparator.comparing(
                warp -> CachePlayerName.getName(warp.getOwnerUUID()),
                String.CASE_INSENSITIVE_ORDER
        ));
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
    public @NotNull InventorySize getInventorySize() {
        return InventorySize.LARGEST;
    }

    @Override
    public int getSizeOfItems() {
        return warps.size();
    }

    @Override
    public @NotNull Component getName() {
        return TranslationManager.translation("feature.playerwarp.menu.title");
    }

    @Override
    public String getTexture() {
        return null;
    }

    @Override
    public List<ItemStack> getItems() {
        List<ItemStack> items = new ArrayList<>();

        for (PlayerWarp warp : warps) {
            UUID ownerUUID = warp.getOwnerUUID();
            String ownerName = CachePlayerName.getName(ownerUUID);
            Component ownerWarpName = TranslationManager.translation(
                    "feature.playerwarp.menu.item.name",
                    Component.text(ownerName).color(NamedTextColor.YELLOW)
            );
            boolean hasCustomName = warp.getName() != null && !warp.getName().isBlank();
            Component displayName = hasCustomName ? PlayerWarpUtils.parseName(warp.getName()) : ownerWarpName;

            List<Component> lore = new ArrayList<>();
            if (hasCustomName) {
                lore.add(ownerWarpName);
            }
            lore.add(TranslationManager.translation(
                    "feature.playerwarp.menu.item.world",
                    Component.text(warp.getWorld()).color(NamedTextColor.GRAY)
            ));
            lore.add(TranslationManager.translation(
                    "feature.playerwarp.menu.item.location",
                    Component.text(warp.getX()).color(NamedTextColor.GRAY),
                    Component.text(warp.getY()).color(NamedTextColor.GRAY),
                    Component.text(warp.getZ()).color(NamedTextColor.GRAY)
            ));
            lore.add(Component.empty());
            lore.add(TranslationManager.translation("feature.playerwarp.menu.item.teleport"));

            items.add(new ItemMenuBuilder(this, SkullUtils.getPlayerSkull(ownerUUID, this), itemMeta -> {
                itemMeta.displayName(displayName.decoration(TextDecoration.ITALIC, false));
                itemMeta.lore(lore);
            }).setOnClick(_ -> {
                getOwner().closeInventory();
                PlayerWarpManager.teleport(getOwner(), warp);
            }).hide(ItemUtils.getDataComponentType()));
        }

        return items;
    }

    @Override
    public List<Integer> getTakableSlot() {
        return List.of();
    }

    @Override
    public Map<Integer, ItemMenuBuilder> getButtons() {
        Map<Integer, ItemMenuBuilder> buttons = new HashMap<>();

        buttons.put(48, ItemMenuTemplate.BTN_PREVIOUS_PAGE_ORANGE.apply(this));
        buttons.put(49, ItemMenuTemplate.BTN_CANCEL.apply(this));
        buttons.put(50, ItemMenuTemplate.BTN_NEXT_PAGE_ORANGE.apply(this));

        return buttons;
    }

    @Override
    public void onInventoryClick(InventoryClickEvent event) {
        // les actions sont gérées par les items
    }

    @Override
    public void onClose(InventoryCloseEvent event) {
        // rien à faire
    }
}
