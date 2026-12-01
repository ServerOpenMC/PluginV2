package fr.openmc.core.features.mainmenu;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.api.packetmenulib.PacketMenuLib;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.mainmenu.commands.MainMenuCommand;
import fr.openmc.core.features.mainmenu.listeners.MainMenuListener;
import fr.openmc.core.features.mainmenu.menus.Page1;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.features.annotations.Credit;
import fr.openmc.core.hooks.ProtocolLibHook;

import java.util.Set;

@Credit(developers = {"miseur"}, graphist = {"Tfloa"})
public class MainMenu extends Feature implements HasCommands {
    @Override
    public void onEnable() {
        new MainMenuListener(OMCPlugin.getInstance(), this);
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new MainMenuCommand(this)
        );
    }

    public void openMainMenu(OMCPlayer player) {
        PacketMenuLib.openMenu(new Page1(player), player);
    }
}
