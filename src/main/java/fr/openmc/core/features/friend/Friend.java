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
    @DatabaseField(canBeNull = false, columnName = "first")
    private UUID playerUUID;
    @Getter
    @DatabaseField(canBeNull = false, columnName = "second")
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
        this.playerUUID = playerUUID;
        this.friendUUID = friendUUID;
        this.since = time;
    }

    public UUID getOther(UUID player) {
        return player.equals(playerUUID) ? friendUUID : playerUUID;
    }
}
