package fr.openmc.core.features.events.contents.christmas.contents.loottable.chest;

import fr.openmc.core.features.events.contents.christmas.registry.ChristmasRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.loots.CustomLoot;
import fr.openmc.core.registry.loottable.loots.EmptyLoot;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemType;
import org.jspecify.annotations.NonNull;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class LargeChristmasChestLootTable extends CustomLootTable {
    @Override
    public @NonNull Component getName() {
        return TranslationManager.translation("feature.events.christmas.loot_table.large_chest");
    }

    @Override
    public String getNamespace() {
        return "omc_christmas:large_chest";
    }

    @Override
    public Set<CustomLoot> getLoots() {
        return new LinkedHashSet<>(List.of(
                new EmptyLoot(0.9),
                new ItemLoot(ChristmasRegistry.ITEMS.GINGERBREAD,0.4, 45, 64),
                new ItemLoot(ChristmasRegistry.ITEMS.RARE_GIFT,0.3, 2, 5),
                new ItemLoot(ChristmasRegistry.ITEMS.LEGENDARY_GIFT,0.2, 1),
                new ItemLoot(ChristmasRegistry.ITEMS.RARE_GIFT,0.03, 8),
                new ItemLoot(ItemType.OMINOUS_BOTTLE.createItemStack(e -> e
                        .setAmplifier(4)), 0.2, 1),

                new ItemLoot(ChristmasRegistry.ITEMS.GINGERBREAD_HELMET, 0.01, 1),
                new ItemLoot(ChristmasRegistry.ITEMS.GINGERBREAD_CHESTPLATE, 0.01, 1),
                new ItemLoot(ChristmasRegistry.ITEMS.GINGERBREAD_LEGGINGS, 0.01, 1),
                new ItemLoot(ChristmasRegistry.ITEMS.GINGERBREAD_BOOTS, 0.01, 1),

                new ItemLoot(ChristmasRegistry.ITEMS.LEGENDARY_GIFT,0.008, 5),
                new ItemLoot(ChristmasRegistry.ITEMS.ONIRISIME_GIFT, 0.003, 1)
        ));
    }
}
