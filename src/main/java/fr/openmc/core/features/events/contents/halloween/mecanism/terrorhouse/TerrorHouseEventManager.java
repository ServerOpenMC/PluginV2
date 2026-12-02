package fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse;

import fr.openmc.api.cooldown.DynamicCooldownManager;
import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.commands.HalloweenCommands;
import fr.openmc.core.features.events.contents.halloween.listeners.CandyListener;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.TerrorHouseDimensionManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.dimension.listeners.protections.*;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.chests.LootChestManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.model.TerrorHouseDB;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchnpc.WitchNPCS;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.db.DBTable;
import fr.openmc.core.lifecycle.interfaces.db.HasDatabase;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.structures.model.CustomStructureManager;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.minecraft.core.UUIDUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class TerrorHouseEventManager extends Feature implements HasDatabase, HasListeners, HasCommands {

    @Getter
    private TerrorHouseDB terrorHouseDB;

    private final DBTable<TerrorHouseDB, String> halloweenTable = DBTable.of(TerrorHouseDB.class);

    @Getter
    private Set<UUID> participant;

    public static final String EVENT_GROUP = "halloween_festival_event";
    private final UUID EVENT_UUID = UUIDUtil.createOfflinePlayerUUID(EVENT_GROUP);
    private final UUID TERROR_HOUSE_UUID = UUIDUtil.createOfflinePlayerUUID("halloween_terror_house");

    private DynamicCooldownManager dynamicCooldownManager;
    private TerrorHouseManager terrorHouseManager;
    private TerrorHouseDimensionManager terrorHouseDimensionManager;
    private CustomStructureManager customStructureManager;

    @Override
    public void onEnable() {
        dynamicCooldownManager = OMCRegistry.FEATURES.DYNAMIC_COOLDOWN.get();
        terrorHouseManager = OMCRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE;
        terrorHouseDimensionManager = OMCRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_DIMENSION;
        customStructureManager = OMCRegistry.FEATURES.CUSTOM_STRUCTURES.get();

        terrorHouseDB = loadEvent();
        participant = terrorHouseDB.getParticipants();

        new LootChestManager();
    }

    @Override
    public List<DBTable<?, ?>> getTables() {
        return List.of(halloweenTable);
    }

    @Override
    protected void onDisable() {
        saveEvent();
    }

    public TerrorHouseDB loadEvent() {
        try {
            TerrorHouseDB halloweenDB = halloweenTable.queryForFirst();

            if (halloweenDB == null) {
                halloweenDB = new TerrorHouseDB(0, 0, false);
                halloweenTable.create(halloweenDB);
            }

            return halloweenDB;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void saveEvent() {
        try {
            terrorHouseDB.setFloorAdvancement(terrorHouseManager.floorAdvancement);
            terrorHouseDB.setGlobalAdvancement(terrorHouseManager.globalAdvancement);
            terrorHouseDB.setParticipants(participant);

            halloweenTable.createOrUpdate(terrorHouseDB);
        } catch (Exception e) {
            OMCLogger.error(
                    "Impossible de sauvegarder l'event d'halloween pendant l'arrêt.",
                    e
            );
        }
    }

    public void startEvent(long duration) {
        if (hasStart())
            return;

        dynamicCooldownManager.use(EVENT_UUID, EVENT_GROUP, duration);
        terrorHouseDB.setActive(true);

        MessagesManager.broadcastMessage(TranslationManager.translation(
                "feature.events.halloween.festival.start_message",
                Component.text(2026).color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD)),
                Prefix.HALLOWEEN, MessageType.INFO);
    }

    public void stopEvent() {
        if (!dynamicCooldownManager.isReady(EVENT_UUID, EVENT_GROUP)) {
            dynamicCooldownManager.clear(EVENT_UUID, EVENT_GROUP, false);
        }
        terrorHouseDB.setActive(false);
        MessagesManager.broadcastMessage(TranslationManager.translation(
                "feature.events.halloween.festival.end_message",
                Component.text(2026).color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD)
        ), Prefix.HALLOWEEN, MessageType.INFO);
    }

    public void forceStopEvent() {
        dynamicCooldownManager.clear(EVENT_UUID, EVENT_GROUP, false);
        terrorHouseDB.setActive(false);
        MessagesManager.broadcastMessage(TranslationManager.translation(
                "feature.events.halloween.festival.end_message",
                Component.text(2026)),
                Prefix.HALLOWEEN, MessageType.INFO);
    }

    public boolean hasStart() {
        return dynamicCooldownManager.getCooldowns(EVENT_UUID) != null;
    }

    public long getRemainingTime() {
        if (!hasStart()) return 0;
        return dynamicCooldownManager.getRemaining(EVENT_UUID, EVENT_GROUP);
    }

    public boolean hasParticipant(UUID uuid) {
        return participant.contains(uuid);
    }

    public boolean isActive() {
        return terrorHouseDB.isActive();
    }

    public void addParticipant(UUID uuid) {
        participant.add(uuid);
    }

    public void sendMailItems(OMCPlayer player, OMCOfflinePlayer receiver, ItemStack[] items) {
        Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () ->
            player.mailbox().sendItemsForce(receiver, items));
    }

    public void placeWitchStore(Location location) {
        try {
            OMCRegistry.CUSTOM_STRUCTURES.WITCH_SHOP.place(EVENT_UUID, location);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void removeWitchStore() {
        try {
            OMCRegistry.CUSTOM_STRUCTURES.WITCH_SHOP.remove(EVENT_UUID);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void placeTerrorHouse() {
        try {
            if (customStructureManager.existsPlacement(TERROR_HOUSE_UUID)) return;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        try {
            OMCRegistry.CUSTOM_STRUCTURES.TERROR_HOUSE.place(
                    TERROR_HOUSE_UUID,
                    new Location(terrorHouseDimensionManager.HALLOWEEN_WORLD, 0, 0, 0)
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void removeTerrorHouse() {
        try {
            OMCRegistry.CUSTOM_STRUCTURES.TERROR_HOUSE.remove(TERROR_HOUSE_UUID);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                CandyListener::new,
                WitchNPCS::new,
                EntityProtection::new,
                FireProtection::new,
                FishProtection::new,
                HangingProtection::new,
                InteractProtection::new,
                LeashProtection::new,
                MountProtection::new,
                TeleportProtection::new,
                TramplingProtection::new,
                VehicleProtection::new,
                CommandProtection::new
        );
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new HalloweenCommands()
        );
    }
}
