package fr.openmc.core.features.city.conditions;

import fr.openmc.core.features.city.City;
import fr.openmc.core.features.city.CityPermission;
import fr.openmc.core.features.city.models.DBCityRank;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.city.models.CityPermission;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.OfflinePlayer;

/**
 * Le but de cette classe est de regrouper toutes les conditions necessaires
 * pour kick une personne (utile pour faire une modif sur menu et commandes).
 */
public class CityKickCondition {
    private CityKickCondition() {}

    /**
     * Retourne un booleen pour dire si le joueur peut etre kick
     *
     * @param city la ville sur laquelle on fait les actions
     * @param player le joueur sur lequel tester les permissions
     * @param playerToKick le joueur sur lequel tester s'il peut etre kick
     * @return booleen
     */
    public static boolean canCityKickPlayer(City city, OMCPlayer player, OfflinePlayer playerToKick) {
        if (city == null) {
            player.message().send(TranslationManager.translation("messages.city.player_no_in_city"), Prefix.CITY, MessageType.ERROR, false);
            return false;
        }

        if (player.getUniqueId().equals(playerToKick.getUniqueId())) {
            player.message().send(TranslationManager.translation("feature.city.player_cannot_kick_himself"), Prefix.CITY, MessageType.ERROR, false);
            return false;
        }

        if (city.hasPermission(player.getUniqueId(), CityPermission.OWNER)) return true;

        if (!(city.hasPermission(player.getUniqueId(), CityPermission.KICK))) {
            player.message().send(TranslationManager.translation("feature.city.player_cannot_kick"), Prefix.CITY, MessageType.ERROR, false);
            return false;
        }

        if (city.hasPermission(playerToKick.getUniqueId(), CityPermission.OWNER)) {
            player.message().send(TranslationManager.translation("feature.city.player_cannot_kick"), Prefix.CITY, MessageType.ERROR, false);
            return false;
        }

        DBCityRank playerRank = city.getRankOfMember(player.getUniqueId());
        DBCityRank playerToKickRank = city.getRankOfMember(playerToKick.getUniqueId());
        if (playerRank != null
                && playerToKickRank != null
                && playerToKickRank.getPriority() <= playerRank.getPriority()) {
            player.message().send(TranslationManager.translation("feature.city.player_cannot_kick"), Prefix.CITY, MessageType.ERROR, false);
            return false;
        }
        return true;
    }
}
