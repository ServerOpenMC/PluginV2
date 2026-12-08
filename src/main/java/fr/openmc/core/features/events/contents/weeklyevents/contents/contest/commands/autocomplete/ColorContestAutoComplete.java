package fr.openmc.core.features.events.contents.weeklyevents.contents.contest.commands.autocomplete;

import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.managers.ContestManager;
import fr.openmc.core.features.events.contents.weeklyevents.registry.WeeklyEventsRegistryLoader;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.node.ExecutionContext;

import java.util.List;

public class ColorContestAutoComplete implements SuggestionProvider<BukkitCommandActor> {
    private final ContestManager contestManager = WeeklyEventsRegistryLoader.WEEKLY_EVENTS.CONTEST.feature();

    @Override
    public @NotNull List<String> getSuggestions(@NotNull ExecutionContext<BukkitCommandActor> context) {
        return contestManager.getColorContestList();
    }
}
