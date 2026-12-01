package fr.openmc.core.features.dream.mecanism.cloudcastle;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.dream.DreamUtils;
import fr.openmc.core.features.dream.contents.DreamItemRegistry;
import fr.openmc.core.features.dream.contents.DreamLootTableRegistry;
import fr.openmc.core.features.dream.mecanism.rng.DreamRngLootEvent;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Vault;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseLootEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class CloudVault implements Listener {
    private final CustomLootTable CLOUD_VAULT_LOOT_TABLE = OMCRegistry.DREAM_LOOT_TABLE.CLOUD_VAULT;

    public static void replaceBlockWithVault(Block block) {
        block.setType(Material.VAULT);

        if (block.getState() instanceof Vault vault) {
            vault.setKeyItem(OMCRegistry.DREAM_ITEM.CLOUD_KEY.getBest());
            vault.setDisplayedItem(OMCRegistry.DREAM_ITEM.CLOUD_KEY.getBest());
            vault.update();
        }
    }

    @EventHandler
    public void onLootGenerate(BlockDispenseLootEvent event) {
        OMCPlayer player = OMCPlayer.of(event.getPlayer());

        if (player == null) return;

        if (!DreamUtils.isInDreamWorld(player)) return;

        if (!(event.getBlock().getState() instanceof Vault)) return;
        if (CLOUD_VAULT_LOOT_TABLE == null) return;


        List<ItemLoot> itemLoots = CLOUD_VAULT_LOOT_TABLE.rollLootsWithAmount(player, 3).loots()
                .stream()
                .filter(ItemLoot.class::isInstance)
                .map(ItemLoot.class::cast).toList();

        List<ItemStack> itemStacks = itemLoots.stream()
                .map(ItemLoot::getItemLootWithAmount)
                .toList();

        event.setDispensedLoot(itemStacks);

        for (ItemStack item : itemStacks) {
            Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () ->
                    Bukkit.getServer().getPluginManager().callEvent(new DreamRngLootEvent(player, item, item.getAmount(), CLOUD_VAULT_LOOT_TABLE.getChanceOf(item)))
            );
        }
    }
}
