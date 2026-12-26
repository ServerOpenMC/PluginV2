package fr.openmc.core.commands.autocomplete;

import fr.openmc.core.OMCPlugin;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.node.ExecutionContext;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AllPlayersAutoComplete implements SuggestionProvider<BukkitCommandActor> {
    @Override
    public @NotNull List<String> getSuggestions(@NotNull ExecutionContext<BukkitCommandActor> context) {
        Set<String> names = new LinkedHashSet<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.hasMetadata(OMCPlugin.VANISH_META_KEY))
                names.add(player.getName());
        }
        for (OfflinePlayer player : Bukkit.getOfflinePlayers()) {
            if (player.getName() != null)
                names.add(player.getName());
        }
        return List.copyOf(names);
    }
}