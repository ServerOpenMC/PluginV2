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

public class MediumChristmasChestLootTable extends CustomLootTable {
    @Override
    public @NonNull Component getName() {
        return TranslationManager.translation("feature.events.christmas.loot_table.medium_chest");
    }

    @Override
    public String getNamespace() {
        return "omc_christmas:medium_chest";
    }

    @Override
    public Set<CustomLoot> getLoots() {
        return new LinkedHashSet<>(List.of(
                new EmptyLoot(0.9),
                new ItemLoot(ChristmasRegistry.ITEMS.COMMON_GIFT,0.5, 1, 3),
                new ItemLoot(ChristmasRegistry.ITEMS.GINGERBREAD, 0.3, 5, 10),
                new ItemLoot(ChristmasRegistry.ITEMS.RARE_GIFT,0.1, 1, 2),
                new ItemLoot(ItemType.OMINOUS_BOTTLE.createItemStack(e -> e
                        .setAmplifier(3)), 0.1, 1),
                new ItemLoot(ChristmasRegistry.ITEMS.LEGENDARY_GIFT,0.007, 1),
                new ItemLoot(ChristmasRegistry.ITEMS.GINGERBREAD,0.006, 40)
        ));
    }
}
