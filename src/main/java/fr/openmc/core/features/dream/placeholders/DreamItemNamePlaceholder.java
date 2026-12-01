package fr.openmc.core.features.dream.placeholders;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.dream.contents.DreamItemRegistry;
import fr.openmc.core.features.dream.models.registry.items.DreamItem;
import fr.openmc.core.features.dream.models.registry.items.DreamItemMeta;
import fr.openmc.core.hooks.itemsadder.placeholders.IAPlaceholder;
import fr.openmc.core.utils.text.messages.TranslationManager;

public class DreamItemNamePlaceholder implements IAPlaceholder {
    private static final String PLACEHOLDER_NAME = "dream_item_name";

    public String name() {
        return PLACEHOLDER_NAME;
    }

    public String resolve(String idItem) {
        if (idItem == null || idItem.isBlank()) {
            return null;
        }

        DreamItem item = OMCRegistry.DREAM_ITEM.getBootstrapRegistry().get("omc_dream:" + idItem);

        if (item == null || !(item.getMeta() instanceof DreamItemMeta d)) return null;

        return "<" + d.getRarity().getColor().name() + ">" +
                "<lang:" + TranslationManager.getTranslationKey(d.getName()) +
                "></"+ d.getRarity().getColor().name() + ">";
    }
}
