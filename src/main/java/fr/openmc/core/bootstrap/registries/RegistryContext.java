package fr.openmc.core.bootstrap.registries;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Création d'un context pour les registres.
 * prends un registre à initialiser, et les conditions d'initialisations du registre.
 * Creer pour éviter des erreurs de {@link org.bukkit.Registry} lié au Material ou autre, qui ne sont pas encore initialisé lors du bootstrap.
 * @param registry le constructeur du registre
 * @param condition la condition à remplir pour créer le registre (ex : un hook activé), évaluée avant sa construction
 * @param loadingTypes les conditions de chargements
 */
public record RegistryContext(Supplier<LifecycleRegistry> registry, BooleanSupplier condition,
                              RegistryLoadingType... loadingTypes) {
    public RegistryContext(Supplier<LifecycleRegistry> registry, RegistryLoadingType... loadingTypes) {
        this(registry, () -> true, loadingTypes);
    }
}
