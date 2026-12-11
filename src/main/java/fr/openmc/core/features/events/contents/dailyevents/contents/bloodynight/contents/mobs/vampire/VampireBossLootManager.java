package fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.mobs.vampire;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.economy.EconomyManager;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.registry.BloodyNightRegistry;
import fr.openmc.core.features.events.contents.dailyevents.registry.DailyEventsRegistry;
import fr.openmc.core.features.mailboxes.MailboxManager;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.loots.CustomLoot;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.registry.loottable.loots.MoneyLoot;
import fr.openmc.core.registry.mobs.CustomMob;
import fr.openmc.core.utils.cache.CacheOfflinePlayer;
import fr.openmc.core.utils.cache.CachePlayerName;
import fr.openmc.core.utils.text.ColorUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static fr.openmc.core.features.mailboxes.utils.MailboxUtils.getHoverEvent;

public class VampireBossLootManager {

    public final Map<UUID, Double> damageContributions = new HashMap<>();
    private final CustomLootTable vampireBossLootTable = BloodyNightRegistry.LOOT_TABLES.VAMPIRE;

    private final EconomyManager economyManager = OMCRegistry.FEATURES.ECONOMY.get();
    private final MailboxManager mailBoxManager = OMCRegistry.FEATURES.MAILBOX.get();

    public void giveContributions(CustomMob<?> mob) {
        double totalHealth = mob.getHealth();

        Map<UUID, Double> orderedMap = damageContributions.entrySet()
                .stream()
                .sorted((entry1, entry2) -> Double.compare(
                        entry2.getValue(),
                        entry1.getValue()
                ))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));


        World world = DailyEventsRegistry.DAILY_EVENTS.BLOODY_NIGHT.getWorld();
        if (world == null) return;

        if (orderedMap.isEmpty()) {
            broadcastToWorld(world, TranslationManager.translation(
                    "feature.dailyevents.bloody_night.vampire_boss.defeated.no_body"
            ));
            return;
        }

        int rankInt = 0;

        broadcastToWorld(world, TranslationManager.translation(
                "feature.dailyevents.bloody_night.vampire_boss.defeated.start"
        ));

        for (Map.Entry<UUID, Double> entry : orderedMap.entrySet()) {
            if (rankInt == 0 || rankInt == 1 || rankInt == 2) {
                broadcastToWorld(world, TranslationManager.translation(
                        "feature.dailyevents.bloody_night.vampire_boss.defeated.rank",
                        Component.text("#"+ (rankInt + 1), ColorUtils.getRankColor(rankInt + 1)),
                        CachePlayerName.name(entry.getKey()).color(NamedTextColor.GOLD),
                        Component.text(String.format("%.1f", entry.getValue()), NamedTextColor.RED)
                ));
            }
            OfflinePlayer offlinePlayer = CacheOfflinePlayer.getOfflinePlayer(entry.getKey());

            if (offlinePlayer != null && offlinePlayer.isOnline() && offlinePlayer.getPlayer() != null) {
                Player player = offlinePlayer.getPlayer();
                if (player == null) continue;

                player.sendMessage(TranslationManager.translation(
                        "feature.dailyevents.bloody_night.vampire_boss.defeated.midle",
                        Component.text((rankInt + 1), ColorUtils.getRankColor(rankInt + 1)),
                        CachePlayerName.name(entry.getKey()).color(NamedTextColor.GOLD),
                        Component.text(String.format("%.1f", entry.getValue()), NamedTextColor.RED)
                ));
            }

            UUID playerUUID = entry.getKey();
            double damage = entry.getValue();
            double participation = damage / totalHealth;

            if (participation < 0.01) continue;

            double chanceMultiplier = getChanceMultiplier(participation);
            giveLootToContributor(playerUUID, chanceMultiplier);

            rankInt++;
        }

        broadcastToWorld(world, TranslationManager.translation(
                "feature.dailyevents.bloody_night.vampire_boss.defeated.end"));

        Component messageMail = TranslationManager.translation("feature.dailyevents.bloody_night.vampire_boss.mail.received")
                .appendNewline()
                .append(TranslationManager.translation("feature.dailyevents.bloody_night.vampire_boss.mail.click"))
                .clickEvent(ClickEvent.runCommand("mailbox"))
                .hoverEvent(getHoverEvent(TranslationManager.translation("feature.dailyevents.bloody_night.vampire_boss.mail.hover")))
                .append(TranslationManager.translation("feature.dailyevents.bloody_night.vampire_boss.mail.open_mailbox"));

        broadcastToWorld(world, messageMail);
    }

    private void giveLootToContributor(UUID playerUUID, double chanceMultiplier) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        OMCOfflinePlayer offlinePlayer = OMCOfflinePlayer.of(playerUUID);

        Player player = offlinePlayer.getPlayer();
        List<ItemStack> rewards = new ArrayList<>();

        for (CustomLoot loot : vampireBossLootTable.getLoots()) {
            if (!(loot instanceof ItemLoot) && !(loot instanceof MoneyLoot)) continue;

            double finalChance = loot.getChance() * chanceMultiplier;

            if (finalChance > 1.0) {
                finalChance = 1.0;
            } else if (finalChance < 0.0) {
                finalChance = 0.0;
            }

            if (random.nextDouble() > finalChance) continue;

            int amount = -1;
            if (loot instanceof ItemLoot itemLoot) {
                ItemStack itemReward = itemLoot.getRepresentativeItem();
                amount = itemReward.getAmount();
                rewards.add(itemReward);
            } else if (loot instanceof MoneyLoot moneyLoot) {
                economyManager.addBalance(playerUUID, moneyLoot.getMoney());
            }

            if (player != null && offlinePlayer.isOnline()) {
                loot.sendLootMessage(player, amount);
            }
        }

        mailBoxManager.sendItems(offlinePlayer, rewards.toArray(ItemStack[]::new));
    }

    private double getChanceMultiplier(double participation) {
        if (participation >= 0.75) {
            return 1.0;
        } else if (participation >= 0.50) {
            return 0.80;
        } else if (participation >= 0.25) {
            return 0.60;
        } else if (participation >= 0.10) {
            return 0.40;
        } else {
            return 0.25;
        }
    }

    private void broadcastToWorld(World world, Component component) {
        for (Player player : world.getPlayers()) {
            player.sendMessage(component);
        }
    }
}
