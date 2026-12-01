package fr.openmc.core.features.events.contents.halloween.mecanism.dimension;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.listeners.CandyListener;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners.TerrorHouseDimensionListener;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners.protections.*;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseEventManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchnpc.WitchNPCS;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.Feature;
import org.bukkit.Bukkit;
import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.entity.SpawnCategory;

import java.util.Set;

public class TerrorHouseDimensionManager extends Feature implements HasListeners {

    public static final String DIMENSION_NAME = "world_omc_halloween_witch_house";
    public World HALLOWEEN_WORLD;

    private TerrorHouseEventManager terrorHouseEventManager;

    @Override
    public void onEnable() {
        HALLOWEEN_WORLD = Bukkit.getWorld(DIMENSION_NAME);
        terrorHouseEventManager = OMCRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_EVENT;

        setupDimension();
    }

    private void setupDimension() {
        if (!HALLOWEEN_WORLD.getName().equals(DIMENSION_NAME)) return;

        // ** SPAWNING RULES **
        HALLOWEEN_WORLD.setSpawnLimit(SpawnCategory.MONSTER, 55);
        HALLOWEEN_WORLD.setSpawnLimit(SpawnCategory.AMBIENT, 10);
        HALLOWEEN_WORLD.setSpawnLimit(SpawnCategory.ANIMAL, 0);

        HALLOWEEN_WORLD.setTicksPerSpawns(SpawnCategory.MONSTER, 30);
        HALLOWEEN_WORLD.setTicksPerSpawns(SpawnCategory.AMBIENT, 15);
        HALLOWEEN_WORLD.setTicksPerSpawns(SpawnCategory.ANIMAL, 30);

        // ** SET GAMERULE FOR THE WORLD **
        HALLOWEEN_WORLD.setGameRule(GameRules.ADVANCE_TIME, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.SHOW_ADVANCEMENT_MESSAGES, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.ADVANCE_WEATHER, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.RAIDS, true);
        HALLOWEEN_WORLD.setGameRule(GameRules.SPAWN_PATROLS, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.SPAWN_WANDERING_TRADERS, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.NATURAL_HEALTH_REGENERATION, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.LOCATOR_BAR, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.ALLOW_ENTERING_NETHER_USING_PORTALS, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.SPAWN_MONSTERS, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.SPAWN_MOBS, false);
        HALLOWEEN_WORLD.setGameRule(GameRules.RANDOM_TICK_SPEED, 0);
        HALLOWEEN_WORLD.setGameRule(GameRules.PVP, false);

        // ** SET WORLD BORDER AND TIME **
        HALLOWEEN_WORLD.getWorldBorder().setSize(500);
        HALLOWEEN_WORLD.setTime(14000);
        HALLOWEEN_WORLD.setThundering(true);
        HALLOWEEN_WORLD.setStorm(true);

        terrorHouseEventManager.placeTerrorHouse();

        OMCLogger.infoFormatted("Dimension de la Maison de la Sorcière setup (gamerules, worldborder, time)");
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                TerrorHouseDimensionListener::new,
                CandyListener::new,
                WitchNPCS::new,
                EntityProtection::new,
                FireProtection::new,
                FishProtection::new,
                HangingProtection::new,
                InteractProtection::new,
                LeashProtection::new,
                MountProtection::new,
                TeleportProtection::new,
                TramplingProtection::new,
                VehicleProtection::new,
                CommandProtection::new

        );
    }
}
