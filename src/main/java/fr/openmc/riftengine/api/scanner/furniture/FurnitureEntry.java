package fr.openmc.riftengine.api.scanner.furniture;

import com.google.gson.JsonObject;
import fr.openmc.riftengine.api.scanner.items.ItemEntry;
import fr.openmc.riftengine.api.scanner.items.entry.behaviours.furniture.FurnitureBehaviour;

import java.nio.file.Path;
import java.util.Locale;

public record FurnitureEntry(
        String namespace,
        String key,
        ItemEntry item,
        FurnitureBehaviour behaviour,
        JsonObject model
) {
    public String namespacedId() {
        return namespace + ":" + key;
    }

    public String geometryId() {
        return "geometry." + namespace + "." + key.replace('/', '.');
    }

    public String entityId() {
        return ("rf:" + namespace + "_" + key.replace('/', '_')).toLowerCase(Locale.ROOT);
    }

    public String textureRef() {
        return "textures/" + namespace + "/furniture/" + key;
    }

    public Path geometryPath(Path bedrockRoot) {
        return bedrockRoot.resolve("models/entity/furniture").resolve(namespace).resolve(key + ".geo.json");
    }

    public Path entityPath(Path bedrockRoot) {
        return bedrockRoot.resolve("entity").resolve(namespace).resolve(key + ".entity.json");
    }

    public Path texturePath(Path bedrockRoot) {
        return bedrockRoot.resolve("textures").resolve(namespace).resolve("furniture").resolve(key + ".png");
    }
}