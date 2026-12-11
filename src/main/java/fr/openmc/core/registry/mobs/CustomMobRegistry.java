package fr.openmc.core.registry.mobs;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.registry.mobs.listeners.CustomMobBossbarListener;
import fr.openmc.core.registry.mobs.listeners.CustomMobDeathListener;
import fr.openmc.core.registry.mobs.listeners.CustomMobLoadListener;
import fr.openmc.core.registry.mobs.task.MobBossbarUpdater;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CustomMobRegistry extends Registry<String, CustomMobEntry> implements HasListeners {

    public static final NamespacedKey CUSTOM_MOB_KEY =
            new NamespacedKey("openmc", "custom_mob");

    public static final Set<UUID> HAS_BOSSBAR = new HashSet<>();

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                CustomMobDeathListener::new,
                CustomMobBossbarListener::new,
                CustomMobLoadListener::new
        );
    }

    @Override
    public void postInit() {
        new MobBossbarUpdater().runTaskTimer(
                OMCPlugin.getInstance(),
                0L,
                20L
        );
    }

    @Override
    public String key(CustomMobEntry registryObject) {
        return registryObject.id();
    }

    @Override
    public CustomMobEntry register(CustomMobEntry mob) {
        CustomMob<?> customMob = mob.getMob();
        if (customMob instanceof Listener listener) {
            OMCPlugin.getInstance().getServer().getPluginManager().registerEvents(listener, OMCPlugin.getInstance());
        }
        return register(mob.id(), mob);
    }

    public CustomMob<? extends Entity> getMob(Entity entity) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        if (!pdc.has(CUSTOM_MOB_KEY, PersistentDataType.STRING)) return null;

        String mobId = pdc.get(CUSTOM_MOB_KEY, PersistentDataType.STRING);
        return get(mobId).map(CustomMobEntry::getMob).orElse(null);
    }

    public static boolean isCustomMob(Entity entity) {
        return entity.getPersistentDataContainer().has(CUSTOM_MOB_KEY);
    }
}
