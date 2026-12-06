package fr.openmc.core.features.reports;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;
import lombok.Getter;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@DatabaseTable(tableName = "reports")
@Getter
public class Report {

    public static int maxDuration = 30; // 30 jours
    @DatabaseField(id = true,columnName = "report_uuid")
    private UUID id;
    @DatabaseField(canBeNull = false, columnName = "created_at")
    private Timestamp createdAt;
    @DatabaseField(canBeNull = false)
    private UUID player;
    @DatabaseField(canBeNull = false)
    private UUID target;
    @DatabaseField(canBeNull = false)
    private String description;
    @DatabaseField(canBeNull = false)
    private ReportType reportType;
    @DatabaseField()
    private UUID moderator;
    @DatabaseField(canBeNull = false)
    private ReportState state;

    // required for ORMLite
    public Report() {}

    public Report(UUID id, Timestamp createdAt, UUID player, UUID target, String description, ReportType type, UUID moderator, ReportState state) {
        this.id = id;
        this.createdAt = createdAt;
        this.player = player;
        this.target = target;
        this.description = description;
        this.reportType = type;
        this.moderator = moderator;
        this.state = state;
    }

    public Report(UUID player, UUID target, String description, ReportType type){
        this.id = UUID.randomUUID();
        this.createdAt = Timestamp.from(Instant.now());
        this.player = player;
        this.target = target;
        this.description = description;
        this.reportType = type;
        this.moderator = null;
        this.state = ReportState.OPEN;
    }

    public boolean isValide(){
        return createdAt.before(Timestamp.from(Instant.now().minus(maxDuration, ChronoUnit.DAYS)));
    }

}
