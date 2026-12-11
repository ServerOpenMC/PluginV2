package fr.openmc.core.features.dream.models.db;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.city.sub.mayor.perks.PerkUtils;
import fr.openmc.core.features.city.sub.mayor.perks.Perks;
import fr.openmc.core.features.dream.DreamManager;
import fr.openmc.core.features.dream.events.DreamEndEvent;
import fr.openmc.core.features.dream.mecanism.cold.ColdTask;
import fr.openmc.core.features.dream.registry.DreamRegistry;
import fr.openmc.core.features.milestones.dialogs.MilestoneDialog;
import fr.openmc.core.utils.bukkit.serializer.BukkitSerializer;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitTask;

@Getter
public class DreamPlayer {
    private final DreamManager dreamManager;

    private final Player player;
    @Setter
    private ItemStack[] oldInventory;
    @Setter
    private Location oldLocation;
    @Setter
    private PlayerInventory dreamInventory;

    @Setter
    private int cold;
    private BukkitTask coldTask;

    private long dreamTime;
    private BukkitTask timeTask;

    public DreamPlayer(Player player, ItemStack[] oldInv, Location oldLocation, PlayerInventory dreamInv) {
        this.dreamManager = OMCRegistry.FEATURES.DREAM.get();
        this.player = player;
        this.oldInventory = oldInv;
        this.oldLocation = oldLocation;
        this.dreamInventory = dreamInv;

        DBDreamPlayer cacheData = dreamManager.getCacheDreamPlayer(player);

        this.dreamTime = cacheData == null ? DreamManager.BASE_DREAM_TIME : cacheData.getMaxDreamTime();

        City city = City.ofPlayer(player.getUniqueId());
        if (city != null && PerkUtils.hasPerk(city.getMayor(), Perks.GREAT_DREAM.getId())) {
            this.dreamTime = (long) (this.dreamTime * 1.6);
            MessagesManager.sendMessage(player,
                    TranslationManager.translation("feature.dream.message.great_dream_bonus"), Prefix.MAYOR, MessageType.INFO, false
            );
        }

        scheduleTimeTask();
    }

    public void addTime(Long additionalTime) {
        this.dreamTime += additionalTime;
    }

    public void removeTime(Long removedTime) {
        if (dreamTime - removedTime <= 0L) {
            this.dreamTime = 0L;
            return;
        }

        this.dreamTime -= removedTime;
    }

    public long getMaxDreamTime() {
        DBDreamPlayer cacheData = dreamManager.getCacheDreamPlayer(player);

        if (cacheData == null) return DreamManager.BASE_DREAM_TIME;

        return cacheData.getMaxDreamTime();
    }

    public void cancelTimeTask() {
        if (timeTask != null) timeTask.cancel();
    }

    public void scheduleTimeTask() {
        this.timeTask = Bukkit.getScheduler().runTaskTimer(OMCPlugin.getInstance(), () -> {
			if (!player.getGameMode().equals(GameMode.SURVIVAL)) return;
			if (MilestoneDialog.isInMilestoneDialog(player)) return;

            this.dreamTime -= 1;

            if (dreamTime <= 0) {
				Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () ->
						Bukkit.getServer().getPluginManager().callEvent(new DreamEndEvent(this.player))
				);
				this.cancelTimeTask();
			}
        }, 0L, 20L);
    }

    public void cancelColdTask() {
        if (coldTask != null) {
            coldTask.cancel();
            cold = 0;
            DreamRegistry.DREAM_FEATURES.COLD.applyColdEffects(player, cold);
            coldTask = null;
        }
    }

    public void scheduleColdTask() {
        this.coldTask = new ColdTask(this).runTaskTimer(OMCPlugin.getInstance(), 0L, 20L);
    }

    public DBDreamPlayer save() {
        return new DBDreamPlayer(this.player.getUniqueId(), this.getMaxDreamTime(), BukkitSerializer.playerInventoryToBase64(this.dreamInventory));
    }

    public DBPlayerSave savePlayer() {
        return new DBPlayerSave(this.player.getUniqueId(), BukkitSerializer.playerInventoryToBase64(oldInventory), oldLocation);
    }

    public void teleportToOldLocation() {
        if (oldLocation != null) {
            player.teleportAsync(oldLocation);
        }
    }
}
