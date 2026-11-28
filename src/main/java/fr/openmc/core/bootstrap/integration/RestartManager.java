package fr.openmc.core.bootstrap.integration;

import fr.openmc.core.OMCPlugin;
import lombok.Getter;
import org.bukkit.Bukkit;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RestartManager {
    private static final List<String> reasons = new ArrayList<>();
    private static File file;
    private static boolean restarting = false;

    @Getter
    private static boolean firstLaunch;


    public static void init(File dataFolder) {
        file = new File(dataFolder, "data/restart.yml");
        firstLaunch = !file.exists();

        if (firstLaunch) {
            require("Premier lancement");
        }
    }

    /**
     * Demande un restart. Peut être appelé depuis n'importe où pendant le démarrage.
     */
    public static void require(String reason) {
        if (!reasons.contains(reason))
            reasons.add(reason);
    }

    public static boolean isRequired() {
        return !reasons.isEmpty();
    }

    public static void restartIfRequired() {
        if (restarting || reasons.isEmpty()) return;
        restarting = true;

        OMCLogger.warnFormatted("Attention! Restart du serveur nécessaire :");
        for (String reason : reasons) {
            OMCLogger.warnFormatted(" - {}", reason);
        }
        reasons.clear();

        saveFile();

        if (Boolean.getBoolean("openmc.dev")) {
            try {
                new File("restart.flag").createNewFile();
            } catch (IOException e) {
                OMCLogger.error("Impossible de créer restart.flag", e);
            }
            Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), Bukkit::shutdown);
        } else {
            Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), Bukkit::restart);
        }
    }

    public static void reset() {
        if (file != null)
            file.delete();
    }

    private static void saveFile() {
        try {
            file.getParentFile().mkdirs();
            file.createNewFile();
        } catch (IOException e) {
            OMCLogger.error("Impossible de créer le fichier de restart", e);
        }
    }
}
