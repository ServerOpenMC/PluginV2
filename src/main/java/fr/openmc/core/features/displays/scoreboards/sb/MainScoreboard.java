package fr.openmc.core.features.displays.scoreboards.sb;

import de.oliver.fancynpcs.api.FancyNpcsPlugin;
import de.oliver.fancynpcs.api.Npc;
import de.oliver.fancynpcs.api.NpcManager;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.api.scoreboard.SternalBoard;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.bits.BitsManager;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.corpse.CorpseManager;
import fr.openmc.core.features.corpse.npc.CorpseNPC;
import fr.openmc.core.features.displays.scoreboards.BaseScoreboard;
import fr.openmc.core.features.economy.EconomyManager;
import fr.openmc.core.features.events.contents.deposit.DepositEvent;
import fr.openmc.core.features.events.contents.deposit.DepositEventManager;
import fr.openmc.core.features.events.sbinfos.ContestInfos;
import fr.openmc.core.features.events.sbinfos.HalloweenFestivalInfos;
import fr.openmc.core.hooks.LuckPermsHook;
import fr.openmc.core.hooks.WorldGuardHook;
import fr.openmc.core.features.economy.utils.EconomyUtils;
import fr.openmc.core.features.events.contents.halloween.managers.HalloweenManager;
import fr.openmc.core.features.events.contents.weeklyevents.WeeklyEventsManager;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.Contest;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.ContestPhase;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.managers.ContestManager;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.models.ContestData;
import fr.openmc.core.utils.bedrock.CharRemplacementUtils;
import fr.openmc.core.utils.text.fonts.SmallCapsUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.ArrayList;
import java.util.List;

import static fr.openmc.core.utils.text.fonts.SmallCapsUtils.toSmall;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;

public class MainScoreboard extends BaseScoreboard {

    private final CorpseManager corpseManager;
    private final WeeklyEventsManager weeklyEventsManager = OMCRegistry.FEATURES.WEEKLY_EVENTS.get();
    private final ContestManager contestManager = OMCRegistry.WEEKLY_EVENTS.CONTEST.feature();

    public MainScoreboard(CorpseManager corpseManager) {
        this.corpseManager = corpseManager;
    }

    @Override
    protected void updateTitle(OMCPlayer player, SternalBoard board) {
        board.updateTitle(getTitle());
    }

    @Override
    public void update(OMCPlayer player, SternalBoard board) {
        List<Component> lines = new ArrayList<>(getDefaultLines(player, false));

        // Corpse
        if (corpseManager.corpseNPCManager.getNPC(player.getUniqueId()) instanceof CorpseNPC corpse) {
            lines.add(MiniMessage.miniMessage().deserialize(
                            "<gradient:#F82C5D:#F64545><title></gradient>",
                            Placeholder.component("title", TranslationManager.translation("feature.displays.scoreboard.corpse.title")))
                    .font(SmallCapsUtils.SMALL_CAPS_FONT)
                    .decoration(TextDecoration.BOLD, true)
                    .appendSpace()
                    .append(player.corpse().getCorpseDirection(corpse))
                    .appendSpace()
                    .append(player.corpse().getRemainingTime())
            );
        }

        updateSwapping(player, lines);

        lines.add(empty());
        lines.add(getFooter());

        board.updateLines(lines);
    }

    @Override
    protected List<InfoSwapper> getSwapping() {
        return List.of(
                new HalloweenFestivalInfos(),
                new ContestInfos()
        );
    }

