package fr.openmc.riftengine.api.scanner.items.entry.behaviours.furniture;

import fr.openmc.core.utils.YmlUtils;

import java.util.Map;

/**
 * Classe représentant une rotation dans l'espace 3D.
 * Généré avec IA, j'ai pas les connaissances néccésaires en math xD
 * @param x la position x
 * @param y la position y
 * @param z la position z
 * @param w la rotation w
 */
public record Quat(double x, double y, double z, double w) {
    public static final Quat IDENTITY = new Quat(0, 0, 0, 1);

    static Quat fromAxisAngleDegrees(double angleDeg, double ax, double ay, double az) {
        double len = Math.sqrt(ax * ax + ay * ay + az * az);
        if (len == 0) return IDENTITY;
        double half = Math.toRadians(angleDeg) / 2.0, s = Math.sin(half) / len;
        return new Quat(ax * s, ay * s, az * s, Math.cos(half));
    }

    public static Quat parseQuat(Object raw) {
        if (!(raw instanceof Map<?, ?> m)) return Quat.IDENTITY;

        if (m.get("axis_angle") instanceof Map<?, ?> aa) {
            Vec3 axis = aa.get("axis") instanceof Map<?, ?> a ?
                    Vec3.parseVec(a, Vec3.ZERO) : new Vec3(0, 1, 0);

            return Quat.fromAxisAngleDegrees(
                    YmlUtils.getDouble(aa, "angle", 0d),
                    axis.x(),
                    axis.y(),
                    axis.z()
            );
        }
        if (m.get("quaternion") instanceof Map<?, ?> q) {
            return new Quat(
                    YmlUtils.getDouble(q, "x", 0d),
                    YmlUtils.getDouble(q, "y", 0d),
                    YmlUtils.getDouble(q, "z", 0d),
                    YmlUtils.getDouble(q, "w", 1d)
            );
        }
        return Quat.IDENTITY;
    }
}