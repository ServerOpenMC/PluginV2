package fr.openmc.core.features.leaderboards.leaderboards;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.features.leaderboards.LeaderBoard;
import fr.openmc.core.utils.cache.CacheQuizCount;
import fr.openmc.core.utils.text.ColorUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class QuizzCountLeaderBoard extends LeaderBoard {

    public QuizzCountLeaderBoard() {
        super("quizz-count");
    }

    @Override
    public double getUpdateDelay() {
        return 15;
    }

    @Override
    public String getId() {
        return "quizz-count";
    }

    @Override
    public Component createComponent() {
        List<Map.Entry<OfflinePlayer, Integer>> stats =
                Arrays.stream(Bukkit.getOfflinePlayers())
                        .filter(p -> p.getName() != null)
                        .map(p -> Map.entry(
                                p,
                                CacheQuizCount.getCorrectAnswers(p.getUniqueId())
                        ))
                        .sorted(Map.Entry.<OfflinePlayer, Integer>comparingByValue().reversed())
                        .limit(10)
                        .toList();

        if (stats.isEmpty())
            return TranslationManager.translation("feature.leaderboards.empty.players")
                    .color(NamedTextColor.RED);

        Component text = TranslationManager.translation("feature.leaderboards.header.quizz-count")
                .color(NamedTextColor.DARK_PURPLE)
                .decorate(TextDecoration.BOLD);

        for (int i = 0; i < stats.size(); i++) {
            Map.Entry<OfflinePlayer, Integer> stat = stats.get(i);

            Component rank = Component.text("#" + (i + 1))
                    .color(ColorUtils.getRankColor(i + 1));

            OMCOfflinePlayer player = OMCOfflinePlayer.of(stat.getKey());
            int correctAnswers = stat.getValue();

            text = text.append(Component.text("\n")
                    .append(TranslationManager.translation(
                            "feature.leaderboards.line.quizz-count",
                            rank,
                            player.getNameWithHead().color(NamedTextColor.LIGHT_PURPLE),
                            Component.text(correctAnswers).color(NamedTextColor.WHITE)
                    )));
        }

        return text.append(Component.text("\n")
                .append(TranslationManager.translation("feature.leaderboards.footer")
                        .color(NamedTextColor.DARK_PURPLE)
                        .decorate(TextDecoration.BOLD)));
    }
}