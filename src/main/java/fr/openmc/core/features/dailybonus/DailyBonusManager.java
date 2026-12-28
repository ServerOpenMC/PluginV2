package fr.openmc.core.features.dailybonus;

import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.types.HasCommands;

import java.util.Set;

public class DailyBonusManager extends Feature implements HasCommands {

    @Override
    public Set<Object> getCommands() {
        return Set.of(new DailyBonusManager());
    }
}
