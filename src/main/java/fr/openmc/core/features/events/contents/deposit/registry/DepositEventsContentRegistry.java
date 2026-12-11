package fr.openmc.core.features.events.contents.deposit.registry;

import fr.openmc.core.features.events.contents.christmas.contents.depositevent.GingerbreadDepositEvent;
import fr.openmc.core.features.events.contents.deposit.models.DepositEvent;
import fr.openmc.core.features.events.contents.halloween.contents.depositevent.HalloweenPumpkinDepositEvent;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;

public class DepositEventsContentRegistry extends Registry<String, DepositEvent> {

    public final DepositEvent HALLOWEEN = register(new HalloweenPumpkinDepositEvent());
    public final DepositEvent CHRISTMAS = register(new GingerbreadDepositEvent());

    @Override
    public String key(DepositEvent registryObject) {
        return registryObject.getId();
    }

    public DepositEvent getEvent(Class<? extends DepositEvent> eventClass) {
        return entries.values().stream()
                .filter(weeklyEvent -> weeklyEvent.getClass().equals(eventClass))
                .findFirst()
                .orElse(null);
    }
}