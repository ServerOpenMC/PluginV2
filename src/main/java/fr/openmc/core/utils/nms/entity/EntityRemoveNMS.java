package fr.openmc.core.utils.nms.entity;

import fr.openmc.api.omcplayer.OMCPlayer;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.entity.Player;

public class EntityRemoveNMS {
    private EntityRemoveNMS() {}

    public static void sendRemovePacket(Player receiver, int entityId) {
        ServerPlayer nmsReceiver = OMCPlayer.unwrapCraftPlayer(receiver).getHandle();

        ClientboundRemoveEntitiesPacket packet = new ClientboundRemoveEntitiesPacket(entityId);
        nmsReceiver.connection.send(packet);
    }
}
