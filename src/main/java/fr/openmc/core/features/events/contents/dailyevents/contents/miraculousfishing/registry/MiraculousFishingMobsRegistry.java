package fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.mobs.*;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.mobs.kraken.Kraken;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.mobs.CustomMobEntry;

public class MiraculousFishingMobsRegistry extends SubRegistry<String, CustomMobEntry> {

    public final CustomMobEntry SEA_GUARD = register(new CustomMobEntry(
            "omc_daily_events:sea_guard",
            SeaGuard::new
    ));

    public final CustomMobEntry CHICKEN_JOCKEY = register(new CustomMobEntry(
            "omc_daily_events:chicken_jockey",
            ChickenJockey::new
    ));

    public final CustomMobEntry ANCIENT_VILLAGER = register(new CustomMobEntry(
            "omc_daily_events:ancient_villager",
            AncientVillager::new
    ));

    public final CustomMobEntry POISSON_STEVE = register(new CustomMobEntry(
            "omc_daily_events:poisson_steve",
            PoissonSteve::new
    ));

    public final CustomMobEntry LEVIATHAN = register(new CustomMobEntry(
            "omc_daily_events:leviathan",
            Leviathan::new
    ));

    public final CustomMobEntry ANGRY_WITCH = register(new CustomMobEntry(
            "omc_daily_events:angry_witch",
            AngryWitch::new
    ));

    public final CustomMobEntry KRAKEN = register(new CustomMobEntry(
            "omc_daily_events:kraken",
            Kraken::new
    ));

    public final CustomMobEntry GIANT_ELDER_GUARDIAN = register(new CustomMobEntry(
            "omc_daily_events:giant_elder_guardian",
            GiantElderGuardian::new
    ));

    @Override
    public Registry<String, ? super CustomMobEntry> getParentRegistry() {
        return OMCRegistry.CUSTOM_MOBS;
    }
}