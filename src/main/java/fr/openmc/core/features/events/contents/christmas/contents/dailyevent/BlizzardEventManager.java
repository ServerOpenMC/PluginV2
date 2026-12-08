package fr.openmc.core.features.events.contents.christmas.contents.dailyevent;

import fr.openmc.core.features.events.contents.christmas.ChristmasRegistry;
import fr.openmc.core.features.events.contents.christmas.mecanism.rift.RiftManager;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.utils.RandomUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import fr.openmc.core.utils.world.LocationUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.util.UUID;

public class BlizzardEventManager extends Feature {
    private static final RiftManager riftManager = ChristmasRegistry.CHRISTMAS_FEATURES.RIFT;

    public void start() {
        spawnRifts();
    }

    public void end() {
        removeRifts();
    }

    private void spawnRifts() {
        for (int i = 0; i < RandomUtils.randomBetween(2, 4); i++) {
            Location rift = LocationUtils.randomLocationInWorld(ChristmasRegistry.CHRISTMAS_DAILY_EVENT.BLIZZARD.getWorld());

            rift.setY(RandomUtils.randomBetween(140, 200));

            riftManager.placeRift(rift);

            Bukkit.broadcast(TranslationManager.translation("feature.dailyevents.blizzard.rift.summoned",
                    Component.text(rift.getBlockX()).color(NamedTextColor.AQUA),
                    Component.text(rift.getBlockY()).color(NamedTextColor.AQUA),
                    Component.text(rift.getBlockZ()).color(NamedTextColor.AQUA)
            ));
        }
    }

    private void removeRifts() {
        for (UUID riftUUID : riftManager.getRifts()) {
            riftManager.removeRift(riftUUID);
        }
    }
}
