package fr.openmc.core.features.events.contents.christmas.mecanism.dimension;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.events.contents.christmas.listeners.DimensionListener;
import fr.openmc.core.features.events.contents.christmas.mecanism.dimension.listeners.PlayerCommandListener;
import fr.openmc.core.features.events.contents.christmas.mecanism.dimension.listeners.ReplaceBlockListener;
import fr.openmc.core.features.events.contents.christmas.mecanism.dimension.task.ChristmasMusicTask;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.Feature;
import org.bukkit.Bukkit;
import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.SpawnCategory;

import java.io.File;
import java.io.IOException;
import java.util.Set;

public class ChristmasDimensionManager extends Feature implements HasListeners {

    public static final String DIMENSION_NAME = "world_omc_christmas_christmas";
    public World CHRISTMAS_WORLD;

    private File seedFile;
    private FileConfiguration seedConfig;
    private boolean seedChanged = false;

    private final ChristmasMusicTask CHRISTMAS_MUSIC_TASK = new ChristmasMusicTask(CHRISTMAS_WORLD);

    @Override
    public void onEnable() {
        seedFile = new File(OMCPlugin.getInstance().getDataFolder() + "/data/christmas", "seed.yml");
        loadSeed();
        CHRISTMAS_WORLD = Bukkit.getWorld(DIMENSION_NAME);

        setupDimension();
        CHRISTMAS_MUSIC_TASK.start();
    }

    @Override
    public void onDisable() {
        OMCLogger.info("[ChristmasDimensionManager] Saving seed: {}", CHRISTMAS_WORLD.getSeed());
        saveSeed(CHRISTMAS_WORLD.getSeed());
        CHRISTMAS_MUSIC_TASK.stop();
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                PlayerCommandListener::new,
                ReplaceBlockListener::new,
                DimensionListener::new
        );
    }

    private void setupDimension() {
        if (!CHRISTMAS_WORLD.getName().equals(DIMENSION_NAME)) return;

        this.checkSeed();

        if (this.hasSeedChanged()) {
            // ** SPAWNING RULES **
            CHRISTMAS_WORLD.setSpawnLimit(SpawnCategory.MONSTER, 10);
            CHRISTMAS_WORLD.setSpawnLimit(SpawnCategory.AMBIENT, 10);
            CHRISTMAS_WORLD.setSpawnLimit(SpawnCategory.ANIMAL, 6);

            CHRISTMAS_WORLD.setTicksPerSpawns(SpawnCategory.MONSTER, 30);
            CHRISTMAS_WORLD.setTicksPerSpawns(SpawnCategory.AMBIENT, 15);
            CHRISTMAS_WORLD.setTicksPerSpawns(SpawnCategory.ANIMAL, 30);

            // ** SET GAMERULE FOR THE WORLD **
            CHRISTMAS_WORLD.setGameRule(GameRules.RAIDS, true);
            CHRISTMAS_WORLD.setGameRule(GameRules.SPAWN_PATROLS, false);
            CHRISTMAS_WORLD.setGameRule(GameRules.SPAWN_WANDERING_TRADERS, false);
            CHRISTMAS_WORLD.setGameRule(GameRules.LOCATOR_BAR, false);
            CHRISTMAS_WORLD.setGameRule(GameRules.ALLOW_ENTERING_NETHER_USING_PORTALS, false);

            // ** SET WORLD BORDER AND TIME **
            CHRISTMAS_WORLD.getWorldBorder().setSize(20000);

            OMCLogger.infoFormatted("Dimension de noel setup (gamerules, worldborder, time)");
        }
    }

    private void loadSeed() {
        if (!seedFile.exists()) {
            OMCLogger.info("Fichier seed.yml manquant, il sera créé au saveSeed().");
        }
        seedConfig = YamlConfiguration.loadConfiguration(seedFile);
    }

    private void saveSeed(long seed) {
        seedConfig.set("world_seed", seed);
        try {
            seedConfig.save(seedFile);
        } catch (IOException e) {
            OMCLogger.error("Cannot save seed christmas_world", e);
        }
    }

    public void checkSeed() {
        long saved = seedConfig.getLong("world_seed", -1);
        if (CHRISTMAS_WORLD == null) return;

        long current = CHRISTMAS_WORLD.getSeed();

        if (saved == -1) {
            saveSeed(current);
            seedChanged = true;
            return;
        }

        seedChanged = saved != current;

        if (seedChanged) {
            OMCLogger.info("La seed de la dimension de noel a changé");
            saveSeed(current);
        }
    }

    public boolean hasSeedChanged() {
        return seedChanged;
    }
}