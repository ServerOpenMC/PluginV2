package fr.openmc.core.features.quests.quests;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.quests.objects.Quest;
import fr.openmc.core.features.quests.objects.QuestTier;
import fr.openmc.core.features.quests.rewards.QuestItemReward;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.StructureGrowEvent;

public class SaveTheEarthQuest extends Quest implements Listener {

    public SaveTheEarthQuest() {
        super(
                TranslationManager.translation("feature.quests.save_the_earth.name"),
                TranslationManager.translationLore("feature.quests.save_the_earth.description"),
                Material.OAK_SAPLING
        );

        this.addTiers(
                new QuestTier(10, new QuestItemReward(Material.OAK_LOG, 32)),
                new QuestTier(40, new QuestItemReward(Material.OAK_LOG, 64)),
                new QuestTier(100, new QuestItemReward(Material.OAK_LOG, 128)),
                new QuestTier(1000, new QuestItemReward(Material.OAK_LOG, 256))
        );
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerBreak(StructureGrowEvent event) {
        Player player = event.getPlayer();
        if (player == null) return;
        if (event.getBlocks().isEmpty()) return;

        Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () -> {
            Material first = event.getLocation().getBlock().getType();

            if (Tag.LOGS.isTagged(first) || Tag.LEAVES.isTagged(first)) {
                this.incrementProgress(event.getPlayer().getUniqueId());
            }
        });
    }
}
