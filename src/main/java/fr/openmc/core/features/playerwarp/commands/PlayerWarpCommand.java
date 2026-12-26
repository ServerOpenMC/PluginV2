package fr.openmc.core.features.playerwarp.commands;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.playerwarp.PlayerWarp;
import fr.openmc.core.features.playerwarp.PlayerWarpManager;
import fr.openmc.core.features.playerwarp.commands.autocomplete.PlayerWarpAutoComplete;
import fr.openmc.core.features.playerwarp.menu.PlayerWarpMenu;
import fr.openmc.core.features.playerwarp.utils.PlayerWarpUtils;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.format.NamedTextColor;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.CommandPlaceholder;
import revxrsal.commands.annotation.Description;
import revxrsal.commands.annotation.Named;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.annotation.SuggestWith;
import revxrsal.commands.bukkit.annotation.CommandPermission;

@Command({"playerwarp", "pwarp"})
public class PlayerWarpCommand {

    @CommandPlaceholder
    @Description("Ouvrir le menu des warps")
    @CommandPermission("omc.commands.playerwarp")
    public void menu(OMCPlayer player) {
        new PlayerWarpMenu(player).open();
    }

    @Subcommand("set")
    @Description("Définir ou déplacer votre warp à votre position")
    @CommandPermission("omc.commands.playerwarp.set")
    public void set(OMCPlayer player) {
        boolean alreadyHasWarp = PlayerWarpManager.hasWarp(player.getUniqueId());

        if (!PlayerWarpManager.setWarp(player.getUniqueId(), player.getLocation())) {
            player.message().sendError(
                    TranslationManager.translation("feature.playerwarp.command.set.error"),
                    Prefix.PWARP,
                    true
            );
            return;
        }

        player.message().sendSuccess(
                TranslationManager.translation(
                        alreadyHasWarp
                                ? "feature.playerwarp.command.set.updated"
                                : "feature.playerwarp.command.set.created"
                ),
                Prefix.PWARP,
                true
        );
    }

    @Subcommand("name")
    @Description("Définir le nom de votre warp")
    @CommandPermission("omc.commands.playerwarp.name")
    public void name(OMCPlayer player, @Named("nom") String name) {
        if (!PlayerWarpManager.hasWarp(player.getUniqueId())) {
            player.message().sendError(
                    TranslationManager.translation("feature.playerwarp.command.name.no_warp"),
                    Prefix.PWARP,
                    true
            );
            return;
        }

        if (!PlayerWarpUtils.isValidName(name)) {
            player.message().sendError(
                    TranslationManager.translation("feature.playerwarp.command.name.invalid"),
                    Prefix.PWARP,
                    true
            );
            return;
        }

        if (!PlayerWarpManager.setWarpName(player.getUniqueId(), name)) {
            player.message().sendError(
                    TranslationManager.translation("feature.playerwarp.command.name.error"),
                    Prefix.PWARP,
                    true
            );
            return;
        }

        player.message().sendSuccess(
                TranslationManager.translation(
                        "feature.playerwarp.command.name.success",
                        PlayerWarpUtils.parseName(name)
                ),
                Prefix.PWARP,
                true
        );
    }

    @Subcommand("tp")
    @Description("Se téléporter au warp d'un joueur")
    @CommandPermission("omc.commands.playerwarp.teleport")
    public void tp(
            OMCPlayer player,
            @Named("joueur") @SuggestWith(PlayerWarpAutoComplete.class) OMCOfflinePlayer target
    ) {
        PlayerWarp warp = PlayerWarpManager.getWarp(target.getUniqueId());

        if (warp == null) {
            player.message().sendError(
                    TranslationManager.translation(
                            "feature.playerwarp.command.tp.not_found",
                            target.getNameWithHead().color(NamedTextColor.YELLOW)
                    ),
                    Prefix.PWARP,
                    true
            );
            return;
        }

        PlayerWarpManager.teleport(player, warp);
    }

    @Subcommand({"remove"})
    @Description("Supprimer votre warp")
    @CommandPermission("omc.commands.playerwarp.remove")
    public void remove(OMCPlayer player) {
        if (!PlayerWarpManager.hasWarp(player.getUniqueId())) {
            player.message().sendError(
                    TranslationManager.translation("feature.playerwarp.command.remove.none"),
                    Prefix.PWARP,
                    true
            );
            return;
        }

        if (!PlayerWarpManager.deleteWarp(player.getUniqueId())) {
            player.message().sendError(
                    TranslationManager.translation("feature.playerwarp.command.remove.error"),
                    Prefix.PWARP,
                    true
            );
            return;
        }

        player.message().sendSuccess(
                TranslationManager.translation("feature.playerwarp.command.remove.success"),
                Prefix.PWARP,
                true
        );
    }
}
