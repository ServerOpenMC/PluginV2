package fr.openmc.core.features.itemsadder.elevator;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomStack;
import fr.openmc.core.features.itemsadder.elevator.registry.ElevatorRegistry;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.HasRegistries;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.features.annotations.Credit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Credit(developers = {"Nocolm"}, graphist = {"Gexary"})
public class ElevatorManager extends Feature implements HasListeners, HasRegistries {

    // Map<(X,Z), Set<Y>>
    public Map<Vector2i, Set<Integer>> elevatorsPerColumn = new HashMap<>();

    /**
     * Know if the player is standing on top of an elevator
     */
    public boolean isOnTop(Player player) {
        Block blockUnderPlayer = player.getLocation().getBlock().getRelative(0, -1, 0);

        if (blockUnderPlayer.isEmpty()) return false;

        CustomBlock cBlock = CustomBlock.byAlreadyPlaced(blockUnderPlayer);

        if (cBlock == null) return false;

        return isElevator(cBlock);
    }

    /**
     * Search for elevator to add in the actual column
     */
    private void scanColumn(Location loc) {
        Set<Integer> elevators = new HashSet<>();

        int minY = loc.getWorld().getMinHeight();
        int maxY = loc.getWorld().getMaxHeight();

        int x = loc.getBlockX();
        int z = loc.getBlockZ();

        for (int y = minY; y < maxY; y++) {
            Block block = loc.getWorld().getBlockAt(x, y, z);

            CustomBlock customBlock = CustomBlock.byAlreadyPlaced(block);

            if (customBlock == null)
                continue;

            if (isElevator(customBlock)) {
                elevators.add(y);
            }
        }

        if (elevators.isEmpty()) return;

        elevatorsPerColumn.put(keyOf(loc), elevators);
    }

    /**
     * Add an elevator to a column
     */
    public void addToColumn(@NotNull Location location) {
        if (!elevatorsPerColumn.containsKey(keyOf(location)))
            scanColumn(location);

        elevatorsPerColumn.computeIfAbsent(
                keyOf(location),
                k -> new HashSet<>())
                .add(location.getBlockY());
    }

    /**
     * Remove an elevator to a column
     */
    public void removeToColumn(@NotNull Location location) {
        if (!elevatorsPerColumn.containsKey(keyOf(location)))
            scanColumn(location);

        elevatorsPerColumn.computeIfPresent(keyOf(location), (k, set) -> {
            set.remove(location.getBlockY());
            return set.isEmpty() ? null : set;
        });
    }

    /**
     * Get the next elevator above the player if there's one
     */
    public Location getNextTop(Player player) {
        Location loc = player.getLocation().clone();

        if (!elevatorsPerColumn.containsKey(keyOf(loc)))
            scanColumn(loc);

        int playerY = loc.getBlockY();

        Set<Integer> elevators = elevatorsPerColumn.get(keyOf(loc));

        if (elevators == null) return loc;

        int y = elevators
                .stream()
                .filter(v -> v > playerY)
                .min(Integer::compareTo)
                .orElse(playerY);

        if (y != playerY)
            loc.setY(y + 1d);

        return loc;
    }

    /**
     * Get the next elevator below the player if there's one
     */
    public Location getNextDown(Player player) {
        Location loc = player.getLocation().clone();

        if (!elevatorsPerColumn.containsKey(keyOf(loc)))
            scanColumn(loc);

        int playerY = loc.getBlockY();

        Set<Integer> elevators = elevatorsPerColumn.get(keyOf(loc));

        if (elevators == null) return loc;

        int y = elevators
                .stream()
                .filter(v -> v < playerY - 1)
                .max(Integer::compareTo)
                .orElse(playerY);

        if (y != playerY)
            loc.setY(y + 1d);

        return loc;
    }

    /**
     * Convert a location to a Vector2i(X,Z), used as a key for the HashMap
     */
    public Vector2i keyOf(@NotNull Location location) {
        return new Vector2i(location.getBlockX(), location.getBlockZ());
    }

    public boolean isElevator(String namespaceID) {
        for (ElevatorColor variant : ElevatorColor.values())
            if (variant.getElevatorId().matches(namespaceID)) return true;
        return false;
    }

    public boolean isElevator(CustomStack item) {
        if (item == null) return false;
        return isElevator(item.getNamespacedID());
    }

    public boolean isSafeGround(Location loc) {
        World world = loc.getWorld();
        Block above = world.getBlockAt(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());

        if (Tag.WOOL_CARPETS.isTagged(above.getType())
                || Tag.BUTTONS.isTagged(above.getType())
                || Tag.PRESSURE_PLATES.isTagged(above.getType())
                || Tag.BANNERS.isTagged(above.getType())
                || Tag.SIGNS.isTagged(above.getType())
                || Tag.FLOWERS.isTagged(above.getType())) return true;

        if (above.getType() == Material.MOSS_CARPET
                || above.getType() == Material.PALE_MOSS_CARPET
                || above.getType() == Material.SCULK_VEIN) return true;

        return !above.isSolid()
                && above.isPassable()
                && !above.isLiquid()
                && above.getType() != Material.LAVA
                && above.getType() != Material.CACTUS
                && above.getType() != Material.MAGMA_BLOCK;
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(ElevatorBlockListener::new);
    }

    @Override
    public SubRegistryLoader getRegistryLoader() {
        return new ElevatorRegistry();
    }
}
