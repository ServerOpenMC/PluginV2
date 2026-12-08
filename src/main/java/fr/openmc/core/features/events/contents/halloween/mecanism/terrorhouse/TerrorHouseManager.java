package fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse;

import com.sk89q.worldedit.math.BlockVector3;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.advancement.PointRewards;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.advancement.floor.Floor;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.advancement.floor.Floors;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.model.TerrorHouseDB;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchshop.WitchShopManager;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.registry.ambient.CustomAmbient;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.regions.CustomRegion;
import fr.openmc.core.utils.EnumUtils;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class TerrorHouseManager extends Feature {

    public Floors currentFloorToReach;
    public PointRewards currentRewardToReach;

    public List<Floors> enabledFloors;
    public List<CustomRegion> useRegions = new ArrayList<>();

    public int globalAdvancement;
    public int floorAdvancement;
    public boolean finalFloorReach;

    public final Floors FINAL_FLOOR = Floors.FLOOR_15;

    public int entityCount = 0;
    public final int MAX_ENTITY = 225; // 15 entities * 15 floors

    @Getter
    public CustomAmbient witchHouseAmbient = OMCRegistry.CUSTOM_AMBIENTS.TERROR_HOUSE;

    @Override
    public void onEnable() {
        TerrorHouseDB terrorHouseDB = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_EVENT.getTerrorHouseDB();

        // Advancement
        globalAdvancement = terrorHouseDB.getGlobalAdvancement();
        floorAdvancement = terrorHouseDB.getFloorAdvancement();

        // Current things that are reachable
        currentFloorToReach = getFloorFromAdvancement(globalAdvancement);
        currentRewardToReach = getRewardFromAdvancement(globalAdvancement);

        // Floors
        finalFloorReach = currentFloorToReach.equals(FINAL_FLOOR) && floorAdvancement >= FINAL_FLOOR.getRequire();
        enabledFloors = EnumUtils.getValuesBefore(currentFloorToReach, finalFloorReach);

        for (Floors floors : Floors.values()) {
            Floor floor = floors.getFloor();
            if (floor == null)
                continue;

            if (enabledFloors.contains(floors))
                floor.enableSpawn();

            CustomRegion region = floor.getRegion();
            if (region != null)
                useRegions.add(region);
        }
    }

    public void updateAdvancement(int increase) {
        globalAdvancement += increase;
        floorAdvancement += increase;

        checkForPointRewards();

        if (finalFloorReach)
            return;

        if (currentFloorToReach.getRequire() > floorAdvancement)
            return;

        updateFloor();
    }

    private void checkForPointRewards() {
        if (currentRewardToReach.equals(PointRewards.NULL))
            return;

        if (globalAdvancement >= currentRewardToReach.getGlobalPointsRequire()) {
            currentRewardToReach.getReward().giveReward();

            currentRewardToReach = currentRewardToReach.getNextReward();
        }
    }

    private void updateFloor() {
        if (finalFloorReach)
            return;

        floorAdvancement -= currentFloorToReach.getRequire();

        enabledFloors.add(currentFloorToReach);

        Floor floor = currentFloorToReach.getFloor();

        if (floor == null)
            return;

        floor.enableSpawn();

        if (currentFloorToReach.equals(Floors.FLOOR_15)) {

            finalFloorReach = true;

            MessagesManager.broadcastMessage(
                    TranslationManager.translation(
                            "feature.events.halloween.festival.last_floor_unlock",
                            Component.text(currentRewardToReach.getGlobalPointsRequire()),
                            Component.text(globalAdvancement),
                            Component.text(WitchShopManager.getHalloweenPointIcon())
                    ), Prefix.HALLOWEEN, MessageType.INFO
            );

            return;
        }

        currentFloorToReach = EnumUtils.getValueAfter(currentFloorToReach);

        if (currentFloorToReach == null)
            return;

        if (floorAdvancement >= currentFloorToReach.getRequire())
            updateFloor();

        else
            MessagesManager.broadcastMessage(
                    TranslationManager.translation(
                            "feature.events.halloween.festival.new_floor_unlock",
                            Component.text(currentFloorToReach.getRequire()),
                            Component.text(floorAdvancement),
                            Component.text(WitchShopManager.getHalloweenPointIcon())
                    ), Prefix.HALLOWEEN, MessageType.INFO
            );

    }

    public Floors getFloorFromAdvancement(int advancement) {
        int i = 0;

        for (Floors floors : EnumUtils.getValuesAfter(Floors.FLOOR_1 ,false)) {
            if (floors.getRequire() > advancement - i)
                return floors;
            else i += floors.getRequire();
        }

        return FINAL_FLOOR;
    }

    public PointRewards getRewardFromAdvancement(int points) {

        for (PointRewards rewards : PointRewards.values())
            if (rewards.getGlobalPointsRequire() >= points)
                return rewards;

        return PointRewards.NULL;
    }

    public void broadcast(Component text) {
        for (Player player : OMCPlugin.getInstance().getServer().getOnlinePlayers()) {
            MessagesManager.sendMessage(
                    player,
                    TranslationManager.translation("", text),
                    Prefix.HALLOWEEN,
                    MessageType.INFO,
                    true
            );
        }
    }

    public void repulsePlayer(CustomRegion region, Entity entity, double force) {
        BlockVector3 coords = region.getCenter();
        Location center = new Location(region.getWorld(), coords.x(), coords.y(), coords.z());
        repulsePlayer(center, entity, force);
    }

    public void repulsePlayer(Location source, Entity entity, double force) {
        Location playerLocation = entity.getLocation();

        if (source.getWorld() == null
                || !source.getWorld().equals(playerLocation.getWorld())) {
            return;
        }

        Vector knockback = playerLocation.toVector()
                .subtract(source.toVector());

        knockback.setY(0);

        if (knockback.lengthSquared() < 1.0E-6) {
            knockback = playerLocation.getDirection().setY(0);
        }

        if (knockback.lengthSquared() < 1.0E-6) {
            knockback = new Vector(1, 0, 0);
        }

        knockback.normalize().multiply(force);

        knockback.setY(-0.15);

        entity.setVelocity(knockback);
    }

    public boolean limitPassed() {
        return entityCount >= MAX_ENTITY;
    }
}
