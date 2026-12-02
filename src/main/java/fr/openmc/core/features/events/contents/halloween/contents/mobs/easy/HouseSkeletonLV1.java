package fr.openmc.core.features.events.contents.halloween.contents.mobs.easy;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseManager;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.registry.loottable.loots.XpLoot;
import fr.openmc.core.registry.mobs.CustomMob;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Skeleton;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class HouseSkeletonLV1 extends CustomMob<Skeleton> {
    private static final TerrorHouseManager terrorHouseManager = OMCRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE;

    public HouseSkeletonLV1(String id) {
        super(id,
                TranslationManager.translation("feature.events.halloween.festival.mob.skeleton.name.0"),
                Skeleton.class,
                20,
                3.0,
                List.of(
                        new XpLoot(25, 40, 0.7),
                        new ItemLoot(OMCRegistry.CUSTOM_ITEMS.CANDY_BROWN, 0.6, 1, 2)
                )
        );
    }

    @Override
    public Skeleton spawn(Location spawnLocation) {
        Skeleton skeleton = getPreBuildMob(spawnLocation);

        skeleton.getEquipment().setHelmet(new ItemStack(Material.LEATHER_HELMET));
        skeleton.getEquipment().setItemInMainHand(new ItemStack(Material.BOW));

        return skeleton;
    }

    @Override
    public void onDeath(CustomMob<?> thisMob, EntityDeathEvent event) {
        if (terrorHouseManager.entityCount > 0)
            terrorHouseManager.entityCount -= 1;
    }
}
