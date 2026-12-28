package fr.openmc.core.features.playerwarp.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public final class PlayerWarpUtils {

    public static final int MAX_NAME_LENGTH = 32;

    private static final LegacyComponentSerializer LEGACY_AMPERSAND = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private PlayerWarpUtils() {
        // classe utilitaire
    }

    /**
     * Convertit un nom de warp contenant des codes couleur (& ou §) en composant Adventure.
     *
     * @param name nom brut saisi par le joueur
     * @return le composant coloré, sans italique
     */
    public static Component parseName(String name) {
        if (name == null) return Component.empty();

        return LEGACY_AMPERSAND.deserialize(name.replace('§', '&'))
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    /**
     * Vérifie qu'un nom de warp est valide.
     *
     * @param name nom brut saisi par le joueur
     * @return true si le nom est valide, false sinon
     */
    public static boolean isValidName(String name) {
        if (name == null || name.isBlank() || name.length() > MAX_NAME_LENGTH) return false;
        if (name.contains("\n") || name.contains("\r")) return false;

        return !PlainTextComponentSerializer.plainText().serialize(parseName(name)).isBlank();
    }
}
