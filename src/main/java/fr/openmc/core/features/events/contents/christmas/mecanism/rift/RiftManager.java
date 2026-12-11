package fr.openmc.core.features.events.contents.christmas.mecanism.rift;

import com.sk89q.worldedit.math.BlockVector3;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.christmas.listeners.PlayerJoinListener;
import fr.openmc.core.features.events.contents.christmas.mecanism.rift.commands.AdminRiftCommands;
import fr.openmc.core.features.events.contents.christmas.mecanism.rift.listeners.RegionListener;
import fr.openmc.core.features.events.contents.christmas.mecanism.rift.listeners.StructureListener;
import fr.openmc.core.features.events.contents.christmas.registry.ChristmasRegistry;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.regions.preset.SquareRegion;
import org.bukkit.Location;
import org.bukkit.World;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class RiftManager extends Feature implements HasListeners, HasCommands {
    private final Set<UUID> rifts = new HashSet<>();

    @Override
    public void onEnable() throws SQLException {
        OMCRegistry.CUSTOM_STRUCTURES.feature().getPlacements(ChristmasRegistry.STRUCTURES.CHRISTMAS_RIFT.getId()).forEach((placement) -> {
            try {
                ChristmasRegistry.STRUCTURES.CHRISTMAS_RIFT.remove(placement.getId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                StructureListener::new,
                RegionListener::new,
                PlayerJoinListener::new
        );
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new AdminRiftCommands()
        );
    }

    public void placeRift(Location loc) {
        UUID riftUUID = UUID.randomUUID();
        try {
            rifts.add(riftUUID);
            ChristmasRegistry.STRUCTURES.CHRISTMAS_RIFT.place(riftUUID, loc);
        } catch (Exception exception) {
            rifts.remove(riftUUID);
            OMCLogger.error("Erreur lors de la création de la faille de noel", exception);
        }
    }

    public void removeRift(UUID riftUUID) {
        try {
            ChristmasRegistry.STRUCTURES.CHRISTMAS_RIFT.remove(riftUUID);
            rifts.remove(riftUUID);
        } catch (Exception exception) {
            OMCLogger.error("Erreur lors de la création de la faille de noel", exception);
        }
    }

    public void registerRegion(UUID riftUUID, World world, BlockVector3 min, BlockVector3 max) {
        OMCRegistry.CUSTOM_REGIONS.register(new SquareRegion(riftUUID.toString(),
                world.getName(),
                min,
                max));
    }

    public void unregisterRegion(UUID riftUUID) {
        OMCRegistry.CUSTOM_REGIONS.unregister(riftUUID.toString());
    }

    public Set<UUID> getRifts() {
        return new HashSet<>(rifts);
    }
}
