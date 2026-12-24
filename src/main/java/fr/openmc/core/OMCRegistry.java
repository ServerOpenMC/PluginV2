package fr.openmc.core;

import fr.openmc.core.bootstrap.features.types.HasListeners;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.bootstrap.registries.LifecycleRegistry;
import fr.openmc.core.bootstrap.registries.RegistryContext;
import fr.openmc.core.bootstrap.registries.RegistryLoadingType;
import fr.openmc.core.features.events.contents.dailyevents.DailyEventsRegistry;
import fr.openmc.core.features.events.contents.deposit.DepositEventsRegistry;
import fr.openmc.core.features.events.contents.weeklyevents.WeeklyEventsRegistry;
import fr.openmc.core.hooks.WorldEditHook;
import fr.openmc.core.registry.ambient.CustomAmbientRegistry;
import fr.openmc.core.registry.enchantments.CustomEnchantmentRegistry;
import fr.openmc.core.registry.items.CustomItemRegistry;
import fr.openmc.core.registry.lootboxes.CustomLootboxRegistry;
import fr.openmc.core.registry.loottable.CustomLootTableRegistry;
import fr.openmc.core.registry.mobs.CustomMobRegistry;
import fr.openmc.core.registry.regions.CustomRegionRegistry;
import fr.openmc.core.registry.structures.CustomStructureRegistry;
import fr.openmc.core.registry.worldtemplates.WorldTemplateRegistry;
import fr.openmc.riftengine.api.registry.scanner.ScannerRegistry;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public final class OMCRegistry {
    // * Registre globaux
    public static CustomItemRegistry CUSTOM_ITEMS;
    public static CustomMobRegistry CUSTOM_MOBS;
    public static CustomEnchantmentRegistry CUSTOM_ENCHANTS;
    public static CustomLootTableRegistry CUSTOM_LOOT_TABLES;
    public static CustomAmbientRegistry CUSTOM_AMBIENTS;
    public static CustomLootboxRegistry CUSTOM_LOOTBOXES;
    public static CustomStructureRegistry CUSTOM_STRUCTURES;
    public static CustomRegionRegistry CUSTOM_REGIONS;
    public static WorldTemplateRegistry WORLD_TEMPLATES;

    // * Registre des features
    public static WeeklyEventsRegistry WEEKLY_EVENTS;
    public static DailyEventsRegistry DAILY_EVENTS;
    public static DepositEventsRegistry DEPOSIT_EVENTS;

    // * Registres internes
    public static ScannerRegistry SCANNERS;

    private static final List<LifecycleRegistry> LOADED = new ArrayList<>();

    private static final List<RegistryContext> ALL = List.of(
            new RegistryContext(
                    () -> CUSTOM_ITEMS = new CustomItemRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(
                    () -> CUSTOM_ENCHANTS = new CustomEnchantmentRegistry(),
                    RegistryLoadingType.BOOTSTRAP, RegistryLoadingType.AFTER_IA),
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
                    WorldEditHook::isEnable,
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(() -> WORLD_TEMPLATES = new WorldTemplateRegistry(),
                    RegistryLoadingType.BOOTSTRAP, RegistryLoadingType.RUNTIME),
            new RegistryContext(() -> WEEKLY_EVENTS = new WeeklyEventsRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(() -> DAILY_EVENTS = new DailyEventsRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(() -> DEPOSIT_EVENTS = new DepositEventsRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(() -> CUSTOM_REGIONS = new CustomRegionRegistry(),
                    WorldEditHook::isEnable,
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(
                    () -> SCANNERS = new ScannerRegistry(),
                    RegistryLoadingType.RUNTIME)
    );

    private OMCRegistry() {}

    public static void bootstrapAll(BootstrapContext context) {
        for (RegistryContext ctx : OMCRegistry.ALL) {
            if (isNotTyped(ctx, RegistryLoadingType.BOOTSTRAP)) continue;
            if (!ctx.condition().getAsBoolean()) continue;

            LifecycleRegistry r = null;
            try {
                r = load(ctx);
                r.bootstrap(context);
            } catch (IOException e) {
                OMCLogger.errorFormatted("Erreur lors du chargement du registre lors du bootstrap");
                OMCLogger.error(e.getMessage());
            }
            OMCLogger.successFormatted("Registre {} chargé pendant le bootstrap", r.getClass().getSimpleName());
        }
    }

    public static void initAll() {
        for (RegistryContext ctx : OMCRegistry.ALL) {
            if (isTyped(ctx, RegistryLoadingType.NOT_LOADED_UNIT_TEST) && OMCPlugin.isUnitTestVersion()) continue;
            if (isNotTyped(ctx, RegistryLoadingType.RUNTIME)) continue;
            if (!ctx.condition().getAsBoolean()) continue;

            LifecycleRegistry r = null;
            try {
                r = load(ctx);

                if (r instanceof HasListeners hasListeners)
                    OMCPlugin.registerEvents(hasListeners.getListeners());

                r.init();
            } catch (Exception e) {
                OMCLogger.errorFormatted("Erreur lors du chargement du registre lors du runtime");
                OMCLogger.error(e.getMessage());
            }
            OMCLogger.successFormatted("Registre {} chargé pendant le runtime", r.getClass().getSimpleName());
        }
    }

    public static void postInitAll() {
        for (RegistryContext ctx : OMCRegistry.ALL) {
            if (isTyped(ctx, RegistryLoadingType.NOT_LOADED_UNIT_TEST) && OMCPlugin.isUnitTestVersion()) continue;
            if (isNotTyped(ctx, RegistryLoadingType.AFTER_IA)) continue;
            if (!ctx.condition().getAsBoolean()) continue;

            LifecycleRegistry r = null;

            try {
                r = load(ctx);

                if (r instanceof HasListeners hasListeners)
                    OMCPlugin.registerEvents(hasListeners.getListeners());

                r.postInit();
            } catch (Exception e) {
                OMCLogger.errorFormatted("Erreur lors du chargement du registre apres ItemsAdder");
                OMCLogger.error(e.getMessage());
            }

            OMCLogger.successFormatted("Registre {} chargé après ItemsAdder", r.getClass().getSimpleName());
        }
    }

    public static void stopAll() {
        for (LifecycleRegistry r : LOADED) {
            r.stop();
            OMCLogger.successFormatted("Registre {} stoppé", r.getClass().getSimpleName());
        }
        LOADED.clear();
    }

    private static LifecycleRegistry load(RegistryContext ctx) {
        LifecycleRegistry registry = ctx.registry().get();
        LOADED.add(registry);
        return registry;
    }

    private static boolean isNotTyped(RegistryContext ctx, RegistryLoadingType type) {
        return Arrays.stream(ctx.loadingTypes()).noneMatch(t -> t == type);
    }

    private static boolean isTyped(RegistryContext ctx, RegistryLoadingType type) {
        return Arrays.stream(ctx.loadingTypes()).anyMatch(t -> t == type);
    }
}
