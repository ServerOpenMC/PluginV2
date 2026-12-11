package fr.openmc.core.features.dream.listeners.dream;

import  fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.dimopener.DimensionOpenerManager;
import fr.openmc.core.features.dream.DreamDimensionManager;
import fr.openmc.core.features.dream.DreamManager;
import fr.openmc.core.features.dream.DreamUtils;
import fr.openmc.core.features.dream.events.DreamEnterEvent;
import fr.openmc.core.features.dream.mecanism.sfx.clone.PlayerCloneNpc;
import fr.openmc.core.features.dream.models.db.DreamPlayer;
import fr.openmc.core.features.dream.registry.DreamRegistry;
import fr.openmc.core.utils.bukkit.ParticleUtils;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.io.IOException;

public class PlayerChangeWorldListener implements Listener {

    private final DreamManager dreamManager;
    private final PlayerCloneNpc playerCloneNpc;
    private final DimensionOpenerManager dimensionOpenerManager;

    public PlayerChangeWorldListener(DreamManager manager) {
        this.dreamManager = manager;
        this.playerCloneNpc = DreamRegistry.DREAM_FEATURES.PLAYER_CLONE_NPC;
        this.dimensionOpenerManager = OMCRegistry.FEATURES.DIMENSION_OPENER.get();
    }

    @EventHandler
    public void onDreamEntrered(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        if (!DreamUtils.isDreamWorld(event.getTo())) return;
        if (DreamUtils.isDreamWorld(event.getFrom())) return;

        if (!dimensionOpenerManager.checkAccess(player, DreamDimensionManager.DIMENSION_NAME, event)) return;

        try {
            dreamManager.addDreamPlayer(player, event.getFrom());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        DreamPlayer dreamPlayer = dreamManager.getDreamPlayer(player);
        if (dreamPlayer == null) return;

        player.setFoodLevel(20);
        player.setSaturation(10.0f);
        AttributeInstance inst = player.getAttribute(Attribute.MAX_HEALTH);
        if (inst == null) return;
        player.setHealth(inst.getBaseValue());

        OMCPlugin.getInstance().getServer().getPluginManager().callEvent(new DreamEnterEvent(player));

        // * SFX
        sendSFX(player);
        if (playerCloneNpc.getCloneNpc(player) == null)
            playerCloneNpc.createCloneNpc(player, player.getLocation(), Pose.SITTING);
        Bukkit.getScheduler().runTaskLater(OMCPlugin.getInstance(), () ->
                sendSFX(player), 20);
    }

    @EventHandler
    public void onDreamLeave(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        if (!DreamUtils.isDreamWorld(event.getFrom())) return;
        if (DreamUtils.isDreamWorld(event.getTo())) return;

        dreamManager.removeDreamPlayer(player, event.getFrom());

        // * SFX
        sendSFX(player);
        playerCloneNpc.deleteCloneNpc(player);
        Bukkit.getScheduler().runTaskLater(OMCPlugin.getInstance(), () ->
            sendSFX(player), 20);
    }

    private void sendSFX(Player player) {
        // * SFX
        ParticleUtils.sendParticlePacket(Particle.FLASH, player.getLocation().add(0, 1, 0), 15);
        ParticleUtils.spawnDispersingParticles(player.getLocation(), Particle.REVERSE_PORTAL, 20, 15, 1, null);
    }
}
