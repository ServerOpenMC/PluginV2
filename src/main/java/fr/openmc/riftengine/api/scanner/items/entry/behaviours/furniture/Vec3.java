package fr.openmc.riftengine.api.scanner.items.entry.behaviours.furniture;

import fr.openmc.core.utils.YmlUtils;

import java.util.Map;

public record Vec3(double x, double y, double z) {
    public static final Vec3 ZERO = new Vec3(0, 0, 0);
    public static final Vec3 ONE = new Vec3(1, 1, 1);

    public static Vec3 parseVec(Object raw, Vec3 def) {
        if (raw instanceof Number n) return new Vec3(n.doubleValue(), n.doubleValue(), n.doubleValue());
        if (!(raw instanceof Map<?, ?> m)) return def;
        return new Vec3(
                YmlUtils.getDouble(m, "x", def.x()),
                YmlUtils.getDouble(m, "y", def.y()),
                YmlUtils.getDouble(m, "z", def.z())
        );
    }
}