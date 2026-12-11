package fr.openmc.core.utils.nms;

import fr.openmc.api.omcplayer.OMCPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import org.bukkit.entity.Player;

public class SkullNMS {
    private SkullNMS() {}

    public static ItemStack getPlayerSkullNMS(Player player) {
        ServerPlayer nmsPlayer = OMCPlayer.unwrapCraftPlayer(player).getHandle();
        ItemStack skull = new ItemStack(Items.PLAYER_HEAD);

        ResolvableProfile profile = ResolvableProfile.createResolved(nmsPlayer.getGameProfile());

        skull.set(DataComponents.PROFILE, profile);
        return skull;
    }
}
