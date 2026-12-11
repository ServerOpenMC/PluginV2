package fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.loottable.VampireLootTable;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.loottable.bloodymob.AncientMobLootTable;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.loottable.bloodymob.CorruptedMobLootTable;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.loottable.bloodymob.CursedMobLootTable;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.loottable.bloodymob.EnragedMobLootTable;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;

public class BloodyNightLootTableRegistry extends SubRegistry<String, CustomLootTable> {
    public final CustomLootTable VAMPIRE = register(new VampireLootTable());
    public final CustomLootTable CORRUPTED_MOB = register(new CorruptedMobLootTable());
    public final CustomLootTable CURSED_MOB = register(new CursedMobLootTable());
    public final CustomLootTable ENRAGED_MOB = register(new EnragedMobLootTable());
    public final CustomLootTable ANCIENT_MOB = register(new AncientMobLootTable());

    @Override
    public Registry<String, ? super CustomLootTable> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOT_TABLES;
    }
}
