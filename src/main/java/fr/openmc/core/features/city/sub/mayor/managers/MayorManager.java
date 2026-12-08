package fr.openmc.core.features.city.sub.mayor.managers;

import com.j256.ormlite.stmt.DeleteBuilder;
import fr.openmc.api.cooldown.DynamicCooldownManager;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.city.CityManager;
import fr.openmc.core.features.city.models.CityPermission;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.city.sub.mayor.ElectionType;
import fr.openmc.core.features.city.sub.mayor.commands.AdminMayorCommands;
import fr.openmc.core.features.city.sub.mayor.commands.MayorCommands;
import fr.openmc.core.features.city.sub.mayor.listeners.JoinListener;
import fr.openmc.core.features.city.sub.mayor.listeners.PhaseListener;
import fr.openmc.core.features.city.sub.mayor.listeners.UrneListener;
import fr.openmc.core.features.city.sub.mayor.models.*;
import fr.openmc.core.features.city.sub.mayor.perks.PerkUtils;
import fr.openmc.core.features.city.sub.mayor.perks.Perks;
import fr.openmc.core.features.city.sub.mayor.perks.basic.*;
import fr.openmc.core.features.city.sub.mayor.perks.event.*;
import fr.openmc.core.features.city.sub.milestone.rewards.FeaturesRewards;
import fr.openmc.core.hooks.FancyNpcsHook;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.db.DBTable;
import fr.openmc.core.lifecycle.interfaces.db.HasDatabase;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.utils.cache.CacheOfflinePlayer;
import fr.openmc.core.utils.text.messages.TranslationManager;
import lombok.Getter;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class MayorManager extends Feature implements HasListeners, HasCommands, HasDatabase {
    private final DynamicCooldownManager dynamicCooldownManager = OMCRegistry.FEATURES.DYNAMIC_COOLDOWN.get();

    private final CityManager cityManager;
    public final MayorNPCManager mayorNPCManager;
    private final FancyNpcsHook fancyNpcsHook;

    public static final int MEMBER_REQUEST_ELECTION = 3;

    private static final List<NamedTextColor> LIST_MAYOR_COLOR = List.of(
            NamedTextColor.RED, NamedTextColor.GOLD, NamedTextColor.YELLOW, NamedTextColor.GREEN,
            NamedTextColor.DARK_GREEN, NamedTextColor.BLUE, NamedTextColor.AQUA, NamedTextColor.DARK_BLUE,
            NamedTextColor.DARK_PURPLE, NamedTextColor.LIGHT_PURPLE, NamedTextColor.WHITE,
            NamedTextColor.GRAY, NamedTextColor.DARK_GRAY);

    @Getter
    private MayorPhase mayorPhase;
    @Getter
    private final Map<UUID, Mayor> cityMayor = new HashMap<>();
    @Getter
    private final Map<UUID, CityLaw> cityLaws = new HashMap<>();
    @Getter
    private final Map<UUID, List<MayorCandidate>> cityElections = new HashMap<>();
    @Getter
    private final Map<UUID, List<MayorVote>> playerVote = new HashMap<>();

    private final Random random = ThreadLocalRandom.current();

    public MayorManager(CityManager cityManager, FancyNpcsHook fancyNpcsHook) {
        this.cityManager = cityManager;
        this.fancyNpcsHook = fancyNpcsHook;
        this.mayorNPCManager = new MayorNPCManager(fancyNpcsHook);
    }

    @Override
    public void onEnable() {
        // LISTENERS
        new PhaseListener(this, OMCPlugin.getInstance());

        this.loadMayorConstant();
        this.loadCityMayors();
        this.loadMayorCandidates();
        this.loadPlayersVote();
        this.loadCityLaws();
    }

    @Override
    public void onDisable() {
        this.saveMayorConstant();
        this.savePlayersVote();
        this.saveMayorCandidates();
        this.saveCityMayors();
        this.saveCityLaws();
    }

    private final DBTable<Mayor, String> mayorsTable = DBTable.of(Mayor.class);
    private final DBTable<MayorCandidate, UUID> candidatesTable = DBTable.of(MayorCandidate.class);
    private final DBTable<MayorVote, UUID> votesTable = DBTable.of(MayorVote.class);
    private final DBTable<CityLaw, String> lawsTable = DBTable.of(CityLaw.class);
    private final DBTable<MayorConstant, Integer> constantsTable = DBTable.of(MayorConstant.class);

    @Override
    public List<DBTable<?, ?>> getTables() {
        return List.of(mayorsTable, candidatesTable, votesTable, lawsTable, constantsTable);
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new MayorCommands(),
                new AdminMayorCommands()
        );
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                () -> new JoinListener(this),
                RagePerk::new,
                MinerPerk::new,
                MascotFriendlyPerk::new,
                () -> new DemonFruitPerk(this),
                CityHunterPerk::new,
                AyweniterPerk::new,
                GPSTrackerPerk::new,
                () -> new SymbiosisPerk(),
                ImpotCollection::new,
                () -> new AgriculturalEssorPerk(this),
                () -> new MineralRushPerk(this),
                MilitaryDissuasion::new,
                IdyllicRain::new,
                () -> new UrneListener(fancyNpcsHook, this),
                () -> this.mayorNPCManager
        );
    }

    // Load and Save Data Methods
    public void loadMayorConstant() {
        List<MayorConstant> constants = constantsTable.loadList();
        MayorConstant constant = constants.isEmpty() ? null : constants.getFirst();
        if (constant == null) {
            constant = new MayorConstant(MayorPhase.OPEN_ELECTION);

            try {
                constantsTable.create(constant);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        if (!constant.getPhase().equals(MayorPhase.OPEN_ELECTION) && !constant.getPhase().equals(MayorPhase.MAYOR_ELECTED)) {
            mayorPhase = MayorPhase.OPEN_ELECTION;
        } else {
            mayorPhase = constant.getPhase();
        }
    }

    public void saveMayorConstant() {
        try {
            if (!mayorPhase.equals(MayorPhase.OPEN_ELECTION) && !mayorPhase.equals(MayorPhase.MAYOR_ELECTED)) {
                mayorPhase = MayorPhase.OPEN_ELECTION;
            }

            constantsTable.createOrUpdate(new MayorConstant(mayorPhase));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void loadCityMayors() {
        cityMayor.clear();
        cityMayor.putAll(mayorsTable.loadMap(Mayor::getCityUUID));
    }

    public void saveCityMayors() {
        mayorsTable.saveMap(cityMayor);
        cityMayor.clear();
    }

    public void loadMayorCandidates() {
        cityElections.clear();
        cityElections.putAll(candidatesTable.loadMapList(MayorCandidate::getCityUUID));
    }

    public void saveMayorCandidates() {
        candidatesTable.saveMapList(cityElections);
        cityElections.clear();
    }

    public void loadPlayersVote() {
        playerVote.clear();
        playerVote.putAll(votesTable.loadMapList(MayorVote::getCityUUID));
    }

    public void savePlayersVote() {
        votesTable.saveMapList(playerVote);
        playerVote.clear();
    }

    public void loadCityLaws() {
        cityLaws.clear();
        cityLaws.putAll(lawsTable.loadMap(CityLaw::getCityUUID));
    }

    public void saveCityLaws() {
        lawsTable.saveMap(cityLaws);
        cityLaws.clear();
    }

    public void removeCity(City city) throws SQLException {
        DeleteBuilder<Mayor, String> mayorsDelete = mayorsTable.deleteBuilder();
        mayorsDelete.where().eq("city_uuid", city.getUniqueId());
        mayorsTable.delete(mayorsDelete.prepare());
        cityMayor.remove(city.getUniqueId());

        DeleteBuilder<MayorCandidate, UUID> candidatesDelete = candidatesTable.deleteBuilder();
        candidatesDelete.where().eq("city_uuid", city.getUniqueId());
        candidatesTable.delete(candidatesDelete.prepare());
        cityElections.remove(city.getUniqueId());

        DeleteBuilder<MayorVote, UUID> votesDelete = votesTable.deleteBuilder();
        votesDelete.where().eq("city_uuid", city.getUniqueId());
        votesTable.delete(votesDelete.prepare());
        playerVote.remove(city.getUniqueId());

        DeleteBuilder<CityLaw, String> lawsDelete = lawsTable.deleteBuilder();
        lawsDelete.where().eq("city_uuid", city.getUniqueId());
        lawsTable.delete(lawsDelete.prepare());
        cityLaws.remove(city.getUniqueId());
    }

    // setup elections
    public void initOpenElectionPhase() {
        // ---OUVERTURE DES ELECTIONS---
        mayorPhase = MayorPhase.OPEN_ELECTION;

        dynamicCooldownManager.clear("city:agricultural_essor");
        dynamicCooldownManager.clear("city:mineral_rush");

        // On vide toutes les tables
        Bukkit.getScheduler().runTaskAsynchronously(OMCPlugin.getInstance(), () -> {
            mayorsTable.clearTable();
            candidatesTable.clearTable();
            votesTable.clearTable();
        });

        Map<UUID, Mayor> copyCityMayor = new HashMap<>(cityMayor);
        cityMayor.clear();
        cityElections.clear();
        playerVote.clear();
        for (City city : cityManager.getCities()) {
            if (!FeaturesRewards.hasUnlockFeature(city, FeaturesRewards.Feature.MAYOR)) continue;

            initCityPhase1(city, copyCityMayor);
        }

        mayorNPCManager.updateAllNPCS();

        Bukkit.broadcast(TranslationManager.translation("feature.city.mayor.broadcast.phase1"));
    }

    public void initElectedMayorPhase() {
        OMCLogger.debug("MAYOR - INIT PHASE 2");
        mayorPhase = MayorPhase.MAYOR_ELECTED;

        // TRAITEMENT DE CHAQUE VILLE - Complexité de O(n log(n))
        for (City city : cityManager.getCities()) {
            if (!FeaturesRewards.hasUnlockFeature(city, FeaturesRewards.Feature.MAYOR)) continue;

            initCityPhase2(city);
        }

        mayorNPCManager.updateAllNPCS();

        Bukkit.broadcast(TranslationManager.translation("feature.city.mayor.broadcast.phase2"));
    }

    public void initCityPhase1(City city, Map<UUID, Mayor> copyCityMayor) {
        // PERKS INIT
        if (copyCityMayor != null) {
            for (UUID uuid : city.getMembers()) {
                OfflinePlayer offlinePlayer = CacheOfflinePlayer.getOfflinePlayer(uuid);
                if (offlinePlayer.isOnline()) {
                    Player player = offlinePlayer.getPlayer();

                    if (player == null) continue;

                    Mayor oldMayor = copyCityMayor.get(city.getUniqueId());

                    // Fou de Rage
                    if (PerkUtils.hasPerk(oldMayor, Perks.FOU_DE_RAGE.getId())) {
                        player.removePotionEffect(PotionEffectType.STRENGTH);
                        player.removePotionEffect(PotionEffectType.RESISTANCE);
                    }

                    // Mineur Dévoué
                    if (PerkUtils.hasPerk(oldMayor, Perks.MINER.getId())) {
                        MinerPerk.updatePlayerEffects(player);
                    }

                    // Mascotte de Compagnie
                    if (PerkUtils.hasPerk(oldMayor, Perks.MASCOTS_FRIENDLY.getId())) {
                        MascotFriendlyPerk.updatePlayerEffects(player);
                    }

                    // Fruit du Démon
                    if (PerkUtils.hasPerk(oldMayor, Perks.FRUIT_DEMON.getId())) {
                        DemonFruitPerk.removeReachBonus(player);
                    }
                }
            }
        }

        if (city.getMembers().size() >= MEMBER_REQUEST_ELECTION) {
            createMayor(null, null, city, null, null, null, null, ElectionType.ELECTION);
        }
        createMayor(null, null, city, null, null, null, null, ElectionType.OWNER_CHOOSE);
    }

    public void initCityPhase2(City city) {
        OMCLogger.debug("- City : {}", city.getName());
        runSetupMayor(city);

        for (UUID uuid : city.getMembers()) {
            OfflinePlayer offlinePlayer = CacheOfflinePlayer.getOfflinePlayer(uuid);
            if (offlinePlayer.isOnline()) {
                Player player = offlinePlayer.getPlayer();
                if (player == null) continue;
                // Mineur Dévoué
                if (PerkUtils.hasPerk(city.getMayor(), Perks.MINER.getId())) {
                    MinerPerk.updatePlayerEffects(player);
                }

                // Mascotte de Compagnie
                if (PerkUtils.hasPerk(city.getMayor(), Perks.MASCOTS_FRIENDLY.getId())) {
                    MascotFriendlyPerk.updatePlayerEffects(player);
                }

                // Fruit du Démon
                if (PerkUtils.hasPerk(city.getMayor(), Perks.FRUIT_DEMON.getId())) {
                    DemonFruitPerk.applyReachBonus(player);
                }

                // Fou de Rage
                if (PerkUtils.hasPerk(city.getMayor(), Perks.FOU_DE_RAGE.getId())) {
                    City locCity = City.of(player.getLocation());
                    RagePerk.updateEffect(locCity, player);
                }
            }
        }
    }

    /**
     * Create a new mayor for the city with the given perks and color.
     *
     * @param city The city to update mayor
     */
    public void runSetupMayor(City city) {
        UUID ownerUUID = city.getPlayerWithPermission(CityPermission.OWNER);
        String ownerName = CacheOfflinePlayer.getOfflinePlayer(ownerUUID).getName();
        Mayor mayor = city.getMayor();

        if (city.getElectionType() == ElectionType.OWNER_CHOOSE) {
            // si maire n'a pas choisis les perks
            if ((mayor.getIdPerk1() == 0) && (mayor.getIdPerk2() == 0) && (mayor.getIdPerk3() == 0)) {
                NamedTextColor color = getRandomMayorColor();
                List<Perks> perks = PerkUtils.getRandomPerksAll(city);
                if (perks.size() < 3) {
                    OMCLogger.warn(
                            "No unlocked mayor perks combination found for city {} (OWNER_CHOOSE)",
                            city.getName()
                    );
                    return;
                }
                createMayor(ownerName, ownerUUID, city, perks.get(0), perks.get(1), perks.get(2), color,
                        ElectionType.OWNER_CHOOSE);
            }
        } else {
            if (cityElections.containsKey(city.getUniqueId())) { // s'il y a des maires qui se sont présenté
                List<MayorCandidate> candidates = cityElections.get(city.getUniqueId());

                // Code fait avec ChatGPT pour avoir une complexité de O(n log(n)) au lieu de
                // 0(n²)
                PriorityQueue<MayorCandidate> candidateQueue = new PriorityQueue<>(
                        Comparator.comparingInt(MayorCandidate::getVote).reversed());
                candidateQueue.addAll(candidates);

                MayorCandidate electedMayor = candidateQueue.peek();

                Perks perk1;
                if (mayor == null || (mayor.getIdPerk1() == 0)) {
                    perk1 = PerkUtils.getRandomPerkEvent(city);
                } else {
                    perk1 = PerkUtils.getPerkById(mayor.getIdPerk1());
                }
                Perks perk2 = PerkUtils.getPerkById(electedMayor.getIdChoicePerk2());
                Perks perk3 = PerkUtils.getPerkById(electedMayor.getIdChoicePerk3());

                createMayor(electedMayor.getName(), electedMayor.getCandidateUUID(), city, perk1, perk2, perk3,
                        electedMayor.getCandidateColor(), ElectionType.ELECTION);

            } else {
                // personne s'est présenté, owner = maire
                NamedTextColor color = getRandomMayorColor();
                List<Perks> perks = PerkUtils.getRandomPerksBasic(city);
                  Perks perk1;
                  if (mayor == null || (mayor.getIdPerk1() == 0)) {
                      perk1 = PerkUtils.getRandomPerkEvent(city);
                  } else {
                      perk1 = PerkUtils.getPerkById(mayor.getIdPerk1());
                  }

                if (perk1 == null || perks.size() < 2) {
                    OMCLogger.warn(
                            "Unable to select unlocked mayor perks for city {} (ELECTION)",
                            city.getName()
                    );
                    return;
                }

                createMayor(ownerName, ownerUUID, city, perk1, perks.get(0),
                          perks.get(1), color, ElectionType.ELECTION);

            }
        }

        Bukkit.getScheduler().runTaskAsynchronously(OMCPlugin.getInstance(), () -> {
            try {
                DeleteBuilder<MayorCandidate, UUID> candidatesDelete = candidatesTable.deleteBuilder();
                candidatesDelete.where().eq("city_uuid", city.getUniqueId());
                candidatesTable.delete(candidatesDelete.prepare());

                DeleteBuilder<MayorVote, UUID> votesDelete = votesTable.deleteBuilder();
                votesDelete.where().eq("city_uuid", city.getUniqueId());
                votesTable.delete(votesDelete.prepare());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
        
        // on supprime donc les elections de la ville avec laquelle le maire a été élu
        cityElections.remove(city.getUniqueId());
        // on supprime donc les votes de la ville avec laquelle le maire a été élu
        playerVote.remove(city.getUniqueId());
    }

    /**
     * Create a new candidate for the city with the given perks and color.
     *
     * @param city      The city to add a candidate
     * @param candidate The candidate to add
     */
    public void createCandidate(City city, MayorCandidate candidate) {
        List<MayorCandidate> candidates = cityElections.computeIfAbsent(city.getUniqueId(), key -> new ArrayList<>());

        candidates.add(candidate);
    }

    /**
     * Get the candidate for the player in the city.
     *
     * @param playerUUID The playerUUID to get a candidate
     */
    public MayorCandidate getCandidate(UUID playerUUID) {
        for (List<MayorCandidate> candidates : cityElections.values()) {
            for (MayorCandidate candidate : candidates) {
                if (candidate.getCandidateUUID().equals(playerUUID)) {
                    return candidate;
                }
            }
        }

        return null;
    }

    /**
     * Has the player candidated for the city.
     *
     * @param player The player to check
     */
    public boolean hasCandidated(Player player) {
        City playerCity = City.ofPlayer(player);

        if (cityElections.get(playerCity.getUniqueId()) == null)
            return false;

        return cityElections.get(playerCity.getUniqueId())
                .stream()
                .anyMatch(candidate -> candidate.getCandidateUUID().equals(player.getUniqueId()));
    }

    /**
     * Remove the player from the vote list.
     *
     * @param player The player to remove a vote
     */
    public void removeVotePlayer(Player player) {
        playerVote.forEach((city, votes) -> votes.removeIf(vote -> vote.getVoterUUID().equals(player.getUniqueId())));
    }

    /**
     * Vote a candidate for the player in the city.
     *
     * @param playerCity The city where player are
     * @param player     The player who votes
     * @param candidate  The candidate to vote
     */
    public void voteCandidate(City playerCity, Player player, MayorCandidate candidate) {
        candidate.setVote(candidate.getVote() + 1);
        List<MayorVote> votes = playerVote.computeIfAbsent(playerCity.getUniqueId(), key -> new ArrayList<>());

        votes.add(new MayorVote(playerCity.getUniqueId(), player.getUniqueId(), candidate));
    }

    /**
     * Check if the player has voted for the city.
     *
     * @param player The player to check
     */
    public boolean hasVoted(Player player) {
        City playerCity = City.ofPlayer(player);

        if (playerVote.get(playerCity.getUniqueId()) == null)
            return false;

        return playerVote.get(playerCity.getUniqueId())
                .stream()
                .anyMatch(mayorVote -> mayorVote.getVoterUUID().equals(player.getUniqueId()) && mayorVote.getCandidateUUID() != null);
    }

    /**
     * Get the player vote for the city.
     *
     * @param player The player to get a vote
     */
    public MayorCandidate getPlayerVote(Player player) {
        for (List<MayorVote> votes : playerVote.values()) {
            for (MayorVote vote : votes) {
                if (vote.getVoterUUID().equals(player.getUniqueId())) {
                    return vote.getCandidateUUID();
                }
            }
        }

        return null;
    }

    /**
     * Check if the owner has a choice perk.
     *
     * @param player The player to check
     */
    public boolean hasChoicePerkOwner(Player player) {
        City playerCity = City.ofPlayer(player);

        Mayor mayor = cityMayor.get(playerCity.getUniqueId());
        if (mayor == null)
            return false;

        return mayor.getIdPerk1() != 0;
    }

    /**
     * Set the perk for the owner.
     *
     * @param city  The city to set perk
     * @param perk1 The perk to set
     */
    public void put1Perk(City city, Perks perk1) {
        Mayor mayor = cityMayor.get(city.getUniqueId());
        if (mayor != null) {
            mayor.setIdPerk1(perk1.getId());
        } else { // au cas où meme si théoriquement c impossible
            cityMayor.put(city.getUniqueId(),
                    new Mayor(city.getUniqueId(), null, null, null, perk1.getId(), 0, 0, city.getElectionType()));
        }
    }

    /**
     * Create a new mayor for the city with the given perks and color.
     *
     * @param playerName The name of the mayor elected
     * @param playerUUID The UUID of the mayor elected
     * @param city       The city to create mayor
     * @param perk1      The first perk of the mayor
     * @param perk2      The second perk of the mayor
     * @param perk3      The third perk of the mayor
     * @param color      The color of the mayor
     * @param type       The type of the election
     */
    public void createMayor(String playerName, UUID playerUUID, City city,
                            Perks perk1, Perks perk2, Perks perk3,
                            NamedTextColor color, ElectionType type) {
        Mayor mayor = cityMayor.get(city.getUniqueId());
        int idPerk1 = perk1 != null ? perk1.getId() : 0;
        int idPerk2 = perk2 != null ? perk2.getId() : 0;
        int idPerk3 = perk3 != null ? perk3.getId() : 0;
        if (mayor != null) {
            mayor.setName(playerName);
            mayor.setMayorUUID(playerUUID);
            mayor.setMayorColor(color);
            mayor.setIdPerk1(idPerk1);
            mayor.setIdPerk2(idPerk2);
            mayor.setIdPerk3(idPerk3);
            mayor.setElectionType(city.getElectionType());
        } else { // au cas où meme si c théoriquement impossible (ont défini tous les maires à la
                 // phase 1 et on le crée quand on crée la ville)
            cityMayor.put(city.getUniqueId(),
                    new Mayor(city.getUniqueId(), playerName, playerUUID, color, idPerk1, idPerk2, idPerk3, type));
        }
    }

    /**
     * Get random mayor color from the list.
     */
    public NamedTextColor getRandomMayorColor() {
        return LIST_MAYOR_COLOR.get(random.nextInt(LIST_MAYOR_COLOR.size()));
    }

    /**
     * Create a new city law for the city with the given pvp and warp.
     *
     * @param city         The city to create law
     * @param pvp          The pvp of the city
     * @param locationWarp The warp location of the city
     */
    public void createCityLaws(City city, boolean pvp, Location locationWarp) {
        CityLaw laws = city.getLaw();
        if (laws != null) {
            laws.setPvp(pvp);
            laws.setWarp(locationWarp);
            
        } else { // au cas où meme si c théoriquement impossible (ont défini tous les maires à la
                 // phase 1 et on le crée quand on crée la ville)
            cityLaws.put(city.getUniqueId(), new CityLaw(city.getUniqueId(), pvp, locationWarp));
        }
    }
}
