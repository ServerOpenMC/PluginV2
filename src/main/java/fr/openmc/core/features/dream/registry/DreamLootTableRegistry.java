package fr.openmc.core.features.dream.registry;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.dream.contents.loottable.CloudFishingLootTable;
import fr.openmc.core.features.dream.contents.loottable.CloudVaultLootTable;
import fr.openmc.core.features.dream.contents.loottable.MetalDetectorLootTable;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.loottable.CustomLootTable;

public class DreamLootTableRegistry extends SubRegistry<String, CustomLootTable> {
    public final CustomLootTable CLOUD_FISHING = register(new CloudFishingLootTable());
    public final CustomLootTable CLOUD_VAULT = register(new CloudVaultLootTable());
    public final CustomLootTable METAL_DETECTOR = register(new MetalDetectorLootTable());

    @Override
    public Registry<String, ? super CustomLootTable> getParentRegistry() {
        return OMCRegistry.CUSTOM_LOOT_TABLES;
    }
}
