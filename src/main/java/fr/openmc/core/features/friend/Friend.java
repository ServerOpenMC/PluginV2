package fr.openmc.core.features.friend;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.UUID;

/**
 * TODO: Supprimer les columnName pour la V3 si recréation de la DB.
 * Les noms de colonnes d'origine ("first", "second", "date") sont conservés
 * pour éviter une migration de base de données.
 */
@DatabaseTable(tableName = "friends")
public class Friend {
    @DatabaseField(generatedId = true)
    private Long id;
    @Getter
    @DatabaseField(canBeNull = false, columnName = "first", uniqueCombo = true)
    private UUID playerUUID;
    @Getter
    @DatabaseField(canBeNull = false, columnName = "second", uniqueCombo = true)
    private UUID friendUUID;
    @Getter
    @DatabaseField(canBeNull = false, columnName = "date")
    private Timestamp since;
    @Getter
    @Setter
    @DatabaseField(columnName = "best_friend")
    private boolean bestFriend;

    Friend() {
        // Requis par ORMLite.
    }

    /**
     * Crée une amitié entre deux joueurs en normalisant l'ordre de la paire.
     *
     * @param playerUUID UUID du premier joueur
     * @param friendUUID UUID du second joueur
     * @param time date de début de l'amitié
     */
    Friend(UUID playerUUID, UUID friendUUID, Timestamp time) {
        // Enregistre la paire dans un ordre déterministe afin que (A, B) et (B, A)
        // ne créent pas deux lignes différentes et que la contrainte d'unicité soit effective.
        boolean ascending = playerUUID.toString().compareTo(friendUUID.toString()) <= 0;
        this.playerUUID = ascending ? playerUUID : friendUUID;
        this.friendUUID = ascending ? friendUUID : playerUUID;
        this.since = time;
    }

    /**
     * Retourne l'UUID de l'autre joueur de l'amitié.
     *
     * @param player UUID de l'un des deux joueurs
     * @return l'UUID de l'autre joueur
     */
    public UUID getOther(UUID player) {
        return player.equals(playerUUID) ? friendUUID : playerUUID;
    }
}
