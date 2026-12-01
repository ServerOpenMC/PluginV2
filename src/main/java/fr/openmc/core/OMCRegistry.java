package fr.openmc.core;

import fr.openmc.core.features.chatanimations.ChatAnimationLootTableRegistry;
import fr.openmc.core.features.city.CityFeaturesRegistry;
import fr.openmc.core.features.dream.contents.DreamFeaturesRegistry;
import fr.openmc.core.features.dream.contents.DreamItemRegistry;
import fr.openmc.core.features.dream.contents.DreamLootTableRegistry;
import fr.openmc.core.features.dream.contents.DreamMobsRegistry;
import fr.openmc.core.features.events.contents.christmas.ChristmasFeaturesRegistry;
import fr.openmc.core.features.events.contents.dailyevents.DailyEventsRegistry;
import fr.openmc.core.features.events.contents.deposit.DepositEventsRegistry;
import fr.openmc.core.features.events.contents.halloween.HalloweenFeaturesRegistry;
import fr.openmc.core.features.events.contents.weeklyevents.WeeklyEventsRegistry;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.ContestFeaturesRegistry;
import fr.openmc.core.features.friend.FriendsFeaturesRegistry;
import fr.openmc.core.features.homes.HomeFeaturesRegistry;
import fr.openmc.core.features.quests.QuestsFeatureRegistry;
import fr.openmc.core.features.shops.ShopFeaturesRegistry;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.registries.LifecycleRegistry;
import fr.openmc.core.lifecycle.registries.RegistryContext;
import fr.openmc.core.lifecycle.registries.RegistryLoadingType;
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
import io.papermc.paper.plugin.bootstrap.BootstrapContext;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public final class OMCRegistry {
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

    // * Registre des features
    public static WeeklyEventsRegistry WEEKLY_EVENTS;
    public static DailyEventsRegistry DAILY_EVENTS;
    public static DepositEventsRegistry DEPOSIT_EVENTS;

    // * Registres internes
    public static ScannerRegistry SCANNERS;

    // ** Registre concernant la feature des animations dans le chat
    public static ChatAnimationLootTableRegistry CHAT_ANIMATION_LOOT_TABLE;

    // ** Registre concernant la feature de la Dimension des reves
    public static DreamFeaturesRegistry DREAM_FEATURES;
    public static DreamItemRegistry DREAM_ITEM;
    public static DreamMobsRegistry DREAM_MOB;
    public static DreamLootTableRegistry DREAM_LOOT_TABLE;

    // * Registre concernant la feature des villes
    public static CityFeaturesRegistry CITY_FEATURES;

    // * Registre concernant la feature des contests
    public static ContestFeaturesRegistry CONTEST_FEATURES;

    // * Registre concernant la feature de noel
    public static ChristmasFeaturesRegistry CHRISTMAS_FEATURES;

    // * Registre concernant la feature d'halloween
    public static HalloweenFeaturesRegistry HALLOWEEN_FEATURES;

    // * Registre concernant la feature des homes
    public static HomeFeaturesRegistry HOME_FEATURES;

    // * Registre concernant la feature des villes
    public static FriendsFeaturesRegistry FRIEND_FEATURES;

    // * Registre concernant la feature des quests
    public static QuestsFeatureRegistry QUEST_FEATURES;

    // * Registre concernant la feature des shops
    public static ShopFeaturesRegistry SHOP_FEATURES;

    private static final List<LifecycleRegistry> LOADED = new ArrayList<>();

    private static final List<RegistryContext> ALL = new ArrayList<>(List.of(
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
                    () -> OMCRegistry.DREAM_ITEM = new DreamItemRegistry(),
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
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(() -> WORLD_TEMPLATES = new WorldTemplateRegistry(),
                    RegistryLoadingType.BOOTSTRAP, RegistryLoadingType.RUNTIME),
            new RegistryContext(() -> DEPOSIT_EVENTS = new DepositEventsRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(() -> CUSTOM_REGIONS = new CustomRegionRegistry(),
                    RegistryLoadingType.AFTER_IA),
            new RegistryContext(
                    () -> FEATURES = new FeaturesRegistry(),
                    RegistryLoadingType.RUNTIME, RegistryLoadingType.AFTER_IA),
            new RegistryContext(
                    () -> SCANNERS = new ScannerRegistry(),
                    RegistryLoadingType.RUNTIME)
    ));

    private OMCRegistry() {}

    public static void bootstrapAll(BootstrapContext context) {
        for (RegistryContext ctx : OMCRegistry.ALL) {
            if (!ctx.has(RegistryLoadingType.BOOTSTRAP)) continue;

            LifecycleRegistry r = null;
            try {
                r = load(ctx);
                r.bootstrap(context);
            } catch (Throwable e) {
                OMCLogger.errorFormatted("Erreur lors du chargement du registre '{}' lors du bootstrap", r.getClass().getSimpleName());
                OMCLogger.error(e.getMessage());
            }
            OMCLogger.successFormatted("Registre {} chargé pendant le bootstrap", r.getClass().getSimpleName());
        }
    }

    public static void initAll() {
        for (RegistryContext ctx : OMCRegistry.ALL) {
            if (!ctx.has(RegistryLoadingType.RUNTIME)) continue;
            if (ctx.has(RegistryLoadingType.NOT_LOADED_UNIT_TEST) && OMCPlugin.isUnitTestVersion()) continue;

            LifecycleRegistry r = load(ctx);

            try {
                if (r instanceof HasListeners hasListeners)
                OMCPlugin.registerEvents(hasListeners.getListeners());

                if (r instanceof HasCommands hasCommands)
                    for (Object command : hasCommands.getCommands()) {
                        CommandsManager.getHandler().register(command);
                    }

                r.init();
            } catch (Throwable e) {
                OMCLogger.errorFormatted("Erreur lors du chargement du registre '{}' lors du runtime", r.getClass().getSimpleName());
                OMCLogger.error(e.getMessage());
            }
            OMCLogger.successFormatted("Registre {} chargé pendant le runtime", r.getClass().getSimpleName());
        }
    }

    public static void postInitAll() {
        for (RegistryContext ctx : OMCRegistry.ALL) {
            if (!ctx.has(RegistryLoadingType.AFTER_IA)) continue;
            if (ctx.has(RegistryLoadingType.NOT_LOADED_UNIT_TEST) && OMCPlugin.isUnitTestVersion()) continue;

            LifecycleRegistry r = null;

            try {
                r = load(ctx);

                if (r instanceof HasListeners hasListeners)
                    OMCPlugin.registerEvents(hasListeners.getListeners());

                if (r instanceof HasCommands hasCommands)
                    for (Object command : hasCommands.getCommands()) {
                        CommandsManager.getHandler().register(command);
                    }

                r.postInit();
            } catch (Throwable e) {
                OMCLogger.errorFormatted("Erreur lors du chargement du registre '{}' lors du bootstrap", r.getClass().getSimpleName());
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
        return load(ctx.get());
    }

    public static LifecycleRegistry load(LifecycleRegistry registry) {
        if (!LOADED.contains(registry)) LOADED.add(registry);
        return registry;
    }
}
