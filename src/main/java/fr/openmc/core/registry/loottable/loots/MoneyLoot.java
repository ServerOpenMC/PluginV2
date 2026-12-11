package fr.openmc.core.registry.loottable.loots;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.features.economy.EconomyManager;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.registry.MiraculousFishingRegistry;
import fr.openmc.core.registry.loottable.LootReward;
import fr.openmc.core.utils.RandomUtils;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;

@Getter
public class MoneyLoot implements CustomLoot, RepresentedItem {
    @Setter
    private double chance;
    private final int money;

    public MoneyLoot(int money) {
        this.chance = 1;
        this.money = money;
    }

    public MoneyLoot(int money, double chance) {
        this.chance = chance;
        this.money = money;
    }

    public MoneyLoot(int minMoney, int maxMoney, double chance) {
        this(RandomUtils.randomBetween(minMoney, maxMoney), chance);
    }

    @Override
    public Component getDisplayText() {
        return Component.text(money, NamedTextColor.GOLD)
                .appendSpace()
                .append(Component.text(EconomyManager.getEconomyIcon()))
                .decoration(TextDecoration.ITALIC, false);
    }

    @Override
    public LootReward run(OMCOfflinePlayer receiver) {
        receiver.economy().addBalance(money);
        return LootReward.loots(Collections.singleton(this));
    }

    @Override
    public ItemStack getRepresentativeItem() {
        return MiraculousFishingRegistry.ITEMS.COIN.getBest();
    }
}