    public static List<Component> getDefaultLines(Player player, boolean inWar) {
        Component rank = LuckPermsHook.isEnable()
                ? Component.text(LuckPermsHook.getFormattedPAPIPrefix(player))
                : TranslationManager.translation("feature.displays.scoreboard.rank.none", true).color(TextColor.color(0xFF1FCC));

        Component rank = OMCRegistry.HOOKS.LUCK_PERMS.isEnable()
                ? Component.text(OMCRegistry.HOOKS.LUCK_PERMS.getFormattedPAPIPrefix(player))
                : TranslationManager.translation("feature.displays.scoreboard.rank.none.to_small", true).color(TextColor.color(0xFF1FCC));

        City city = City.ofPlayer(player);
        City chunkCity = City.of(player.getChunk());
        boolean isInRegion = OMCRegistry.HOOKS.WORLD_GUARD.isRegionConflict(player.getLocation());
        Component location = isInRegion
                ? TranslationManager.translation("feature.displays.scoreboard.location.protected", true)
                : TranslationManager.translation("feature.displays.scoreboard.location.wilderness", true);
        location = (chunkCity != null) ? toSmall(player, chunkCity.getName()) : location;

        String balance = player.economy().getMiniBalance();
        double bits = player.bits().getBits();

        List<Component> lines = new ArrayList<>();

        lines.add(empty());
        lines.add(MiniMessage.miniMessage().deserialize(
                "<gradient:#FF45B9:#FF1FCC><font:omc_fonts:small_caps>%s</font></gradient>".formatted(
                        player.getName())).decoration(TextDecoration.BOLD, true));

        lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                .append(TranslationManager.translation(player, "feature.displays.scoreboard.rank.label", true).color(NamedTextColor.GRAY))
                .appendSpace()
                .append(rank)
        );

        lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                .append(TranslationManager.translation(player, "feature.displays.scoreboard.city.label", true).color(NamedTextColor.GRAY))
                .appendSpace()
                .append(city != null
                        ? toSmall(player, city.getName()).color(TextColor.color(0xFF06DC))
                        : TranslationManager.translation(player, "feature.displays.scoreboard.city.none", true).color(TextColor.color(0xFF06DC)))
        );

        if (!inWar) {
            lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                    .append(TranslationManager.translation(player, "feature.displays.scoreboard.balance.label", true).color(NamedTextColor.GRAY))
                    .appendSpace()
                    .append(toSmall(player, balance).color(TextColor.color(0xFF06DC)))
                    .appendSpace()
                    .append(text(economyManager.getEconomyIcon()))
            );

            if (bits > 0) {
                lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                        .append(TranslationManager.translation(player, "feature.displays.scoreboard.bits.label", true).color(NamedTextColor.GRAY))
                        .appendSpace()
                        .append(toSmall(player, EconomyUtils.getFormattedSimplifiedNumber(bits)).color(TextColor.color(0x07A0F5)))
                        .appendSpace()
                        .append(text(bitsManager.getBitsIcon()))
                );
            }
        }

        lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                .append(TranslationManager.translation(player, "feature.displays.scoreboard.location.label", true).color(NamedTextColor.GRAY))
                .appendSpace()
                .append(location.color(TextColor.color(0xFF06DC)))
        );

        for (DepositEvent event : OMCRegistry.DEPOSIT_EVENTS.values()) {
            if (!DepositEventManager.isActive(event)) continue;

            String count = EconomyManager.getFormattedSimplifiedNumber(
                    DepositEventManager.getCount(event, player.getUniqueId()));

            lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                    .append(TranslationManager.translation(player, event.getTranslationKey() + ".scoreboard.label", true).color(NamedTextColor.GRAY))
                    .appendSpace()
                    .append(toSmall(player, count).color(TextColor.color(event.getMainColor())))
            );
        }

        lines.add(empty());
        return lines;
    }

    @Override
    protected boolean shouldDisplay(OMCPlayer player) {
        return true; // Toujours afficher ce scoreboard par défaut
    }

    @Override
    protected int priority() {
        return 0; // Priorité la plus basse
    }

    @Override
    protected int updateInterval(Player player) {
        // If the player has a corpse make the scoreboard update faster
        return CorpseNPCManager.getNPC(player.getUniqueId()) != null ? 2 : 5;
    }
}
