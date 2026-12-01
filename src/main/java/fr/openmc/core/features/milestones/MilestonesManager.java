package fr.openmc.core.features.milestones;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.displays.bossbar.BossbarManager;
import fr.openmc.core.features.milestones.bossbar.MilestoneBossBar;
import fr.openmc.core.features.milestones.commands.AdminMilestoneCommand;
import fr.openmc.core.features.milestones.commands.MilestoneCommand;
import fr.openmc.core.features.milestones.listeners.PlayerJoinListener;
import fr.openmc.core.features.milestones.models.Milestone;
import fr.openmc.core.features.milestones.models.MilestoneModel;
import fr.openmc.core.features.milestones.models.MilestoneType;
import fr.openmc.core.features.quests.objects.Quest;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.db.DBTable;
import fr.openmc.core.lifecycle.interfaces.db.HasDatabase;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.features.annotations.Credit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.sql.SQLException;
import java.util.*;

@Credit(developers = {"iambibi_", "gab400"})
public class MilestonesManager extends Feature implements HasDatabase, HasListeners, HasCommands {
    private final Set<Milestone<?>> milestones = new HashSet<>();

    private final DBTable<MilestoneModel, String> millestoneTable = DBTable.of(MilestoneModel.class);

    @Override
    public void onEnable() {
		Arrays.stream(MilestoneType.values()).toList().forEach(milestoneType -> registerMilestone(milestoneType.getMilestone()));

	    loadMilestonesData();
		loadMilestonesProgress();
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new MilestoneCommand(),
                new AdminMilestoneCommand()
        );
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(PlayerJoinListener::new);
    }

    @Override
    public void onDisable() {
        this.saveMilestonesData();
    }

    @Override
    public List<DBTable<?, ?>> getTables() {
        return List.of(millestoneTable);
    }

    /**
     * Load all milestone data from the database.
     * This method retrieves all MilestoneModel entries and populates the player data for each milestone type.
     */
    public void loadMilestonesData() {
        try {
            BossbarManager bossbarManager = OMCRegistry.FEATURES.BOSSBAR.get();
            List<MilestoneModel> milestoneData = millestoneTable.queryForAll();
            for (MilestoneModel data : milestoneData) {
	            MilestoneType type = MilestoneType.valueOf(data.getType());
                Milestone<?> milestone = type.getMilestone();
                bossbarManager.registerBossbars(new MilestoneBossBar(milestone));
	            milestone.getPlayerData().put(data.getPlayerUUID(), data);
            }
			OMCLogger.infoFormatted("Milestones loaded successfully from the database!");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Save all milestone data to the database.
     * This method iterates through each milestone and saves the player data for each milestone type.
     */
    public void saveMilestonesData() {
        try {
            for (Milestone<?> milestone : milestones) {
                for (Map.Entry<UUID, MilestoneModel> entry : milestone.getPlayerData().entrySet()) {
                    MilestoneModel model = entry.getValue();
                    millestoneTable.createOrUpdate(model);
                }
            }
	        OMCLogger.infoFormatted("Milestones saved successfully to the database!");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
	
	/**
	 * Load the quest progress for each player of each milestone
	 */
	public void loadMilestonesProgress() {
		for (Milestone<?> milestone : milestones) {
			if (milestone.getPlayerData().isEmpty()) continue;
			// Pour tous les joueurs du milestone, la progression est chargée à l'étape actuelle
			for (Map.Entry<UUID, MilestoneModel> playerData : milestone.getPlayerData().entrySet()) {
                int step = playerData.getValue().getStep();

                if (step >= milestone.getSteps().size()) continue;

                milestone.getSteps()
                        .get(step)
                        .setProgress(playerData.getKey(), playerData.getValue().getProgress());
			}
		}
	}

    /**
     * Get the player data for a specific milestone.
     * @param milestone the milestone to get data for
     * @return a map of player UUIDs to their MilestoneModel
     */
    public Map<UUID, MilestoneModel> getMilestoneData(Milestone<?> milestone) {
        return milestone.getPlayerData();
    }

    /**
     * Get the player data for a specific milestone type.
     * @param type the type of milestone to get data for
     * @return a map of player UUIDs to their MilestoneModel
     */
    public Map<UUID, MilestoneModel> getMilestoneData(MilestoneType type) {
        return type.getMilestone().getPlayerData();
    }

    /**
     * Get the player step for a specific milestone type and player UUID.
     * @param type the type of milestone
     * @param playerUUID the UUID of the player
     * @return the step of the milestone for the player
     */
    public int getPlayerStep(MilestoneType type, UUID playerUUID) {
        var data = getMilestoneData(type);
        if (data == null) return 0;
        return data.get(playerUUID).getStep();
    }

    /**
     * Get the player step for a specific milestone type and player.
     *
     * @param type the type of milestone
     * @param player the player to get the step for
     * @return the step of the milestone for the player
     */
    public int getPlayerStep(MilestoneType type, Player player) {
        return getPlayerStep(type, player.getUniqueId());
    }

    /**
     * Set the player step for a specific milestone type and player UUID.
     * @param type the type of milestone
     * @param playerUUID the UUID of the player
     * @param step the step to set for the player
     */
    public void setPlayerStep(MilestoneType type, UUID playerUUID, int step) {
        getMilestoneData(type).get(playerUUID).setStep(step);
    }

    /**
     * Set the player step for a specific milestone type and player.
     * @param type the type of milestone
     * @param player the player to set the step for
     * @param step the step to set for the player
     */
    public void setPlayerStep(MilestoneType type, Player player, int step) {
        setPlayerStep(type, player.getUniqueId(), step);
    }

    /**
     * Get all registered milestones.
     * @return a set of all registered milestones
     */
    public Set<Milestone<?>> getRegisteredMilestones() {
        return milestones;
    }

    /**
     * Register a milestone.
     * This method adds the provided milestone to the internal set and registers it quests.
     * @param milestone the milestone to register
     */
    public void registerMilestone(Milestone<?> milestone) {
		if (milestone == null) return;
		milestones.add(milestone);
		
		registerQuestMilestone(milestone);
    }

    /**
     * Register quests associated with a milestone.
     * This method iterates through the steps of the milestone and registers any Listener instances.
     * @param milestone the milestone whose quests are to be registered
     */
    public void registerQuestMilestone(Milestone<?> milestone) {
        for (Quest quest : milestone.getSteps()) {
            if (quest instanceof Listener listener) {
                OMCPlugin.getInstance().getServer().getPluginManager().registerEvents(listener, OMCPlugin.getInstance());
            }
        }
    }

    /**
     * @return Les noms (en minuscules) des milestones ouvrables via {@code /milestones <milestone>}
     */
    public static List<String> getMilestoneNames() {
        List<String> names = new ArrayList<>();

        for (MilestoneType type : MilestoneType.values())
            names.add(type.name().toLowerCase(Locale.ROOT));

        names.add("city");

        return names;
    }
}
