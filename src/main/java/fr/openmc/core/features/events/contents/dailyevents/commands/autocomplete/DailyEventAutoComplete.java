package fr.openmc.core.features.events.contents.dailyevents.commands.autocomplete;

import fr.openmc.core.features.events.contents.dailyevents.models.dailyevent.DailyEvent;
import fr.openmc.core.features.events.contents.dailyevents.registry.DailyEventsRegistryLoader;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.node.ExecutionContext;

import java.util.List;

public class DailyEventAutoComplete implements SuggestionProvider<BukkitCommandActor> {

    @Override
    public @NotNull List<String> getSuggestions(@NotNull ExecutionContext<BukkitCommandActor> context) {
        return DailyEventsRegistryLoader.DAILY_EVENTS.values().stream()
                .map(DailyEvent::getEventId)
                .toList();
    }
}
