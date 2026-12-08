package fr.openmc.core.lifecycle.registries.models.registry;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public abstract class Registry<K, V> implements LifecycleRegistry {
    protected boolean hasStarted = false;
    protected final Map<K, V> entries = new LinkedHashMap<>();

    public abstract K key(V value);

    // * à @Override si vous voulez faire un init d'une certaine valeur,
    // ex. charger un daily event doit charger une feature, et peut etre fait dynamiquement
    public void registerValue(V value) {}

    @Override
    public final void onStart() {
        for (V value : entries.values())
            registerValue(value);

        init();

        hasStarted = true;
    }

    public V register(K key, V value) {
        if (hasStarted)
            registerValue(value);

        entries.put(key, value);
        return value;
    }

    public <T extends V> T register(T value) {
        register(key(value), value);
        return value;
    }

    public void register(V... values) {
        for (V value : values) {
            register(value);
        }
    }

    public void register(Iterable<V> values) {
        for (V value : values) {
            register(value);
        }
    }

    public void unregister(K key) {
        entries.remove(key);
    }

    public Optional<V> get(K key) {
        return Optional.ofNullable(entries.get(key));
    }

    public V getOrThrow(K key) {
        return get(key).orElseThrow(() -> new IllegalArgumentException("No entry found for key: " + key));
    }

    public Collection<K> keys() {
        return entries.keySet();
    }

    public Collection<V> values() {
        return entries.values();
    }
}
