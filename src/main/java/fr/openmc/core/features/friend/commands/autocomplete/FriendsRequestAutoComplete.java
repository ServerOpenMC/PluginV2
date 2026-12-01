package fr.openmc.core.features.friend.commands.autocomplete;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.friend.FriendRequest;
import fr.openmc.core.utils.cache.CacheOfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import revxrsal.commands.autocomplete.SuggestionProvider;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.node.ExecutionContext;

import java.util.List;
import java.util.UUID;

public class FriendsRequestAutoComplete implements SuggestionProvider<BukkitCommandActor> {

    @Override
    public @NotNull List<String> getSuggestions(@NotNull ExecutionContext<BukkitCommandActor> context) {
        Player sender = context.actor().requirePlayer();
        OMCPlayer player = OMCPlayer.of(sender);

        List<UUID> requestUUIDs = friendsRequests.stream()
                .filter(request -> request.getReceiverUUID().equals(sender.getUniqueId()))
                .map(FriendRequest::getSenderUUID)
                .toList();

        return requestUUIDs.stream()
                .map(uuid -> CacheOfflinePlayer.getOfflinePlayer(uuid).getName())
                .filter(name -> !sender.hasMetadata(OMCPlugin.VANISH_META_KEY))
                .toList();
    }
}
