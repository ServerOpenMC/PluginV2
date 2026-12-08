package fr.openmc.core;

import com.j256.ormlite.logger.LoggerFactory;
import fr.openmc.api.menulib.MenuLib;
import fr.openmc.api.packetmenulib.PacketMenuLib;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.ContestParticlesUtils;
import fr.openmc.core.lifecycle.integration.DatabaseManager;
import fr.openmc.core.lifecycle.integration.ErrorReporter;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.integration.restart.RestartManager;
import fr.openmc.core.lifecycle.interfaces.db.DBTable;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.listeners.ItemsAddersListener;
import io.papermc.paper.datapack.Datapack;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;

/**
 * Plugin principal OpenMC.
 * Gère le cycle de vie, les features et les hooks globaux.
 */
public class OMCPlugin extends JavaPlugin {
    @Getter
    public static OMCPlugin instance;
    @Getter
    private OMCRegistry registry;
    @Getter
    public static FileConfiguration configs;

    public static final String VANISH_META_KEY = "omcstaff.vanished";

    @Override
    public void onLoad() {
        LoggerFactory.setLogBackendFactory(DatabaseManager.ShutUpOrmLite::new);
    }

    /**
     * Initialise la configuration, les hooks, les managers et les features.
     */
    @Override
    public void onEnable() {
        instance = this;

        /* CONFIG */
        saveDefaultConfig();
        configs = this.getConfig();
        OMCLogger.setRuntimeLogger(this.getSLF4JLogger());
        DatabaseManager.init();

        /* EXTERNALS */
        MenuLib.init(this);
        this.registry = new OMCRegistry();

        OMCLogger.logLoadMessage(this);
        if (!OMCPlugin.isUnitTestVersion()) {
            Datapack pack = this.getServer().getDatapackManager().getPack(getPluginMeta().getName() + "/omc");
            if (pack != null) {
                if (pack.isEnabled()) {
                    OMCLogger.successFormatted("Lancement du datapack réussi");
                } else {
                    OMCLogger.error("Lancement du datapack échoué");
                }
            }
        }
        new ErrorReporter();

        // * Commandes
        CommandsManager.init();

        // * REGISTRIES
        this.getRegistry().init();

        // * Listeners
        ListenersManager.init();

        if (!OMCPlugin.isUnitTestVersion() && OMCRegistry.HOOKS.PROTOCOL_LIB.isEnable())
            PacketMenuLib.init(this);

        // * Si ItemsAdder n'est pas présent, alors on charge les dernières features maintenant
        if (!OMCRegistry.HOOKS.ITEMS_ADDER.isEnable() || isUnitTestVersion()) {
            loadAfterItemsAdder();
        }
    }

    /**
     * Charge les registres et features qui doivent être lancé apres ItemsAdder
     */
    public void loadAfterItemsAdder() {
        ItemsAddersListener.setLoaded(true);

        //* LOAD ITEMS ADDER CONTENTS
        OMCRegistry.HOOKS.ITEMS_ADDER.loadContents();

        //* REGISTRIES
        this.getRegistry().postInit();

        //* LISTENERS
        ListenersManager.postInit();

        if (OMCRegistry.HOOKS.WORLD_GUARD.isEnable()) {
            ContestParticlesUtils.spawnParticlesInRegion("spawn", Bukkit.getWorld("world"), Particle.CHERRY_LEAVES, 50, 70, 130);
        }

        Bukkit.getScheduler().runTaskLater(this, RestartManager::restartIfRequired, 20L * 3);
    }

    /**
     * Sauvegarde l'état des features
     */
    @Override
    public void onDisable() {
        // ** SAVE **
        // * REGISTRIES
        this.getRegistry().stop();

        DBTable.clearCache();

        // * Close all inventories
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.closeInventory();
        }

        // * If the plugin crashes, shutdown the server
        if (!isUnitTestVersion() && !Bukkit.isStopping())
            Bukkit.shutdown();
    }

    /**
     * Enregistre une liste de listeners Bukkit sur l'instance du plugin.
     *
     * @param listeners Listeners à enregistrer
     */
    public static void registerEvents(ListenerFactory... listeners) {
        ListenersManager.registerEvents(listeners);
    }

    /**
     * Enregistre une liste de listeners Bukkit sur l'instance du plugin.
     *
     * @param listeners Listeners à enregistrer
     */
    public static void registerEvents(Collection<ListenerFactory> listeners) {
        registerEvents(listeners.toArray(new ListenerFactory[0]));
    }

    /**
     * Indique si le plugin tourne dans les tests unitaires.
     *
     * @return True si l'instance serveur correspond à MockBukkit
     */
    public static boolean isUnitTestVersion() {
        return OMCPlugin.instance.getServer().getVersion().contains("MockBukkit");
    }

    public static boolean isDevVersion() {
        return Boolean.getBoolean("openmc.dev");
    }
}
