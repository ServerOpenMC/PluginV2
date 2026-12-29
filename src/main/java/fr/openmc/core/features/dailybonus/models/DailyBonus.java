package fr.openmc.core.features.dailybonus.models;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@DatabaseTable(tableName = "daily_bonus")
public class DailyBonus {

    @Getter
    @DatabaseField(id = true)
    private UUID uuid;

    @Getter
    @Setter
    @DatabaseField(canBeNull = false)
    private String lastClaim;

    @Getter
    @Setter
    @DatabaseField(canBeNull = false)
    private int streak;

    public DailyBonus() {
        //
    }

    public DailyBonus(UUID uuid, String lastClaim, int streak) {
        this.uuid = uuid;
        this.lastClaim = lastClaim;
        this.streak = streak;
    }

}