package fr.openmc.riftengine.api.scanner.items;

import dev.lone.itemsadder.api.CustomStack;
import fr.openmc.core.utils.YmlUtils;
import fr.openmc.riftengine.api.scanner.equipements.EquipementEntry;
import fr.openmc.riftengine.api.scanner.items.entry.ItemGraphics;
import fr.openmc.riftengine.api.scanner.items.entry.ItemInfo;
import fr.openmc.riftengine.api.scanner.items.entry.ItemModel;
import fr.openmc.riftengine.api.scanner.items.entry.ItemResource;
import fr.openmc.riftengine.api.scanner.items.entry.behaviours.IABehaviour;
import fr.openmc.riftengine.api.scanner.items.entry.behaviours.block.BlocksBehaviour;
import fr.openmc.riftengine.api.utils.IdentifierUtils;
import fr.openmc.riftengine.core.RiftPlugin;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public class ItemEntry {
    public static final String DEFAULT_STATE = "normal";

    private final String namespace;
    private final String key;
    private final Integer customModelData;

    private final Material material;
    private final Material blockMaterial;

    private final String tooltipResourceId;

    private final ItemResource resource;
    private final ItemGraphics graphics;
    private final ItemModel model;
    private final Function<Path, Map<String, Path>> resourcePath;

    private final String componentsNbtFile;

    private final IABehaviour behaviour;

    private final Path sourceYml;

    private ItemEntry(
            String namespace,
            String key,
            Integer customModelData,
            Material material,
            Material blockMaterial,
            String tooltipResourceId,

            // * Méthodes de création d'items (moderne ou legacy)
            ItemResource resource,
            ItemGraphics graphics,
            ItemModel model,
            Function<Path, Map<String, Path>> resourcePath,

            String componentsNbtFile,
            IABehaviour behaviour,

            Path sourceYml
    ) {
        this.namespace = namespace;
        this.key = key;
        this.customModelData = customModelData;
        this.material = material;
        this.blockMaterial = blockMaterial;
        this.tooltipResourceId = tooltipResourceId;
        this.resource = resource;
        this.graphics = graphics;
        this.model = model;
        this.resourcePath = resourcePath;
        this.componentsNbtFile = componentsNbtFile;
        this.behaviour = behaviour;
        this.sourceYml = sourceYml;
    }

    public static ItemEntry from(Path sourceYml,
                                 String namespace,
                                 String key,
                                 Map<?, ?> data,
                                 List<EquipementEntry> equipements) throws Exception {
        return from(sourceYml, namespace, key, data, null, equipements);
    }

    public static ItemEntry from(Path sourceYml,
                                 String namespace,
                                 String key,
                                 Map<?, ?> data,
                                 Map<?, ?> template,
                                 List<EquipementEntry> equipements) throws Exception {
        data = applyTemplate(template, data);
        ItemResource itemResource = ItemResource.from(data);
        ItemGraphics itemGraphics = ItemGraphics.from(data);

        String namespacedId = namespace + ":" + key;
        Material material = getMaterial(itemResource, itemGraphics);
        Integer customModelData = null;

        CustomStack stack = CustomStack.getInstance(namespacedId);
        if (stack != null) {
            ItemStack itemStack = stack.getItemStack();
            material = itemStack.getType();

            ItemMeta meta = itemStack.getItemMeta();
            if (meta != null && meta.hasCustomModelData()) {
                customModelData = meta.getCustomModelData();
            }
        } else {
            RiftPlugin.getInstance().getLogger().warning("Item inconnu d'ItemsAdder : " + namespacedId);
        }

        ItemInfo itemInfo = ItemInfo.from(namespace, key, material);
        ItemModel itemModel = new ItemModel(itemInfo, itemResource, itemGraphics);

        String tooltipResourceId = YmlUtils.getString(data, "tooltip_style", null);
        IABehaviour behaviour = IABehaviour.from(itemInfo, data, equipements);

        Material blockMaterial = null;
        if (behaviour.isBlock()
                && behaviour instanceof BlocksBehaviour blockBehaviour
                && itemGraphics.icon() == null) {
            blockMaterial = blockBehaviour.blockState().materialBlock();
        }

        String componentsNbtFile = YmlUtils.getString(
                data,
                "components_nbt_file",
                null
        );

        return new ItemEntry(
                namespace,
                key,
                customModelData,
                material,
                blockMaterial,
                tooltipResourceId,
                itemResource,
                itemGraphics,
                itemModel,
                resolvePathFunction(namespace, itemGraphics, itemResource),
                componentsNbtFile,
                behaviour,
                sourceYml
        );
    }

    private static Map<String, Object> applyTemplate(Map<?, ?> template, Map<?, ?> data) {
        Map<String, Object> result = template == null
                ? new HashMap<>()
                : YmlUtils.deepCopy(template);

        for (Map.Entry<?, ?> entry : data.entrySet()) {
            String key = String.valueOf(entry.getKey());
            Object value = entry.getValue();
            if (value instanceof Map<?, ?> child && result.get(key) instanceof Map<?, ?> inherited) {
                result.put(key, applyTemplate(inherited, child));
            } else {
                result.put(key, YmlUtils.deepCopyObject(value));
            }
        }

        return result;
    }

    public Path getComponentsNbtFile() {
        if (componentsNbtFile == null || componentsNbtFile.isBlank()) {
            return null;
        }

        return sourceYml.getParent()
                .resolve(componentsNbtFile)
                .normalize();
    }

    public Map<String, String> getBestResourcesId() {
        if (resource != null) {
            if (resource.hasTextures())
                return resource.textures().stream()
                        .map(id -> IdentifierUtils.normalizeId(id, namespace))
                        .collect(Collectors.toMap(id -> DEFAULT_STATE, id -> id));
            else if (resource.hasModel())
                return getMapResource(IdentifierUtils.normalizeId(resource.model(), namespace));
        }

        // * Méthode graphics
        if (graphics != null) {
            if (graphics.hasModel()) {
                return getMapResource(IdentifierUtils.normalizeId(graphics.model(), namespace));
            }
            if (graphics.hasTexture()) {
                return getMapResource(IdentifierUtils.normalizeId(graphics.texture(), namespace));
            }
            if (graphics.hasTextures()) {
                return new HashMap<>(graphics.textures());
            }
        }

        return null;
    }

    private static Material getMaterial(ItemResource resource, ItemGraphics graphics) {
        if (resource != null && resource.material() != null && !resource.material().equals(Material.PAPER))
            return resource.material();

        if (graphics != null && graphics.material() != null && !graphics.material().equals(Material.PAPER))
            return graphics.material();

        return Material.valueOf(ItemResource.DEFAULT_MATERIAL);
    }

    private static Function<Path, Map<String, Path>> resolvePathFunction(String namespace, ItemGraphics graphics, ItemResource resource) {
        // * Méthode legacy
        if (resource != null) {
            if (resource.hasTextures())
                return javaRoot -> resource.textures().stream()
                        .map(id -> IdentifierUtils.resolveTextureId(javaRoot,
                                IdentifierUtils.normalizeId(id, namespace)))
                        .collect(Collectors.toMap(_ -> DEFAULT_STATE, k -> k));
            else if (resource.hasModel())
                return javaRoot -> getMapResource(IdentifierUtils.resolveModelId(javaRoot,
                        IdentifierUtils.normalizeId(resource.model(), namespace)));
        }

        // * Méthode graphics
        if (graphics != null) {
            if (graphics.hasModel()) {
                return javaRoot -> getMapResource(IdentifierUtils.resolveModelId(javaRoot,
                        IdentifierUtils.normalizeId(graphics.model(), namespace)));
            }
            if (graphics.hasTexture()) {
                return javaRoot -> getMapResource(IdentifierUtils.resolveTextureId(javaRoot,
                        IdentifierUtils.normalizeId(graphics.texture(), namespace)));
            }
            if (graphics.hasTextures()) {
                return javaRoot -> graphics.textures().entrySet().stream()
                        .map(entry -> Map.entry(entry.getKey(), IdentifierUtils.resolveTextureId(javaRoot,
                                IdentifierUtils.normalizeId(entry.getValue(), namespace))))
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            }
        }

        return _ -> null;
    }

    public String namespacedId() {
        return namespace + ":" + key;
    }

    public static <T> Map<String, T> getMapResource(T value) {
        return Map.of(DEFAULT_STATE, value);
    }
}
