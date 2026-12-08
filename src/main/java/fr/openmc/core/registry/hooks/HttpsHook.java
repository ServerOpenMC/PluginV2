package fr.openmc.core.registry.hooks;

import java.util.Collections;
import java.util.Set;

public abstract class HttpsHook extends Hooks {
    public abstract String getName();

    @Override
    protected Set<String> getPluginsName() {
        return Collections.singleton(getName());
    }
}
