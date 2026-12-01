package fr.openmc.core.utils.world;

import com.sk89q.worldedit.math.BlockVector3;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class LocationUtils {
    private LocationUtils() {}
    
    private static final Random random = ThreadLocalRandom.current();

    public static Location findSafeSpawnLocation(World world, Location center, double minDistance, double maxDistance, int maxTries) {
        WorldBorder border = world.getWorldBorder();

        double borderRadius = border.getSize() / 2.0;
        double distanceMax = Math.min(maxDistance, Math.max(borderRadius, minDistance));

        for (int i = 0; i < maxTries; i++) {
            Location tryLocation = randomLocation(center, minDistance, distanceMax);

            if (border.isInside(tryLocation) && isSafeGround(tryLocation))
                return tryLocation;
        }

        return randomLocation(center, minDistance, distanceMax);
    }

    public static boolean isSafeGround(Location loc) {
        World world = loc.getWorld();
        Block feet = world.getBlockAt(loc.getBlockX(), loc.getBlockY() - 1, loc.getBlockZ());
        Block above = world.getBlockAt(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());

        return feet.getType().isSolid()
                && !feet.isLiquid()
                && feet.getType() != Material.LAVA
                && feet.getType() != Material.CACTUS
                && feet.getType() != Material.MAGMA_BLOCK
                && above.getType().isAir();
    }


    public static Location randomLocation(Location origin, double distance) {
        double angle = Math.random() * 2 * Math.PI;

        double x = origin.getX() + Math.cos(angle) * distance;
        double z = origin.getZ() + Math.sin(angle) * distance;

        Location target = new Location(origin.getWorld(), x, origin.getY(), z);
        return target.getWorld().getHighestBlockAt(target).getLocation().add(0, 1, 0);
    }

    public static Location randomLocation(Location origin, double minDistance, double maxDistance) {
        double distance = minDistance + Math.random() * (maxDistance - minDistance);

        return randomLocation(origin, distance);
    }

    public static Location randomLocationInWorld(World world) {
        WorldBorder border = world.getWorldBorder();
        Location center = border.getCenter();
        double half = border.getSize() / 2.0;

        double x = center.getX() + (Math.random() * 2 - 1) * half;
        double z = center.getZ() + (Math.random() * 2 - 1) * half;
        double y = world.getHighestBlockYAt((int) x, (int) z) + 1;

        return new Location(world, x, y, z);
    }

    public static Location getSafeNearbySurface(Location location, int radius) {
        World world = location.getWorld();
        int baseY = location.getBlockY();
        int maxY = Math.min(baseY + 10, world.getMaxHeight() - 2);
        int minY = Math.max(baseY - 10, world.getMinHeight() + 1);

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int baseX = location.getBlockX() + dx;
                int baseZ = location.getBlockZ() + dz;

                for (int dy = 0; dy <= (maxY - minY); dy++) {
                    int offsetY = (dy % 2 == 0) ? dy / 2 : -(dy / 2);
                    int y = baseY + offsetY;
                    if (y > maxY || y < minY) continue;

                    Block under = world.getBlockAt(baseX, y - 1, baseZ);
                    Block feet = world.getBlockAt(baseX, y, baseZ);
                    Block head = world.getBlockAt(baseX, y + 1, baseZ);

                    if (!under.isPassable() && feet.isPassable() && head.isPassable()) {
                        return new Location(world, baseX + 0.5, y, baseZ + 0.5);
                    }
                }
            }
        }

        return new Location(
                world,
                location.getBlockX() + 0.5,
                location.getBlockY(),
                location.getBlockZ() + 0.5
        );
    }

    public static Location findLocationInBiome(World world, Biome biome) {
        WorldBorder border = world.getWorldBorder();

        Location center = border.getCenter();
        double radius = border.getSize() / 2.0;

        for (int i = 0; i < 1000; i++) {
            double x = center.getX() + (random.nextDouble() * 2 - 1) * radius;
            double z = center.getZ() + (random.nextDouble() * 2 - 1) * radius;

            Location loc = world.getHighestBlockAt((int) x, (int) z).getLocation();

            if (world.getBiome(loc) == biome) {
                return loc.add(0, 1, 0);
            }
        }
        return null;
    }

    public static boolean isSameLocation(Location a, Location b) {
        if (a == null || b == null) return false;
        return a.getWorld().equals(b.getWorld())
                && a.getBlockX() == b.getBlockX()
                && a.getBlockY() == b.getBlockY()
                && a.getBlockZ() == b.getBlockZ();
    }

    public static Location fromVector(World world, BlockVector3 blockVector3) {
        return new Location(world, blockVector3.x(), blockVector3.y(), blockVector3.z());
    }
}
