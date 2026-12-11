package fr.openmc.core.registry.features.types.dimension;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.registry.features.Feature;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

public abstract class DimensionFeature extends Feature {
    public abstract String getDimensionName();
    public abstract Consumer<World> onSetupDimension();

    public World WORLD = null;

    private static final File seedFile = new File(OMCPlugin.getInstance().getDataFolder() + "/data/", "seed.yml");
    private FileConfiguration seedConfig;
    private boolean seedChanged = false;

    @Override
    public final void onEnable() {
        seedConfig = loadSeed();
        WORLD = Bukkit.getWorld(this.getDimensionName());

        setupDimension();
    }

    @Override
    public final void onDisable() {
        OMCLogger.info("{} sauvegarde la seed: {}", this.getDimensionName(), WORLD.getSeed());
        saveSeed(WORLD.getSeed());
    }

    private void setupDimension() {
        if (!WORLD.getName().equals(this.getDimensionName())) return;

        this.checkSeed();

        if (this.hasSeedChanged()) {
            onSetupDimension().accept(WORLD);

            OMCLogger.infoFormatted("La feature {} est setup (gamerules, worldborder, time)", this.getDimensionName());
        }
    }

    private FileConfiguration loadSeed() {
        if (!seedFile.exists()) {
            OMCLogger.info("La feature {} dit que seed.yml est manquant, il sera créé au saveSeed().", this.getDimensionName());
            return null;
        }

        return seedConfig = YamlConfiguration.loadConfiguration(seedFile);
    }

    private void saveSeed(long seed) {
        seedConfig.set(getDimensionName(), seed);
        try {
            seedConfig.save(seedFile);
        } catch (IOException e) {
            OMCLogger.error("Impossible de sauvegarder la seed de " + getDimensionName(), e);
        }
    }

    public void checkSeed() {
        long saved = seedConfig.getLong(getDimensionName(), -1);
        if (WORLD == null) return;

        long current = WORLD.getSeed();

        if (saved == -1) {
            saveSeed(current);
            seedChanged = true;
            return;
        }

        seedChanged = saved != current;

        if (seedChanged) {
            OMCLogger.info("La seed de {} a changé", this.getDimensionName());
            saveSeed(current);
        }
    }

    public boolean hasSeedChanged() {
        return seedChanged;
    }
}
