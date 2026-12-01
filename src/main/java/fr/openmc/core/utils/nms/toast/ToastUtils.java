package fr.openmc.core.utils.nms.toast;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.advancements.*;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.bukkit.Material;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ToastUtils {
    private ToastUtils() {}
    private static final Identifier TOAST_IDENTIFIER = Identifier.fromNamespaceAndPath("omc", "custom_toast");
    private static final AdvancementRequirements ADV_REQUIREMENTS = AdvancementRequirements.allOf(Set.of("c"));

    /**
     * Affiche un Toast (= pop up lorsqu'on obtient un succes) Customisable
     * @param player Le joueur ciblé
     * @param material le material utilisé
     * @param name le component du nom
     * @param type le type du succes
     */
    public static void sendCustomToast(
            Player player,
            Material material,
            Component name,
            AdvancementType type) {
        sendCustomToast(player, new org.bukkit.inventory.ItemStack(material), name, Component.empty(), type);
    }

    /**
     * Affiche un Toast (= pop up lorsqu'on obtient un succes) Customisable
     * @param player Le joueur ciblé
     * @param item l'item utilisé
     * @param name le Component du nom
     * @param description le Component de la description
     * @param type le type du succes
     */
    public static void sendCustomToast(
            Player player,
            org.bukkit.inventory.ItemStack item,
            Component name,
            Component description,
            AdvancementType type) {
        Advancement adv = new Advancement(
                Optional.empty(),
                Optional.of(new DisplayInfo(
                        ItemStackTemplate.fromNonEmptyStack(CraftItemStack.asNMSCopy(item)),
                        PaperAdventure.asVanilla(name),
                        PaperAdventure.asVanilla(description),
                        Optional.empty(),
                        type,
                        true,
                        false,
                        true
                )),
                AdvancementRewards.EMPTY,
                Map.of(),
                ADV_REQUIREMENTS,
                false
        );

        AdvancementHolder holder = new AdvancementHolder(TOAST_IDENTIFIER, adv);
        ClientboundUpdateAdvancementsPacket.PositionedAdvancement positionedAdvancement = new ClientboundUpdateAdvancementsPacket.PositionedAdvancement(
                holder,
                0,
                0
        );

        AdvancementProgress progress = new AdvancementProgress();
        progress.update(ADV_REQUIREMENTS);
        progress.grantProgress("c");

        ServerPlayer nmsPlayer = ((CraftPlayer) player).getHandle();
        nmsPlayer.connection.send(new ClientboundUpdateAdvancementsPacket(
                false,
                List.of(positionedAdvancement),
                Set.of(),
                Map.of(TOAST_IDENTIFIER, progress),
                true
        ));

        nmsPlayer.connection.send(new ClientboundUpdateAdvancementsPacket(
                false,
                List.of(),
                Set.of(TOAST_IDENTIFIER),
                Map.of(),
                false
        ));
    }

    /**
     * Affiche un Toast (= pop up lorsqu'on obtient un succes) Customisable
     * @param player Le joueur ciblé
     * @param toastData wrapper qui contient les données du taost
     */
    public static void sendCustomToast(
            Player player,
            CustomToastData toastData) {
        sendCustomToast(player,
                toastData.icon(),
                toastData.name(),
                toastData.description(),
                toastData.type()
        );
    }
}
