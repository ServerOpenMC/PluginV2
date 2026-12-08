package fr.openmc.core.features.homes.command;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.features.homes.command.autocomplete.HomeWorldAddAutoComplete;
import fr.openmc.core.features.homes.command.autocomplete.HomeWorldRemoveAutoComplete;
import fr.openmc.core.features.homes.registry.HomeRegistry;
import fr.openmc.core.features.homes.world.DisabledWorldHome;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import revxrsal.commands.annotation.*;
import revxrsal.commands.bukkit.annotation.CommandPermission;

@Command("homeworld")
@Description("Permet de définir les mondes où les homes sont interdits")
@CommandPermission("omc.admins.commands.home.world")
public class HomeWorldCommand {
    private final DisabledWorldHome disabledWorldHome = HomeRegistry.HOME_FEATURES.DISABLED_WORLD_HOME;

    @Subcommand("add")
    @Description("Set the world where homes are disabled")
    @CommandPermission("omc.admins.commands.home.world.add")
    public void setHomeDisabledWorld(
            OMCPlayer player,
            @Named("homeWorldAdd") @SuggestWith(HomeWorldAddAutoComplete.class) String worldName
    ) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            player.message().sendError(TranslationManager.translation("feature.homes.world.not_found"), Prefix.HOME, true);
            return;
        }

        if (disabledWorldHome.isDisabledWorld(world)) {
            player.message().sendError(
                    TranslationManager.translation(
                            "feature.homes.world.already_disabled",
                            Component.text(world.getName()).color(NamedTextColor.YELLOW)
                    ),
                    Prefix.HOME,
                    true
            );
            return;
        }

        disabledWorldHome.addDisabledWorld(world, player);
        player.message().sendSuccess(
                TranslationManager.translation(
                        "feature.homes.world.added",
                        Component.text(world.getName()).color(NamedTextColor.YELLOW)
                ),
                Prefix.HOME,
                true
        );
    }

    @Subcommand("remove")
    @Description("Remove the world where homes are disabled")
    @CommandPermission("omc.admins.commands.home.world")
    public void removeWorld(OMCPlayer player, @SuggestWith(HomeWorldRemoveAutoComplete.class) String worldName) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            player.message().sendError(
                    TranslationManager.translation(
                            "feature.homes.world.remove.not_found",
                            Component.text(worldName).color(NamedTextColor.YELLOW)
                    ),
                    Prefix.HOME,
                    true
            );
            return;
        }

        if (disabledWorldHome.isDisabledWorld(world)) {
            disabledWorldHome.removeDisabledWorld(world);
            player.message().sendSuccess(
                    TranslationManager.translation(
                            "feature.homes.world.removed",
                            Component.text(world.getName()).color(NamedTextColor.YELLOW)
                    ),
                    Prefix.HOME,
                    true
            );
        } else {
            player.message().sendError(
                    TranslationManager.translation(
                            "feature.homes.world.not_disabled",
                            Component.text(world.getName()).color(NamedTextColor.YELLOW)
                    ),
                    Prefix.HOME,
                    true
            );
        }
    }

    @Subcommand("list")
    @Description("List the worlds where homes are disabled")
    @CommandPermission("omc.admins.commands.home.world")
    public void listWorlds(OMCPlayer player) {
        if (disabledWorldHome.getDisabledWorlds().isEmpty()) {
            player.message().sendError(TranslationManager.translation("feature.homes.world.list.empty"), Prefix.HOME, true);
            return;
        }
        player.message().sendInfo(TranslationManager.translation("feature.homes.world.list.title"), Prefix.HOME, true);
        disabledWorldHome.getDisabledWorlds().forEach(worldName1 ->
                player.sendMessage(
                        TranslationManager.translation(
                                "feature.homes.world.list.item",
                                Component.text(worldName1).color(NamedTextColor.YELLOW),
                                disabledWorldHome.getDisabledWorldInfo(worldName1)
                        )
                ));
    }

}
