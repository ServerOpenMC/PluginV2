package fr.openmc.core.features.quests.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.quests.QuestProgressSaveManager;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.features.Feature;

public class QuestsFeatureRegistry extends SubRegistry<String, Feature> {
    public final QuestProgressSaveManager QUEST_PROGRESS = register(new QuestProgressSaveManager());

    @Override
    public Registry<String, ? super Feature> getParentRegistry() {
        return OMCRegistry.FEATURES;
    }
}
