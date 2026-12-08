package fr.openmc.core.registry.hooks;

import com.j256.ormlite.support.ConnectionSource;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.NotLoadInUnitTest;
import fr.openmc.core.lifecycle.interfaces.db.HasDatabase;
import org.bukkit.plugin.PluginManager;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Base pour les hooks vers des plugins externes.
 * Detecte l'etat d'activation et cache le resultat par type de hook.
 */
public abstract class Hooks {
    private static final Map<Class<? extends Hooks>, Boolean> ENABLED = new ConcurrentHashMap<>();

    public boolean arePluginEnabled() {
        if (this instanceof HttpsHook) return true;

        PluginManager pluginManager = OMCPlugin.getInstance().getServer().getPluginManager();
        for (String pluginName : getPluginsName()) {
            if (pluginManager.getPlugin(pluginName) == null
                    || !pluginManager.isPluginEnabled(pluginName)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Verifie la presence du plugin cible, puis initialise le hook si actif.
     */
    public final void startInit() {
        if (this instanceof HttpsHook httpsHook) {
            String hookName = httpsHook.getName();
            try {
                httpsHook.init();
                OMCLogger.successFormatted("Hook " + hookName + " activé.");
            } catch (Exception e) {
                OMCLogger.errorFormatted("Hook " + hookName + " non activé.");
                OMCLogger.error(e.getMessage(), e);
            }
            return;
        }

        String hookName = this.getClass().getSimpleName();

        if (!arePluginEnabled()) {
            OMCLogger.warn("Hook {} ignoré : plugin(s) {} absent(s).", hookName, getPluginsName());
            return;
        }

        try {
            this.init();
            ENABLED.put(getClass(), true);
            OMCLogger.successFormatted("Hook " + hookName + " activé.");
        } catch (Throwable e) {
            OMCLogger.errorFormatted("Hook " + hookName + " non activé.");
            OMCLogger.error(e.getMessage(), e);
        }
    }

    /**
     * Verifie la presence du plugin cible, puis save le hook si actif.
     */
    public final void startSave() {
        if (this instanceof HttpsHook httpsHook) {
            String hookName = httpsHook.getName();
            try {
                httpsHook.save();
                OMCLogger.successFormatted("Hook " + hookName + " desactivé avec succes.");
            } catch (Exception e) {
                OMCLogger.errorFormatted("Hook " + hookName + " a rencontré une erreur lors du save.");
                OMCLogger.error(e.getMessage(), e);
            }
            return;
        }

        String hookName = this.getClass().getSimpleName();

        if (ENABLED.get(getClass()) == null || !ENABLED.get(getClass())) return;

        ENABLED.remove(getClass());
        save();
        OMCLogger.successFormatted("Hook " + hookName + " désactivé avec succès.");
    }

    /**
     * Delegue l'initialisation base de donnees si le hook la supporte.
     *
     * @param connectionSource Source de connexion ORMLite
     * @throws SQLException Si l'initialisation DB échoue
     */
    public final void startDB(ConnectionSource connectionSource) throws SQLException {
        if (this instanceof NotLoadInUnitTest && OMCPlugin.isUnitTestVersion()) return;
        if (this instanceof HasDatabase dbHook) {
            dbHook.initDB(connectionSource);
        }
    }

    /**
     * Retourne l'etat d'activation en cache pour un hook.
     *
     * @return True si le hook est actif, false dans l'autre cas
     */
    public final boolean isEnable() {
        if (this instanceof HttpsHook) return true;
        return ENABLED.getOrDefault(this.getClass(), false);
    }

    /**
     * Nom du plugin externe a verifier.
     *
     * @return Nom du plugin cible
     */
    protected abstract Set<String> getPluginsName();

    /**
     * Initialise les méthodes du hook lorsqu'il est actif.
     */
    protected void init() throws IOException {
        // a @Override dans les classes si besoin
    }

    /**
     * Sauvegarde les méthodes du hook lorsqu'il est actif.
     */
    protected void save() {
        // a @Override dans les classes si besoin
    }

    public static boolean isEnabled(Class<? extends Hooks> classHook) {
        return ENABLED.getOrDefault(classHook, false);
    }
}
