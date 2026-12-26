package fr.openmc.core.features.playerwarp.commands.autocomplete;

import fr.openmc.core.features.playerwarp.PlayerWarpManager;
import fr.openmc.core.utils.cache.CachePlayerName;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.node.ExecutionContext;

import java.util.List;

public class PlayerWarpAutoComplete implements SuggestionProvider<BukkitCommandActor> {

    @Override
    public @NotNull List<String> getSuggestions(@NotNull ExecutionContext<BukkitCommandActor> context) {
        return PlayerWarpManager.getWarps().keySet().stream()
                .map(CachePlayerName::getName)
                .filter(name -> !name.equals("null"))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
