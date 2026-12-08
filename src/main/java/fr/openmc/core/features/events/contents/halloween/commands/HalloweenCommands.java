package fr.openmc.core.features.events.contents.halloween.commands;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.deposit.DepositEventManager;
import fr.openmc.core.features.events.contents.deposit.registry.DepositEventsRegistryLoader;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.TerrorHouseDimensionManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseEventManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchnpc.WitchNPCS;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchshop.menu.WitchShopStoreMenu;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import org.bukkit.entity.Player;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.bukkit.annotation.CommandPermission;

import java.time.Duration;

@Command("halloween")
public class HalloweenCommands {

    // two weeks 14L * 24 * 60 * 60 * 1000 = 1_209_600_000
    private static final DepositEventManager depositEventManager = OMCRegistry.FEATURES.DEPOSIT_EVENT.get();
    private static final TerrorHouseEventManager terrorHouseEventManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_EVENT;
    private static final TerrorHouseDimensionManager terrorHouseDimensionManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_DIMENSION;
    private static final WitchNPCS witchNPCS = HalloweenRegistry.HALLOWEEN_FEATURES.WITCH_NPC;

    @Subcommand("start")
    @CommandPermission("omc.admins.commands.halloween.start")
    public void startHalloweenEvent(long duration) {
        depositEventManager.start(DepositEventsRegistryLoader.DEPOSIT_EVENT.HALLOWEEN, Duration.ofMillis(duration));
        terrorHouseEventManager.startEvent(duration);
    }

    @Subcommand("force-end")
    @CommandPermission("omc.admins.commands.halloween.force-end")
    public void endHalloweenFestival() {
        depositEventManager.end(DepositEventsRegistryLoader.DEPOSIT_EVENT.HALLOWEEN);
        terrorHouseEventManager.forceStopEvent();
    }

    @Subcommand("store")
    public void openStoreMenu(Player player) {
        new WitchShopStoreMenu(player, 1).open();
    }

    @Subcommand("place house")
    @CommandPermission("omc.admins.commands.halloween.place.house")
    public void placeHouse(Player player) {
        terrorHouseDimensionManager.placeTerrorHouse();
    }

    @Subcommand("remove house")
    @CommandPermission("omc.admins.commands.halloween.remove.house")
    public void removeHouse(Player player) {
        terrorHouseDimensionManager.removeTerrorHouse();
    }

    @Subcommand("place npc")
    @CommandPermission("omc.admins.commands.halloween.place.npc")
    public void placeNPC(Player player) {
        witchNPCS.createNPC(player.getLocation());
    }

    @Subcommand("remove npc")
    @CommandPermission("omc.admins.commands.halloween.remove.npc")
    public void removeNPC(Player player) {
        witchNPCS.removeNPCS();
    }
}
