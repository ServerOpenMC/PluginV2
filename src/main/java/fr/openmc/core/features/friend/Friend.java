package fr.openmc.core.features.friend;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.UUID;

/**
 * Original column names are kept as the original ones ("first", "second", "date")
 * to avoid a database migration. Do not rename them without one.
 */
@DatabaseTable(tableName = "friends")
public class Friend {
    @DatabaseField(generatedId = true)
    private Long id;
    @Getter
    @DatabaseField(canBeNull = false, columnName = "first", uniqueCombo = true, uniqueIndexName = "friends_pair")
    private UUID playerUUID;
    @Getter
    @DatabaseField(canBeNull = false, columnName = "second", uniqueCombo = true, uniqueIndexName = "friends_pair")
    private UUID friendUUID;
    @Getter
    @DatabaseField(canBeNull = false, columnName = "date")
    private Timestamp since;
    @Getter
    @Setter
    @DatabaseField(columnName = "best_friend")
    private boolean bestFriend;

    Friend() {
        // required by ORMLite
    }

    Friend(UUID playerUUID, UUID friendUUID, Timestamp time) {
        // Store the pair in a deterministic order so that (A, B) and (B, A)
        // cannot create two different rows and the unique index is effective.
        boolean ascending = playerUUID.toString().compareTo(friendUUID.toString()) <= 0;
        this.playerUUID = ascending ? playerUUID : friendUUID;
        this.friendUUID = ascending ? friendUUID : playerUUID;
        this.since = time;
    }

    public UUID getOther(UUID player) {
        return player.equals(playerUUID) ? friendUUID : playerUUID;
    }
}
