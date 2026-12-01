package fr.openmc.core.registry.loottable.loots;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.registry.loottable.LootReward;
import fr.openmc.core.utils.RandomUtils;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;

@Getter
public class XpLoot implements CustomLoot, RepresentedItem {
    @Setter
    private double chance;
    private final int amountExp;

    public XpLoot(int amountExp) {
        this.chance = 1;
        this.amountExp = amountExp;
    }

    public XpLoot(int amountExp, double chance) {
        this.chance = chance;
        this.amountExp = amountExp;
    }

    public XpLoot(int minAmountExp, int maxAmountExp, double chance) {
        this(RandomUtils.randomBetween(minAmountExp, maxAmountExp), chance);
    }

    public XpLoot(int minAmountExp, int maxAmountExp) {
        this(RandomUtils.randomBetween(minAmountExp, maxAmountExp));
    }

    @Override
    public Component getDisplayText() {
        return Component.text(amountExp + " XP", NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false);
    }

    @Override
    public LootReward run(OfflinePlayer receiver) {
        if (receiver.isOnline() && receiver.getPlayer() != null)
            receiver.getPlayer().giveExp(amountExp);
        return LootReward.loots(Collections.singleton(this));
    }

    @Override
    public ItemStack getRepresentativeItem() {
        return ItemStack.of(Material.EXPERIENCE_BOTTLE);
    }
}
