package fr.openmc.core.features.events.contents.opening;

import fr.openmc.api.cooldown.DynamicCooldownManager;
import fr.openmc.core.OMCRegistry;
import org.bukkit.entity.Player;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Description;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.bukkit.annotation.CommandPermission;

@Command({"opening"})
@Description("Les commandes d'ouverture")
public class OpenCommand {
    private static final OpenManager OPEN_MANAGER = OMCRegistry.FEATURES.OPEN.get();
    private static final DynamicCooldownManager DYNAMIC_COOLDOWN_MANAGER = OMCRegistry.FEATURES.DYNAMIC_COOLDOWN.get();

    @Subcommand("start")
    @CommandPermission("omc.admins.commands.open.start")
    public void startCommand(Player player) {
        OPEN_MANAGER.startOpening(player);
    }

    @Subcommand("end")
    @CommandPermission("omc.admins.commands.open.end")
    public void endCommand(Player player) {
        DYNAMIC_COOLDOWN_MANAGER.clear(OpenManager.COOLDOWN_NAME);
        OPEN_MANAGER.endOpening();
    }
}
