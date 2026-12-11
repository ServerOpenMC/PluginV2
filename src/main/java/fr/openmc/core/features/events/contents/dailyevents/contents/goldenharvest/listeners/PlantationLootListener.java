package fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.listeners;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.DailyEventsManager;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.GoldenHarvestEvent;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.GoldenHarvestManager;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.registry.GoldenHarvestRegistry;
import fr.openmc.core.features.events.contents.dailyevents.registry.DailyEventsRegistry;
import fr.openmc.core.registry.items.keys.KeyBlock;
import fr.openmc.core.registry.loottable.loots.CustomLoot;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.utils.bukkit.ParticleUtils;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.BlockType;
import org.bukkit.block.data.Ageable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.List;

public class PlantationLootListener implements Listener {
    private final DailyEventsManager dailyEventsManager = OMCRegistry.FEATURES.DAILY_EVENTS.get();
    private final GoldenHarvestManager goldenHarvestManager = DailyEventsRegistry.DAILY_EVENTS.GOLDEN_HARVEST.feature();

    @EventHandler(ignoreCancelled = true)
    public void onCropBreak(BlockBreakEvent event) {
        if (!dailyEventsManager.isActiveDailyEvent()
                || !(dailyEventsManager.getActiveDailyEvent() instanceof GoldenHarvestEvent)) return;

        BlockType blockType = event.getBlock().getType().asBlockType();
        KeyBlock keyBlock = KeyBlock.vanilla(blockType);
        ItemLoot itemLoot = goldenHarvestManager.getGoldenCropsOnBreakMapping().get(keyBlock);
        if (itemLoot == null) return;
        if (!(event.getBlock().getBlockData() instanceof Ageable ageable)) return;
        if (ageable.getAge() != ageable.getMaximumAge()) return;

        OMCPlayer player = OMCPlayer.of(event.getPlayer());
        List<CustomLoot> loots = GoldenHarvestRegistry.LOOT_TABLES.CROPS.rollLootsWithoutGuarantee(player).loots();

        if (loots.isEmpty()) return;

        player.message().send(TranslationManager.translation(
                "feature.dailyevents.golden_harvest.loot_table.crop_break.message"
        ), Prefix.GOLDEN_HARVEST, MessageType.INFO, false);

        for (CustomLoot loot : loots) {
            loot.sendLootMessage(player, 1);
        }

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 0.6f);
        ParticleUtils.spawnDispersingParticles(
                event.getBlock().getLocation().add(0.5, 0.5, 0.5),
                Particle.TOTEM_OF_UNDYING,
                25,
                40,
                0.3,
                null);
    }
}
