package fr.openmc.core.registry.loottable.loots;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.mailboxes.MailboxManager;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.loottable.LootReward;
import fr.openmc.core.utils.bukkit.ItemUtils;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

@Getter
public class ItemLoot implements CustomLoot, RepresentedItem {
    private static final MailboxManager mailboxManager = OMCRegistry.FEATURES.MAILBOX.get();

    @Setter
    private double chance;
    private final ItemStack item;
    private boolean predicateToLoot = true;
    private Function<OfflinePlayer, ItemStack> itemSupplier = null;
    private final int minAmount;
    private final int maxAmount;

    public ItemLoot(Function<OfflinePlayer, ItemStack> itemSupplier, ItemStack displayedItem, double chance, int minAmount, int maxAmount) {
        this.chance = chance;
        this.item = displayedItem;
        this.itemSupplier = itemSupplier;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
    }

    public ItemLoot(Function<OfflinePlayer, ItemStack> itemSupplier, Material displayedItem, double chance, int minAmount, int maxAmount) {
        this(itemSupplier, ItemStack.of(displayedItem), chance, minAmount, maxAmount);
    }

    public ItemLoot(Function<OfflinePlayer, ItemStack> itemSupplier, Material displayedItem, double chance, int amount) {
        this(itemSupplier, ItemStack.of(displayedItem), chance, amount, amount);
    }

    public ItemLoot(Function<OfflinePlayer, ItemStack> itemSupplier, Material displayedItem, int amount) {
        this(itemSupplier, ItemStack.of(displayedItem), 1, amount, amount);
    }

    public ItemLoot(Function<OfflinePlayer, ItemStack> itemSupplier, CustomItem displayedItem, int amount) {
        this(itemSupplier, displayedItem.getBest(), 1, amount, amount);
    }

    public ItemLoot(ItemStack item, double chance, int minAmount, int maxAmount) {
        this.chance = chance;
        this.item = item;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
    }

    public ItemLoot(ItemStack item, double chance, int amount) {
        this(item,
                chance,
                amount,
                amount);
    }

    public ItemLoot(ItemStack item, int amount) {
        this(item,
                1,
                amount,
                amount);
    }

    public ItemLoot(Material item, double chance, int minAmount, int maxAmount) {
        this(ItemStack.of(item),
                chance,
                minAmount,
                maxAmount);
    }

    public ItemLoot(Material item, int minAmount, int maxAmount) {
        this(ItemStack.of(item),
                1,
                minAmount,
                maxAmount);
    }

    public ItemLoot(Material material, double chance, int amount) {
        this(ItemStack.of(material),
                chance,
                amount);
    }

    public ItemLoot(CustomItem item, double chance, int amount) {
        this(item.getBest(),
                chance,
                amount);
    }

    public ItemLoot(CustomItem item, int amount) {
        this(item.getBest(),
                1,
                amount);
    }

    public ItemLoot(CustomItem item, boolean predicate, double chance, int amount) {
        this(item.getBest(),
                chance,
                amount);

        this.predicateToLoot = predicate;
    }

    public ItemLoot(CustomItem item, double chance, int minAmount, int maxAmount) {
        this(item.getBest(),
                chance,
                minAmount,
                maxAmount);
    }

    public ItemLoot(CustomItem item, int minAmount, int maxAmount) {
        this(item.getBest(),
                1,
                minAmount,
                maxAmount);
    }

    public ItemStack getItemLootWithAmount() {
        ItemStack itemLoot = item.clone();
        itemLoot.setAmount(this.getRandomAmount());
        return itemLoot;
    }

    public int getRandomAmount() {
        if (minAmount == maxAmount) return minAmount;
        return minAmount + (int) (Math.random() * (maxAmount - minAmount + 1));
    }

    @Override
    public Component getDisplayText() {
        return item.displayName();
    }

    /**
     * Renvoie un nom d'item simple, sans crochet et sans hover
     * @return un component contenant le nouveau nom du loot
     */
    public Component getSimpleText() {
        return item.effectiveName().asHoverEvent().value()
                .decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    @Override
    public LootReward run(OMCOfflinePlayer receiver) {
        if (!predicateToLoot) return null;

        return runBase(receiver, (items) -> {
            if (receiver.getPlayer() == null) {
                receiver.mailbox().sendItems(items.toArray(new ItemStack[0]));
            } else {
                Player player = receiver.getPlayer();

                for (ItemStack item : items) {
                    if (ItemUtils.hasEnoughSpace(player, item)) {
                        player.getInventory().addItem(item);
                    } else {
                        Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () ->
                                player.getWorld().dropItemNaturally(player.getLocation(), item)
                        );
                    }
                }
            }
        });
    }

    public LootReward run(Player receiver, Location location) {
        if (!predicateToLoot) return null;

        return runBase(receiver, (items) -> {
            for (ItemStack item : items) {
                Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () ->
                        receiver.getWorld().dropItemNaturally(location, item)
                );
            }
        });
    }

    private LootReward runBase(OfflinePlayer receiver, Consumer<List<ItemStack>> consumer) {
        ItemStack item;

        if (itemSupplier != null) {
            item = itemSupplier.apply(receiver);
        } else {
            item = this.item.clone();
        }

        item.setAmount(this.getRandomAmount());

        consumer.accept(ItemUtils.splitAmountIntoStack(item));

        return LootReward.loots(Collections.singleton(this));
    }

    @Override
    public ItemStack getRepresentativeItem() {
        ItemStack loot = getItemLootWithAmount();
        if (loot.getAmount() > 99)
            return item;

        return getItemLootWithAmount();
    }
}