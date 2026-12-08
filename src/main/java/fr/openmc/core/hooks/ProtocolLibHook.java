package fr.openmc.core.hooks;

import fr.openmc.core.registry.hooks.Hooks;

import java.util.Collections;
import java.util.Set;

public class ProtocolLibHook extends Hooks {
    @Override
    protected Set<String> getPluginsName() {
        return Collections.singleton("ProtocolLib");
    }
}
