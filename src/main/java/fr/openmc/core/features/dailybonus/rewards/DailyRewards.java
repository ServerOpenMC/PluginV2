package fr.openmc.core.features.dailybonus.rewards;

public class DailyRewards {

    public static DailyReward forStreak(int streak) {
        if (streak % 7 == 0) {
            return new MoneyDailyReward(5000);
        }
        return new MoneyDailyReward(500);

    }
}
