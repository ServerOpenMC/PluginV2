package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.loottable.fishing;

import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.MiraculousFishingRegistry;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.SeaCreatureLoot;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.loots.CustomLoot;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SeaCreatureLootTable extends CustomLootTable {
    @Override
    public @NonNull Component getName() {
        return TranslationManager.translation("feature.dailyevents.miraculousfishing.loot_table.sea_creature");
    }

    @Override
    public String getNamespace() {
        return "omc_daily_events:sea_creature";
    }

    @Override
    public Set<CustomLoot> getLoots() {
        return new LinkedHashSet<>(List.of(
                new SeaCreatureLoot(MiraculousFishingRegistry.MOBS.SEA_GUARD, 0.6),
                new SeaCreatureLoot(MiraculousFishingRegistry.MOBS.CHICKEN_JOCKEY, 0.5),
                new SeaCreatureLoot(MiraculousFishingRegistry.MOBS.POISSON_STEVE, MiraculousFishingRegistry.ITEMS.POISSON_STEVE_HEAD, 0.3),
                new SeaCreatureLoot(MiraculousFishingRegistry.MOBS.ANGRY_WITCH, 0.2),
                new SeaCreatureLoot(MiraculousFishingRegistry.MOBS.ANCIENT_VILLAGER, 0.1),
                new SeaCreatureLoot(MiraculousFishingRegistry.MOBS.LEVIATHAN, MiraculousFishingRegistry.ITEMS.LEVIATHAN_HEAD, 0.1, false),
                new SeaCreatureLoot(MiraculousFishingRegistry.MOBS.GIANT_ELDER_GUARDIAN, 0.05, false),
                new SeaCreatureLoot(MiraculousFishingRegistry.MOBS.KRAKEN, MiraculousFishingRegistry.ITEMS.KRAKEN_HEAD, 0.03, false)
        ));
    }
}