package fr.openmc.core.features.chatanimations.registry;

import fr.openmc.core.lifecycle.registries.SubRegistryLoader;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ChatAnimationRegistry extends SubRegistryLoader {
    public static ChatAnimationLootTableRegistry CHAT_ANIMATION_LOOT_TABLE;

    @Override
    protected List<Supplier<LifecycleRegistry>> getRegistries() {
        return new ArrayList<>(List.of(
                () -> SubRegistry.boot(new ChatAnimationLootTableRegistry(),
                r -> ChatAnimationRegistry.CHAT_ANIMATION_LOOT_TABLE = r)
        ));
    }
}

