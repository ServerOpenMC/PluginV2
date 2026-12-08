package fr.openmc.core.listeners;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.commands.utils.SpawnManager;
import fr.openmc.core.features.displays.TabList;
import fr.openmc.core.features.events.contents.christmas.ChristmasRegistry;
import fr.openmc.core.features.events.contents.christmas.mecanism.advent.AdventCalendar;
import fr.openmc.core.features.events.contents.christmas.mecanism.advent.AdventManager;
import fr.openmc.core.features.friend.FriendManager;
import fr.openmc.core.features.quests.QuestsManager;
import fr.openmc.core.features.quests.objects.Quest;
import fr.openmc.core.features.tpa.TPAManager;
import fr.openmc.core.hooks.LuckPermsHook;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.object.ObjectContents;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class JoinQuitMessageListener implements Listener {
    private final double balanceOnJoin;

    private final SpawnManager spawnManager = OMCRegistry.FEATURES.SPAWN.get();
    private final QuestsManager questsManager = OMCRegistry.FEATURES.QUESTS.get();
    private final AdventManager christmasManager = ChristmasRegistry.CHRISTMAS_FEATURES.ADVENT;
    private final FriendManager friendManager = OMCRegistry.FEATURES.FRIENDS.get();
    private final TPAManager tpaManager = OMCRegistry.FEATURES.TPA.get();
    private static final LuckPermsHook luckPermsHook = OMCRegistry.HOOKS.LUCK_PERMS;

    public JoinQuitMessageListener() {
        this.balanceOnJoin = OMCPlugin.getInstance().getConfigs().getDouble("money-on-first-join", 500D);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        final OMCPlayer player = OMCPlayer.of(event.getPlayer());
        UUID uuid = player.getUniqueId();
        TabList tabList = OMCRegistry.FEATURES.TAB.get();

        player.message().send(TranslationManager.translation("core.player.join.welcome"), Prefix.OPENMC, MessageType.INFO, false);

        tabList.updateTabList(player);

        // Quest pending reward notification
        Bukkit.getScheduler().runTaskAsynchronously(OMCPlugin.getInstance(), () -> {
            for (Quest quest : questsManager.getAllQuests()) {
                if (!quest.hasPendingRewards(uuid))
                    continue;

                int pendingRewardsNumber = quest.getPendingRewardTiers(uuid).size();
                Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () -> {
                    player.message().send(
                            TranslationManager.translation("core.player.join.quest_reward", Component.text(pendingRewardsNumber))
                                    .append(Component.text(" "))
                                    .append(TranslationManager.translation("core.player.join.quest_reward_click"))
                                    .clickEvent(ClickEvent.runCommand("/quest")),
                            Prefix.QUEST,
                            MessageType.INFO,
                            true);
                });
            }

            OMCRegistry.HOOKS.GITHUB.refreshContributorId(uuid);
        });

        // Adjust player's spawn location
        if (!player.hasPlayedBefore()) {
            player.teleport(spawnManager.getSpawnLocation());
            player.economy().setBalance(this.balanceOnJoin);
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }

                tabList.updateTabList(player);
            }
        }.runTaskTimer(OMCPlugin.getInstance(), 0L, 100L);

        friendManager.getFriendsAsync(uuid).thenAccept(friendsUUIDS -> {
            for (UUID friendUUID : friendsUUIDS) {
                final Player friend = Bukkit.getPlayer(friendUUID);
                if (friend != null && friend.isOnline() && !friend.hasMetadata(OMCPlugin.VANISH_META_KEY)) {
                    MessagesManager.sendMessage(friend, TranslationManager.translation(
                            "core.player.quit.friend_offline",
                            Component.object(ObjectContents.playerHead(player.getUniqueId())).color(NamedTextColor.WHITE)
                                    .appendSpace()
                                    .append(Component.text(luckPermsHook.getFormattedPAPIPrefix(player) + player.getName())).color(NamedTextColor.YELLOW)
                    ), Prefix.FRIEND, MessageType.NONE, true);
                }
            }
        }).exceptionally(throwable -> {
            OMCLogger.error("An error occurred while loading friends of {} : {}", player.getName(), throwable.getMessage(), throwable);
            return null;
        });

        if (!player.hasMetadata(OMCPlugin.VANISH_META_KEY))
            event.joinMessage(getJoinMessageComponent(player));

        if (AdventCalendar.isCalendarActive() && !christmasManager.hasClaimAllCaseAvailable(player)) {
            MessagesManager.sendMessage(player,
                    TranslationManager.translation("feature.events.christmas.advent_calendar.case")
                            .clickEvent(ClickEvent.runCommand("/christmas calendar")),
                    Prefix.CHRISTMAS, MessageType.INFO, false);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        final OMCPlayer player = OMCPlayer.of(event.getPlayer());
        UUID uuid = player.getUniqueId();

        Bukkit.getScheduler().runTaskAsynchronously(OMCPlugin.getInstance(), () -> questsManager.saveQuests(uuid));

        if (tpaManager.requesterHasPendingRequest(player)) {
            OMCPlayer targetTPA = tpaManager.getTargetByRequester(player);
            if (targetTPA != null) {
                tpaManager.removeRequest(player, targetTPA);
                MessagesManager.sendMessage(targetTPA, TranslationManager.translation(
                        "core.player.tpa.expired_target",
                        targetTPA.getNameWithHead().color(NamedTextColor.GOLD)
                ), Prefix.OPENMC, MessageType.INFO, true);
            }
        } else if (tpaManager.hasPendingRequest(player)) {
            for (OMCPlayer requester : tpaManager.getRequesters(player)) {
                tpaManager.removeRequest(requester, player);
                MessagesManager.sendMessage(requester, TranslationManager.translation(
                        "core.player.tpa.expired_requester",
                        requester.getNameWithHead().color(NamedTextColor.GOLD)
                ), Prefix.OPENMC, MessageType.WARNING, true);
            }
        }

        friendManager.getFriendsAsync(uuid).thenAccept(friendsUUIDS -> {
            for (UUID friendUUID : friendsUUIDS) {
                OMCOfflinePlayer friend = OMCOfflinePlayer.of(friendUUID);
                if (friend == null || !friend.isOnline()) continue;

                OMCPlayer friendPlayer = OMCPlayer.of(friend.getPlayer());

                if (friendPlayer.hasMetadata(OMCPlugin.VANISH_META_KEY)) continue;

                if (!friendPlayer.settings().canReceiveFriendJoinLeaveMessages()) continue;

                MessagesManager.sendMessage(friend, TranslationManager.translation(
                        "core.player.quit.friend_offline",
                        Component.object(ObjectContents.playerHead(uuid)).color(NamedTextColor.WHITE)
                                .appendSpace()
                                .append(Component.text(luckPermsHook.getFormattedPAPIPrefix(player) + player.getName()).color(NamedTextColor.RED))
                ), Prefix.FRIEND, MessageType.NONE, true);
            }
        }).exceptionally(throwable -> {
            OMCLogger.error("An error occurred while loading friends of {} : {}", player.getName(), throwable.getMessage(), throwable);
            return null;
        });

        if (!player.hasMetadata(OMCPlugin.VANISH_META_KEY))
            event.quitMessage(getQuitMessageComponent(player));
    }

    public static Component getJoinMessageComponent(Player player) {
        return Component.text("§8[§a§l+§8] §r")
                .append(Component.object(ObjectContents.playerHead(player.getUniqueId())).color(NamedTextColor.WHITE))
                .appendSpace()
                .append(Component.text(OMCRegistry.HOOKS.LUCK_PERMS.getFormattedPAPIPrefix(player)))
                .append(Component.text(player.getName()));
    }

    public static Component getQuitMessageComponent(Player player) {
        return Component.text("§8[§c§l-§8] §r")
                .append(Component.object(ObjectContents.playerHead(player.getUniqueId())).color(NamedTextColor.WHITE))
                .appendSpace()
                .append(Component.text(OMCRegistry.HOOKS.LUCK_PERMS.getFormattedPAPIPrefix(player)))
                .append(Component.text(player.getName()));
    }
}
