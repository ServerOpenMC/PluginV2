package fr.openmc.riftengine.api.scanner.items.entry.behaviours.furniture;

import fr.openmc.core.utils.YmlUtils;
import fr.openmc.riftengine.api.scanner.items.entry.ItemInfo;
import fr.openmc.riftengine.api.scanner.items.entry.behaviours.EmptyBehaviour;
import fr.openmc.riftengine.api.scanner.items.entry.behaviours.IABehaviour;

import java.util.Map;

public record FurnitureBehaviour(
        boolean enabled,
        FurnitureEntityType entity,
        boolean gravity,
        boolean solid,
        boolean small,
        boolean fixedRotation,
        boolean oppositeDirection,
        boolean shiftInteractRotate,
        boolean dropWhenMined,
        int lightLevel,
        Hitbox hitbox,
        DisplayTransformation transformation
) implements IABehaviour {

    public record Hitbox(double length, double width, double height,
                         double lengthOffset, double widthOffset, double heightOffset) {
        public static final Hitbox DEFAULT = new Hitbox(1, 1, 1,
                0, 0, 0);

        static Hitbox from(Map<?, ?> m) {
            if (m == null) return DEFAULT;
            return new Hitbox(
                    YmlUtils.getDouble(m, "length", 1d),
                    YmlUtils.getDouble(m, "width", 1d),
                    YmlUtils.getDouble(m, "height", 1d),
                    YmlUtils.getDouble(m, "length_offset", 0d),
                    YmlUtils.getDouble(m, "width_offset", 0d),
                    YmlUtils.getDouble(m, "height_offset", 0d));
        }
    }

    public static IABehaviour detect(ItemInfo info, Map<?, ?> data) {
        Map<?, ?> section = findSection(data);
        if (section == null) return new EmptyBehaviour();
        return from(info, section);
    }

    private static Map<?, ?> findSection(Map<?, ?> data) {
        for (String root : new String[]{"behaviours", "specific_properties"}) {
            if (data.get(root) instanceof Map<?, ?> parent && parent.containsKey("furniture")) {
                if (parent.get("furniture") instanceof Map<?, ?> f) {
                    return f;
                }
                return Map.of();
            }
        }
        return null;
    }

    private static FurnitureBehaviour from(ItemInfo info, Map<?, ?> f) {
        FurnitureEntityType entity = FurnitureEntityType.parse(info, f.get("entity"));

        DisplayTransformation transformation = entity == FurnitureEntityType.ITEM_DISPLAY
                ? (DisplayTransformation.from(f.get("display_transformation") instanceof Map<?, ?> t ? t : Map.of()))
                : null;

        return new FurnitureBehaviour(
                YmlUtils.getBool(f, "enabled", true),
                entity,
                YmlUtils.getBool(f, "gravity", false),
                YmlUtils.getBool(f, "solid", false),
                YmlUtils.getBool(f, "small", false),
                YmlUtils.getBool(f, "fixed_rotation", false),
                YmlUtils.getBool(f, "opposite_direction", false),
                YmlUtils.getBool(f, "shift_interact_rotate", true),
                YmlUtils.getBool(f, "drop_when_mined", true),
                YmlUtils.getInt(f, "light_level", 0),
                Hitbox.from(f.get("hitbox") instanceof Map<?, ?> h ? h : null),
                transformation
        );
    }
}