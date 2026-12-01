package fr.openmc.core.hooks.itemsadder;

import dev.lone.itemsadder.api.ItemsAdder;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.bootstrap.hooks.ApiHook;
import fr.openmc.core.bootstrap.hooks.Hooks;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.bootstrap.integration.restart.RestartManager;
import fr.openmc.core.hooks.itemsadder.behaviours.BehaviourUpBlock;
import fr.openmc.core.hooks.itemsadder.events.IAItemLoadEvent;
import fr.openmc.core.hooks.itemsadder.placeholders.IAPlaceholderRegistry;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.registry.hooks.ApiHook;
import fr.openmc.core.registry.hooks.Hooks;
import fr.openmc.core.utils.FilesUtils;
import fr.openmc.core.utils.ZipUtils;
import fr.openmc.core.utils.file.FilesUtils;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Gère toutes les actions spéciales avec items adder (injecteur de namespaces)
 */
@SuppressWarnings("UnstableApiUsage")
public class ItemsAdderHook extends Hooks implements ApiHook<ItemsAdder> {
    @Getter
    private ItemsAdder api;

    private static final String CONTENTS_FOLDER_NAME = "contents";
    private static final String MERGE_RESOURCEPACK_PATH = "resource_pack.merge_other_plugins_resourcepacks_folders.list";
    private static final Set<String> PROTECTIONS_TO_DISABLE = Set.of(
            "resource_pack.obfuscation.zip_entries",
            "resource_pack.obfuscation.zip_archive",
            "resource_pack.obfuscation.short_texture_references"
    );

    @Getter
    private static Path extractedGeneratedResourcePack;

    public boolean isEnable() {
        return Hooks.isEnabled(ItemsAdderHook.class);
    }

    @Override
    protected Set<String> getPluginsName() {
        return Collections.singleton("ItemsAdder");
    }

    @Override
    public void init() throws IOException {
        api = ApiHook.super.api();

        OMCPlugin.registerEvents(
                BehaviourUpBlock::new
        );

        mergeResourcePack(Set.of("OpenMC/generated-rp-langs"));
        disableProtectionsZip();

        // * Unzip (néccesite que les protections soient désactivé)
        extractedGeneratedResourcePack = extractResourcePack();
    }

    public static void launchIazip() {
        Bukkit.dispatchCommand(
                    Bukkit.getConsoleSender(),
                    "itemsadder:iazip"
            );
    }

    private Path extractResourcePack() throws IOException {
        Path packPath = getPackPath();

        if (!Files.exists(packPath)) {
            RestartManager.require("Néccesite que le pack d'ItemsAdder soit généré",
                    ItemsAdderHook::launchIazip);
            return null;
        }

        Path rpExtractedPath = OMCPlugin.getInstance().getDataPath().resolve("rp-extracted");
        FilesUtils.deleteDirectory(rpExtractedPath.toFile());
        Path unzipDir = Files.createDirectory(rpExtractedPath);
        ZipUtils.unzip(packPath, unzipDir);
        return unzipDir;
    }

    public static Path getItemsAdderPath(Path dataPath) {
        File pluginsDir = dataPath.toFile().getParentFile(); // * root/plugins
        File itemsAdderDir = new File(pluginsDir, "ItemsAdder"); // * root/plugins/ItemsAdder

        return itemsAdderDir.toPath();
    }

