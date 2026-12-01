package fr.openmc.core.bootstrap.integration.restart;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import lombok.Getter;
import org.bukkit.Bukkit;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RestartManager {
    private static final List<RestartData> reasons = new ArrayList<>();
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
        if (reasons.stream().noneMatch(data -> data.reason().equals(reason)))
            reasons.add(new RestartData(reason));
    }

    public static void require(String reason, Runnable action) {
        if (reasons.stream().noneMatch(data -> data.reason().equals(reason)))
            reasons.add(new RestartData(reason, action));
    }

    public static boolean isRequired() {
        return !reasons.isEmpty();
    }

    public static void restartIfRequired() {
        if (restarting || reasons.isEmpty()) return;
        restarting = true;

        OMCLogger.warnFormatted("Attention! Restart du serveur nécessaire :");
        int numberOfActions = 0;
        for (RestartData reason : reasons) {
            OMCLogger.warnFormatted(" - {}", reason.reason());

            if (reason.action() != null) {
                reason.action().run();
                numberOfActions++;
            }
        }
        reasons.clear();

        saveFile();

        OMCLogger.infoFormatted("Restart dans {} minute(s)", numberOfActions);

        Bukkit.getScheduler().runTaskLater(OMCPlugin.getInstance(), () -> {
            if (OMCPlugin.isDevVersion()) {
                try {
                    new File("restart.flag").createNewFile();
                } catch (IOException e) {
                    OMCLogger.error("Impossible de créer restart.flag", e);
                }
                Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), Bukkit::shutdown);
            } else {
                OMCLogger.warnFormatted("Veuillez rédémarrez le serveur");
                Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), Bukkit::shutdown);
            }
        }, 20L * 60L * numberOfActions);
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
