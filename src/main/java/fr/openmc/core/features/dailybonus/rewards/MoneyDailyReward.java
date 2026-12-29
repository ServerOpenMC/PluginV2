package fr.openmc.core.features.dailybonus.rewards;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.economy.EconomyManager;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;


public record MoneyDailyReward(double amount) implements DailyReward {

    @Override
    public void give(OMCPlayer player) {
        EconomyManager.addBalance(player.getUniqueId(), amount);
        player.message().sendSuccess(TranslationManager.translation("feature.dailybonus.reward.money", Component.text(EconomyManager.getFormattedNumber(amount))));
    }

}
