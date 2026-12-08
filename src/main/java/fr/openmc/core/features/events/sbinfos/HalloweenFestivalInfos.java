package fr.openmc.core.features.events.sbinfos;

import fr.openmc.core.features.displays.scoreboards.sb.InfoSwapper;
import fr.openmc.core.features.economy.utils.EconomyUtils;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseEventManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.advancement.PointRewards;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.advancement.floor.Floors;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchshop.WitchShopManager;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.utils.bedrock.CharRemplacementUtils;
import fr.openmc.core.utils.text.DateUtils;
import fr.openmc.core.utils.text.fonts.SmallCapsUtils;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

public class HalloweenFestivalInfos implements InfoSwapper {
    private static final TerrorHouseEventManager TERROR_HOUSE_EVENT_MANAGER = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_EVENT;
    private static final TerrorHouseManager TERROR_HOUSE_MANAGER = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE;

    @Override
    public boolean isActive() {
        return TERROR_HOUSE_EVENT_MANAGER.isActive();
    }

    @Override
    public void addInfosTo(Player player, List<Component> lines) {

        lines.add(Prefix.HALLOWEEN.getPrefix()
                .font(SmallCapsUtils.SMALL_CAPS_FONT)
                .decoration(TextDecoration.BOLD, true));

        PointRewards reward = TERROR_HOUSE_MANAGER.currentRewardToReach;
        Floors floorToReach = TERROR_HOUSE_MANAGER.currentFloorToReach;

        double globalAdvancement = TERROR_HOUSE_MANAGER.globalAdvancement;
        double floorAdvancement = TERROR_HOUSE_MANAGER.floorAdvancement;

        lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                .append(reward.equals(PointRewards.NULL)
                                ? TranslationManager.translation("feature.events.halloween.festival.sb.info.0", true,
                                text(EconomyUtils.getFormattedSimplifiedNumber(globalAdvancement))
                        )

                                : TranslationManager.translation("feature.events.halloween.festival.sb.info.1", true,
                                text(EconomyUtils.getFormattedSimplifiedNumber(globalAdvancement)),
                                text(EconomyUtils.getFormattedSimplifiedNumber(reward.getGlobalPointsRequire()))
                        )
                )
                .append(text(WitchShopManager.getHalloweenPointIcon()))
        );

        Component lore;
        if (TERROR_HOUSE_MANAGER.finalFloorReach) {
            lore = TranslationManager.translation("feature.events.halloween.festival.sb.info.2", true);
        } else {
            lore = TranslationManager.translation("feature.events.halloween.festival.sb.info.3", true,
                    text(floorToReach.getSimplifyFloor()),
                    text(EconomyUtils.getFormattedSimplifiedNumber(floorAdvancement)),
                    text(EconomyUtils.getFormattedSimplifiedNumber(floorToReach.getRequire()))
            ).append(text(WitchShopManager.getHalloweenPointIcon()).font(Key.key("minecraft:default")));
        }
        lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                .append(lore)
        );

        lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                .appendSpace()
                .append(text(DateUtils.convertMillisToTime(TERROR_HOUSE_EVENT_MANAGER.getRemainingTime()), TextColor.color(0xFF8F06)))
        );
    }
}
