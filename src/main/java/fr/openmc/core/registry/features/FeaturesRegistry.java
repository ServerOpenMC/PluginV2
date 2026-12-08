package fr.openmc.core.registry.features;

import fr.openmc.api.cooldown.DynamicCooldownManager;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.commands.utils.SpawnManager;
import fr.openmc.core.features.adminshop.AdminShopManager;
import fr.openmc.core.features.analytics.AnalyticsManager;
import fr.openmc.core.features.animations.AnimationsManager;
import fr.openmc.core.features.bits.BitsManager;
import fr.openmc.core.features.chatanimations.ChatAnimationManager;
import fr.openmc.core.features.city.CityManager;
import fr.openmc.core.features.corpse.CorpseManager;
import fr.openmc.core.features.cube.multiblocks.MultiBlockManager;
import fr.openmc.core.features.dimopener.DimensionOpenerManager;
import fr.openmc.core.features.displays.TabList;
import fr.openmc.core.features.displays.bossbar.BossbarManager;
import fr.openmc.core.features.displays.bossbar.contents.HelpConfigManager;
import fr.openmc.core.features.displays.holograms.HologramLoader;
import fr.openmc.core.features.displays.scoreboards.ScoreboardManager;
import fr.openmc.core.features.dream.DreamManager;
import fr.openmc.core.features.economy.BankManager;
import fr.openmc.core.features.economy.EconomyManager;
import fr.openmc.core.features.economy.TransactionsManager;
import fr.openmc.core.features.events.EventsManager;
import fr.openmc.core.features.events.contents.christmas.ChristmasManager;
import fr.openmc.core.features.events.contents.dailyevents.DailyEventsManager;
import fr.openmc.core.features.events.contents.deposit.DepositEventManager;
import fr.openmc.core.features.events.contents.halloween.HalloweenManager;
import fr.openmc.core.features.events.contents.opening.OpenManager;
import fr.openmc.core.features.events.contents.weeklyevents.WeeklyEventsManager;
import fr.openmc.core.features.freeze.FreezeManager;
import fr.openmc.core.features.friend.FriendManager;
import fr.openmc.core.features.homes.HomesManager;
import fr.openmc.core.features.homes.icons.HomeIconCacheManager;
import fr.openmc.core.features.itemsadder.elevator.ElevatorManager;
import fr.openmc.core.features.leaderboards.LeaderBoardManager;
import fr.openmc.core.features.mailboxes.MailboxManager;
import fr.openmc.core.features.mainmenu.MainMenu;
import fr.openmc.core.features.milestones.MilestonesManager;
import fr.openmc.core.features.privatemessage.PrivateMessageManager;
import fr.openmc.core.features.privatemessage.SocialSpyManager;
import fr.openmc.core.features.profile.ProfileManager;
import fr.openmc.core.features.quests.QuestsManager;
import fr.openmc.core.features.settings.PlayerSettingsManager;
import fr.openmc.core.features.shops.managers.ShopManager;
import fr.openmc.core.features.tickets.TicketManager;
import fr.openmc.core.features.toor.DiscordLinkManager;
import fr.openmc.core.features.tpa.TPAManager;
import fr.openmc.core.features.updates.UpdateManager;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.registries.models.registry.Registry;
import fr.openmc.core.registry.features.loading.FeatureEntry;
import fr.openmc.core.registry.features.loading.FeatureFlag;
import fr.openmc.core.registry.features.loading.FeatureLoadingType;
import fr.openmc.core.registry.structures.model.CustomStructureManager;
import fr.openmc.core.utils.text.MotdUtils;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class FeaturesRegistry extends Registry<String, Feature> {

    // * Flags pré enregistrés
    public final FeatureFlag NOT_IN_UNIT_TEST = new FeatureFlag.NotInUnitTest();
    public final FeatureFlag NEED_FANCY_NPC = new FeatureFlag.NeedApi(OMCRegistry.HOOKS.FANCY_NPCS::isEnable, "FancyNPC");
    public final FeatureFlag NEED_LUCK_PERMS = new FeatureFlag.NeedApi(OMCRegistry.HOOKS.LUCK_PERMS::isEnable, "LuckPerms");
    public final FeatureFlag NEED_ITEMS_ADDER = new FeatureFlag.NeedApi(OMCRegistry.HOOKS.ITEMS_ADDER::isEnable, "ItemsAdder");
    public final FeatureFlag NEED_PAPI = new FeatureFlag.NeedApi(OMCRegistry.HOOKS.PAPI::isEnable, "PlaceHolderAPI");
    public final FeatureFlag NEED_PROTOCOL_LIB = new FeatureFlag.NeedApi(OMCRegistry.HOOKS.PROTOCOL_LIB::isEnable, "ProtocolLib");
    public final FeatureFlag NEED_WORLD_GUARD = new FeatureFlag.NeedApi(OMCRegistry.HOOKS.WORLD_GUARD::isEnable, "WorldGuard");
    public final FeatureFlag NEED_WORLD_EDIT = new FeatureFlag.NeedApi(OMCRegistry.HOOKS.WORLD_EDIT::isEnable, "WorldEdit");
    // public final FeatureFlag NEED_BEDROCK = new FeatureFlag.NeedApi(OMCRegistry.HOOKS.BEDROCK::isEnable, "Bedrock");

    private final List<FeatureEntry<?>> declarations = new ArrayList<>();

    public final FeatureEntry<DynamicCooldownManager> DYNAMIC_COOLDOWN = declare(FeatureLoadingType.RUNTIME,
            DynamicCooldownManager::new);
    public final FeatureEntry<HologramLoader> HOLOGRAM_LOADER = declare(FeatureLoadingType.RUNTIME,
            () -> new HologramLoader(), NOT_IN_UNIT_TEST);
    public final FeatureEntry<TicketManager> TICKETS = declare(FeatureLoadingType.RUNTIME,
            () -> new TicketManager(new File(OMCPlugin.getInstance().getDataFolder(), "data/stats")));
    public final FeatureEntry<SocialSpyManager> SOCIAL_SPY = declare(FeatureLoadingType.RUNTIME,
            SocialSpyManager::new);
    public final FeatureEntry<PrivateMessageManager> PRIVATE_SPY = declare(FeatureLoadingType.RUNTIME,
            PrivateMessageManager::new);
    public final FeatureEntry<SpawnManager> SPAWN = declare(FeatureLoadingType.RUNTIME,
            SpawnManager::new);
    public final FeatureEntry<UpdateManager> UPDATE = declare(FeatureLoadingType.RUNTIME,
            UpdateManager::new);
    public final FeatureEntry<TransactionsManager> TRANSACTIONS = declare(FeatureLoadingType.RUNTIME,
            TransactionsManager::new);
    public final FeatureEntry<EconomyManager> ECONOMY = declare(FeatureLoadingType.RUNTIME,
            EconomyManager::new);
    public final FeatureEntry<BankManager> BANK = declare(FeatureLoadingType.RUNTIME,
            BankManager::new);
    public final FeatureEntry<BitsManager> BITS = declare(FeatureLoadingType.RUNTIME,
            BitsManager::new);
    public final FeatureEntry<HomesManager> HOMES = declare(FeatureLoadingType.RUNTIME,
            HomesManager::new);
    public final FeatureEntry<TPAManager> TPA = declare(FeatureLoadingType.RUNTIME,
            TPAManager::new);
    public final FeatureEntry<FreezeManager> FREEZE = declare(FeatureLoadingType.RUNTIME,
            FreezeManager::new);
    public final FeatureEntry<AnalyticsManager> ANALYTICS = declare(FeatureLoadingType.RUNTIME,
            AnalyticsManager::new);
    public final FeatureEntry<FriendManager> FRIENDS = declare(FeatureLoadingType.RUNTIME,
            FriendManager::new);
    public final FeatureEntry<TabList> TAB = declare(FeatureLoadingType.RUNTIME,
            () -> new TabList(), NOT_IN_UNIT_TEST, NEED_PROTOCOL_LIB);
    public final FeatureEntry<AdminShopManager> ADMIN_SHOP = declare(FeatureLoadingType.RUNTIME,
            AdminShopManager::new);
    public final FeatureEntry<HelpConfigManager> HELP_CONFIG = declare(FeatureLoadingType.RUNTIME,
            HelpConfigManager::new);
    public final FeatureEntry<MotdUtils> MOTD = declare(FeatureLoadingType.RUNTIME,
            MotdUtils::new);
    public final FeatureEntry<OpenManager> OPEN = declare(FeatureLoadingType.RUNTIME,
            OpenManager::new);
    public final FeatureEntry<AnimationsManager> ANIMATIONS = declare(FeatureLoadingType.RUNTIME,
            () -> new AnimationsManager(), NOT_IN_UNIT_TEST, NEED_ITEMS_ADDER);
    public final FeatureEntry<MailboxManager> MAILBOX = declare(FeatureLoadingType.RUNTIME,
            MailboxManager::new);
    public final FeatureEntry<DiscordLinkManager> DISCORD_LINK = declare(FeatureLoadingType.RUNTIME,
            DiscordLinkManager::new);
    public final FeatureEntry<CorpseManager> CORPSE = declare(FeatureLoadingType.RUNTIME,
            () -> new CorpseManager(), NEED_FANCY_NPC);
    public final FeatureEntry<PlayerSettingsManager> PLAYER_SETTINGS = declare(FeatureLoadingType.AFTER_IA,
            PlayerSettingsManager::new);
    public final FeatureEntry<ProfileManager> PROFILE = declare(FeatureLoadingType.AFTER_IA,
            ProfileManager::new);
    // todo refaire ça dans un registre ou une feature associé au regitre?
    public final FeatureEntry<CustomStructureManager> CUSTOM_STRUCTURES = declare(FeatureLoadingType.RUNTIME,
            CustomStructureManager::new, NEED_WORLD_EDIT);
    public final FeatureEntry<WeeklyEventsManager> WEEKLY_EVENTS = declare(FeatureLoadingType.RUNTIME,
            WeeklyEventsManager::new);
    public final FeatureEntry<QuestsManager> QUESTS = declare(FeatureLoadingType.AFTER_IA,
            QuestsManager::new);
    public final FeatureEntry<ShopManager> SHOP = declare(FeatureLoadingType.AFTER_IA,
            ShopManager::new);
    public final FeatureEntry<DepositEventManager> DEPOSIT_EVENT = declare(FeatureLoadingType.AFTER_IA,
            DepositEventManager::new, NEED_FANCY_NPC);
    public final FeatureEntry<HalloweenManager> HALLOWEEN = declare(FeatureLoadingType.AFTER_IA,
            HalloweenManager::new);
    public final FeatureEntry<CityManager> CITY = declare(FeatureLoadingType.AFTER_IA,
            CityManager::new);
    public final FeatureEntry<ElevatorManager> ELEVATOR = declare(FeatureLoadingType.AFTER_IA,
            () -> new ElevatorManager(), NEED_ITEMS_ADDER);
    public final FeatureEntry<DailyEventsManager> DAILY_EVENTS = declare(FeatureLoadingType.AFTER_IA,
            DailyEventsManager::new);
    public final FeatureEntry<ChristmasManager> CHRISTMAS = declare(FeatureLoadingType.AFTER_IA,
            ChristmasManager::new);
    public final FeatureEntry<ChatAnimationManager> CHAT_ANIMATIONS = declare(FeatureLoadingType.AFTER_IA,
            ChatAnimationManager::new);
    public final FeatureEntry<EventsManager> EVENTS = declare(FeatureLoadingType.AFTER_IA,
            EventsManager::new);
    public final FeatureEntry<DimensionOpenerManager> DIMENSION_OPENER = declare(FeatureLoadingType.AFTER_IA,
            DimensionOpenerManager::new);
    public final FeatureEntry<DreamManager> DREAM = declare(FeatureLoadingType.AFTER_IA,
            DreamManager::new);
    public final FeatureEntry<ScoreboardManager> SCOREBOARD = declare(FeatureLoadingType.AFTER_IA,
            () -> new ScoreboardManager(), NOT_IN_UNIT_TEST, NEED_LUCK_PERMS);
    public final FeatureEntry<MultiBlockManager> MULTIBLOCKS = declare(FeatureLoadingType.AFTER_IA,
            () -> new MultiBlockManager(), NOT_IN_UNIT_TEST);
    public final FeatureEntry<BossbarManager> BOSSBAR = declare(FeatureLoadingType.AFTER_IA,
            BossbarManager::new);
    public final FeatureEntry<MilestonesManager> MILESTONES = declare(FeatureLoadingType.AFTER_IA,
            MilestonesManager::new);
    public final FeatureEntry<LeaderBoardManager> LEADERBOARD = declare(FeatureLoadingType.AFTER_IA,
            () -> new LeaderBoardManager(), NOT_IN_UNIT_TEST);
    public final FeatureEntry<MainMenu> MAIN_MENU = declare(FeatureLoadingType.AFTER_IA,
            () -> new MainMenu(), NOT_IN_UNIT_TEST, NEED_PROTOCOL_LIB);
    public final FeatureEntry<HomeIconCacheManager> HOME_ICON_CACHE = declare(FeatureLoadingType.AFTER_IA,
            HomeIconCacheManager::new);

    private <V extends Feature> FeatureEntry<V> declare(FeatureLoadingType type, Supplier<V> supplier, FeatureFlag... flags) {
        FeatureEntry<V> entry = new FeatureEntry<>(supplier, type, flags);
        declarations.add(entry);
        return entry;
    }

    @Override
    public void bootstrap(BootstrapContext context) throws IOException {

    }

    @Override
    public void init() {
        load(FeatureLoadingType.RUNTIME);
    }

    @Override
    public void postInit() {
        load(FeatureLoadingType.AFTER_IA);
    }

    @Override
    public void stop() {
        for (Feature feature : values()) {
            feature.startDisable();
        }
    }

    @Override
    public Feature register(String id, Feature feature) {
        feature.startEnable();
        super.register(id, feature);
        return feature;
    }

    public Optional<Feature> register(FeatureEntry<?> entry) {
        if (!entry.shouldLoad()) return Optional.empty();

        Feature feature = entry.create();
        register(key(feature), feature);
        return Optional.of(feature);
    }

    public void load(FeatureLoadingType loadingType) {
        for (FeatureEntry<?> entry : declarations) {
            try {
                if (entry.getLoadingType() != loadingType) continue;
                register(entry);
            } catch (Throwable throwable) {
                OMCLogger.error("Une erreur est survenue lors du chargement des features : " + throwable.getMessage(), throwable);
            }
        }
    }

    @Override
    public String key(Feature registryObject) {
        return registryObject.getClass().getSimpleName();
    }
}
