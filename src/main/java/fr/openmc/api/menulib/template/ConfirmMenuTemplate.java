package fr.openmc.api.menulib.template;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import fr.openmc.api.menulib.Menu;
import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfirmMenuTemplate extends Menu {

    private final List<Component> loreAcceptMsg;
    private final List<Component> loreDenyMsg;
    private final Runnable accept;
    private final Runnable deny;
    private boolean closed;
    private String texture = null;
    private InventorySize inventorySize = InventorySize.SMALLEST;
    private int posAcceptBtn = 5;
    private int posDenyBtn = 3;

    /**
     * Add Confirmation Menu, it must use it for all
     *
     * @param owner        Player for a Menu owner
     * @param methodAccept Run your action when Accept
     * @param methodDeny   Run your action when Accept
     * @param loreAccept   Put your lore for Accept
     * @param loreDeny     Run your lore for Deny
     */
    public ConfirmMenuTemplate(Player owner, Runnable methodAccept, Runnable methodDeny, List<Component> loreAccept, List<Component> loreDeny) {
        super(owner);
        this.accept = methodAccept != null ? methodAccept : () -> {};
        this.deny = methodDeny != null ? methodDeny : () -> {};
        this.loreAcceptMsg = loreAccept;
        this.loreDenyMsg = loreDeny;
    }

    /**
     * Add Confirmation Menu, it must use it for all
     *
     * @param owner        Player for a Menu owner
     * @param methodAccept Run your action when Accept
     * @param methodDeny   Run your action when Accept
     * @param loreAccept   Put your lore for Accept
     * @param loreDeny     Run your lore for Deny
     * @param texture      set textures
     * @param size         Set inventory size
     */
    public ConfirmMenuTemplate(Player owner,
                       Runnable methodAccept, Runnable methodDeny,
                       List<Component> loreAccept, List<Component> loreDeny,
                       String texture,
                       InventorySize size, int posAcceptBtn, int posDenyBtn) {
        super(owner);
        this.accept = methodAccept != null ? methodAccept : () -> {};
        this.deny = methodDeny != null ? methodDeny : () -> {};
        this.loreAcceptMsg = loreAccept;
        this.loreDenyMsg = loreDeny;
        this.texture = texture;
        this.inventorySize = size;
        this.posAcceptBtn = posAcceptBtn;
        this.posDenyBtn = posDenyBtn;
    }

    @Override
    public @NotNull Component getName() {
        return TranslationManager.translation("api.menulib.menu.confirm.title");
    }

    @Override
    public String getTexture() {
        return texture == null ? FontImageWrapper.replaceFontImages("§r§f:offset_-8::confirm_menu:") : texture;
    }

    @Override
    public @NotNull InventorySize getInventorySize() {
        return inventorySize;
    }

    @Override
    public void onInventoryClick(InventoryClickEvent click) {
        // empty
    }

    @Override
    public void onClose(InventoryCloseEvent event) {
        if (closed) return;
        closed = true;
        deny.run();
    }

    @Override
    public @NotNull Map<Integer, ItemMenuBuilder> getContent() {
        Map<Integer, ItemMenuBuilder> inventory = new HashMap<>();
        Player player = getOwner();

        List<Component> loreAccept = new ArrayList<>(loreAcceptMsg);

        loreAccept.add(TranslationManager.translation("api.menulib.menu.confirm.accept.lore"));

        List<Component> loreDeny = new ArrayList<>(loreDenyMsg);

        loreDeny.add(TranslationManager.translation("api.menulib.menu.confirm.deny.lore"));

        inventory.put(posDenyBtn, new ItemMenuBuilder(this, OMCRegistry.CUSTOM_ITEMS.REFUSE_BTN, itemMeta -> {
            itemMeta.displayName(TranslationManager.translation("api.menulib.menu.confirm.deny.title"));
            itemMeta.lore(loreDeny);
        }).setOnClick(_ -> {
            if (closed) return;
            closed = true;
            try {
                deny.run();
            } catch (Exception e) {
                MessagesManager.sendMessage(player, TranslationManager.translation("api.menulib.an_error_occurred"), Prefix.OPENMC, MessageType.ERROR, false);
                player.closeInventory();
                throw new RuntimeException(e);
            }
        }));

        inventory.put(posAcceptBtn, new ItemMenuBuilder(this, OMCRegistry.CUSTOM_ITEMS.ACCEPT_BTN, itemMeta -> {
            itemMeta.displayName(TranslationManager.translation("api.menulib.menu.confirm.accept.title"));
            itemMeta.lore(loreAccept);
        }).setOnClick(_ -> {
            if (closed) return;
            closed = true;
            try {
                accept.run();
            } catch (Exception e) {
                MessagesManager.sendMessage(player, TranslationManager.translation("api.menulib.an_error_occurred"), Prefix.OPENMC, MessageType.ERROR, false);
                player.closeInventory();
                throw new RuntimeException(e);
            }
        }));

        return inventory;
    }

    @Override
    public List<Integer> getTakableSlot() {
        return List.of();
    }
}
