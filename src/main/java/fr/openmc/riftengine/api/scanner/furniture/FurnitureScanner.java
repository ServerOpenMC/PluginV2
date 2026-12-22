package fr.openmc.riftengine.api.scanner.furniture;

import com.google.gson.JsonObject;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.riftengine.api.registry.scanner.AbstractScanner;
import fr.openmc.riftengine.api.scanner.items.ItemEntry;
import fr.openmc.riftengine.api.scanner.items.entry.ItemModel;
import fr.openmc.riftengine.api.scanner.items.entry.behaviours.furniture.FurnitureBehaviour;
import fr.openmc.riftengine.api.scanner.items.entry.behaviours.furniture.FurnitureEntityType;
import fr.openmc.riftengine.api.utils.JavaModelLoader;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Scan les meubles item_display et charge leur modèle Java (parents fusionnés).
 * La conversion en Bedrock est faite dans core, par les writers.
 * Clé du résultat : id du meuble, ex omc_blocks:ball_machine
 */
public class FurnitureScanner extends AbstractScanner<Map<String, FurnitureEntry>, FurnitureScanner.Input> {

    public record Input(List<ItemEntry> items, Path javaRoot) { }

    public Map<String, FurnitureEntry> scan(Input input) throws Exception {
        Map<String, FurnitureEntry> furnitures = new LinkedHashMap<>();

        for (ItemEntry item : input.items()) {
            System.out.println("item " + item.namespacedId());
            if (!(item.getBehaviour() instanceof FurnitureBehaviour furniture)) continue;
            System.out.println("furniture " + furniture.toString());
            if (!furniture.enabled()
                    || (furniture.entity() != FurnitureEntityType.ITEM_DISPLAY
                    && furniture.entity() != FurnitureEntityType.ARMOR_STAND
                    && furniture.entity() != FurnitureEntityType.ITEM_FRAME)) continue;
            System.out.println("load " + furniture.toString());

            FurnitureEntry entry = load(input.javaRoot(), item, furniture);
            if (entry != null) furnitures.put(item.namespacedId(), entry);
        }
        return furnitures;
    }

    private FurnitureEntry load(Path javaRoot, ItemEntry item, FurnitureBehaviour furniture) {
        String id = item.namespacedId();
        ItemModel itemModel = item.getModel();

        if (itemModel == null || !itemModel.hasModel()) {
            OMCLogger.warn("furniture " + id + " ignoré, pas de model_path");
            return null;
        }
        if (itemModel.isVanillaModel()) {
            OMCLogger.warn("furniture " + id + " ignoré, modele vanilla");
            return null;
        }

        JsonObject model = JavaModelLoader.loadMerged(javaRoot, item.getNamespace(), itemModel.getModel());
        if (model == null) {
            OMCLogger.warn("furniture " + id + " ignoré, model fusionné nul");
            return null;
        }
        if (!model.has("elements")) {
            OMCLogger.warn("furniture " + id + " ignoré, pas d'elements");
            return null;
        }

        // todo: a faire si besojn .adjustLegacyModel()

        return new FurnitureEntry(item.getNamespace(), item.getKey(), item, furniture, model);
    }
}