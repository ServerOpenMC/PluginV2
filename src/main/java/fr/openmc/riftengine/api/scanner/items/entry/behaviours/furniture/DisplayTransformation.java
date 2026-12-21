package fr.openmc.riftengine.api.scanner.items.entry.behaviours.furniture;

import fr.openmc.core.utils.YmlUtils;

import java.util.Map;

public record DisplayTransformation(ItemDisplayMode mode, Vec3 translation, Vec3 scale,
                                    Quat leftRotation, Quat rightRotation,
                                    String adjustLegacyModel) {

    static DisplayTransformation from(Map<?, ?> m) {
        return new DisplayTransformation(
                parseMode(m.get("transform")),
                Vec3.parseVec(m.get("translation"), Vec3.ZERO),
                Vec3.parseVec(m.get("scale"), Vec3.ONE),
                Quat.parseQuat(m.get("left_rotation")),
                Quat.parseQuat(m.get("right_rotation")),
                YmlUtils.getString(m, "adjust_legacy_model", null)
        );
    }

    public enum ItemDisplayMode {
        HEAD, FIXED
    }

    private static ItemDisplayMode parseMode(Object raw) {
        if (raw == null) return ItemDisplayMode.FIXED;

        try {
            return ItemDisplayMode.valueOf(raw.toString().toUpperCase());
        } catch (Exception e) {
            return ItemDisplayMode.FIXED;
        }
    }
}