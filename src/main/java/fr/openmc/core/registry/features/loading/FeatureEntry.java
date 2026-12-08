package fr.openmc.core.registry.features.loading;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.registry.features.Feature;
import lombok.Getter;

import java.util.Set;
import java.util.function.Supplier;

public class FeatureEntry<F extends Feature> {
    private final Supplier<F> supplier;
    @Getter
    private final FeatureLoadingType loadingType;
    private final Set<FeatureFlag> flags;
    private F instance;

    public FeatureEntry(Supplier<F> supplier, FeatureLoadingType loadingType, FeatureFlag... flags) {
        this.supplier = supplier;
        this.loadingType = loadingType;
        this.flags = Set.of(flags);
    }

    public static <V extends Feature> FeatureEntry<V> of(FeatureLoadingType loadingType, Supplier<V> supplier, FeatureFlag... flags) {
        return new FeatureEntry<>(supplier, loadingType, flags);
    }

    public static <V extends Feature> FeatureEntry<V> of(Supplier<V> supplier, FeatureFlag... flags) {
        return FeatureEntry.of(FeatureLoadingType.NONE, supplier, flags);
    }

    public boolean isCreated() {
        return instance != null;
    }

    public F create() {
        if (instance == null)
            instance = supplier.get();

        return instance;
    }

    public boolean shouldLoad() {
        for (FeatureFlag flag : flags) {
            if (flag == null) {
                OMCLogger.errorFormatted("Un FeatureFlag est nul dans une feature");
                return false;
            }

            boolean blocked = switch (flag) {
                case FeatureFlag.NotInUnitTest _ -> OMCPlugin.isUnitTestVersion();
                case FeatureFlag.NeedApi needApi -> !needApi.isEnabled().get();
                default -> throw new IllegalStateException("FeatureFlag non implémenté dans FeatureEntry#shouldLoad() : " + flag);
            };

            if (blocked) return false;
        }
        return true;
    }

    public F get() {
        if (instance == null)
            throw new IllegalStateException("La feature n'est pas encore crée");
        return instance;
    }

    public boolean has(FeatureFlag flag) {
        return flags.contains(flag);
    }
}
