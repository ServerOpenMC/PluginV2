package fr.openmc.core.features.events.contents.halloween.contents.mobs.normal;

import fr.openmc.core.features.events.contents.halloween.models.TerrorHouseMob;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.registry.loottable.loots.XpLoot;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class HouseWitherSkeletonLV2 extends TerrorHouseMob<WitherSkeleton> {
    public HouseWitherSkeletonLV2(String id) {
        super(
                id,
                TranslationManager.translation(
                        "feature.events.halloween.festival.mob.wither_skeleton.name.1"
                ),
                WitherSkeleton.class,
                30,
                6.0,
                List.of(
                        new XpLoot(90, 130, 0.75),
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
                                2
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
    public WitherSkeleton spawn(Location spawnLocation) {
        WitherSkeleton skeleton = getPreBuildMob(spawnLocation);

        skeleton.getEquipment().setHelmet(
                new ItemStack(Material.CHAINMAIL_HELMET)
        );

        skeleton.getEquipment().setChestplate(
                new ItemStack(Material.IRON_CHESTPLATE)
        );

        skeleton.getEquipment().setItemInMainHand(
                new ItemStack(Material.STONE_SWORD)
        );

        return skeleton;
    }
}
