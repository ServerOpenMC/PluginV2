package fr.openmc.core.features.dream.mecanism.tradernpc;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.dream.models.registry.items.DreamItem;
import fr.openmc.core.features.dream.registry.DreamRegistry;
import fr.openmc.core.utils.text.messages.TranslationManager;
import lombok.Getter;
import net.kyori.adventure.text.Component;

@Getter
public enum GlaciteTrade {
    ORB_GLACITE(
            DreamRegistry.DREAM_ITEM.GLACITE_ORB,
            200,
            15,
            TranslationManager.translation("feature.dream.trader.trade.glacite_orb")
    ),
    SOULBOUND_BOOK(
            (DreamItem) OMCRegistry.CUSTOM_ENCHANTS.SOULBOUND.getEnchantedBookItem(2),
            150,
            5,
            TranslationManager.translation("feature.dream.trader.trade.soulbound_book")
    ),
    SOMNIFERE(
            DreamRegistry.DREAM_ITEM.SOMNIFERE,
            20,
            0,
            TranslationManager.translation("feature.dream.trader.trade.somnifere")
    ),
    ETERNAL_CAMPFIRE(
            DreamRegistry.DREAM_ITEM.ETERNAL_CAMPFIRE,
            0,
            2,
            TranslationManager.translation("feature.dream.trader.trade.eternal_campfire")
    ),
    EWENITE(
            DreamRegistry.DREAM_ITEM.EWENITE,
            80,
            0,
            TranslationManager.translation("feature.dream.trader.trade.ewenite")
    );
    private final DreamItem result;
    private final int glaciteCost;
    private final int eweniteCost;
    private final Component displayName;

    GlaciteTrade(DreamItem result, int glaciteCost, int eweniteCost, Component displayName) {
        this.result = result;
        this.glaciteCost = glaciteCost;
        this.eweniteCost = eweniteCost;
        this.displayName = displayName;
    }
}
