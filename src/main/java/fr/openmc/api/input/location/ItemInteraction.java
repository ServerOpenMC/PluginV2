package fr.openmc.api.input.location;

import fr.openmc.api.chronometer.Chronometer;
import fr.openmc.api.chronometer.ChronometerInfo;
import fr.openmc.api.chronometer.ChronometerType;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.utils.bukkit.ItemUtils;
import fr.openmc.core.utils.bukkit.MaterialUtils;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;


public class ItemInteraction implements Listener {

    private static final Map<UUID, HashMap<String, Predicate<Location>>> playerCallbacks = new HashMap<>();
    private static final Map<UUID, HashMap<String, Runnable>> playerCallbacksFail = new HashMap<>();
    private static final Map<UUID, HashMap<String, InteractionInfo>> playerChronometerData = new HashMap<>();
    private static final Map<UUID, HashMap<String, ItemStack>> playerOldItemHand = new HashMap<>();

    private static final NamespacedKey NAMESPACE_KEY = new NamespacedKey(OMCPlugin.getInstance(), "interaction_item");

    /*
     * Méthode qui permet de donner un objet à une personne et de quand elle clique avec l'Item, la méthode renverra la positon ou il a cliqué
     */
    public static void runLocationInteraction(OMCPlayer player,
                                              ItemStack item,
                                              String chronometerGroup,
                                              int chronometerTime,
                                              String startMessage,
                                              Component endMessage,
                                              Predicate<Location> result,
                                              Runnable onFail) {
        if (!ItemUtils.hasAvailableSlot(player)) {
            player.message().sendError(
                    TranslationManager.translation("api.iteminteraction.not_egnough_space"), Prefix.OPENMC, false);
            return;
        }

        if (player.chronometer().containsChronometer(chronometerGroup)) {
            player.message().sendError(
                    TranslationManager.translation("api.iteminteraction.have_already_item"), Prefix.OPENMC, false);
            return;
        }

        ItemStack itemInteraction = getItemInteraction(item, chronometerGroup);

        player.closeInventory();
        player.chronometer().startChronometer(chronometerGroup, chronometerTime, ChronometerType.ACTION_BAR, startMessage, ChronometerType.ACTION_BAR, endMessage);

        ItemStack oldItemHand = player.getInventory().getItemInMainHand();
        player.getInventory().setItemInMainHand(itemInteraction);

        playerOldItemHand
                .computeIfAbsent(player.getUniqueId(), k -> new HashMap<>())
                .put(chronometerGroup, oldItemHand);

        playerCallbacks
                .computeIfAbsent(player.getUniqueId(), k -> new HashMap<>())
                .put(chronometerGroup, result);

        playerCallbacksFail
                .computeIfAbsent(player.getUniqueId(), k -> new HashMap<>())
                .put(chronometerGroup, onFail);

        playerChronometerData
                .computeIfAbsent(player.getUniqueId(), k -> new HashMap<>())
                .put(chronometerGroup, new InteractionInfo(itemInteraction, new ChronometerInfo(chronometerGroup, chronometerTime)));
    }

    public static boolean hasInteraction(Player player) {
        return playerChronometerData.containsKey(player.getUniqueId()) && !playerChronometerData.get(player.getUniqueId()).isEmpty();
    }

    /*
     * Méthode qui permet d'arreter une interaction
     */
    public static void stopInteraction(Player player, String chronometerGroup) {
        HashMap<String, Function<Location, Boolean>> playerCallbacksMap = playerCallbacks.get(player.getUniqueId());
        HashMap<String, InteractionInfo> playerChronometerMap = playerChronometerData.get(player.getUniqueId());

        if (playerCallbacksMap != null && playerChronometerMap != null) {
            Function<Location, Boolean> callback = playerCallbacksMap.get(chronometerGroup);
            ItemStack item = playerChronometerMap.get(chronometerGroup).item();
            ChronometerInfo chronoInfo = playerChronometerMap.get(chronometerGroup).chronometerInfo();
            ItemStack oldItem = playerOldItemHand.getOrDefault(player.getUniqueId(), new HashMap<>()).remove(chronometerGroup);

            if (chronoInfo != null) {
                Chronometer.stopChronometer(player, chronoInfo.chronometerGroup(), null, null);
            }

            int slotOfItem = ItemUtils.getSlotOfItem(player, item);

            player.getInventory().remove(item);
            if (slotOfItem != -1) player.getInventory().setItem(slotOfItem, oldItem);

            if (ItemUtils.isSimilar(player.getInventory().getItemInOffHand(), item)) {
                player.getInventory().setItemInOffHand(null);
            }

            if (ItemUtils.isSimilar(player.getItemOnCursor(), item)) {
                player.setItemOnCursor(null);
            }

            playerCallbacksMap.remove(chronometerGroup);
            playerChronometerMap.remove(chronometerGroup);

            callback.apply(null);
        }
    }

