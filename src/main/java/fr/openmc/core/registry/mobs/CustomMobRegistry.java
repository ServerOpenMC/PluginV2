package fr.openmc.core.registry.mobs;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.bootstrap.features.types.HasListeners;
import fr.openmc.core.bootstrap.listeners.ListenerFactory;
import fr.openmc.core.bootstrap.registries.KeyedRegistry;
import fr.openmc.core.bootstrap.registries.Registry;
import fr.openmc.core.features.events.contents.christmas.contents.mobs.GiftMob;
import fr.openmc.core.features.events.contents.christmas.mecanism.gift.models.GiftType;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bat.ExplosiveVampireBat;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bat.LevitationVampireBat;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bat.PoisonVampireBat;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bloodytypes.AncientMonster;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bloodytypes.CorruptedMonster;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bloodytypes.CursedMonster;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.bloodytypes.EnragedMonster;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.vampire.VampireBoss;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.vampire.VampireSlave;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.mobs.*;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.mobs.kraken.Kraken;
import fr.openmc.core.features.events.contents.halloween.contents.mobs.easy.HouseSkeletonLV1;
import fr.openmc.core.features.events.contents.halloween.contents.mobs.easy.HouseSpiderLV1;
import fr.openmc.core.features.events.contents.halloween.contents.mobs.easy.HouseZombieLV1;
import fr.openmc.core.features.events.contents.halloween.contents.mobs.hard.HouseBruteLV3;
import fr.openmc.core.features.events.contents.halloween.contents.mobs.hard.HouseWitchLV3;
import fr.openmc.core.features.events.contents.halloween.contents.mobs.hard.HouseZombieLV3;
import fr.openmc.core.features.events.contents.halloween.contents.mobs.normal.*;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.KeyedRegistry;
import fr.openmc.core.lifecycle.registries.Registry;
import fr.openmc.core.registry.mobs.listeners.CustomMobBossbarListener;
import fr.openmc.core.registry.mobs.listeners.CustomMobDeathListener;
import fr.openmc.core.registry.mobs.listeners.CustomMobLoadListener;
import fr.openmc.core.registry.mobs.task.MobBossbarUpdater;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CustomMobRegistry extends Registry<String, CustomMobEntry>
        implements KeyedRegistry<String, CustomMobEntry>, HasListeners {

    public static final NamespacedKey CUSTOM_MOB_KEY =
            new NamespacedKey("openmc", "custom_mob");

    // ** REGISTER MOBS **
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

    // TERROR HOUSE MOB //

    public final CustomMobEntry HOUSE_ZOMBIE_LV1 = register(new CustomMobEntry(
            "omc_witch_house:house_zombie_lv1",
            HouseZombieLV1::new
    ));

    public final CustomMobEntry HOUSE_SKELETON_LV1 = register(new CustomMobEntry(
            "omc_witch_house:house_skeleton_lv1",
            HouseSkeletonLV1::new
    ));

    public final CustomMobEntry HOUSE_SPIDER_LV1 = register(new CustomMobEntry(
            "omc_witch_house:house_spider_lv1",
            HouseSpiderLV1::new
    ));


    public final CustomMobEntry HOUSE_ZOMBIE_LV2 = register(new CustomMobEntry(
            "omc_witch_house:house_zombie_lv2",
            HouseZombieLV2::new
    ));

    public final CustomMobEntry HOUSE_SKELETON_LV2 = register(new CustomMobEntry(
            "omc_witch_house:house_skeleton_lv2",
            HouseSkeletonLV2::new
    ));

    public final CustomMobEntry HOUSE_MOSSY_SKELETON_LV2 = register(new CustomMobEntry(
            "omc_witch_house:house_mossy_skeleton_lv2",
            HouseMossySkeletonLV2::new
    ));

    public final CustomMobEntry HOUSE_SPIDER_LV2 = register(new CustomMobEntry(
            "omc_witch_house:house_spider_lv2",
            HouseSpiderLV2::new
    ));

    public final CustomMobEntry HOUSE_BLAZE_LV2 = register(new CustomMobEntry(
            "omc_witch_house:house_blaze_lv2",
            HouseBlazeLV2::new
    ));

    public final CustomMobEntry HOUSE_WITHER_SKELETON_LV2 = register(new CustomMobEntry(
            "omc_witch_house:house_wither_skeleton_lv2",
            HouseWitherSkeletonLV2::new
    ));

    public final CustomMobEntry HOUSE_ZOMBIE_LV3 = register(new CustomMobEntry(
            "omc_witch_house:house_zombie_lv3",
            HouseZombieLV3::new
    ));

    public final CustomMobEntry HOUSE_WITCH_LV3 = register(new CustomMobEntry(
            "omc_witch_house:house_witch_lv3",
            HouseWitchLV3::new
    ));

    public final CustomMobEntry HOUSE_BRUTE_LV3 = register(new CustomMobEntry(
            "omc_witch_house:house_brute_lv3",
            HouseBruteLV3::new
    ));

    public final CustomMobEntry GIFT_COMMON = register(new CustomMobEntry(
            "omc_christmas:gift_common",
            (id) -> new GiftMob(id, GiftType.COMMON)
    ));

    public final CustomMobEntry GIFT_RARE = register(new CustomMobEntry(
            "omc_christmas:gift_rare",
            (id) -> new GiftMob(id, GiftType.RARE)
    ));

    public final CustomMobEntry GIFT_LEGENDARY = register(new CustomMobEntry(
            "omc_christmas:gift_legendary",
            (id) -> new GiftMob(id, GiftType.LEGENDARY)
    ));

    public final CustomMobEntry GIFT_ONIRISME = register(new CustomMobEntry(
            "omc_christmas:gift_onirisme",
            (id) -> new GiftMob(id, GiftType.ONIRISME)
    ));

    public static final Set<UUID> HAS_BOSSBAR = new HashSet<>();

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                CustomMobDeathListener::new,
                CustomMobBossbarListener::new,
                CustomMobLoadListener::new
        );
    }

    @Override
    public void postInit() {
        new MobBossbarUpdater().runTaskTimer(
                OMCPlugin.getInstance(),
                0L,
                20L
        );
    }

    @Override
    public String key(CustomMobEntry registryObject) {
        return registryObject.id();
    }

    @Override
    public CustomMobEntry register(CustomMobEntry mob) {
        CustomMob<?> customMob = mob.getMob();
        if (customMob instanceof Listener listener) {
            OMCPlugin.getInstance().getServer().getPluginManager().registerEvents(listener, OMCPlugin.getInstance());
        }
        return register(mob.id(), mob);
    }

    public CustomMob<? extends LivingEntity> getMob(Entity entity) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        if (!pdc.has(CUSTOM_MOB_KEY, PersistentDataType.STRING)) return null;

        String mobId = pdc.get(CUSTOM_MOB_KEY, PersistentDataType.STRING);
        return get(mobId).map(CustomMobEntry::getMob).orElse(null);
    }

    public static boolean isCustomMob(Entity entity) {
        return entity.getPersistentDataContainer().has(CUSTOM_MOB_KEY);
    }
}
