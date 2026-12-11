package fr.openmc.core;

import fr.openmc.core.features.dream.registry.DreamItemRegistry;
import fr.openmc.core.features.dream.registry.DreamRegistry;
import fr.openmc.core.lifecycle.registries.RegistryLoader;
import fr.openmc.core.lifecycle.registries.models.context.RegistryContext;
import fr.openmc.core.lifecycle.registries.models.context.RegistryLoadingType;
import fr.openmc.core.registry.ambient.CustomAmbientRegistry;
import fr.openmc.core.registry.enchantments.CustomEnchantmentRegistry;
import fr.openmc.core.registry.features.FeaturesRegistry;
import fr.openmc.core.registry.hooks.HooksRegistry;
import fr.openmc.core.registry.items.CustomItemRegistry;
import fr.openmc.core.registry.lootboxes.CustomLootboxRegistry;
import fr.openmc.core.registry.loottable.CustomLootTableRegistry;
import fr.openmc.core.registry.mobs.CustomMobRegistry;
import fr.openmc.core.registry.regions.CustomRegionRegistry;
import fr.openmc.core.registry.structures.CustomStructureRegistry;
import fr.openmc.core.registry.worldtemplates.WorldTemplateRegistry;
import fr.openmc.riftengine.api.registry.scanner.ScannerRegistry;

import java.util.ArrayList;
import java.util.List;

public class OMCRegistry extends RegistryLoader {
    private static final OMCRegistry INSTANCE = new OMCRegistry();

    public static OMCRegistry getInstance() {
        return INSTANCE;
    }

    // * Registre globaux
    public static FeaturesRegistry FEATURES;
    public static HooksRegistry HOOKS;

    public static CustomItemRegistry CUSTOM_ITEMS;
    public static CustomMobRegistry CUSTOM_MOBS;
    public static CustomEnchantmentRegistry CUSTOM_ENCHANTS;
    public static CustomLootTableRegistry CUSTOM_LOOT_TABLES;
    public static CustomAmbientRegistry CUSTOM_AMBIENTS;
    public static CustomLootboxRegistry CUSTOM_LOOTBOXES;
    public static CustomStructureRegistry CUSTOM_STRUCTURES;
    public static CustomRegionRegistry CUSTOM_REGIONS;
    public static WorldTemplateRegistry WORLD_TEMPLATES;

    // * Registres internes
    public static ScannerRegistry SCANNERS;

    @Override
    protected List<RegistryContext> getContexts() {
        return new ArrayList<>(List.of(
            new RegistryContext(
                    () -> HOOKS = new HooksRegistry(),
                    RegistryLoadingType.RUNTIME),
            new RegistryContext(
                    () -> CUSTOM_ITEMS = new CustomItemRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(
                    () -> CUSTOM_ENCHANTS = new CustomEnchantmentRegistry(),
                    RegistryLoadingType.BOOTSTRAP, RegistryLoadingType.AFTER_IA),
            new RegistryContext(
                    () -> DreamRegistry.DREAM_ITEM = new DreamItemRegistry(),
                    RegistryLoadingType.BOOTSTRAP),
            new RegistryContext(
                    () -> CUSTOM_LOOT_TABLES = new CustomLootTableRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(
                    () -> CUSTOM_AMBIENTS = new CustomAmbientRegistry(),
                    RegistryLoadingType.BOOTSTRAP, RegistryLoadingType.RUNTIME, RegistryLoadingType.NOT_LOADED_UNIT_TEST),
            new RegistryContext(
                    () -> CUSTOM_LOOTBOXES = new CustomLootboxRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(() -> CUSTOM_MOBS = new CustomMobRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(() -> CUSTOM_STRUCTURES = new CustomStructureRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(() -> WORLD_TEMPLATES = new WorldTemplateRegistry(),
                    RegistryLoadingType.BOOTSTRAP, RegistryLoadingType.RUNTIME),
            new RegistryContext(() -> CUSTOM_REGIONS = new CustomRegionRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(
                    () -> FEATURES = new FeaturesRegistry(),
                    RegistryLoadingType.RUNTIME, RegistryLoadingType.AFTER_IA),
            new RegistryContext(
                    () -> SCANNERS = new ScannerRegistry(),
                    RegistryLoadingType.RUNTIME)
        ));
    }
}
