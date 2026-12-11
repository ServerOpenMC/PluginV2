package fr.openmc.core.features.chatanimations.contents.quizz;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.weeklyevents.WeeklyEventsManager;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.Contest;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.ContestPhase;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.registry.ContestRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.loots.CustomLoot;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.registry.loottable.loots.MoneyLoot;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import java.util.Set;

public class QuizzLootTable extends CustomLootTable {
    private final WeeklyEventsManager weeklyEventsManager = OMCRegistry.FEATURES.WEEKLY_EVENTS.get();

    @Override
    public @NonNull Component getName() {
        return TranslationManager.translation("feature.chatanimations.quizz.table.name");
    }

    @Override
    public String getNamespace() {
        return "omc:quizz_table";
    }

    @Override
    public Set<CustomLoot> getLoots() {
        return Set.of(
                new MoneyLoot(100, 300, 1),
                new ItemLoot(ContestRegistry.ITEMS.CONTEST_SHELL,
                        weeklyEventsManager.isEventActive()
                                && weeklyEventsManager.getCurrentEvent() instanceof Contest
                                && ContestPhase.TRADE_PHASE.getPhase() == weeklyEventsManager.getCurrentPhase(),
                        1,
                        50
                )
        );
    }
}
