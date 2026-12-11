package fr.openmc.core.features.friend.commands;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.commands.autocomplete.OnlinePlayerAutoComplete;
import fr.openmc.core.features.city.City;
import fr.openmc.core.features.city.CityManager;
import fr.openmc.core.features.economy.EconomyManager;
import fr.openmc.core.features.friend.FriendManager;
import fr.openmc.core.features.friend.FriendRequest;
import fr.openmc.core.features.friend.commands.autocomplete.FriendsAutoComplete;
import fr.openmc.core.features.friend.commands.autocomplete.FriendsRequestAutoComplete;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import revxrsal.commands.annotation.*;

import javax.annotation.Syntax;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Command({"friends", "friend", "ami", "f"})
public class FriendCommand {

    @Subcommand("add")
    @Description("Envoyer une demande d'ami")
    public void addCommand(
            OMCPlayer player,
            @Named("joueur") @SuggestWith(OnlinePlayerAutoComplete.class) OMCPlayer target
    ) {
        try {
            if (player.getUniqueId().equals(target.getUniqueId())) {
                player.message().sendError(TranslationManager.translation("feature.friend.add.self"), Prefix.FRIEND, true);
                return;
            }

            if (!target.settings().canReceiveFriendRequest(target.getUniqueId())) {
                player.message().sendError(TranslationManager.translation("feature.friend.add.disabled"), Prefix.FRIEND, true);
                return;
            }

            if (FriendManager.isRequestPending(target.getUniqueId())) {
                player.message().sendError(TranslationManager.translation("feature.friend.add.already_sent"), Prefix.FRIEND, true);
                return;
            }

            if (FriendManager.hasRequestBetween(player.getUniqueId(), target.getUniqueId())) {
                player.message().sendError(TranslationManager.translation("feature.friend.add.already_sent"), Prefix.FRIEND, true);
                return;
            }

            if (FriendManager.areFriends(player.getUniqueId(), target.getUniqueId())) {
                player.message().sendError(
                        TranslationManager.translation("feature.friend.add.already_friend"),
                        Prefix.FRIEND,
                        true
                );
                return;
            }
            FriendManager.addRequest(player.getUniqueId(), target.getUniqueId());
            player.message().sendInfo(
                    TranslationManager.translation(
                            "feature.friend.add.sent",
                            target.getNameWithHead().color(NamedTextColor.YELLOW)
                    ),
                    Prefix.FRIEND,
                    true
            );

            Component acceptButton = TranslationManager.translation("feature.friend.button.accept")
                    .color(NamedTextColor.GREEN)
                    .clickEvent(ClickEvent.runCommand("/friend accept " + player.getName()))
                    .hoverEvent(HoverEvent.showText(TranslationManager.translation("feature.friend.button.accept_hover").color(NamedTextColor.GREEN)));

            Component ignoreButton = TranslationManager.translation("feature.friend.button.ignore")
                    .color(NamedTextColor.GRAY)
                    .clickEvent(ClickEvent.callback(audience -> {
                        if (FriendManager.areFriends(player.getUniqueId(), target.getUniqueId())) {
                            MessagesManager.sendMessage(target, TranslationManager.translation("feature.friend.add.already_friend"), Prefix.FRIEND, MessageType.INFO, true);
                            return;
                        }

                        if (!FriendManager.isRequestPending(player.getUniqueId())) {
                            MessagesManager.sendMessage(target, TranslationManager.translation("feature.friend.request.expired"), Prefix.FRIEND, MessageType.INFO, true);
                            return;
                        }

                        FriendManager.removeRequest(FriendManager.getRequestFromTo(player.getUniqueId(), target.getUniqueId()));
                        MessagesManager.sendMessage(
                                target,
                                TranslationManager.translation(
                                        "feature.friend.request.ignored",
                                        player.getNameWithHead().color(NamedTextColor.YELLOW)
                                ),
                                Prefix.FRIEND,
                                MessageType.INFO,
                                true
                        );
                    }))
                    .hoverEvent(HoverEvent.showText(TranslationManager.translation("feature.friend.button.ignore_hover").color(NamedTextColor.GRAY)));

            Component denyButton = TranslationManager.translation("feature.friend.button.deny")
                    .color(NamedTextColor.RED)
                    .clickEvent(ClickEvent.runCommand("/friend deny " + player.getName()))
                    .hoverEvent(HoverEvent.showText(TranslationManager.translation("feature.friend.button.deny_hover").color(NamedTextColor.RED)));

            target.message().sendInfo(
                    TranslationManager.translation(
                                    "feature.friend.request.received",
                                    player.getNameWithHead().color(NamedTextColor.YELLOW)
                            ).appendNewline()
                            .append(acceptButton).appendSpace()
                            .append(ignoreButton).appendSpace()
                            .append(denyButton),
                    Prefix.FRIEND,
                    true
            );
        } catch (Exception e) {
            player.message().sendError(
                    TranslationManager.translation("feature.friend.add.error"),
                    Prefix.FRIEND,
                    true
            );
            throw new RuntimeException(e);
        }
    }

