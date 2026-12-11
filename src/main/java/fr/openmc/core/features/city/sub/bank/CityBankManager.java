package fr.openmc.core.features.city.sub.bank;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.city.CityManager;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.city.sub.bank.commands.CityBankCommand;
import fr.openmc.core.features.city.sub.bank.conditions.CityBankConditions;
import fr.openmc.core.features.city.sub.mayor.managers.MayorManager;
import fr.openmc.core.features.city.sub.mayor.models.MayorPhase;
import fr.openmc.core.features.city.sub.mayor.perks.PerkUtils;
import fr.openmc.core.features.city.sub.mayor.perks.Perks;
import fr.openmc.core.features.city.sub.milestone.rewards.InterestRewards;
import fr.openmc.core.features.economy.EconomyManager;
import fr.openmc.core.features.economy.utils.EconomyUtils;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.utils.text.InputUtils;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.UUID;


public class CityBankManager extends Feature implements HasCommands {
    private final CityManager cityManager;
    private final MayorManager mayorManager;
    private final EconomyManager economyManager = OMCRegistry.FEATURES.ECONOMY.get();

    public CityBankManager(CityManager cityManager, MayorManager mayorManager) {
        this.cityManager = cityManager;
        this.mayorManager = mayorManager;
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new CityBankCommand()
        );
    }

    /**
     * Adds money to the city bank and removes it from {@link Player}
     *
     * @param player The player depositing into the bank
     * @param input  The input string to get the money value
     */
    public void depositCityBank(City city, OMCPlayer player, String input) {
        if (!CityBankConditions.canCityDeposit(city, player)) return;

        boolean all = InputUtils.isInputAll(input);

        if (!all && !InputUtils.isInputMoney(input)) {
            player.message().sendError(TranslationManager.translation("messages.global.invalid_input"),
                    Prefix.CITY);
            return;
        }

        if (city == null || city.getLevel() < 2) {
            player.message().sendError(
                    TranslationManager.translation("feature.city.bank.errors.min_level"),
                    Prefix.CITY);
            return;
        }

        // "all" est résolu ici (au moment de l'exécution) pour refléter le solde actuel du joueur
        double amount = all ? economyManager.getBalance(player.getUniqueId()) : InputUtils.convertToMoneyValue(input);

        if (amount <= 0 || !player.economy().withdrawBalance(amount)) {
            MessagesManager.sendMessage(player,
                    TranslationManager.translation("messages.global.player_missing_money"),
                    Prefix.CITY, MessageType.ERROR, false);
            return;
        }

        city.updateBalance(amount);

        player.message().send(
                TranslationManager.translation(
                        "feature.city.bank.deposit.success",
                        Component.text(economyManager.getFormattedNumber(amount))
                ),
                Prefix.CITY, MessageType.SUCCESS, false);
    }

    /**
     * Removes money from the city bank and add it to {@link Player}
     *
     * @param player The player withdrawing from the bank
     * @param input  The input string to get the money value
     */
    public void withdrawCityBank(City city, OMCPlayer player, String input) {
        if (!CityBankConditions.canCityWithdraw(city, player)) return;

        boolean all = InputUtils.isInputAll(input);

        if (!all && !InputUtils.isInputMoney(input)) {
            player.message().send(TranslationManager.translation("messages.global.invalid_input"),
                    Prefix.CITY, MessageType.ERROR, true);
            return;
        }

        // "all" est résolu ici (au moment de l'exécution) pour refléter le solde actuel de la banque de ville
        double amount = all ? city.getBalance() : InputUtils.convertToMoneyValue(input);

        if (amount <= 0 || city.getBalance() < amount) {
            player.message().send(TranslationManager.translation("feature.city.bank.errors.not_enough_city_money"),
                    Prefix.CITY, MessageType.ERROR, false);
            return;
        }

        city.updateBalance(-amount);
        player.economy().addBalance(amount, "Retrait banque de ville");

        player.message().send(TranslationManager.translation(
                "feature.city.bank.withdraw.success",
                        Component.text(EconomyUtils.getFormattedSimplifiedNumber(amount)).color(NamedTextColor.LIGHT_PURPLE),
                        Component.text(economyManager.getEconomyIcon()).color(NamedTextColor.LIGHT_PURPLE)
                ),
                Prefix.CITY, MessageType.SUCCESS, false);
    }

    /**
     * Calculates the interest for the city
     * Interests calculated as proportion not percentage (e.g.: 0.01 = 1%)
     *
     * @return The calculated interest as a double.
     */
    public double calculateCityInterest(City city) {
        double interest = .01; // base interest is 1%

        interest += InterestRewards.getTotalInterest(city.getLevel());

        if (mayorManager.getMayorPhase().equals(MayorPhase.MAYOR_ELECTED)
                && PerkUtils.hasPerk(city.getMayor(), Perks.BUSINESS_MAN.getId())) {
            interest += .02; // interest is +2% when perk Business Man enabled
        }

        return interest;
    }

    /**
     * Applies the interest to the city balance and updates it in the database.
     */
    public void applyCityInterest(City city) {
        double interest = calculateCityInterest(city);
        double amount = city.getBalance() * interest;

        BigDecimal rounded = BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);

        city.updateBalance(rounded.doubleValue());
    }

    /**
     * Apply all city interests
     * WARNING: THIS FUNCTION IS VERY EXPENSIVE DO NOT RUN FREQUENTLY IT WILL AFFECT PERFORMANCE IF THERE ARE MANY CITIES SAVED IN THE DB
     */
    public void applyAllCityInterests() {
        List<UUID> cityUUIDs = cityManager.getAllCityUUIDs();
        for (UUID cityUUID : cityUUIDs) {
            City.of(cityUUID).applyCityInterest();
        }
    }
}
