package fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.advancement.reward.plush;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseEventManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.advancement.reward.PointReward;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;

public class HalloweenRoot2026 implements PointReward {
    private static final TerrorHouseEventManager terrorHouseEventManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_EVENT;

    private final CustomItem reward = OMCRegistry.CUSTOM_ITEMS.PELUCHE_ROOT_HALLOWEEN_2026;

    @Override
    public void giveReward() {
        ItemStack[] rewardToGive = new ItemStack[]{reward.getBest()};

        for (UUID uuid : terrorHouseEventManager.getParticipant()) {
            OMCOfflinePlayer omcOfflinePlayer = OMCOfflinePlayer.of(uuid);
            omcOfflinePlayer.mailbox().sendItems(rewardToGive);
        }

    }

    @Override
    public ItemStack getItemMenuPreview() {
        return reward.getBest();
    }

    @Override
    public Component getRewardName() {
        return TranslationManager.translation("itemsadder.omc_halloween.root_plush.name");
    }

    @Override
    public List<Component> getRewardLore() {
        return TranslationManager.translationLore("itemsadder.omc_halloween.root_plush.lore.0");
    }
}
