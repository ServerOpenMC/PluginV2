package fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bat.ExplosiveVampireBat;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bat.LevitationVampireBat;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bat.PoisonVampireBat;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bloodytypes.AncientMonster;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bloodytypes.CorruptedMonster;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bloodytypes.CursedMonster;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bloodytypes.EnragedMonster;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.vampire.VampireBoss;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.vampire.VampireSlave;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.mobs.CustomMobEntry;

public class BloodyNightMobsRegistry extends SubRegistry<String, CustomMobEntry> {
    public final CustomMobEntry ANCIENT_MONSTER = register(new CustomMobEntry(
            "omc_daily_events:ancient_monster",
            AncientMonster::new
    ));

    public final CustomMobEntry CURSED_MONSTER = register(new CustomMobEntry(
            "omc_daily_events:cursed_monster",
            CursedMonster::new
    ));

    public final CustomMobEntry ENRAGED_MONSTER = register(new CustomMobEntry(
            "omc_daily_events:enraged_monster",
            EnragedMonster::new
    ));

    public final CustomMobEntry CORRUPTED_MONSTER = register(new CustomMobEntry(
            "omc_daily_events:corrupted_monster",
            CorruptedMonster::new
    ));

    public final CustomMobEntry EXPLOSIVE_VAMPIRE_BAT = register(new CustomMobEntry(
            "omc_daily_events:explosive_vampire_bat",
            ExplosiveVampireBat::new
    ));

    public final CustomMobEntry POISON_VAMPIRE_BAT = register(new CustomMobEntry(
            "omc_daily_events:poison_vampire_bat",
            PoisonVampireBat::new
    ));

    public final CustomMobEntry LEVITATION_VAMPIRE_BAT = register(new CustomMobEntry(
            "omc_daily_events:levitation_vampire_bat",
            LevitationVampireBat::new
    ));

    public final CustomMobEntry VAMPIRE_BOSS = register(new CustomMobEntry(
            "omc_daily_events:vampire_boss",
            VampireBoss::new
    ));

    public final CustomMobEntry VAMPIRE_SLAVE = register(new CustomMobEntry(
            "omc_daily_events:vampire_slave",
            VampireSlave::new
    ));

    @Override
    public Registry<String, ? super CustomMobEntry> getParentRegistry() {
        return OMCRegistry.CUSTOM_MOBS;
    }
}