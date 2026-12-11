package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.mobs;

import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.MiraculousFishingRegistry;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.registry.loottable.loots.XpLoot;
import fr.openmc.core.registry.mobs.CustomMob;
import fr.openmc.core.utils.RandomUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Mannequin;

import java.util.List;
import java.util.UUID;

@SuppressWarnings("UnstableApiUsage")
public class PoissonSteve extends CustomMob<Mannequin> {
    public PoissonSteve(String id) {
        super(id,
                TranslationManager.translation("feature.dailyevents.miraculousfishing.mob.poisson_steve"),
                Mannequin.class,
                50,
                67,
                RandomUtils.randomBetween(0.1, 0.1),
                List.of(
                        new ItemLoot(Material.TROPICAL_FISH,
                                1, 10, 20),
                        new ItemLoot(MiraculousFishingRegistry.ITEMS.POISSON_STEVE_HEAD,
                                0.5, 1),
                        new XpLoot(20, 35, 1),
                        new ItemLoot(MiraculousFishingRegistry.ITEMS.POISSON_STEVE_DISC,
                                0.05, 1)
                )
        );
    }

    @Override
    public Mannequin spawn(Location spawnLocation) {
        Mannequin mannequin = this.getPreBuildMob(spawnLocation);

        mannequin.setDescription(Component.empty());

        mannequin.setProfile(ResolvableProfile.resolvableProfile()
                .uuid(UUID.fromString("d715d08e-c54c-45e6-b6d0-fe6caf2716a7"))
                .build());
        mannequin.getEquipment().setHelmet(MiraculousFishingRegistry.ITEMS.POISSON_STEVE_HEAD.getBest());

        return mannequin;
    }
}
