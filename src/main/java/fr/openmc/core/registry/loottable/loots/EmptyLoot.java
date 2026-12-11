package fr.openmc.core.registry.loottable.loots;


import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.registry.loottable.LootReward;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;

@Getter
public class EmptyLoot implements CustomLoot {
    @Setter
    private double chance;

    public EmptyLoot(double chance) {
        this.chance = chance;
    }

    @Override
    public Component getDisplayText() {
        return Component.text("Empty");
    }

    @Override
    public LootReward run(OMCOfflinePlayer receiver) {
        return null;
    }
}