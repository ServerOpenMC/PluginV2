package fr.openmc.core.features.events.contents.deposit.listener;

import de.oliver.fancynpcs.api.events.NpcInteractEvent;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.deposit.DepositEventManager;
import fr.openmc.core.features.events.contents.deposit.menu.DepositMenu;
import fr.openmc.core.features.events.contents.deposit.models.DepositEvent;
import fr.openmc.core.features.events.contents.deposit.models.DepositEventModel;
import fr.openmc.core.features.events.contents.deposit.registry.DepositEventsRegistryLoader;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class DepositListener implements Listener {

    private static final DepositEventManager DEPOSIT_EVENT_MANAGER = OMCRegistry.FEATURES.DEPOSIT_EVENT.get();

    @EventHandler
    public void onNpcClick(NpcInteractEvent event) {
        String npcName = event.getNpc().getData().getName();
        OMCPlayer player = OMCPlayer.of(event.getPlayer());

        for (DepositEvent e : DepositEventsRegistryLoader.DEPOSIT_EVENT.values()) {
            if (e.getNpcId().equals(npcName)) {
                if (!DEPOSIT_EVENT_MANAGER.isActive(e)) {
                    boolean ended = DEPOSIT_EVENT_MANAGER.getInfo(e).map(DepositEventModel::isEnded).orElse(false);

                    player.message().sendError(
                            TranslationManager.translation((ended ? "feature.events.deposit.ended" : "feature.events.deposit.not_started"), e.getName())
                    );
                    player.closeInventory();
                } else {
                    new DepositMenu(player, e).open();
                }
            }
        }
    }

}