    /**
     * Charge les contents qui sont chargé dans ItemsAdder
     * Appelle {@code IAItemLoadEvent} et donne en meme temps le Yaml de l'item.
     * DOIT ETRE LANCE APRES QUE ITEMS ADDER SOIT COMPLETEMENT CHARGE
     */
    public void loadContents() {
        File pluginsDir = OMCPlugin.getInstance().getDataFolder().getParentFile(); // * root/pluigns
        File itemsAdderDir = new File(pluginsDir, "ItemsAdder"); // * root/pluigns/ItemsAdder
        File contentDir = new File(itemsAdderDir, CONTENTS_FOLDER_NAME); // * root/pluigns/ItemsAdder/contents

        List<String> contentFoldersName = FilesUtils.listFolderNames(contentDir.getAbsolutePath());

        for (String content : contentFoldersName) {
            File inContentDir = new File(contentDir, content);

            List<File> ymlFiles = FilesUtils.getAllFiles(inContentDir, "yml");

            for (File ymlFile : ymlFiles) {
                YamlConfiguration config = YamlConfiguration.loadConfiguration(ymlFile);

                String namespace = config.getString("info.namespace");
                ConfigurationSection itemsSection = config.getConfigurationSection("items");

                if (itemsSection == null) continue;

                for (String itemId : itemsSection.getKeys(false)) {
                    ConfigurationSection itemSection = itemsSection.getConfigurationSection(itemId);

                    Bukkit.getScheduler().runTask(OMCPlugin.getInstance(),
                            () -> Bukkit.getPluginManager().callEvent(new IAItemLoadEvent(namespace, itemId, itemSection)));
                }
            }
        }
    }

    /**
     * Copie tous les dossiers de contents depuis les ressources du plugin
     * vers plugins/ItemsAdder/CONTENTS_FOLDER_NAME
     */
    public static void copyContentsToItemsAdder(BootstrapContext context, String contentsName) {
        try {
            File pluginsDir = context.getDataDirectory().toFile().getParentFile(); // * root/plugins
            File itemsAdderDir = new File(pluginsDir, "ItemsAdder"); // * root/plugins/ItemsAdder
            File contentDir = new File(itemsAdderDir, CONTENTS_FOLDER_NAME); // * root/plugins/ItemsAdder/contents

            if (!FilesUtils.createDirectoryIfNotExists(contentDir)) {
                OMCLogger.error("Impossible de créer le dossier {}", contentDir.getAbsolutePath());
                return;
            }

            // * Recupere la liste des namespaces qu'il y a dans contents
            List<String> contentFolders = FilesUtils.listFolderNamesInResource(contentsName);

            if (contentFolders.isEmpty()) return;

            // * On supprime que ceux qu'on connait déjà
            for (String folder : contentFolders) {
                File toDelete = new File(contentDir, folder);
                FilesUtils.deleteDirectory(toDelete);
            }

            // * On supprime tout les dossier commençant par omc_ (protection)
            File[] existing = contentDir.listFiles();
            if (existing != null) {
                for (File f : existing) {
                    if (f.isDirectory() && f.getName().startsWith("omc_")) {
                        FilesUtils.deleteDirectory(f);
                    }
                }
            }

            // * Charge les registres de nos placeholders
            IAPlaceholderRegistry placeholderRegistry = IAPlaceholderRegistry.loadDefault();
            OMCLogger.infoFormatted("{} placeholders ItemsAdder chargés", placeholderRegistry.getPlaceholdersCount());

            // * Copie chaque dossier de contenu
            for (String folder : contentFolders) {
                copyContentFolder(folder, contentDir, placeholderRegistry);
            }

            OMCLogger.infoFormatted("Contenus ItemsAdder copiés avec succès");
        } catch (Exception e) {
            OMCLogger.error("Erreur lors de la copie des contenus ItemsAdder", e);
        }
    }

