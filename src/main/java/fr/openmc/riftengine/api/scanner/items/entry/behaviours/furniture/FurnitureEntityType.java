package fr.openmc.riftengine.api.scanner.items.entry.behaviours.furniture;

import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.riftengine.api.scanner.items.entry.ItemInfo;

public enum FurnitureEntityType {
    ITEM_DISPLAY,
    ARMOR_STAND,
    ITEM_FRAME;

    static FurnitureEntityType parse(ItemInfo info, Object data) {
        if (data == null) return ARMOR_STAND;

        try {
            return valueOf(data.toString().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            OMCLogger.warn("Type d'entité furniture inconnu " + data + " pour " + info.namespacedId());
            return ARMOR_STAND;
        }
    }
}