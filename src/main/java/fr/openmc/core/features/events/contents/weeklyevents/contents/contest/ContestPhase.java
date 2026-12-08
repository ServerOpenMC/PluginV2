package fr.openmc.core.features.events.contents.weeklyevents.contents.contest;

import fr.openmc.core.features.events.contents.weeklyevents.models.WeeklyEventPhase;
import fr.openmc.core.features.events.contents.weeklyevents.registry.WeeklyEventsRegistryLoader;
import fr.openmc.core.utils.text.messages.TranslationManager;
import lombok.Getter;
import net.kyori.adventure.text.Component;

import java.time.DayOfWeek;
import java.util.List;

@Getter
public enum ContestPhase {
    VOTE_CAMP(new WeeklyEventPhase() {
        @Override
        public String getId() {
            return "omc_contest:vote_camp";
        }

        @Override
        public Component getName() {
            return TranslationManager.translation("feature.events.contest.phase.vote.name");
        }

        @Override
        public List<Component> getDescription() {
            return TranslationManager.translationLore("feature.events.contest.phase.vote.lore");
        }

        @Override
        public DayOfWeek getStartDay() {
            return DayOfWeek.FRIDAY;
        }

        @Override
        public int getStartHour() {
            return 0;
        }

        @Override
        public int getStartMinutes() {
            return 0;
        }

        @Override
        public Runnable runAction() {
            return WeeklyEventsRegistryLoader.WEEKLY_EVENTS.CONTEST.feature()::initPhase1;
        }
    }),
    TRADE_PHASE(new WeeklyEventPhase() {
        @Override
        public String getId() {
            return "omc_contest:trade_phase";
        }

        @Override
        public Component getName() {
            return TranslationManager.translation("feature.events.contest.phase.trade.name");
        }

        @Override
        public List<Component> getDescription() {
            return TranslationManager.translationLore("feature.events.contest.phase.trade.lore");
        }

        @Override
        public DayOfWeek getStartDay() {
            return DayOfWeek.SATURDAY;
        }

        @Override
        public int getStartHour() {
            return 0;
        }

        @Override
        public int getStartMinutes() {
            return 0;
        }

        @Override
        public Runnable runAction() {
            return WeeklyEventsRegistryLoader.WEEKLY_EVENTS.CONTEST.feature()::initPhase2;
        }
    }),
    END_PHASE(new WeeklyEventPhase() {
        @Override
        public String getId() {
            return "omc_contest:end_phase";
        }

        @Override
        public Component getName() {
            return TranslationManager.translation("feature.events.contest.phase.end.name");
        }

        @Override
        public List<Component> getDescription() {
            return TranslationManager.translationLore("feature.events.contest.phase.end.lore");
        }

        @Override
        public DayOfWeek getStartDay() {
            return DayOfWeek.MONDAY;
        }

        @Override
        public int getStartHour() {
            return 0;
        }

        @Override
        public int getStartMinutes() {
            return 0;
        }

        @Override
        public Runnable runAction() {
            return WeeklyEventsRegistryLoader.WEEKLY_EVENTS.CONTEST.feature()::initPhase3;
        }
    })
    ;

    private final WeeklyEventPhase phase;

    ContestPhase(WeeklyEventPhase phase) {
        this.phase = phase;
    }
}
