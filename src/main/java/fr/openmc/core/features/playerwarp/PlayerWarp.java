package fr.openmc.core.features.playerwarp;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.util.UUID;

@Getter
@DatabaseTable(tableName = "player_warps")
public class PlayerWarp {
    @DatabaseField(id = true, canBeNull = false, columnName = "owner_uuid")
    private UUID ownerUUID;
    @Setter
    @DatabaseField
    private String name;
    @DatabaseField(canBeNull = false)
    private String world;
    @DatabaseField(canBeNull = false)
    private double x;
    @DatabaseField(canBeNull = false)
    private double y;
    @DatabaseField(canBeNull = false)
    private double z;
    @DatabaseField(canBeNull = false)
    private float yaw;
    @DatabaseField(canBeNull = false)
    private float pitch;

    PlayerWarp() {
        // Requis par ORMLite
    }

    public PlayerWarp(UUID ownerUUID, Location location) {
        this.ownerUUID = ownerUUID;
        setLocation(location);
    }

    public Location getLocation() {
        return new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);
    }

    public void setLocation(Location location) {
        if (location == null || location.getWorld() == null) {
            throw new IllegalArgumentException("La location et le monde du warp ne peuvent pas être nuls");
        }

        this.world = location.getWorld().getName();
        this.x = Math.round(location.getX() * 10d) / 10d;
        this.y = Math.round(location.getY() * 10d) / 10d;
        this.z = Math.round(location.getZ() * 10d) / 10d;
        this.yaw = location.getYaw();
        this.pitch = location.getPitch();
    }

}
