package fr.openmc.core.utils.nms.entity;

import fr.openmc.api.omcplayer.OMCPlayer;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class EntityTeleportNMS {
    private EntityTeleportNMS() {}

    public static void sendTeleportPacket(Player receiver, int entityId, Location loc) {
        ServerPlayer nmsReceiver = OMCPlayer.unwrapCraftPlayer(receiver).getHandle();

        ClientboundEntityPositionSyncPacket packet = new ClientboundEntityPositionSyncPacket(
                entityId,
                PositionPath.of(new Vec3(loc.getX(), loc.getY(), loc.getZ())),
                loc.getYaw(),
                loc.getPitch(),
                false
        );

        nmsReceiver.connection.send(packet);
    }
}
