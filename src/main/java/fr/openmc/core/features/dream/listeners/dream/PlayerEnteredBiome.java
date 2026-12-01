package fr.openmc.core.features.dream.listeners.dream;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.dream.DreamManager;
import fr.openmc.core.features.dream.DreamUtils;
import fr.openmc.core.features.dream.contents.DreamBiome;
import fr.openmc.core.features.dream.events.PlayerEnterBiomeEvent;
import fr.openmc.core.features.dream.models.db.DBDreamPlayer;
import fr.openmc.core.utils.bukkit.ParticleUtils;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerEnteredBiome implements Listener {

    private final DreamManager dreamManager;

    public PlayerEnteredBiome(DreamManager manager) {
        this.dreamManager = manager;
    }

    private static final List<Biome> BIOME_ORDER = List.of(
            DreamBiome.SCULK_PLAINS.getBiome(),
            DreamBiome.SOUL_FOREST.getBiome(),
            DreamBiome.CLOUD_LAND.getBiome(),
            DreamBiome.MUD_BEACH.getBiome(),
            DreamBiome.GLACITE_GROTTO.getBiome()
    );

    private static final List<Component> ORB_UNLOCKER = List.of(
            Component.empty(),
            TranslationManager.translation("feature.dream.item.domination_orb.name"),
            TranslationManager.translation("feature.dream.item.ame_orb.name"),
            TranslationManager.translation("feature.dream.item.cloud_orb.name"),
            TranslationManager.translation("feature.dream.item.mud_orb.name")
    );

    private final Map<UUID, BukkitTask> activeTasks = new HashMap<>();

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (!DreamUtils.isInDream(player)) return;

        Biome biome = player.getLocation().getBlock().getBiome();
        int index = BIOME_ORDER.indexOf(biome);
        if (index == -1) return;
        
        Bukkit.getServer().getPluginManager().callEvent(new PlayerEnterBiomeEvent(player, biome));
        
        DBDreamPlayer cacheData = dreamManager.getCacheDreamPlayer(player);
        int unlocked = cacheData == null ? 0 : cacheData.getProgressionOrb();

        if (index <= unlocked) {
            stopTask(player);
            return;
        }

        if (!activeTasks.containsKey(player.getUniqueId())) {
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(
                    OMCPlugin.getInstance(),
                    () -> {
                        if (!player.isOnline()) {
                            stopTask(player);
                            return;
                        }

                        Biome current = player.getLocation().getBlock().getBiome();
                        int index2 = BIOME_ORDER.indexOf(current);
                        if (index2 == -1 || index2 <= unlocked) {
                            stopTask(player);
                            return;
                        }

                        applyEffects(player);
                        applyPostEffects(player);
                        spawnParticles(player);
                    },
                    0L, 40L
            );

            activeTasks.put(player.getUniqueId(), task);
            MessagesManager.sendMessage(player, TranslationManager.translation(
                    "feature.dream.biome.message.not_unlocked",
                    ORB_UNLOCKER.get(index)
            ), Prefix.DREAM, MessageType.WARNING, false);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        stopTask(event.getPlayer());
    }

    private void stopTask(Player player) {
        BukkitTask task = activeTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            removePostEffects(player);
        }
    }

    private void applyEffects(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 60, 1, true, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 60, 3, true, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1, true, false));
    }

    private void applyPostEffects(Player player) {
        player.postEffects().add(Key.key("minecraft", "spider"));
    }

    private void removePostEffects(Player player) {
        player.postEffects().remove(Key.key("minecraft", "spider"));
    }

    private void spawnParticles(Player player) {
        ParticleUtils.sendParticlePacket(
                player,
                Particle.CLOUD,
                player.getLocation(),
                100, 1.0, 1.0, 1.0, 0.1, null
        );
    }
}