    /*
     * Méthode qui permet d'arreter toutes les intéractions d'un joueur
     */
    public static void stopAllInteractions(Player player) {
        if (player == null) return;

        HashMap<String, Function<Location, Boolean>> playerCallbacksMap = playerCallbacks.get(player.getUniqueId());
        HashMap<String, InteractionInfo> playerChronometerMap = playerChronometerData.get(player.getUniqueId());

        if (playerCallbacksMap != null) {
            for (String interactionId : playerCallbacksMap.keySet()) {
                stopInteraction(player, interactionId);
            }
        }
        if (playerChronometerMap != null) {
            for (String interactionId : playerChronometerMap.keySet()) {
                stopInteraction(player, interactionId);
            }
        }
    }

    /*
     * Detecter l'interaction de location
     */
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        OMCPlayer player = OMCPlayer.of(event.getPlayer());
        ItemStack item = event.getItem();
        if (isItemInteraction(item)) {
            event.setCancelled(true);

            String interactionId = item.getItemMeta().getPersistentDataContainer().get(NAMESPACE_KEY, PersistentDataType.STRING);
            if (interactionId == null) return;

            Block targetBlock;

            if (event.getClickedBlock() != null) {
                BlockFace face = event.getBlockFace();
                targetBlock = event.getClickedBlock().getRelative(face);
            } else {
                targetBlock = player.getTargetBlockExact(5);
            }

            if (targetBlock != null) {
                HashMap<String, Predicate<Location>> playerCallbacksMap = playerCallbacks.get(player.getUniqueId());
                HashMap<String, InteractionInfo> playerChronometerMap = playerChronometerData.get(player.getUniqueId());

                if (playerCallbacksMap != null && playerChronometerMap != null) {
                    Predicate<Location> callback = playerCallbacksMap.get(interactionId);
                    InteractionInfo interactionInfo = playerChronometerMap.get(interactionId);

                    if (callback != null && interactionInfo != null) {
                        boolean success = callback.test(targetBlock.getLocation().add(0.5, 0, 0.5));

                        if (success) {
                            playerCallbacksMap.remove(interactionId);
                            playerChronometerMap.remove(interactionId);

                            ChronometerInfo chronoInfo = interactionInfo.chronometerInfo();
                            if (chronoInfo != null) {
                                player.chronometer().stopChronometer(chronoInfo.chronometerGroup(), null, null);
                            }

                            ItemStack oldItem = playerOldItemHand.getOrDefault(player.getUniqueId(), new HashMap<>()).remove(interactionId);

                            int slotOfItem = ItemUtils.getSlotOfItem(player, item);

                            player.getInventory().remove(item);
                            if (slotOfItem != -1) player.getInventory().setItem(slotOfItem, oldItem);
                        }
                    }
                }
            }
        }
    }

    /*
     * Stopper les intéractions quand le joueur quitte
     */
    @EventHandler
    void onPlayerQuit(PlayerQuitEvent e) {
        OMCPlayer player = OMCPlayer.of(e.getPlayer());

        stopAllInteractions(player);
    }

    /*
     * Stopper les intéractions quand le joueur meurt
     */
    @EventHandler
    void onPlayerDeath(PlayerDeathEvent event) {
        OMCPlayer player = OMCPlayer.of(event.getPlayer());

        stopAllInteractions(player);
    }

    /*
     * Méthode qui permet de verifier si l'item est celui avec qui on interagit
     */
    private static boolean isItemInteraction(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        if (item.hasItemMeta()) {
            PersistentDataContainer data = item.getItemMeta().getPersistentDataContainer();
            return data.has(NAMESPACE_KEY, PersistentDataType.STRING);
        }
        return false;
    }

    @EventHandler
    public void onBundling(InventoryClickEvent event) {
        OMCPlayer player = OMCPlayer.of((Player) event.getWhoClicked());

        ItemStack clickedItem = event.getCurrentItem();
        ItemStack cursorItem = event.getCursor();

        if (clickedItem != null && MaterialUtils.isBundle(clickedItem)) {
            if (isItemInteraction(cursorItem)) {
                event.setCancelled(true);
                player.message().sendError(
                        TranslationManager.translation("api.iteminteraction.cant_move_item"), Prefix.OPENMC, false);
            }
        } else if (MaterialUtils.isBundle(cursorItem)
                && isItemInteraction(clickedItem)) {
            event.setCancelled(true);
            player.message().sendError(
                    TranslationManager.translation("api.iteminteraction.cant_move_item"), Prefix.OPENMC, false);
        }
    }

    /*
     * Empecher de déplacer l'Item d'intéraction
     */
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        OMCPlayer player = OMCPlayer.of((Player) event.getWhoClicked());

        ItemStack protectedItem = null;
        if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) {
            protectedItem = event.getCurrentItem();
        } else if (event.getCursor() != null && event.getCursor().getType() != Material.AIR) {
            protectedItem = event.getCursor();
        }
        if (protectedItem == null) return;

        if (!isItemInteraction(protectedItem)) return;

        if (event.getClickedInventory() != null) {
            InventoryType invType = event.getClickedInventory().getType();
            if (invType != InventoryType.PLAYER &&
                    invType != InventoryType.CREATIVE &&
                    invType != InventoryType.CRAFTING) {
                player.message().sendError(
                        TranslationManager.translation("api.iteminteraction.cant_move_item"), Prefix.OPENMC, false);
                event.setCancelled(true);
                return;
            }
        }

        if (event.getSlotType() == InventoryType.SlotType.CRAFTING) {
            player.message().sendError(
                    TranslationManager.translation("api.iteminteraction.cant_move_item"), Prefix.OPENMC, false);
            event.setCancelled(true);
            return;
        }

        if (event.getClick() == ClickType.DROP || event.getClick() == ClickType.CONTROL_DROP) {
            player.message().sendError(
                    TranslationManager.translation("api.iteminteraction.cant_throw_item"), Prefix.OPENMC, false);
            event.setCancelled(true);
            return;
        }

        if (event.isShiftClick()) {
            player.message().sendError(
                    TranslationManager.translation("api.iteminteraction.cant_move_item_by_shiftclick"), Prefix.OPENMC, false);
            event.setCancelled(true);
        }
    }

    /*
     * Empecher de jeter l'Item d'interaction
     */
    @EventHandler
    void onItemDrop(PlayerDropItemEvent event) {
        ItemStack item = event.getItemDrop().getItemStack();
        OMCPlayer player = OMCPlayer.of(event.getPlayer());

        if (isItemInteraction(item)) {
            event.setCancelled(true);
            player.message().sendError(
                    TranslationManager.translation("api.iteminteraction.cant_throw_item"), Prefix.OPENMC, false);
        }
    }

    /*
     * Empecher de prendre un item quand il a un item d'interaction
     */
    @EventHandler
    void onItemPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (hasInteraction(player)) {
            event.setCancelled(true);
            MessagesManager.sendMessage(player,
                    TranslationManager.translation("api.iteminteraction.cant_pickup_item"), Prefix.OPENMC, MessageType.ERROR, false);
        }
    }

    /*
     * Empecher de mettre l'Item dans une ItemFrame
     */
    @EventHandler
    public void onItemFrameInteract(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof ItemFrame)) return;

        OMCPlayer player = OMCPlayer.of(event.getPlayer());
        ItemStack item = player.getInventory().getItemInMainHand();

        if (!isItemInteraction(item)) return;

        event.setCancelled(true);
        player.message().sendError(
                TranslationManager.translation("api.iteminteraction.cant_move_item"), Prefix.OPENMC, false);
    }

    /*
     * Méthode qui permet de donner l'Item spécial pour les intéractions
     */
    private static ItemStack getItemInteraction(ItemStack item, String id) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(item.effectiveName());
            meta.lore(item.lore());
            PersistentDataContainer data = meta.getPersistentDataContainer();
            data.set(NAMESPACE_KEY, PersistentDataType.STRING, id);

            item.setItemMeta(meta);
        }

        return item;
    }

    /*
     * Stopper l'interaction dès que le Chronometre est fini
     */
    @EventHandler
    void onTimeEnd(Chronometer.ChronometerEndEvent e) {
        OMCPlayer player = OMCPlayer.of((Player) e.getEntity());
        String chronometerGroup = e.getGroup();

        HashMap<String, Runnable> playerCallbacksMap = playerCallbacksFail.get(player.getUniqueId());

        if (playerCallbacksMap != null) {
            Runnable onFail = playerCallbacksMap.get(chronometerGroup);

            if (onFail == null) return;

            onFail.run();
        }

        stopInteraction(player, chronometerGroup);
    }
}
