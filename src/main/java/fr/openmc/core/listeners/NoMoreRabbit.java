package fr.openmc.core.listeners;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.entity.Rabbit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NoMoreRabbit implements Listener {
    private final Map<UUID, UUID> firstFed = new HashMap<>();

    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        event.getEntities().forEach(entity -> {
            if (entity instanceof Rabbit rabbit)
                rabbit.setAI(false);
        });
    }

    @EventHandler
    public void onEntitySpawn(EntitySpawnEvent event) {
        if (event.getEntity() instanceof Rabbit rabbit)
            rabbit.setAI(false);
    }

    @EventHandler(ignoreCancelled = true)
    public void onRabbitClick(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Rabbit rabbit)) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItem(event.getHand());

        if (!isRabbitFood(item.getType())) return;
        if (!rabbit.isAdult() || !rabbit.canBreed() || rabbit.isLoveMode()) return;

        UUID playerId = player.getUniqueId();
        UUID firstId = firstFed.get(playerId);

        if (firstId != null
                && !firstId.equals(rabbit.getUniqueId())
                && Bukkit.getEntity(firstId) instanceof Rabbit first
                && first.isValid()
                && first.isLoveMode()
                && first.getWorld().equals(rabbit.getWorld())
                && first.getLocation().distanceSquared(rabbit.getLocation()) <= 64) {

            event.setCancelled(true);
            if (player.getGameMode() != GameMode.CREATIVE)
                item.setAmount(item.getAmount() - 1);

            first.setLoveModeTicks(0);
            first.setAge(6000);
            rabbit.setAge(6000);
            firstFed.remove(playerId);

            grantCriterion(player, "husbandry/breed_an_animal", "bred");
            grantCriterion(player, "husbandry/bred_all_animals", "minecraft:rabbit");
            return;
        }

        firstFed.put(playerId, rabbit.getUniqueId());
    }

    private boolean isRabbitFood(Material material) {
        return material == Material.CARROT
                || material == Material.GOLDEN_CARROT
                || material == Material.DANDELION;
    }

    private void grantCriterion(Player player, String key, String criterion) {
        Advancement advancement = Bukkit.getAdvancement(NamespacedKey.minecraft(key));
        if (advancement == null) return;

        player.getAdvancementProgress(advancement).awardCriteria(criterion);
    }
}