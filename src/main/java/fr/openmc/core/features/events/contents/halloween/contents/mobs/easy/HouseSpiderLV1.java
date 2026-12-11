package fr.openmc.core.features.events.contents.halloween.contents.mobs.easy;

import fr.openmc.core.features.events.contents.halloween.models.TerrorHouseMob;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.registry.loottable.loots.XpLoot;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Location;
import org.bukkit.entity.Spider;

import java.util.List;

public class HouseSpiderLV1 extends TerrorHouseMob<Spider> {
    public HouseSpiderLV1(String id) {
        super(id,
                TranslationManager.translation("feature.events.halloween.festival.mob.spider.name.0"),
                Spider.class,
                16,
                3.0,
                List.of(
                        new XpLoot(25, 50, 0.5),
                        new ItemLoot(HalloweenRegistry.ITEMS.CANDY_BROWN, 0.6, 1, 2)
                )
        );
    }

    @Override
    public Spider spawn(Location spawnLocation) {
        return getPreBuildMob(spawnLocation);
    }
}
