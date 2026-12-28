package fr.openmc.core.features.tickets;

import dev.lone.itemsadder.api.Events.FurnitureBreakEvent;
import dev.lone.itemsadder.api.Events.FurnitureInteractEvent;
import dev.lone.itemsadder.api.Events.FurniturePlacedEvent;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.bootstrap.features.types.NotLoadInUnitTest;
import fr.openmc.core.events.LootboxRewardEvent;
import fr.openmc.core.features.displays.holograms.Hologram;
import fr.openmc.core.features.displays.holograms.HologramLoader;
import fr.openmc.core.features.tickets.menus.MachineBallsMenu;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class TicketListener implements Listener, NotLoadInUnitTest {

    private final Map<Location, String> machineHolograms = new ConcurrentHashMap<>();

    private int hologramCounter = 0;

    @EventHandler
    public void onGetRewardLootBox(LootboxRewardEvent event) {
        if (!event.getBox().getNamespace().equals("omc:machine_ball")) return;

        String pelushKey = "omc_plush:peluche_seinyy";

        if (!(event.getLoot() instanceof ItemLoot itemLoot)) return;

        boolean hasLootPelucheSeinyy = false;
        if (OMCRegistry.CUSTOM_ITEMS.get(itemLoot.getItemLootWithAmount()).isPresent()) {
            hasLootPelucheSeinyy = OMCRegistry.CUSTOM_ITEMS.getOrThrow(itemLoot.getItemLootWithAmount())
                    .getId().equals(pelushKey);
        }

        Player player = event.getPlayer();
        PlayerStats ps = TicketManager.getPlayerStats(player.getUniqueId());
        if (ps == null) return;
        int alreadyWon = ps.getMaxItemsGiven().getOrDefault(pelushKey, 0);

        if (hasLootPelucheSeinyy && alreadyWon >= 1) {
            MessagesManager.sendMessage(player,
                    TranslationManager.translation("feature.tickets.loot.limit_reached")
                            .append(OMCRegistry.CUSTOM_ITEMS.getOrThrow(pelushKey).getBest().displayName().color(NamedTextColor.RED)),
                    Prefix.OPENMC, MessageType.ERROR, true);
            event.setCancelled(true);
            TicketManager.setTicketGiven(player.getUniqueId(), ps.getTicketRemaining()+1, ps.isTicketGiven());
            return;
        } else if (hasLootPelucheSeinyy && alreadyWon == 0) {
            ps.getMaxItemsGiven().put(pelushKey, alreadyWon + 1);
        }

        TicketManager.setTicketGiven(player.getUniqueId(), ps.getTicketRemaining(), ps.isTicketGiven());
    }

    @EventHandler
    public void onMachineBallsInteraction(FurnitureInteractEvent furniture) {
        if (Objects.equals(furniture.getNamespacedID(), "omc_blocks:ball_machine")) {
            furniture.getPlayer().playSound(Sound.sound(Key.key("minecraft", "block.barrel.open"), Sound.Source.BLOCK, 1f, 1f));
            new MachineBallsMenu(furniture.getPlayer()).open();
        }
    }

    @EventHandler
    public void onMachinePlaced(FurniturePlacedEvent event) {
        if (Objects.equals(event.getNamespacedID(), "omc_blocks:ball_machine")) {
            Bukkit.getScheduler().runTaskLater(fr.openmc.core.OMCPlugin.getInstance(), () -> {
                Location machineLocation = event.getBukkitEntity().getLocation();
                createMachineHologram(machineLocation);
            }, 1L);
        }
    }

    @EventHandler
    public void onMachineBreak(FurnitureBreakEvent event) {
        if (Objects.equals(event.getNamespacedID(), "omc_blocks:ball_machine")) {
            Location machineLocation = event.getBukkitEntity().getLocation();
            removeMachineHologram(machineLocation);
        }
    }

    private void createMachineHologram(Location machineLocation) {
        if (machineHolograms.containsKey(machineLocation)) return;

        String hologramName = "ball_machine_" + (++hologramCounter);

        Location hologramLocation = machineLocation.clone().add(0, 2.3, 0);

        Hologram hologram = new Hologram(hologramName);
        hologram.setLocation(hologramLocation.getX(), hologramLocation.getY(), hologramLocation.getZ());
        hologram.setScale(0.7f);
        hologram.setLines(
                TranslationManager.translation("feature.tickets.machine.hologram_line1"),
                TranslationManager.translation("feature.tickets.machine.hologram_line2"),
                TranslationManager.translation("feature.tickets.machine.hologram_line3")
        );

        HologramLoader.registerHolograms(hologram);

        machineHolograms.put(machineLocation, hologramName);
    }

    private void removeMachineHologram(Location machineLocation) {
        String hologramName = machineHolograms.remove(machineLocation);
        var hologramInfo = hologramName != null ? HologramLoader.displays.get(hologramName) : null;
        if (hologramInfo == null) return;

        hologramInfo.display().remove();
        HologramLoader.displays.remove(hologramName);

        if (hologramInfo.file().exists()) {
            hologramInfo.file().delete();
        }
    }
}
