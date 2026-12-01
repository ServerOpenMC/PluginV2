package fr.openmc.core.registry.ambient;

import fr.openmc.api.datapacks.OMCDatapack;
import fr.openmc.api.datapacks.injectors.BiomesInjector;
import fr.openmc.core.bootstrap.features.types.HasListeners;
import fr.openmc.core.bootstrap.integration.OMCLogger;
import fr.openmc.core.bootstrap.integration.restart.RestartManager;
import fr.openmc.core.bootstrap.listeners.ListenerFactory;
import fr.openmc.core.bootstrap.registries.KeyedRegistry;
import fr.openmc.core.bootstrap.registries.Registry;
import fr.openmc.core.features.events.contents.christmas.contents.ambient.BlizzardAmbient;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.ambient.BloodyAmbient;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.contents.ambient.GoldenAmbient;
import fr.openmc.core.features.events.contents.dailyevents.contents.miraculousfishing.contents.ambient.BlessedAmbient;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.lifecycle.registries.KeyedRegistry;
import fr.openmc.core.lifecycle.registries.Registry;
import fr.openmc.core.features.events.contents.halloween.contents.ambient.TerrorHouseAmbient;
import fr.openmc.core.registry.ambient.contents.DarkAmbient;
import fr.openmc.core.registry.ambient.contents.HellAmbient;
import fr.openmc.core.registry.ambient.contents.OpenAmbient;
import fr.openmc.core.registry.ambient.listeners.AmbientFixedTimeListener;
import fr.openmc.core.registry.ambient.listeners.AmbientWeatherListener;
import fr.openmc.core.registry.ambient.listeners.BiomesOnChunkLoad;
import fr.openmc.core.registry.ambient.listeners.CustomAmbientListener;
import fr.openmc.core.utils.ReloadConfig;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Stream;

@SuppressWarnings("UnstableApiUsage")
public class CustomAmbientRegistry extends Registry<String, CustomAmbient>
        implements KeyedRegistry<String, CustomAmbient>, HasListeners {
    public static final String NAMESPACE = "omc_ambient";
    private final OMCDatapack ambientDatapack = new OMCDatapack(NAMESPACE);

    // ** REGISTER AMBIENT **
    public final CustomAmbient DARK = register(new DarkAmbient());
    public final CustomAmbient HELL = register(new HellAmbient());
    public final CustomAmbient OPEN = register(new OpenAmbient());
    public final CustomAmbient GOLDEN = register(new GoldenAmbient());
    public final CustomAmbient BLOODY = register(new BloodyAmbient());
    public final CustomAmbient BLESSED = register(new BlessedAmbient());
    public final CustomAmbient TERROR_HOUSE = register(new TerrorHouseAmbient());
    public final CustomAmbient BLIZZARD = register(new BlizzardAmbient());

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                CustomAmbientListener::new,
                () -> new BiomesOnChunkLoad(),
                () -> new AmbientWeatherListener(),
                () -> new AmbientFixedTimeListener()
        );
    }

    @Override
    public String key(CustomAmbient registryObject) {
        return registryObject.getId();
    }

    @Override
    public void bootstrap(BootstrapContext context) throws IOException {
        if (RestartManager.isFirstLaunch()) {
            OMCLogger.infoFormatted("Suppression du datapack/" + ambientDatapack.ID_DATAPACK_INJECTED);
            ambientDatapack.cleanupBootstrap(context);
        }
    }

    @Override
    public void init() {
        boolean changed = RestartManager.isFirstLaunch() || checkIfAmbientChange();

        for (CustomAmbient ambient : values()) {
            ambient.getAmbientBuilder().runInjectors(ambient, ambientDatapack);
        }

        // todo: remove ReloadConfig et convertir en REstartManagaer
        if (changed) {
            try {
                ambientDatapack.buildRuntime();
                RestartManager.require("Ambients : datapack régénéré");
            } catch (IOException e) {
                OMCLogger.error("Erreur survenue durant le build du datapack lors du runtime {}", e.getMessage());
            }
        } else {
            OMCLogger.infoFormatted("Aucun ambient rajouté, inutile de redémarrer le serveur");
        }
    }

    private boolean checkIfAmbientChange() {
        net.minecraft.core.Registry<Biome> biomeRegistry =
                MinecraftServer.getServer().registryAccess().lookupOrThrow(Registries.BIOME);

        long numberOfAmbient = values().stream()
                .filter(ambient -> ambient.getAmbientBuilder().utilizeBiome())
                .count();
        long numberOfVanillaBiome = biomeRegistry.keySet().stream()
                .filter(key -> !key.getNamespace().equals(NAMESPACE))
                .map(Identifier::getPath)
                .distinct()
                .count();

        long numberOfBiomeVariant = numberOfAmbient * numberOfVanillaBiome;
        long numberOfBiomeVarientInDatapack = countBiomeJsonOnDisk();

       // * On regarde si notre nombre de variante de biome, est pas égale aux nombres de variente de biome dans le datapack
        // si ça a changé ça veut dire qu'il y a des nouveaux biomes ou des nouvelles ambiences
        return numberOfBiomeVariant != numberOfBiomeVarientInDatapack;
    }

    private long countBiomeJsonOnDisk() {
        Path biomeDir = ambientDatapack.getBiomeDirectory();

        if (biomeDir == null || !Files.isDirectory(biomeDir)) return -1;

        try (Stream<Path> files = Files.walk(biomeDir)) {
            return files.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".json"))
                    .count();
        } catch (IOException e) {
            return -1;
        }
    }
}
