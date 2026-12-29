package fr.openmc.core.features.dailybonus.rewards;

import fr.openmc.api.omcplayer.OMCPlayer;

public interface DailyReward {

    void give(OMCPlayer player);
}