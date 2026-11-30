package fr.openmc.core.features.animations;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.bootstrap.features.Feature;
import fr.openmc.core.bootstrap.features.annotations.Credit;
import fr.openmc.core.bootstrap.features.types.HasCommands;
import fr.openmc.core.bootstrap.features.types.HasListeners;
import fr.openmc.core.bootstrap.features.types.LoadIfEnable;
import fr.openmc.core.bootstrap.features.types.NotLoadInUnitTest;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.bootstrap.listeners.ListenerFactory;
import fr.openmc.core.features.animations.commands.DebugAnimationCommand;
import fr.openmc.core.features.animations.listeners.BlockSelfInteractionListener;
import fr.openmc.core.features.animations.listeners.EmoteListener;
import fr.openmc.core.features.animations.listeners.PlayerFinishJoiningListener;
import fr.openmc.core.hooks.itemsadder.ItemsAdderHook;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.Set;

@Credit(developers = {"iambibi_", "gab400"}, graphist = {"Tfloa"})
public class AnimationsManager extends Feature implements NotLoadInUnitTest, LoadIfEnable<ItemsAdderHook>, HasListeners, HasCommands {

    @Override
    public void init() {
        OMCPlugin plugin = OMCPlugin.getInstance();
        BlockSelfInteractionListener.register();

        saveAllAnimation(plugin);

        loadAllAnimations(plugin);
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new DebugAnimationCommand()
        );
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(EmoteListener::new, PlayerFinishJoiningListener::new);
    }

    @Override
    public void save() {
        // nothing to save
    }

    public static JsonObject loadAnimation(OMCPlugin plugin, String resourcePath) {
        try (InputStream inputStream = plugin.getResource(resourcePath)) {
            if (inputStream == null) {
                OMCLogger.error("Animation resource not found: {}", resourcePath);
                return null;
            }

            try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }

        } catch (IOException e) {
            OMCLogger.error("Failed to load Animation {}", resourcePath, e);
            return null;
        }
    }

    public static void loadAllAnimations(OMCPlugin plugin) {
        for (Animation animation : Animation.values()) {
            String animationName = animation.getNameAnimation();

            String resourcePath = "contents/omc_animations/" + animationName + ".animation.json";
            JsonObject animationJson = loadAnimation(plugin, resourcePath);

            JsonObject animations = animationJson.getAsJsonObject("animations");
            JsonObject animationObject = animations.getAsJsonObject(animationName);
            animation.setTotalTicks((int) Math.round(animationObject.get("animation_length").getAsDouble() * 20));

            JsonObject bones = animationObject.getAsJsonObject("bones");

            JsonObject cameraPos = bones.getAsJsonObject("camera_pos").getAsJsonObject("position");
            for (Map.Entry<String, JsonElement> entry : cameraPos.entrySet()) {
                int tick = (int) Math.round(Double.parseDouble(entry.getKey()) * 20);
                JsonArray arr = entry.getValue().getAsJsonArray();
                animation.cameraPositions.put(tick,
                        new Vector(
                                arr.get(0).getAsDouble() / 16.0,
                                arr.get(1).getAsDouble() / 16.0,
                                arr.get(2).getAsDouble() / 16.0
                        )
                );
            }

            JsonObject cameraView = bones.getAsJsonObject("camera_view").getAsJsonObject("position");
            for (Map.Entry<String, JsonElement> entry : cameraView.entrySet()) {
                int tick = (int) Math.round(Double.parseDouble(entry.getKey()) * 20); // ex. 0.05s en tick
                JsonArray arr = entry.getValue().getAsJsonArray();
                animation.cameraViews.put(tick, new Vector(arr.get(0).getAsDouble(), arr.get(1).getAsDouble(), arr.get(2).getAsDouble()));
            }
        }
    }

    public static void saveAllAnimation(OMCPlugin plugin) {
        for (Animation animation : Animation.values()) {
            String animationJsonName = animation.getNameAnimation();

            String resourcePath = "data/animations/" + animationJsonName + ".animation.json";
            saveDefaultAnimation(plugin, resourcePath);
        }
    }

    public static void saveDefaultAnimation(OMCPlugin plugin, String resourcePath) {
        File folder = new File(plugin.getDataFolder(), "data/animations");
        if (!folder.exists()) {
            folder.mkdirs();
        }

        File targetFile = new File(plugin.getDataFolder(), resourcePath);
        if (!targetFile.exists()) {
            try (InputStream in = plugin.getResource(resourcePath)) {
                if (in == null) {
                    return;
                }

                Files.copy(in, targetFile.toPath());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
