package fr.openmc.core.features.animations.listeners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import fr.openmc.core.OMCPlugin;
import org.bukkit.entity.Player;

public class BlockSelfInteractionListener {

    public static void register() {
        ProtocolLibrary.getProtocolManager().addPacketListener(
                new PacketAdapter(
                        OMCPlugin.getInstance(),
                        ListenerPriority.LOWEST,
                        PacketType.Play.Client.ATTACK,
                        PacketType.Play.Client.USE_ENTITY
                ) {
                    @Override
                    public void onPacketReceiving(PacketEvent event) {
                        Player player = event.getPlayer();

                        if (!EmoteListener.playingAnimations.containsKey(player)) return;

                        int entityId = event.getPacket()
                                .getIntegers()
                                .read(0);

                        if (entityId == player.getEntityId()) {
                            event.setCancelled(true);
                        }
                    }
                }
        );
    }
}