    @Subcommand("remove")
    @Description("Supprimer un ami de votre liste")
    public void removeCommand(
            OMCPlayer player,
            @Named("ami") @SuggestWith(FriendsAutoComplete.class) OMCOfflinePlayer target
    ) {
        try {
            if (!target.hasPlayedBefore() && !target.isOnline()) {
                player.message().send(TranslationManager.translation("feature.friend.player_not_found"), Prefix.OPENMC, MessageType.ERROR, true);
                return;
            }
            if (!FriendManager.areFriends(player.getUniqueId(), target.getUniqueId())) {
                player.message().send(TranslationManager.translation("feature.friend.remove.not_friend"), Prefix.FRIEND, MessageType.ERROR, true);
                return;
            }
            if (!FriendManager.removeFriend(player.getUniqueId(), target.getUniqueId())) {
                player.message().send(TranslationManager.translation("feature.friend.remove.error"), Prefix.FRIEND, MessageType.ERROR, true);
                return;
            }

            player.message().send(TranslationManager.translation(
                            "feature.friend.remove.success",
                            target.getNameWithHead().color(NamedTextColor.YELLOW)
                    ),
                    Prefix.FRIEND,
                    MessageType.INFO,
                    true);

            if (target instanceof Player targetPlayer && targetPlayer.isOnline()) {
                MessagesManager.sendMessage(
                        targetPlayer,
                        TranslationManager.translation(
                                "feature.friend.remove.removed_by",
                                player.getNameWithHead().color(NamedTextColor.YELLOW)
                        ),
                        Prefix.FRIEND,
                        MessageType.INFO,
                        true
                );
            }
        } catch (Exception e) {
            player.message().send(TranslationManager.translation("feature.friend.remove.error"), Prefix.FRIEND, MessageType.ERROR, true);
            throw new RuntimeException(e);
        }
    }

