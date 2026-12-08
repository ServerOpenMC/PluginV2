package fr.openmc.core.lifecycle.interfaces;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;

/**
 * Interface mettant a disposition des registres a une classe (ex. Feature)
 */
public interface HasRegistries {
    /**
     * Registres à initialiser
     */
    SubRegistryLoader getRegistryLoader();
}
