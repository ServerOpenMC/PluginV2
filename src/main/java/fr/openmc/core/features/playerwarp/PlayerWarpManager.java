package fr.openmc.core.features.playerwarp;

import com.j256.ormlite.support.ConnectionSource;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.types.HasCommands;
import fr.openmc.core.bootstrap.features.types.HasDatabase;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.features.city.City;
import fr.openmc.core.features.city.CityManager;
import fr.openmc.core.features.city.CityType;
import fr.openmc.core.features.playerwarp.commands.PlayerWarpCommand;
import fr.openmc.core.utils.bukkit.PlayerUtils;
import fr.openmc.core.utils.cache.CachePlayerName;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Gère les warps joueurs : cache mémoire, persistance et accès aux warps.
 * La persistance est déléguée à {@link PlayerWarpSQLManager}.
 */
public class PlayerWarpManager extends Feature implements HasDatabase, HasCommands {

    private static final String WAR_BYPASS_PERMISSION = "omc.admins.commands.playerwarp.bypass";
    private static final Map<UUID, PlayerWarp> warps = new HashMap<>();

    @Override
    public void init() {
        loadWarps();
    }

    @Override
    public void initDB(ConnectionSource connectionSource) throws SQLException {
        PlayerWarpSQLManager.initDB(connectionSource);
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new PlayerWarpCommand()
        );
    }

    /**
     * Charge tous les warps depuis la base de données dans le cache mémoire.
     */
    private static void loadWarps() {
        warps.clear();

        try {
            for (PlayerWarp warp : PlayerWarpSQLManager.findAll()) {
                warps.put(warp.getOwnerUUID(), warp);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement des PlayerWarps", e);
        }
    }

    /**
     * Retourne le warp d'un joueur.
     *
     * @param ownerUUID UUID du propriétaire
     * @return le warp du joueur, ou null s'il n'en a pas
     */
    public static PlayerWarp getWarp(UUID ownerUUID) {
        return warps.get(ownerUUID);
    }

    /**
     * Retourne une copie de tous les warps enregistrés.
     *
     * @return une map non modifiable des warps par propriétaire
     */
    public static Map<UUID, PlayerWarp> getWarps() {
        return Map.copyOf(warps);
    }

    /**
     * Indique si un joueur possède un warp.
     *
     * @param ownerUUID UUID du joueur
     * @return true si le joueur possède un warp, false sinon
     */
    public static boolean hasWarp(UUID ownerUUID) {
        return warps.containsKey(ownerUUID);
    }

    /**
     * Définit ou déplace le warp d'un joueur à la location donnée.
     * La modification est persistée en base avant de mettre à jour le cache.
     *
     * @param ownerUUID UUID du propriétaire
     * @param location  nouvelle location du warp
     * @return true si le warp a été sauvegardé, false en cas d'erreur base de données
     */
    public static boolean setWarp(UUID ownerUUID, Location location) {
        PlayerWarp existing = warps.get(ownerUUID);
        PlayerWarp warp = new PlayerWarp(ownerUUID, location);
        if (existing != null) warp.setName(existing.getName());

        try {
            PlayerWarpSQLManager.upsert(warp);
            warps.put(ownerUUID, warp);
            return true;
        } catch (SQLException e) {
            OMCLogger.error("Erreur lors de la sauvegarde du PlayerWarp de {}", ownerUUID, e);
            return false;
        }
    }

    /**
     * Définit le nom personnalisé du warp d'un joueur.
     *
     * @param ownerUUID UUID du propriétaire
     * @param name      nom personnalisé (les codes couleur sont stockés tels quels)
     * @return true si le nom a été sauvegardé, false si le joueur n'a pas de warp ou en cas d'erreur base de données
     */
    public static boolean setWarpName(UUID ownerUUID, String name) {
        PlayerWarp warp = warps.get(ownerUUID);
        if (warp == null) return false;

        String oldName = warp.getName();
        warp.setName(name);

        try {
            PlayerWarpSQLManager.upsert(warp);
            return true;
        } catch (SQLException e) {
            warp.setName(oldName);
            OMCLogger.error("Erreur lors de la sauvegarde du nom du PlayerWarp de {}", ownerUUID, e);
            return false;
        }
    }

    /**
     * Supprime le warp d'un joueur.
     *
     * @param ownerUUID UUID du propriétaire
     * @return true si le warp a été supprimé, false s'il n'existe pas ou en cas d'erreur base de données
     */
    public static boolean deleteWarp(UUID ownerUUID) {
        if (!warps.containsKey(ownerUUID)) return false;

        try {
            PlayerWarpSQLManager.delete(ownerUUID);
            warps.remove(ownerUUID);
            return true;
        } catch (SQLException e) {
            OMCLogger.error("Erreur lors de la suppression du PlayerWarp de {}", ownerUUID, e);
            return false;
        }
    }

    /**
     * Téléporte un joueur au warp d'un autre joueur.
     *
     * @param player joueur à téléporter
     * @param warp   warp de destination
     * @return true si la téléportation a été lancée, false si le monde du warp est indisponible
     * ou si la ville de destination est en guerre
     */
    public static boolean teleport(OMCPlayer player, PlayerWarp warp) {
        Location location = warp.getLocation();

        if (location.getWorld() == null) {
            player.message().sendError(
                    TranslationManager.translation("feature.playerwarp.command.tp.world_unavailable"),
                    Prefix.PWARP,
                    true
            );
            return false;
        }

        if (isCityAtWar(location) && !player.hasPermission(WAR_BYPASS_PERMISSION)) {
            player.message().sendError(
                    TranslationManager.translation("feature.playerwarp.command.tp.city_in_war"),
                    Prefix.PWARP,
                    true
            );
            return false;
        }

        PlayerUtils.sendFadeTitleTeleport(player, location);
        player.message().sendSuccess(
                TranslationManager.translation(
                        "feature.playerwarp.command.tp.success",
                        Component.text(CachePlayerName.getName(warp.getOwnerUUID())).color(NamedTextColor.YELLOW)
                ),
                Prefix.PWARP,
                true
        );
        return true;
    }

    /**
     * Indique si la location se trouve dans une ville en guerre.
     * Les claims de villes n'existent que dans le monde "world".
     *
     * @param location location à vérifier
     * @return true si la location est dans une ville en guerre, false sinon
     */
    private static boolean isCityAtWar(Location location) {
        if (!location.getWorld().getName().equals("world")) return false;

        City city = CityManager.getCityFromChunk(location.getBlockX() >> 4, location.getBlockZ() >> 4);
        return city != null && (city.getType() == CityType.WAR || city.isInWar());
    }
}
