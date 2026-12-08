package fr.openmc.core.features.events.contents.halloween.models;

import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseManager;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.registry.loottable.loots.CustomLoot;
import fr.openmc.core.registry.mobs.CustomMob;
import fr.openmc.core.registry.mobs.CustomMobAttribute;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.List;

@Getter
public abstract class TerrorHouseMob<T extends Entity> extends CustomMob<T> {
    protected TerrorHouseMob(String id, Component name, Class<T> entityClass, double health, double damage, CustomMobAttribute... baseAttributes) {
        super(id, name, entityClass, health, damage, baseAttributes);
    }

    protected TerrorHouseMob(String id, Component name, Class<T> entityClass, double health, double damage, double speed, CustomMobAttribute... baseAttributes) {
        super(id, name, entityClass, health, damage, speed, baseAttributes);
    }

    public TerrorHouseMob(String id, Component name, Class<T> entityClass, double health, double damage, double speed, CustomLootTable lootTable, CustomMobAttribute... baseAttributes) {
        super(id, name, entityClass, health, damage, speed, lootTable, baseAttributes);
    }

    public TerrorHouseMob(String id, Component name, Class<T> entityClass, double health, double damage, CustomLootTable lootTable, CustomMobAttribute... baseAttributes) {
        super(id, name, entityClass, health, damage, lootTable, baseAttributes);
    }

    protected TerrorHouseMob(String id, Component name, Class<T> entityClass, double health, double damage, double speed, List<CustomLoot> loots, CustomMobAttribute... baseAttributes) {
        super(id, name, entityClass, health, damage, speed, loots, baseAttributes);
    }

    protected TerrorHouseMob(String id, Component name, Class<T> entityClass, double health, double damage, List<CustomLoot> loots, CustomMobAttribute... baseAttributes) {
        super(id, name, entityClass, health, damage, loots, baseAttributes);
    }

    @Override
    public void onDeath(CustomMob<?> thisMob, EntityDeathEvent event) {
        TerrorHouseManager terrorHouseManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE;
        if (terrorHouseManager.entityCount > 0)
            terrorHouseManager.entityCount -= 1;
    }
}
