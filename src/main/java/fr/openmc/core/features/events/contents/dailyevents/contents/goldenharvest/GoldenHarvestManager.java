package fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest;

import dev.lone.itemsadder.api.CustomBlock;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.listeners.*;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.obesecrops.ObeseCropsRegistry;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.registry.GoldenHarvestRegistry;
import fr.openmc.core.hooks.itemsadder.behaviours.BehaviourUpBlock;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.HasRegistries;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.keys.KeyBlock;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import org.bukkit.block.Block;
import org.bukkit.block.BlockType;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;

public class GoldenHarvestManager extends Feature implements HasListeners, HasRegistries {
    public Map<KeyBlock, Map<Double, CustomItem>> obeseCropsMapping = null;
    public static final double OBESE_CROP_CHANCE = 0.05; // 10% d'avoir une crop obèse

    public Map<KeyBlock, ItemLoot> goldenCropsOnBreakMapping = null;
    public Map<KeyBlock, KeyBlock> goldenCropsOnGrowMapping = null;
    public static final double GOLDEN_CROP_ON_CROP_CHANCE = 0.04; // 4% d'avoir une golden crosps sur des crops
    public static final double GOLDEN_CROP_ON_OBESE_CHANCE = 0.5; // 50% d'avoir une golden crosps sur des crops

    @Override
    public void onEnable() {
        ObeseCropsRegistry.init();
    }

    @Override
    public void onDisable() {
        ObeseCropsRegistry.save();
    }

    @Override
    public SubRegistryLoader getRegistryLoader() {
        return new GoldenHarvestRegistry();
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                GoldenCropsListener::new,
                ObeseCropsListener::new,
                FixGoldenBlockListener::new,
                PlantationLootListener::new,
                PeeledObeseCropsListener::new
        );
    }

    /**
     * On génère un mapping pour savoir quels types de blocs peuvent se transformer en un autre block
     * qu'on genere seulement sur le moment afin d'éviter des erreurs
     * @return notre mapping
     */
    public Map<KeyBlock, Map<Double, CustomItem>> getObeseCropsMapping() {
        if (obeseCropsMapping == null) {
            obeseCropsMapping = new HashMap<>(
                    Map.of(
                            KeyBlock.vanilla(BlockType.POTATOES), new TreeMap<>(Map.of(
                                    0.05, GoldenHarvestRegistry.ITEMS.OBESE_POISONOUS_POTATO,
                                    1d, GoldenHarvestRegistry.ITEMS.OBESE_POTATO)),
                            KeyBlock.vanilla(BlockType.CARROTS), Map.of(1d, GoldenHarvestRegistry.ITEMS.OBESE_CARROT),
                            KeyBlock.vanilla(BlockType.BEETROOTS), Map.of(1d, GoldenHarvestRegistry.ITEMS.OBESE_BEETROOT),
                            KeyBlock.vanilla(BlockType.NETHER_WART), Map.of(1d, GoldenHarvestRegistry.ITEMS.OBESE_NETHER_WART)
                    )
                    // todo: add obese onion, obese cabbage and more with ItemsAdder CropsApi
            );
        }
        return obeseCropsMapping;
    }

    /**
     * On génère un mapping pour savoir quels types de blocs donnent quel type de plantation dorée
     * qu'on genere seulement sur le moment afin d'éviter des erreurs
     * @return notre mapping
     */
    public Map<KeyBlock, ItemLoot> getGoldenCropsOnBreakMapping() {
        if (goldenCropsOnBreakMapping == null) {
            goldenCropsOnBreakMapping = new HashMap<>(
                    Map.of(
                            KeyBlock.vanilla(BlockType.POTATOES),
                            new ItemLoot(GoldenHarvestRegistry.ITEMS.GOLDEN_POTATO, 1, 1),
                            KeyBlock.vanilla(BlockType.WHEAT),
                            new ItemLoot(GoldenHarvestRegistry.ITEMS.GOLDEN_WHEAT, 1, 1),
                            KeyBlock.vanilla(BlockType.CARROTS),
                            new ItemLoot(GoldenHarvestRegistry.ITEMS.REALLY_GOLDEN_CARROT, 1, 1),
                            KeyBlock.vanilla(BlockType.BEETROOTS),
                            new ItemLoot(GoldenHarvestRegistry.ITEMS.GOLDEN_BEETROOT, 1, 1),

                            KeyBlock.custom(GoldenHarvestRegistry.ITEMS.OBESE_POTATO),
                            new ItemLoot(GoldenHarvestRegistry.ITEMS.GOLDEN_POTATO, 1, 3, 6),
                            KeyBlock.custom(GoldenHarvestRegistry.ITEMS.OBESE_CARROT),
                            new ItemLoot(GoldenHarvestRegistry.ITEMS.REALLY_GOLDEN_CARROT, 3, 6),
                            KeyBlock.custom(GoldenHarvestRegistry.ITEMS.OBESE_BEETROOT),
                            new ItemLoot(GoldenHarvestRegistry.ITEMS.GOLDEN_BEETROOT, 1, 3, 6)
                    )
            );
        }
        return goldenCropsOnBreakMapping;
    }

    /**
     * On génère un mapping pour savoir quels types de blocs donnent
     * quel type de plantation dorée lorsqu'ils ont fini de pousser
     * qu'on genere seulement sur le moment afin d'éviter des erreurs
     * @return notre mapping
     */
    public Map<KeyBlock, KeyBlock> getGoldenCropsOnGrowMapping() {
        if (goldenCropsOnGrowMapping == null) {
            goldenCropsOnGrowMapping = new HashMap<>(
                    Map.of(
                            KeyBlock.vanilla(BlockType.MELON),
                            KeyBlock.custom(GoldenHarvestRegistry.ITEMS.GOLDEN_MELON),
                            KeyBlock.vanilla(BlockType.PUMPKIN),
                            KeyBlock.custom(GoldenHarvestRegistry.ITEMS.GOLDEN_PUMPKIN)
                    )
            );
        }
        return goldenCropsOnGrowMapping;
    }

    public void setObeseCrop(Block block) {
        BlockType type = block.getType().asBlockType();

        Map<Double, CustomItem> obeseCrops = getObeseCropsMapping().get(KeyBlock.vanilla(type));
        if (obeseCrops == null) return;

        double chance = ThreadLocalRandom.current().nextDouble();

        for (Map.Entry<Double, CustomItem> entry : obeseCrops.entrySet()) {
            if (chance <= entry.getKey()) {
                CustomBlock customBlock = entry.getValue().getCustomBlock();
                if (customBlock == null) return;
                customBlock.place(block.getLocation());
                ObeseCropsRegistry.mark(block.getLocation());
                BehaviourUpBlock.onPlace(block, customBlock.getNamespacedID());
                return;
            }
        }
    }
}
