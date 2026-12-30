package fr.openmc.core.features.dailybonus.commands;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.dailybonus.DailyBonusManager;
import fr.openmc.core.features.dailybonus.models.DailyBonus;
import fr.openmc.core.utils.cache.CachePlayerName;
import fr.openmc.core.utils.text.messages.TranslationManager;
import revxrsal.commands.annotation.Command;
import net.kyori.adventure.text.Component;

import java.util.List;

public class DailyBonusCommands {

    @Command({"daily", "dailybonus"})
    public void daily(OMCPlayer player) {
        DailyBonusManager.claim(player);

    }

    @SuppressWarnings("unused")
    @Command({"daily streak", "dailybonus streak"})
    public void streak(OMCPlayer player) {
        int streak = DailyBonusManager.getStreak(player);
        player.message().sendInfo(TranslationManager.translation("feature.dailybonus.streak", Component.text(streak)));
    }

    @Command({"daily top", "dailybonus top"})
    public void top(OMCPlayer player) {
        List<DailyBonus> top = DailyBonusManager.getTopStreaks();
        if (top.isEmpty()) {
            player.message().sendInfo(TranslationManager.translation("feature.dailybonus.top.empty"));
        } else {
            player.message().sendInfo(TranslationManager.translation("feature.dailybonus.top.header"));
            for (int i = 0; i < top.size(); i++) {
                DailyBonus dailyBonus = top.get(i);
                player.sendMessage(TranslationManager.translation("feature.dailybonus.top.entry", Component.text(i + 1),
                        Component.text(CachePlayerName.getName(dailyBonus.getUuid())), Component.text(String.valueOf(dailyBonus.getStreak()))));
            }
        }

    }


}
