package fr.openmc.core.features.events.contents.weeklyevents.contents.contest.managers;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.models.ContestData;
import fr.openmc.core.features.events.contents.weeklyevents.registry.WeeklyEventsRegistryLoader;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.utils.YmlUtils;
import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Gestionnaire du fichier YML de contest.
 * Permet le chargement, la sauvegarde et la modification de la configuration des trades et contests.
 */
public class TradeYMLManager extends Feature {
    private final ContestManager contestManager = WeeklyEventsRegistryLoader.WEEKLY_EVENTS.CONTEST.feature();

    private final Random random = ThreadLocalRandom.current();

    @Getter
    private File contestFile;
    @Getter
    private YamlConfiguration contestConfig;

    /**
     * Constructeur de TradeYMLManager.
     * Initialise le fichier contest.yml et charge sa configuration.
     */
    @Override
    public void onEnable() {
        contestFile = new File(OMCPlugin.getInstance().getDataFolder() + "/data", "contest.yml");
        loadContestConfig();
    }

    /**
     * Charge la configuration du fichier contest.yml.
     * Si le fichier n'existe pas, il est créé à partir de la ressource par défaut.
     */
    private void loadContestConfig() {
        if (!contestFile.exists()) {
            contestFile.getParentFile().mkdirs();
            OMCPlugin.getInstance().saveResource("data/contest.yml", false);
        }
        contestConfig = YamlConfiguration.loadConfiguration(contestFile);
    }

    /**
     * Sauvegarde la configuration actuelle dans contest.yml.
     * En cas d'erreur lors de la sauvegarde, un avertissement est loggé.
     */
    public void saveContestConfig() {
        try {
            contestConfig.save(contestFile);
        } catch (IOException e) {
            OMCLogger.warn("Failed to save contest configuration file: {}", e.getMessage(), e);
        }
    }

    /**
     * Retourne une liste de trades sélectionnés en fonction du booléen fourni.
     *
     * @param bool vrai pour récupérer les trades sélectionnés, faux sinon.
     * @return une liste de trades sous forme de Map avec les clés et valeurs correspondantes.
     */
    public List<Map<String, Object>> getTradeSelected(boolean bool) {
        List<Map<?, ?>> contestTrades = contestConfig.getMapList("contestTrades");

        List<Map<String, Object>> filteredTrades = contestTrades.stream()
                .map(YmlUtils::deepCopy)
                .filter(trade -> (boolean) trade.get("selected") == bool)
                .collect(Collectors.toList());

        Collections.shuffle(filteredTrades);
        return filteredTrades.stream().limit(12).toList();
    }

    /**
     * Met à jour le booléen "selected" d'un trade dans la configuration.
     *
     * @param bool la nouvelle valeur du booléen.
     * @param ress la ressource associée au trade à mettre à jour.
     */
    public void updateColumnBooleanFromRandomTrades(Boolean bool, String ress) {
        List<Map<?, ?>> contestTrades = contestConfig.getMapList("contestTrades");
        List<Map<String, Object>> updatedTrades = new ArrayList<>();

        for (Map<?, ?> trade : contestTrades) {
            Map<String, Object> copy = YmlUtils.deepCopy(trade);
            if (copy.get("ress").equals(ress)) {
                copy.put("selected", bool);
            }
            updatedTrades.add(copy);
        }

        contestConfig.set("contestTrades", updatedTrades);
        saveContestConfig();
    }

    /**
     * Extrait la liste des ressources à partir de la configuration.
     *
     * @return une liste de chaînes contenant les ressources (ex : NETHERITE_BLOCK).
     */
    public List<String> getRessListFromConfig() {
        FileConfiguration config = OMCPlugin.getInstance().getConfigs();
        List<Map<?, ?>> trades = config.getMapList("contestTrades");
        List<String> ressList = new ArrayList<>();

        for (Map<?, ?> tradeEntry : trades) {
            Map<String, Object> copy = YmlUtils.deepCopy(tradeEntry);
            if (copy.containsKey("ress")) {
                ressList.add(copy.get("ress").toString());
            }
        }
        return ressList;
    }

    /**
     * Met à jour le nombre de sélections pour un contest donné.
     * Incrémente la valeur de "selected" si le camp correspond.
     *
     * @param camp le nom du camp à mettre à jour.
     */
    private void updateSelected(String camp) {
        List<Map<?, ?>> contestList = contestConfig.getMapList("contestList");
        List<Map<String, Object>> updatedContestList = new ArrayList<>();

        for (Map<?, ?> contest : contestList) {
            Map<String, Object> fusionContestList = YmlUtils.deepCopy(contest);

            if (fusionContestList.get("camp1").equals(camp)) {
                Object selectedObj = fusionContestList.get("selected");
                int selected = 0;

                if (selectedObj instanceof Integer integer) {
                    selected = integer;
                } else if (selectedObj instanceof String s && s.matches("\\d+")) {
                    selected = Integer.parseInt(s);
                } else {
                    OMCLogger.warn("⚠️ Valeur inattendue pour 'selected' dans TradeYMLManager : {} (réinitialisation à 0)", selectedObj);
                }

                fusionContestList.put("selected", selected + 1);
            }

            updatedContestList.add(fusionContestList);
        }

        contestConfig.set("contestList", updatedContestList);
        saveContestConfig();
    }

    /**
     * Ajoute 1 au compte de sélection du dernier contest associé au camp fourni.
     * Ceci permet d'éviter que ce contest ne soit repioché.
     *
     * @param camps le nom du camp pour lequel la mise à jour est effectuée.
     */
    public void addOneToLastContest(String camps) {
        List<Map<?, ?>> contestList = contestConfig.getMapList("contestList");

        for (Map<?, ?> contest : contestList) {
            Map<String, Object> copy = YmlUtils.deepCopy(contest);
            if (copy.get("camp1").equals(camps)) {
                updateSelected(camps);
            }
        }
    }

    /**
     * Sélectionne aléatoirement un contest basé sur le nombre de sélections le plus faible.
     * Le contest sélectionné est assigné à {@code ContestManager.data}.
     */
    public void selectRandomlyContest() {
        List<Map<?, ?>> contestList = contestConfig.getMapList("contestList");
        List<Map<String, Object>> orderedContestList = new ArrayList<>();

        for (Map<?, ?> contest : contestList) {
            orderedContestList.add(YmlUtils.deepCopy(contest));
        }

        int minSelected = orderedContestList.stream()
                .mapToInt(c -> (int) c.get("selected"))
                .min()
                .orElse(0);

        List<Map<String, Object>> leastSelectedContests = orderedContestList.stream()
                .filter(c -> (int) c.get("selected") == minSelected)
                .toList();

        Map<String, Object> selectedContest = leastSelectedContests.get(random.nextInt(leastSelectedContests.size()));

        contestManager.setData(new ContestData(
                (String) selectedContest.get("camp1"),
                (String) selectedContest.get("camp2"),
                (String) selectedContest.get("color1"),
                (String) selectedContest.get("color2"),
                0,
                0
        ));
    }
}
