package fr.openmc.core.features.events.contents.christmas.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.christmas.contents.mobs.GiftMob;
import fr.openmc.core.features.events.contents.christmas.mecanism.gift.models.GiftType;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.mobs.CustomMobEntry;

public class ChristmasMobsRegistry extends SubRegistry<String, CustomMobEntry> {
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

    @Override
    public Registry<String, ? super CustomMobEntry> getParentRegistry() {
        return OMCRegistry.CUSTOM_MOBS;
    }
}