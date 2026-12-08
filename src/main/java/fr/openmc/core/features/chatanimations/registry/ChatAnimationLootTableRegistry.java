package fr.openmc.core.features.chatanimations.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.chatanimations.contents.challenge.ChallengeLootTable;
import fr.openmc.core.features.chatanimations.contents.quizz.QuizzLootTable;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;

public class ChatAnimationLootTableRegistry extends SubRegistry<String, CustomLootTable> {
    public final QuizzLootTable QUIZZ = register(new QuizzLootTable());
    public final ChallengeLootTable CHALLENGE = register(new ChallengeLootTable());

    @Override
    public Registry<String, ? super CustomLootTable> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOT_TABLES;
    }
}
