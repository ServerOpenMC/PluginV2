package fr.openmc.core.features.events.contents.halloween.mecanism.dimension;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.listeners.CandyListener;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners.TerrorHouseDimensionListener;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners.protections.*;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchnpc.WitchNPCS;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.types.dimension.DimensionFeature;
import fr.openmc.core.registry.structures.model.CustomStructureManager;
import net.minecraft.core.UUIDUtil;
import org.bukkit.GameRules;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.SpawnCategory;

import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public class TerrorHouseDimensionManager extends DimensionFeature implements HasListeners {

    public static final String DIMENSION_NAME = "world_omc_halloween_witch_house";
    private final CustomStructureManager customStructureManager = OMCRegistry.CUSTOM_STRUCTURES.feature();

    @Override
    public String getDimensionName() {
        return DIMENSION_NAME;
    }

    @Override
    public Consumer<World> onSetupDimension() {
        return world -> {
            world.setSpawnLimit(SpawnCategory.MONSTER, 55);
            world.setSpawnLimit(SpawnCategory.AMBIENT, 10);
            world.setSpawnLimit(SpawnCategory.ANIMAL, 0);

            world.setTicksPerSpawns(SpawnCategory.MONSTER, 30);
            world.setTicksPerSpawns(SpawnCategory.AMBIENT, 15);
            world.setTicksPerSpawns(SpawnCategory.ANIMAL, 30);

            // ** SET GAMERULE FOR THE WORLD **
            world.setGameRule(GameRules.ADVANCE_TIME, false);
            world.setGameRule(GameRules.SHOW_ADVANCEMENT_MESSAGES, false);
            world.setGameRule(GameRules.ADVANCE_WEATHER, false);
            world.setGameRule(GameRules.RAIDS, true);
            world.setGameRule(GameRules.SPAWN_PATROLS, false);
            world.setGameRule(GameRules.SPAWN_WANDERING_TRADERS, false);
            world.setGameRule(GameRules.NATURAL_HEALTH_REGENERATION, false);
            world.setGameRule(GameRules.LOCATOR_BAR, false);
            world.setGameRule(GameRules.ALLOW_ENTERING_NETHER_USING_PORTALS, false);
            world.setGameRule(GameRules.SPAWN_MONSTERS, false);
            world.setGameRule(GameRules.SPAWN_MOBS, false);
            world.setGameRule(GameRules.RANDOM_TICK_SPEED, 0);
            world.setGameRule(GameRules.PVP, false);

            // ** SET WORLD BORDER AND TIME **
            world.getWorldBorder().setSize(500);
            world.setTime(14000);
            world.setThundering(true);
            world.setStorm(true);

            this.placeTerrorHouse();
        };
    }

    private final UUID TERROR_HOUSE_UUID = UUIDUtil.createOfflinePlayerUUID("halloween_terror_house");

    public void placeTerrorHouse() {
        try {
            if (customStructureManager.existsPlacement(TERROR_HOUSE_UUID)) return;

            HalloweenRegistry.STRUCTURES.TERROR_HOUSE.place(
                    TERROR_HOUSE_UUID,
                    new Location(WORLD, 0, 0, 0)
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void removeTerrorHouse() {
        try {
            HalloweenRegistry.STRUCTURES.TERROR_HOUSE.remove(TERROR_HOUSE_UUID);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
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
