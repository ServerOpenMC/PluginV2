package fr.openmc.core.features.dream.contents.mobs;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.dream.contents.DreamItemRegistry;
import fr.openmc.core.features.dream.models.registry.DreamMob;
import fr.openmc.core.features.milestones.dialogs.MilestoneDialog;
import fr.openmc.core.registry.loottable.loots.ItemLoot;
import fr.openmc.core.registry.mobs.CustomMobRegistry;
import fr.openmc.core.utils.RandomUtils;
import fr.openmc.core.utils.bukkit.EntityUtils;
import fr.openmc.core.utils.bukkit.SkullUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class Soul extends DreamMob<Vex> {

    public Soul(String id) {
        super(id,
                TranslationManager.translation("feature.dream.mob.soul"),
                Vex.class,
                2,
                3L,
                RandomUtils.randomBetween(0.4, 0.5),
                RandomUtils.randomBetween(0.7, 0.9)
        );
    }

    @Override
    public Vex spawn(Location location) {
        World world = location.getWorld();
        if (world == null) return null;

        Vex vex = (Vex) world.spawnEntity(location, EntityType.VEX, CreatureSpawnEvent.SpawnReason.CUSTOM);

        vex.setSilent(true);
        vex.setInvisible(true);
        vex.setPersistent(false);

        vex.getEquipment().clear();

        EntityUtils.setAttributeIfPresent(vex, Attribute.MAX_HEALTH, this.getHealth());
        vex.setHealth(this.getHealth());
        EntityUtils.setAttributeIfPresent(vex, Attribute.MOVEMENT_SPEED, this.getSpeed());
        EntityUtils.setAttributeIfPresent(vex, Attribute.SCALE, this.getScale());

        vex.getPersistentDataContainer().set(
                CustomMobRegistry.CUSTOM_MOB_KEY,
                PersistentDataType.STRING,
                this.getId()
        );

        ArmorStand stand = (ArmorStand) world.spawnEntity(location, EntityType.ARMOR_STAND);
        stand.customName(TranslationManager.translation("feature.dream.mob.soul.display"));
        stand.setCustomNameVisible(true);
        stand.setInvisible(true);
        stand.setSmall(true);
        stand.setPersistent(false);
        stand.setGravity(false);
        stand.setMarker(false);

        stand.getEquipment().setHelmet(SkullUtils.getCustomHead(
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTc5YTkxMTg0NmJjY2YzNWM5ODM4ZjljMmQ5NjRmMjNjMzI1ODQ3ZTQ0ZDA3ZTU0NGFmZjdhMjA2YmY0NGI3MyJ9fX0=",
                TranslationManager.translation("feature.dream.mob.soul.skull")
        ));

        EntityUtils.setAttributeIfPresent(stand, Attribute.MAX_HEALTH, this.getHealth());
        stand.setHealth(this.getHealth());

        stand.getPersistentDataContainer().set(
                CustomMobRegistry.CUSTOM_MOB_KEY,
                PersistentDataType.STRING,
                this.getId()
        );

        vex.addPassenger(stand);

        registerSoulLink(vex, stand);

        return vex;
    }

    private final List<ItemLoot> loots = List.of(new ItemLoot(
            DreamItemRegistry.SOUL,
            0.70,
            1,
            2
    ));

    private void registerSoulLink(Vex vex, ArmorStand stand) {
        Bukkit.getPluginManager().registerEvent(EntityDamageEvent.class, new Listener() {
        }, EventPriority.HIGHEST, (listener, event) -> {
            if (!(event instanceof EntityDamageEvent dmgEvent)) return;
            Entity entity = dmgEvent.getEntity();

            if (dmgEvent instanceof EntityDamageByEntityEvent damageByEntityEvent
                    && entity instanceof Player player
                    && MilestoneDialog.isInMilestoneDialog(player)) {
                Entity damager = damageByEntityEvent.getDamager();
                if (damager.equals(vex) || damager.equals(stand)) {
                    dmgEvent.setCancelled(true);
                }
                return;
            }

            if (dmgEvent.isCancelled()) return;

            if (entity.equals(vex) && stand.isValid() && stand instanceof LivingEntity armor) {
                double newHealth = Math.max(0, armor.getHealth() - dmgEvent.getFinalDamage());
                armor.setHealth(newHealth);
            } else if (entity.equals(stand) && vex.isValid()) {
                double newHealth = Math.max(0, vex.getHealth() - dmgEvent.getFinalDamage());
                vex.setHealth(newHealth);
            }
        }, OMCPlugin.getInstance());

        Bukkit.getPluginManager().registerEvent(EntityDeathEvent.class, new Listener() {
        }, EventPriority.NORMAL, (listener, event) -> {
            if (!(event instanceof EntityDeathEvent e)) return;

            Entity dead = e.getEntity();
            if (dead.equals(vex) && stand.isValid()) {
                stand.remove();
                for (ItemLoot loot : loots) {
                    if (Math.random() >= loot.getChance()) return;

                    int amount = loot.getMinAmount() + (int) (Math.random() * (loot.getMaxAmount() - loot.getMinAmount() + 1));
                    ItemStack drop = loot.getItemLootWithAmount().asQuantity(amount);
                    dead.getWorld().dropItemNaturally(dead.getLocation(), drop);
                }
            } else if (dead.equals(stand) && vex.isValid()) {
                vex.remove();
                for (ItemLoot loot : loots) {
                    if (Math.random() >= loot.getChance()) return;

                    int amount = loot.getMinAmount() + (int) (Math.random() * (loot.getMaxAmount() - loot.getMinAmount() + 1));
                    ItemStack drop = loot.getItemLootWithAmount().asQuantity(amount);
                    dead.getWorld().dropItemNaturally(dead.getLocation(), drop);
                }
            }
        }, OMCPlugin.getInstance());

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!vex.isValid() || !stand.isValid()) {
                    if (vex.isValid()) vex.remove();
                    if (stand.isValid()) stand.remove();
                    cancel();
                }
            }
        }.runTaskTimer(OMCPlugin.getInstance(), 0L, 40L);
    }
}