    /**
     * Copie un dossier de contenu depuis les ressources vers le dossier ItemsAdder
     *
     * @param folderName Nom du dossier à copier
     * @param targetDir Dossier destination
     */
    private static void copyContentFolder(String folderName, File targetDir,
                                          IAPlaceholderRegistry placeholderRegistry) {
        try {
            File destFolder = new File(targetDir, folderName);

            // * On supprime le dossier qui se trouve déjà ds contents
            if (destFolder.exists()) {
                FilesUtils.deleteDirectory(destFolder);
            }

            // * On crée le dossier si il n'est pas fait
            if (!FilesUtils.createDirectoryIfNotExists(destFolder)) {
                OMCLogger.warn("Impossible de créer le dossier {}", destFolder.getAbsolutePath());
                return;
            }

            // * On copie les resources contents vers la plugins/ItemAdder/contents
            FilesUtils.copyResourceFolder(CONTENTS_FOLDER_NAME + "/" + folderName, destFolder,
                    placeholderRegistry::applyPlaceholders);

            OMCLogger.debug("Dossier {} copié avec succès", folderName);
        } catch (Exception e) {
            OMCLogger.warn("Erreur lors de la copie du dossier {}: {}", folderName, e.getMessage());
        }
    }

    /**
     * Combine une liste de resource packs dans le dossier plugins du serveur à celui d'ItemsAdder
     * @param locationsRp les chemins des resourcespack à partir de root/plugins
     */
    private void mergeResourcePack(Set<String> locationsRp) {
        for (String rpToMerge : locationsRp) {
            try {
                File pluginsDir = OMCPlugin.getInstance().getDataFolder().getParentFile(); // * root/plugins
                File itemsAdderDir = new File(pluginsDir, "ItemsAdder"); // * root/plugins/ItemsAdder
                File configFile = new File(itemsAdderDir, "config.yml"); // * root/plugins/ItemsAdder/config.yml

                if (!configFile.exists()) {
                    OMCLogger.warn("config.yml d'ItemsAdder introuvable ({})", configFile.getAbsolutePath());
                    return;
                }

                YamlConfiguration config = YamlConfiguration.loadConfiguration(configFile);
                List<String> folders = config.getStringList(MERGE_RESOURCEPACK_PATH);

                if (folders.contains(rpToMerge)) return;

                List<String> updated = new ArrayList<>(folders);
                updated.add(rpToMerge);
                config.set(MERGE_RESOURCEPACK_PATH, updated);

                config.save(configFile);
                OMCLogger.infoFormatted("{} ajouté au resourcepack d'ItemsAdder", rpToMerge);
            } catch (IOException e) {
                OMCLogger.error("Erreur lors de la mise à jour du config.yml d'ItemsAdder", e);
            }
        }
    }

    private void disableProtectionsZip() {
        try {
            File pluginsDir = OMCPlugin.getInstance().getDataFolder().getParentFile(); // * root/plugins
            File itemsAdderDir = new File(pluginsDir, "ItemsAdder"); // * root/plugins/ItemsAdder
            File configFile = new File(itemsAdderDir, "config.yml"); // * root/plugins/ItemsAdder/config.yml

            if (!configFile.exists()) {
                OMCLogger.warn("config.yml d'ItemsAdder introuvable ({})", configFile.getAbsolutePath());
                return;
            }

            YamlConfiguration config = YamlConfiguration.loadConfiguration(configFile);

            for (String protection : PROTECTIONS_TO_DISABLE) {
                config.set(protection, false);

                config.save(configFile);
            }

            OMCLogger.infoFormatted("Protections du zip d'ItemsAdder désactivé");
        } catch (IOException e) {
            OMCLogger.error("Erreur lors de la mise à jour du config.yml d'ItemsAdder", e);
        }
    }

    public static Path getPackPath() {
        try {
            File pluginsDir = OMCPlugin.getInstance().getDataFolder().getParentFile(); // * root/plugins/
            File itemsAdderDir = new File(pluginsDir, "ItemsAdder"); // * root/plugins/ItemsAdder
            File outputDir = new File(itemsAdderDir, "output"); // * root/plugins/ItemsAdder/output
            File generatedDir = new File(outputDir, "generated.zip"); // * root/plugins/ItemsAdder/output/generated.zip

            return generatedDir.toPath();
        } catch (Exception _) {
            return null;
        }
    }

    @Override
    public Class<ItemsAdder> apiClass() {
        return ItemsAdder.class;
    }
}
