package fr.openmc.core.utils.text;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.city.models.city.City;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;

public class InputUtils {

    public static final int MAX_LENGTH = 100;
    public static final int MAX_LENGTH_CITY = 24;
    public static final int MAX_LENGTH_PLAYERNAME = 16;

    private InputUtils() {
        // for Sonar
    }

    /**
     * Vérifie si l'entrée est le mot-clé (insensible à la casse).
     * Le montant réel doit être résolu par l'appelant, au moment de l'exécution.
     *
     * @param input Entrée du joueur
     * @return true si le joueur a saisi "all"
     */
    public static boolean isInputAll(String input) {
        return input != null && input.trim().equalsIgnoreCase("all");
    }

    public static boolean isInputMoney(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        String regex = "^(\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?)([kKmM]?)$";

        if (!input.matches(regex)) {
            return false;
        }

        String numericPart = input.replaceAll("[kKmM]", "");
        try {
            double value = Double.parseDouble(numericPart);
            return value > 0;
        } catch (NumberFormatException _) {
            return false;
        }
    }

    /**
     * Convertit une chaîne représentant une somme d'argent en sa valeur numérique.
     *
     * @param input Chaîne représentant une somme d'argent (e.g., "3m", "2.5m", "200k", "500").
     * @return La valeur numérique correspondant à l'entrée, ou -1 si l'entrée est invalide.
     */
    public static double convertToMoneyValue(String input) {
        if (!isInputMoney(input)) {
            return -1;
        }

        char suffix = input.charAt(input.length() - 1);
        String numericPart = input.replaceAll("[kKmM]", "");

        try {
            double value = Double.parseDouble(numericPart);

            if (Character.isLetter(suffix)) {
                char lowerChar = Character.toLowerCase(suffix);
                if (lowerChar == 'k') {
                    return value * 1_000;
                } else if (lowerChar == 'm') {
                    return value * 1_000_000;
                }
            }

            return value;

        } catch (NumberFormatException _) {
            return -1;
        }
    }

    /**
     * Check if input was for a name
     * @param input Input of Player
     * @return Boolean
     */
    public static boolean isInputCityName(String input) {
        if (input == null || input.isBlank()) {
            return false;
        }

        if (input.length() > MAX_LENGTH_CITY) {
            return false;
        }

        for (City city : OMCRegistry.FEATURES.CITY.get().getCities()) {
            String testCityName = city.getName();
            if (testCityName.equalsIgnoreCase(input)) {
                return false;
            }
        }

        return input.matches("[A-Za-z0-9]+");
    }

    /**
     * Check if input was for a player
     * @param input Input of Player
     * @return Boolean
     */
    public static boolean isInputPlayer(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        if (input.length() > MAX_LENGTH_PLAYERNAME) {
            return false;
        }

        return Bukkit.getPlayer(input) != null;
    }

    public static Component pluralize(Component word, int count) {
        if (count > 1 && word instanceof TextComponent textComponent) {
            return Component.text(textComponent.content() + "s", textComponent.style());
        }
        return word.append(Component.text((count > 1 ? "s" : "")));
    }

    public static Component pluralize(Component word, long count) {
        if (count > 1 && word instanceof TextComponent textComponent) {
            return Component.text(textComponent.content() + "s", textComponent.style());
        }
        return word.append(Component.text((count > 1 ? "s" : "")));
    }
}
