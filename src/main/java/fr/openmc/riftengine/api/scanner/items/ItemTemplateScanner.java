package fr.openmc.riftengine.api.scanner.items;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.utils.YmlUtils;
import fr.openmc.riftengine.api.registry.scanner.AbstractScanner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ItemTemplateScanner extends AbstractScanner<Map<String, Map<String, Object>>, Path> {
    @Override
    public Map<String, Map<String, Object>> scan(Path itemsAdderContentsPath) throws Exception {
        Map<String, Map<String, Object>> templates = new HashMap<>();
        if (!Files.isDirectory(itemsAdderContentsPath)) return templates;

        for (Path ymlFile : OMCRegistry.SCANNERS.YAML.scan(itemsAdderContentsPath)) {
            Map<String, Object> root = YmlUtils.loadYml(ymlFile);
            if (root == null) continue;

            Map<?, ?> items = YmlUtils.getMap(root, "items");
            if (items == null) continue;

            String namespace = OMCRegistry.SCANNERS.YAML_ITEMSADDER_NAMESPACE.scan(root);
            for (Map.Entry<?, ?> entry : items.entrySet()) {
                if (!(entry.getValue() instanceof Map<?, ?> data)) continue;
                if (!YmlUtils.getBool(data, "template", false)) continue;

                templates.put(namespace + ":" + entry.getKey(), YmlUtils.deepCopy(data));
            }
        }

        return templates;
    }
}