    @Subcommand("list")
    @Description("Afficher la liste de vos amis")
    @Syntax("[page]")
    public void listCommand(
            OMCPlayer player,
            @Named("page") @Optional Integer page
    ) {
        int currentPage = (page != null && page > 0) ? page : 1;
        final int ITEMS_PER_PAGE = 7;

        FriendManager.getFriendsAsync(player.getUniqueId()).thenAccept(friends -> {
            if (friends.isEmpty()) {
                player.message().send(TranslationManager.translation("feature.friend.list.none"), Prefix.FRIEND, MessageType.ERROR, true);
                return;
            }

            List<UUID> friendsList = new ArrayList<>(friends);
            int totalPages = (int) Math.ceil((double) friendsList.size() / ITEMS_PER_PAGE);

            if (currentPage > totalPages) {
                player.message().send(TranslationManager.translation(
                                "feature.friend.list.page_invalid",
                                Component.text(currentPage).color(NamedTextColor.RED),
                                Component.text(totalPages).color(NamedTextColor.RED)
                        ),
                        Prefix.FRIEND,
                        MessageType.ERROR,
                        true
                );
                return;
            }

            int startIndex = (currentPage - 1) * ITEMS_PER_PAGE;
            int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, friendsList.size());

            Component header = TranslationManager.translation(
                            "feature.friend.list.header",
                            Component.text(currentPage),
                            Component.text(totalPages)
                    )
                    .color(NamedTextColor.GOLD);
            player.message().send(header);

            for (int i = startIndex; i < endIndex; i++) {
                UUID friendUUID = friendsList.get(i);
                OMCOfflinePlayer friend = OMCOfflinePlayer.of(friendUUID);

                try {
                    Timestamp timestamp = FriendManager.getTimestamp(player.getUniqueId(), friend.getUniqueId());
                    String formattedDate = getFormattedDate(timestamp);

                    boolean isOnline = friend.isOnline();

                    City city = CityManager.getPlayerCity(friend.getUniqueId());
                    String formattedMoney = EconomyManager.getFormattedBalance(friend.getUniqueId());
                    Component cityComponent = city != null ? Component.text(city.getName()).color(NamedTextColor.YELLOW) :
                            TranslationManager.translation("feature.friend.list.city.none").color(NamedTextColor.YELLOW);
                    Component moneyComponent = Component.text(formattedMoney).color(NamedTextColor.YELLOW);
                    Component statusComponent = isOnline
                            ? TranslationManager.translation("feature.friend.status.online").color(NamedTextColor.GREEN)
                            : TranslationManager.translation("feature.friend.status.offline").color(NamedTextColor.RED);

                    TextComponent friendComponent = Component.text("  " + (i + 1) + ". ")
                            .color(NamedTextColor.GRAY)
                            .append(friend.getNameWithHead()
                                    .color(isOnline ? NamedTextColor.GREEN : NamedTextColor.YELLOW)
                                    .decoration(TextDecoration.BOLD, isOnline))
                            .hoverEvent(HoverEvent.showText(
                                    TranslationManager.translation(
                                            "feature.friend.list.hover",
                                            cityComponent,
                                            moneyComponent,
                                            statusComponent
                                    )));

                    Component statusIcon = isOnline
                            ? Component.text(" ⬤ ").color(NamedTextColor.GREEN)
                            : Component.text(" ⬤ ").color(NamedTextColor.RED);

                    Component dateInfo = TranslationManager.translation(
                                    "feature.friend.list.date_since",
                                    Component.text(formattedDate).color(NamedTextColor.GRAY)
                            )
                            .color(NamedTextColor.GRAY);

                    Component actions = TranslationManager.translation("feature.friend.list.action.remove")
                            .color(NamedTextColor.RED)
                            .clickEvent(ClickEvent.runCommand("/friends remove " + friend.getName()))
                            .hoverEvent(HoverEvent.showText(TranslationManager.translation("feature.friend.list.action.remove_hover").color(NamedTextColor.RED)));

                    player.sendMessage(friendComponent.append(statusIcon).append(dateInfo).appendSpace().append(actions));

                } catch (Exception e) {
                    player.sendMessage(
                            TranslationManager.translation(
                                    "feature.friend.list.fetch_error",
                                    friend.getNameWithHead().color(NamedTextColor.RED)
                            ).color(NamedTextColor.RED)
                    );
                    throw new RuntimeException(e);
                }
            }

            if (totalPages > 1) {
                Component navigation = Component.empty();

                if (currentPage > 1) {
                    navigation = navigation.append(
                            TranslationManager.translation("feature.friend.list.navigation.previous")
                                    .color(NamedTextColor.AQUA)
                                    .clickEvent(ClickEvent.runCommand("/friends list " + (currentPage - 1)))
                                    .hoverEvent(HoverEvent.showText(TranslationManager.translation(
                                            "feature.friend.list.navigation.page",
                                            Component.text(currentPage - 1)
                                    )))
                    );
                } else {
                    navigation = navigation.append(
                            TranslationManager.translation("feature.friend.list.navigation.previous")
                                    .color(NamedTextColor.DARK_GRAY)
                    );
                }

                navigation = navigation.append(TranslationManager.translation("feature.friend.list.navigation.separator").color(NamedTextColor.GRAY));

                if (currentPage < totalPages) {
                    navigation = navigation.append(
                            TranslationManager.translation("feature.friend.list.navigation.next")
                                    .color(NamedTextColor.AQUA)
                                    .clickEvent(ClickEvent.runCommand("/friends list " + (currentPage + 1)))
                                    .hoverEvent(HoverEvent.showText(TranslationManager.translation(
                                            "feature.friend.list.navigation.page",
                                            Component.text(currentPage + 1)
                                    )))
                    );
                } else {
                    navigation = navigation.append(
                            TranslationManager.translation("feature.friend.list.navigation.next")
                                    .color(NamedTextColor.DARK_GRAY)
                    );
                }

                player.sendMessage(navigation);
            }
        }).exceptionally(ex -> {
            player.message().send(TranslationManager.translation("feature.friend.list.error"), Prefix.FRIEND, MessageType.ERROR, true);
            throw new RuntimeException(ex);
        });
    }

    @Subcommand("accept")
    @Description("Accepter une demande d'ami")
    public void acceptCommand(
            OMCPlayer player,
            @Named("ami") @SuggestWith(FriendsRequestAutoComplete.class) OMCOfflinePlayer target
    ) {
        try {
            if (!target.hasPlayedBefore() && !target.isOnline()) {
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.player_not_found"), Prefix.OPENMC, MessageType.ERROR, true);
                return;
            }

            if (FriendManager.areFriends(player.getUniqueId(), target.getUniqueId())) {
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.add.already_friend"), Prefix.FRIEND, MessageType.INFO, true);
                return;
            }

            if (!FriendManager.isRequestPending(target.getUniqueId())) {
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.request.not_received"), Prefix.FRIEND, MessageType.ERROR, true);
                return;
            }

            if (!FriendManager.hasReceivedRequestFrom(player.getUniqueId(), target.getUniqueId())) {
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.request.not_received"), Prefix.FRIEND, MessageType.ERROR, true);
                return;
            }


            FriendManager.addFriend(target.getUniqueId(), player.getUniqueId());
            player.message().send(
                    TranslationManager.translation(
                            "feature.friend.request.accepted",
                            target.getNameWithHead().color(NamedTextColor.YELLOW)
                    ),
                    Prefix.FRIEND,
                    MessageType.INFO,
                    true
            );

            if (target instanceof Player targetPlayer && targetPlayer.isOnline()) {
                MessagesManager.sendMessage(
                        targetPlayer,
                        TranslationManager.translation(
                                "feature.friend.request.accepted",
                                player.getNameWithHead().color(NamedTextColor.YELLOW)
                        ),
                        Prefix.FRIEND,
                        MessageType.INFO,
                        true
                );
            }
        } catch (Exception e) {
            player.message().send(TranslationManager.translation("feature.friend.request.accept_error"), Prefix.FRIEND, MessageType.ERROR, true);
            throw new RuntimeException(e);
        }
    }

    @Subcommand("deny")
    @Description("Refuser une demande d'ami")
    public void denyCommand(
            OMCPlayer player,
            @Named("demande d'ami") @SuggestWith(FriendsRequestAutoComplete.class) OMCOfflinePlayer target
    ) {
        try {
            if (!target.hasPlayedBefore() && !target.isOnline()) {
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.player_not_found"), Prefix.OPENMC, MessageType.ERROR, true);
                return;
            }

            if (!FriendManager.isRequestPending(target.getUniqueId())) {
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.request.not_received"), Prefix.FRIEND, MessageType.ERROR, true);
                return;
            }

            FriendRequest request = FriendManager.getRequestFromTo(target.getUniqueId(), player.getUniqueId());
            if (request == null) {
                MessagesManager.sendMessage(player, TranslationManager.translation("feature.friend.request.not_received"), Prefix.FRIEND, MessageType.ERROR, true);
                return;
            }

            FriendManager.removeRequest(FriendManager.getRequestFromTo(target.getUniqueId(), player.getUniqueId()));
            player.message().send(
                    TranslationManager.translation(
                            "feature.friend.request.denied",
                            target.getNameWithHead().color(NamedTextColor.YELLOW)
                    ),
                    Prefix.FRIEND,
                    MessageType.INFO,
                    true
            );
            if (target instanceof Player targetPlayer && targetPlayer.isOnline()) {
                MessagesManager.sendMessage(
                        targetPlayer,
                        TranslationManager.translation(
                                "feature.friend.request.denied_by",
                                Component.text(player.getName()).color(NamedTextColor.YELLOW)
                        ),
                        Prefix.FRIEND,
                        MessageType.INFO,
                        true
                );
            }
        } catch (Exception e) {
            player.message().send(TranslationManager.translation("feature.friend.request.deny_error"), Prefix.FRIEND, MessageType.ERROR, true);
            throw new RuntimeException(e);
        }
    }

    public String getFormattedDate(Timestamp timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        Date date = new Date(timestamp.getTime());
        return sdf.format(date);
    }
}
