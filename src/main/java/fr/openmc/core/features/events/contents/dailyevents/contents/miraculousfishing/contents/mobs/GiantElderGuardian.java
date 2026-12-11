package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.mobs;

import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.MiraculousFishingRegistry;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.registry.loottable.loots.XpLoot;
import fr.openmc.core.registry.mobs.CustomMob;
import fr.openmc.core.registry.mobs.CustomMobAttribute;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ElderGuardian;
import org.bukkit.entity.Guardian;
import org.bukkit.event.Listener;

import java.util.List;

public class GiantElderGuardian extends CustomMob<ElderGuardian> implements Listener {
    public GiantElderGuardian(String id) {
        super(id,
                TranslationManager.translation("feature.dailyevents.miraculousfishing.mob.giant_elder_guardian"),
                ElderGuardian.class,
                100,
                4,
                List.of(
                        new ItemLoot(MiraculousFishingRegistry.ITEMS.ANCIENT_FISHER_CHESTPLATE, 0.3, 1),
                        new XpLoot(100, 120, 1)
                ),
                new CustomMobAttribute(Attribute.SCALE, 7)
        );
    }

    @Override
    public ElderGuardian spawn(Location spawnLocation) {
        ElderGuardian elderGuardian = this.getPreBuildMob(spawnLocation);

        for (int i = 0; i < 3; i++) {
            spawnLocation.getWorld().spawn(spawnLocation, Guardian.class);
        }

        return elderGuardian;
    }
}
