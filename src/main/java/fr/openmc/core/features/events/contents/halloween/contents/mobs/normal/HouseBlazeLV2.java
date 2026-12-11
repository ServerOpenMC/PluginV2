package fr.openmc.core.features.events.contents.halloween.contents.mobs.normal;

import fr.openmc.core.features.events.contents.halloween.models.TerrorHouseMob;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.registry.loottable.loots.XpLoot;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Location;
import org.bukkit.entity.Blaze;

import java.util.List;

public class HouseBlazeLV2 extends TerrorHouseMob<Blaze> {
    public HouseBlazeLV2(String id) {
        super(
                id,
                TranslationManager.translation(
                        "feature.events.halloween.festival.mob.blaze.name.1"
                ),
                Blaze.class,
                25,
                6.0,
                List.of(
                        new XpLoot(75, 110, 0.7),
                        new ItemLoot(
                                HalloweenRegistry.ITEMS.CANDY_BROWN,
                                0.6,
                                1,
                                4
                        ),
                        new ItemLoot(
                                HalloweenRegistry.ITEMS.CANDY_GREEN,
                                0.4,
                                1,
                                4
                        ),
                        new ItemLoot(
                                HalloweenRegistry.ITEMS.CANDY_BLUE,
                                0.2,
                                1
                        )
                )
        );
    }

    @Override
    public Blaze spawn(Location spawnLocation) {
        return getPreBuildMob(spawnLocation);
    }
}
