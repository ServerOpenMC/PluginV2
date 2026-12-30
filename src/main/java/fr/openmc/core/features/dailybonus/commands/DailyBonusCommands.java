package fr.openmc.core.features.dailybonus.commands;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.dailybonus.DailyBonusManager;
import fr.openmc.core.utils.text.messages.TranslationManager;
import revxrsal.commands.annotation.Command;
import net.kyori.adventure.text.Component;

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

}
