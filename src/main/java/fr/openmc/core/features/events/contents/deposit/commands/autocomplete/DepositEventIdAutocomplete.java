package fr.openmc.core.features.events.contents.deposit.commands.autocomplete;

import fr.openmc.core.features.events.contents.deposit.models.DepositEvent;
import fr.openmc.core.features.events.contents.deposit.registry.DepositEventsRegistryLoader;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.node.ExecutionContext;

import java.util.List;

public class DepositEventIdAutocomplete implements SuggestionProvider<BukkitCommandActor> {

    @Override
    public @NotNull List<String> getSuggestions(@NotNull ExecutionContext<BukkitCommandActor> context) {
        return DepositEventsRegistryLoader.DEPOSIT_EVENT.values().stream()
                .map(DepositEvent::getId)
                .toList();
    }
}
