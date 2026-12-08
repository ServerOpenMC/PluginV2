package fr.openmc.core.lifecycle.registries.models.registry;

import lombok.Getter;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

public abstract class SubRegistry<K, V> implements LifecycleRegistry {
    // todo: faire qu'ils soient accessible depuis la Feature au lieu du OMCRegistry.

    @Getter
    private final Set<V> registry = new LinkedHashSet<>();
    private boolean started;

    // * Pas besoin de toucher au onStart, étant donné que les valeurs ajoutés ici sont déjà initialisées via le Registre Parent
    @Override
    public final void onStart() {}

    /**
     * Mets les instances des objets du registre
     */
    public void build() {
        // à @Override
    }

    public abstract Registry<K, ? super V> getParentRegistry();

    public <T extends V> T register(T value) {
        registry.add(value);
        if (started) pushToParent(value);
        return value;
    }

    public void start() {
        started = true;
        for (V value : registry) pushToParent(value);
    }

    private void pushToParent(V value) {
        Registry<K, ? super V> parent = getParentRegistry();
        if (parent != null) parent.register(value);
    }

    /**
     * Fait pour bypass une erreur, qui empeche de lire le registre qui va etre initialisé, dans ce meme registre
     * @param registry le registre qu'on veut initialiser
     * @param assign le registre où on veut l'initialiser
     * @return le registre initialisé
     */
    public static <R extends SubRegistry<?, ?>> R boot(R registry, Consumer<R> assign) {
        assign.accept(registry);
        registry.build();
        registry.start();
        return registry;
    }
}