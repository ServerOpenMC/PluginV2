package fr.openmc.core.lifecycle.registries;

import fr.openmc.core.CommandsManager;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasFeature;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.LoadIfEnable;
import fr.openmc.core.lifecycle.registries.models.context.RegistryContext;
import fr.openmc.core.lifecycle.registries.models.context.RegistryLoadingType;
import fr.openmc.core.lifecycle.registries.models.registry.LifecycleRegistry;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public abstract class RegistryLoader implements LifecycleRegistry {
    private static final List<LifecycleRegistry> loadedRegistries = new ArrayList<>();
    private List<RegistryContext> contextsCache = null;

    protected abstract List<RegistryContext> getContexts();

    @Override
    public void bootstrap(BootstrapContext context) {
        for (RegistryContext ctx : contexts()) {
            if (!ctx.has(RegistryLoadingType.BOOTSTRAP)) continue;

            bootstrapRegistry(context, ctx);
        }
    }

    public void bootstrapRegistry(BootstrapContext bootstrapContext, RegistryContext registryContext) {
        LifecycleRegistry r = null;
        try {
            r = load(registryContext);
            r.bootstrap(bootstrapContext);
            OMCLogger.successFormatted("Registre {} chargé pendant le bootstrap", r.getClass().getSimpleName());
        } catch (Throwable e) {
            OMCLogger.errorFormatted("Erreur lors du chargement du registre '{}' lors du bootstrap",
                    r != null ? r.getClass().getSimpleName() : registryContext.toString(), e);
        }
    }

    @Override
    public void init() {
        for (RegistryContext ctx : contexts()) {
            if (!ctx.has(RegistryLoadingType.RUNTIME)) continue;

            initRegistry(ctx, true);
        }
    }

    public void initRegistry(RegistryContext registryContext, boolean showLog) {
        if (registryContext.has(RegistryLoadingType.NOT_LOADED_UNIT_TEST) && OMCPlugin.isUnitTestVersion()) return;

        LifecycleRegistry r = load(registryContext);

        try {
            if (r instanceof LoadIfEnable<?> loadIfEnable && !loadIfEnable.shouldLoad()) return;

            if (r instanceof HasFeature hasFeature)
                OMCRegistry.FEATURES.register(hasFeature.featureEntry());

            if (r instanceof HasListeners hasListeners)
                OMCPlugin.registerEvents(hasListeners.getListeners());

            if (r instanceof HasCommands hasCommands)
                for (Object command : hasCommands.getCommands()) {
                    CommandsManager.getHandler().register(command);
                }

            r.onStart();
            if (showLog)
                OMCLogger.successFormatted("Registre {} chargé pendant le runtime", r.getClass().getSimpleName());
        } catch (Throwable e) {
            OMCLogger.errorFormatted("Erreur lors du chargement du registre '{}' lors du runtime",
                    r != null ? r.getClass().getSimpleName() : registryContext.toString(), e);
        }
    }

    @Override
    public void postInit() {
        for (RegistryContext ctx : contexts()) {
            if (!ctx.has(RegistryLoadingType.AFTER_IA)) continue;

            postInitRegistry(ctx, true);
        }
    }

    public void postInitRegistry(RegistryContext registryContext, boolean showLog) {
        if (registryContext.has(RegistryLoadingType.NOT_LOADED_UNIT_TEST) && OMCPlugin.isUnitTestVersion()) return;

        LifecycleRegistry r = null;

        try {
            r = load(registryContext);

            if (r instanceof LoadIfEnable<?> loadIfEnable && !loadIfEnable.shouldLoad()) return;

            if (r instanceof HasFeature hasFeature)
                OMCRegistry.FEATURES.register(hasFeature.featureEntry());

            if (r instanceof HasListeners hasListeners)
                OMCPlugin.registerEvents(hasListeners.getListeners());

            if (r instanceof HasCommands hasCommands)
                for (Object command : hasCommands.getCommands()) {
                    CommandsManager.getHandler().register(command);
                }

            r.postInit();
        } catch (Throwable e) {
            OMCLogger.errorFormatted("Erreur lors du chargement du registre après ItemsAdder", e);
        }

        if (r != null && showLog)
            OMCLogger.successFormatted("Registre {} chargé après ItemsAdder", r.getClass().getSimpleName());
    }

    @Override
    public void stop() {
        for (LifecycleRegistry r : loadedRegistries) {
            r.stop();
            OMCLogger.successFormatted("Registre {} stoppé", r.getClass().getSimpleName());
        }
        loadedRegistries.clear();
    }

    @Override
    public void onStart() {}

    private List<RegistryContext> contexts() {
        if (contextsCache == null)
            this.contextsCache = getContexts();
        return contextsCache;
    }

    private LifecycleRegistry load(RegistryContext ctx) {
        return load(ctx.get());
    }

    public LifecycleRegistry load(LifecycleRegistry registry) {
        if (!loadedRegistries.contains(registry)) loadedRegistries.add(registry);
        return registry;
    }
}
