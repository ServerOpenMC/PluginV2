package fr.openmc.core.features.displays.scoreboards.sb;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.api.scoreboard.SternalBoard;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.city.models.city.City;
import fr.openmc.core.features.city.sub.war.War;
import fr.openmc.core.features.city.sub.war.WarManager;
import fr.openmc.core.features.displays.scoreboards.BaseScoreboard;
import fr.openmc.core.utils.MathUtils;
import fr.openmc.core.utils.bedrock.CharRemplacementUtils;
import fr.openmc.core.utils.text.DateUtils;
import fr.openmc.core.utils.text.DirectionUtils;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

import static fr.openmc.core.utils.text.fonts.SmallCapsUtils.toSmall;
import static fr.openmc.core.utils.text.fonts.SmallCapsUtils.toSmallComponent;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;

public class CityWarScoreboard extends BaseScoreboard {
    private final WarManager warManager = OMCRegistry.CITY_FEATURES.WAR;
    @Override
    protected void updateTitle(OMCPlayer player, SternalBoard board) {
        board.updateTitle(getTitle());
    }

    @Override
    public void update(OMCPlayer player, SternalBoard board) {

        City city = City.ofPlayer(player.getUniqueId());
        if (city == null || !city.isInWar()) return;

        War war = city.getWar();
        City enemyCity = war.getCityAttacker().equals(city) ? war.getCityDefender() : war.getCityAttacker();

        List<Component> lines = new ArrayList<>(MainScoreboard.getDefaultLines(player, true));

        lines.add(MiniMessage.miniMessage()
                .deserialize(
                        "<gradient:#FF0000:#FF7F7F><title></gradient>",
                        Placeholder.component("title", TranslationManager.translation("feature.displays.scoreboard.citywar.title", true))
                )
                .decoration(TextDecoration.BOLD, true));

        lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                .append(TranslationManager.translation(player, "feature.displays.scoreboard.citywar.enemy.label", true).color(TextColor.color(0xAAAAAA)))
                .appendSpace()
                .append(toSmall(player, enemyCity.getName()).color(TextColor.color(0xFF0634)))
        );

        Component phaseComponent;
        switch (war.getPhase()) {
            case PREPARATION -> phaseComponent = MiniMessage.miniMessage()
                    .deserialize("<gradient:#FF7518:#FFD580><title></gradient>",
                            Placeholder.component("title", toSmallComponent(player, warManager.getFormattedPhase(war.getPhase()))));
            case COMBAT -> phaseComponent = toSmallComponent(player, warManager.getFormattedPhase(war.getPhase()))
                    .color(TextColor.color(0xFC1C1C));
            case ENDED -> phaseComponent = toSmallComponent(player, warManager.getFormattedPhase(war.getPhase()))
                    .color(NamedTextColor.GRAY);
            default -> phaseComponent = toSmallComponent(player, warManager.getFormattedPhase(war.getPhase()))
                    .color(NamedTextColor.WHITE);
        }

        lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                .append(TranslationManager.translation(player, "feature.displays.scoreboard.citywar.phase.label", true).color(NamedTextColor.GRAY))
                .appendSpace()
                .append(phaseComponent)
        );

        Chunk chunk = enemyCity.getMascot().getChunk();
        World world = chunk.getWorld();
        int x = (chunk.getX() << 4) + 8;
        int z = (chunk.getZ() << 4) + 8;
        int y = world.getHighestBlockYAt(x, z);

        LivingEntity mascot = city.getMascot() != null ? (LivingEntity) city.getMascot().getEntity() : null;
        LivingEntity enemyMascot = enemyCity.getMascot() != null ? (LivingEntity) enemyCity.getMascot().getEntity() : null;

        Location mascotLocation = enemyMascot != null ? enemyMascot.getLocation() : new Location(world, x, y, z);
        String direction = DirectionUtils.getDirectionArrow(player, mascotLocation);
        double distance = mascotLocation.distance(player.getLocation());
        int rounded = (int) Math.round(distance);

        lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                .append(TranslationManager.translation(player, "feature.displays.scoreboard.citywar.distance.label", true).color(NamedTextColor.GRAY))
                .appendSpace()
                .append(text(direction, TextColor.color(0xFFE206)))
                .appendSpace()
                .append(text("(%s)".formatted(rounded), TextColor.color(0xFFFE35)))
        );


        switch (war.getPhase()) {
            case PREPARATION -> lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                    .append(TranslationManager.translation(player, "feature.displays.scoreboard.citywar.starts_in.label", true).color(NamedTextColor.GRAY))
                    .appendSpace()
                    .append(text(DateUtils.convertSecondToTime(war.getPreparationTimeRemaining()), TextColor.color(0xF52727)))
            );

            case COMBAT -> {
                if (mascot != null)
                    lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                            .append(TranslationManager.translation(player, "feature.displays.scoreboard.citywar.mascot.label", true).color(NamedTextColor.GRAY))
                            .appendSpace()
                            .append(getColoredHealth(mascot))
                    );

                if (enemyMascot != null)
                    lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                            .append(TranslationManager.translation(player, "feature.displays.scoreboard.citywar.enemy.label", true).color(NamedTextColor.GRAY))
                            .appendSpace()
                            .append(getColoredHealth(enemyMascot))
                    );

                lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                        .append(TranslationManager.translation(player, "feature.displays.scoreboard.citywar.ends_in.label", true).color(NamedTextColor.GRAY))
                        .appendSpace()
                        .append(text(DateUtils.convertSecondToTime(war.getCombatTimeRemaining()), TextColor.color(0xF52727)))
                );
            }

            case ENDED -> lines.add(text("  " + CharRemplacementUtils.getPointChar(player) + " ", NamedTextColor.DARK_GRAY)
                    .append(TranslationManager.translation(player, "feature.displays.scoreboard.citywar.state.label", true).color(NamedTextColor.GRAY))
                    .appendSpace()
                    .append(TranslationManager.translation(player,"feature.displays.scoreboard.citywar.state.ended", true).color(NamedTextColor.GRAY))
            );
        }

        lines.add(empty());
        lines.add(getFooter());

        board.updateLines(lines);
    }

    @Override
    public boolean shouldDisplay(OMCPlayer player) {
        if (!player.getWorld().getName().equalsIgnoreCase("world")) return false;
        City city = City.ofPlayer(player.getUniqueId());
        return city != null && city.isInWar();
    }

    @Override
    public int priority() {
        return 100;
    }

    @Override
    protected int updateInterval(Player player) {
        return 1;
    }

    private Component getColoredHealth(LivingEntity entity) {
        if (entity.isDead())
            return TranslationManager.translation(
                    "feature.displays.scoreboard.citywar.mascot.dead", true,
                    Component.text(FontImageWrapper.replaceFontImages(":dead1:"))
            ).color(TextColor.color(0xFF3246));

        double health = entity.getHealth();
        double maxHealth = entity.getAttribute(Attribute.MAX_HEALTH).getValue();
        double ratio = health / maxHealth;

        int fullLifeColor = 0x14FF59; // Vert
        int noLifeColor = 0xFF3D1F;   // Rouge

        double lerpRatio = 1.0 - ratio;
        int interpolatedColor = MathUtils.lerpColor(fullLifeColor, noLifeColor, lerpRatio);
        TextColor color = TextColor.color(interpolatedColor);

        return text("%d/%d %s".formatted((int) health, (int) maxHealth, FontImageWrapper.replaceFontImages(":heart:")), color);
    }
}
