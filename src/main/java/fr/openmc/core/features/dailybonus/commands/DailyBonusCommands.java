package fr.openmc.core.features.dailybonus.commands;

import fr.openmc.api.omcplayer.OMCPlayer;
import revxrsal.commands.annotation.Command;
import net.kyori.adventure.text.Component;

public class DailyBonusCommands {

    @Command({"daily", "dailybonus"})
    public void daily(OMCPlayer player) {
        player.sendMessage(Component.text("Vous avez réclamé votre bonus quotidien !"));

    }

}
