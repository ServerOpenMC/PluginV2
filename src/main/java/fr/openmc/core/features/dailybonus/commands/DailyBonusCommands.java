package fr.openmc.core.features.dailybonus.commands;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.dailybonus.DailyBonusManager;
import revxrsal.commands.annotation.Command;

public class DailyBonusCommands {

    @Command({"daily", "dailybonus"})
    public void daily(OMCPlayer player) {
        DailyBonusManager.claim(player);

    }

}
