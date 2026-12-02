package fr.openmc.core.registry.structures.model;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.lifecycle.interfaces.db.DBTable;
import fr.openmc.core.lifecycle.interfaces.db.HasDatabase;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.utils.file.FilesUtils;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/**
 * Provides simple synchronous database access for placed structures.
 */
public class CustomStructureManager extends Feature implements HasDatabase {

    private static final DBTable<DBPlacedStructure, UUID> placedStructureTable = new DBTable<>(DBPlacedStructure.class);

    public static final File STRUCTURE_FOLDER =
            new File(OMCPlugin.getInstance().getDataFolder(), "data/omc_structure");

    @Override
    public void onEnable() {
        try {
            FilesUtils.copyResourceFolder("data/omc_structure", STRUCTURE_FOLDER);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<DBTable<?, ?>> getTables() {
        return List.of(placedStructureTable);
    }

    public void savePlacement(DBPlacedStructure placement) throws SQLException {
        requireInitialized();
        placedStructureTable.create(placement);
    }

    public DBPlacedStructure getPlacement(UUID id) throws SQLException {
        requireInitialized();
        return placedStructureTable.queryForId(id);
    }

    public boolean existsPlacement(UUID id) throws SQLException {
        requireInitialized();
        return placedStructureTable.idExists(id);
    }

    public List<DBPlacedStructure> getPlacements(String structureId) throws SQLException {
        requireInitialized();
        return placedStructureTable.queryBuilder()
                .orderBy("createdAt", false)
                .where()
                .eq("structureId", structureId)
                .query();
    }

    public void deletePlacement(UUID id) throws SQLException {
        requireInitialized();
        placedStructureTable.deleteById(id);
    }

    public static boolean actionAllow() {
        return OMCRegistry.HOOKS.WORLD_EDIT.isEnable();
    }

    private void requireInitialized() {
        if (placedStructureTable == null) {
            throw new IllegalStateException("CustomStructureManager database has not been initialized.");
        }
    }
}
