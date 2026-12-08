package fr.openmc.core.features.city.sub.mascots.utils;

import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.city.registry.CityRegistry;
import fr.openmc.core.features.city.sub.mascots.MascotsManager;
import fr.openmc.core.features.city.sub.mascots.models.Mascot;
import fr.openmc.core.features.city.sub.mascots.models.MascotType;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class MascotUtils {
	private MascotUtils() {}

	private static final Set<EntityType> POSSIBLE_MASCOT_TYPES = Arrays.stream(MascotType.values())
			.map(MascotType::getEntityType)
			.collect(Collectors.toUnmodifiableSet());

	private static final MascotsManager mascotsManager = CityRegistry.CITY_FEATURES.MASCOTS;
	/**
	 * Checks if an entity can be a mascot based on their type.
	 * @param entity The entity to check.
	 * @return true if the entity can be a mascot, false otherwise.
	 */
	public static boolean canBeAMascot(Entity entity) {
		// Check if the entity is of a type that can be a mascot
		// So it doesn't check the persistent data container that takes more time
		if (!POSSIBLE_MASCOT_TYPES.contains(entity.getType()))
			return false;

		return entity.getPersistentDataContainer().has(CityRegistry.CITY_FEATURES.MASCOTS.getMascotsKey(), PersistentDataType.STRING);
	}

	public static void updateName(LivingEntity entityMascot, Mascot mascot, String newName) {
		updateDisplayName(entityMascot, mascot, 0, newName);
	}

	public static void updateDisplayName(LivingEntity entityMascot, Mascot mascot, double damage) {
		updateDisplayName(entityMascot, mascot, damage, mascot.getCity().getName());
	}

	public static void updateDisplayName(LivingEntity entityMascot, Mascot mascot, double damage, String newName) {
		double newHealth = Math.floor(entityMascot.getHealth());
		entityMascot.setHealth(newHealth);
		AttributeInstance maxHealthInst = entityMascot.getAttribute(Attribute.MAX_HEALTH);
		if (maxHealthInst == null) return;
		double maxHealth = maxHealthInst.getValue();

		double healthAfterDamage = entityMascot.getHealth() - damage;
		if (healthAfterDamage < 0) healthAfterDamage = 0;

		if (!mascot.isAlive()) {
            entityMascot.customName(mascotsManager.getDeadMascotName());
        } else {
            entityMascot.customName(mascotsManager.getAliveMascotName(
					newName,
                    healthAfterDamage,
                    maxHealth
            ));
		}
	}

	public static City getCityFromEntity(UUID entityUUID) {
		City city = null;

		if (mascotsManager.getMascotsByEntityUUID().containsKey(entityUUID)) {
			Mascot mascot = mascotsManager.getMascotsByEntityUUID().get(entityUUID);
			city = mascot.getCity();
		}

		return city;
	}
}

