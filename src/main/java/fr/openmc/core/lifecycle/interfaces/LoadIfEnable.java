package fr.openmc.core.lifecycle.interfaces;

import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.registry.hooks.Hooks;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

/**
 * Charge la feature ou le listener si un hook est active.
 * Le hook est determine par le parametre generique de l'interface.
 */
public interface LoadIfEnable <T extends Hooks> {

    /**
     * Indique si la feature doit etre chargee selon l'etat du hook cible.
     *
     * @return True si le hook est actif et la feature doit etre chargée
     */
    default boolean shouldLoad() {
        try {
            Class<T> hookClass = resolveHookClass();
            if (hookClass == null)
                return false;

            return Hooks.isEnabled(hookClass);
        } catch (Exception e) {
            OMCLogger.errorFormatted("Le plugin n'arrive pas à lancer la classe {} car une erreur est survenue : {}, ",
                    this.getClass().getSimpleName(), e.getMessage(), e);
            return false;
        } catch (NoClassDefFoundError e) {
            OMCLogger.errorFormatted("Le plugin n'arrive pas à lancer la classe {} car {} n'existe pas.",
                    this.getClass().getSimpleName(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * Resolue la classe du hook a partir du parametre generique.
     *
     * @return Classe du hook cible, ou null si non resolu
     */
    private Class<T> resolveHookClass() {
        for (Type type : getClass().getGenericInterfaces()) {
            if (type instanceof ParameterizedType parameterizedType) {
                Type rawType = parameterizedType.getRawType();
                if (rawType instanceof Class<?> rawClass && LoadIfEnable.class.isAssignableFrom(rawClass)) {
                    Type arg = parameterizedType.getActualTypeArguments()[0];
                    if (arg instanceof Class<?> hookClass && Hooks.class.isAssignableFrom(hookClass)) {
                        return (Class<T>) hookClass;
                    }
                }
            }
        }
        return null;
    }
}
