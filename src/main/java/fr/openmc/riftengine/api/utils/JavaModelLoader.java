package fr.openmc.riftengine.api.utils;

import com.google.gson.JsonObject;
import fr.openmc.core.utils.JsonUtils;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Fusionne les modèles parents
 */
public final class JavaModelLoader {
    public static JsonObject loadMerged(Path javaRoot, String namespace, String modelId) {
        return load(javaRoot, namespace, modelId, 0);
    }

    private static JsonObject load(Path javaRoot, String namespace, String modelId, int depth) {
        if (depth > 16) return null; // evite la récursivité infinie

        JsonObject model;
        try {
            Path file = IdentifierUtils.resolveModelId(javaRoot, namespace, modelId);
            if (file == null || !Files.exists(file)) return null;
            model = JsonUtils.loadJson(file);
        } catch (RuntimeException e) {
            return null;
        }
        if (model == null) return null;

        model = model.deepCopy();
        if (!model.has("parent")) return model;

        String parentId = model.get("parent").getAsString();
        if (parentId.contains("builtin/")) return model;

        JsonObject parent = load(javaRoot, namespace, parentId, depth + 1);
        if (parent == null) return model;

        for (String key : model.keySet()) {
            if (key.equals("parent")) continue;
            boolean merge = (key.equals("textures") || key.equals("display"))
                    && parent.has(key) && parent.get(key).isJsonObject() && model.get(key).isJsonObject();
            if (merge) {
                JsonObject target = parent.getAsJsonObject(key);
                model.getAsJsonObject(key).entrySet().forEach(e -> target.add(e.getKey(), e.getValue()));
            } else {
                parent.add(key, model.get(key));
            }
        }
        return parent;
    }
}