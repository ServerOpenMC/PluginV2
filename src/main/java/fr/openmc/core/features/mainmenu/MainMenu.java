package fr.openmc.core.features.mainmenu;

import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.api.packetmenulib.PacketMenuLib;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.mainmenu.commands.MainMenuCommand;
import fr.openmc.core.features.mainmenu.listeners.MainMenuListener;
import fr.openmc.core.features.mainmenu.menus.Page1;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.features.annotations.Credit;
import fr.openmc.core.utils.text.messages.TranslationManager;
import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.advancements.*;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStackTemplate;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Credit(developers = {"miseur", "iambibi_"}, graphist = {"Tfloa"})
public class MainMenu extends Feature implements HasCommands, HasListeners {
    private final String PIPELINE_NAME = "omc_main_menu_injector";
    private final Identifier MENU_TAB_ID = Identifier.fromNamespaceAndPath("openmc_mainmenu", "mainmenu");

    private final Set<UUID> isModeAdvancementActived = new HashSet<>();
    private final Map<UUID, ClientboundUpdateAdvancementsPacket> mainMenuOpened = new ConcurrentHashMap<>();

    private ClientboundUpdateAdvancementsPacket tabMainMenuPacket;

    @Override
    public void onEnable() {
        this.tabMainMenuPacket = createMenuOnlyPacket();
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new MainMenuCommand(this)
        );
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                MainMenuListener::new
        );
    }

    public void inject(UUID playerUUID, ServerGamePacketListenerImpl connection) {
        Channel channel = connection.connection.channel;
        if (!channel.isOpen()) return;

        if (channel.pipeline().get(PIPELINE_NAME) != null) return;

        channel.pipeline().addBefore("packet_handler", PIPELINE_NAME, new ChannelDuplexHandler() {

            @Override
            public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                if (msg instanceof ServerboundSeenAdvancementsPacket packet) {
                    if (packet.getAction() == ServerboundSeenAdvancementsPacket.Action.OPENED_TAB
                            && packet.getTab() != null
                            && packet.getTab().getNamespace().equals("openmc_mainmenu")) {
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                OMCRegistry.FEATURES.MAIN_MENU.get().openMainMenu(OMCPlayer.of(playerUUID));
                            }
                        }.runTask(OMCPlugin.getInstance());
                    } else if (packet.getAction() == ServerboundSeenAdvancementsPacket.Action.CLOSED_SCREEN
                            && isModeAdvancementActived.remove(playerUUID)) {
                        connection.connection.send(tabMainMenuPacket);
                    }
                }
                super.channelRead(ctx, msg);
            }

            @Override
            public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
                if (msg instanceof ClientboundUpdateAdvancementsPacket packet) {
                    if (packet == tabMainMenuPacket) {
                        super.write(ctx, packet, promise);
                        return;
                    }

                    if (packet.shouldReset()) {
                        mainMenuOpened.put(playerUUID, packet);

                        if (isModeAdvancementActived.contains(playerUUID)) {
                            // * Mode succes normal
                            super.write(ctx, packet, promise);
                        } else {
                            // * Mode MainMenu OMC
                            super.write(ctx, tabMainMenuPacket, promise);
                        }
                        return;
                    }
                }
                super.write(ctx, msg, promise);
            }
        });
    }

    public void removeInject(UUID playerUUID) {
        isModeAdvancementActived.remove(playerUUID);
        mainMenuOpened.remove(playerUUID);
    }

    public void setModeAdvancement(OMCPlayer player) {
        UUID uuid = player.getUniqueId();
        isModeAdvancementActived.add(uuid);

        ClientboundUpdateAdvancementsPacket realTree = mainMenuOpened.get(uuid);
        if (realTree != null) {
            player.getServerPlayer().connection.send(realTree);
        }
    }

    public void openMainMenu(OMCPlayer player) {
        PacketMenuLib.openMenu(new Page1(player), player);
    }

    /**
     * Créé un packet de progrès vides avec écrit "Chargement..." en attendant que le menu principal soit affiché.
     *
     * @return Un packet {@link ClientboundUpdateAdvancementsPacket} avec les progrès vides.
     */
    private ClientboundUpdateAdvancementsPacket createMenuOnlyPacket() {
        AdvancementHolder holder = createMenuTabHolder();
        ClientboundUpdateAdvancementsPacket.PositionedAdvancement positioned =
                new ClientboundUpdateAdvancementsPacket.PositionedAdvancement(holder, 0, 0);
        return new ClientboundUpdateAdvancementsPacket(
                true,
                List.of(positioned),
                Set.of(),
                Map.of(),
                false
        );
    }

    private AdvancementHolder createMenuTabHolder() {
        DisplayInfo displayInfo = new DisplayInfo(
                ItemStackTemplate.fromNonEmptyStack(CraftItemStack.asNMSCopy(getMenuIcon())),
                PaperAdventure.asVanilla(TranslationManager.translation("feature.mainmenu.advancements.loading")),
                Component.empty(),
                Optional.of(new ClientAsset.ResourceTexture(
                        Identifier.fromNamespaceAndPath("minecraft", "textures/gui/advancements/backgrounds/stone.png")
                )),
                AdvancementType.GOAL,
                false, false, false
        );
        Advancement advancement = new Advancement(
                Optional.empty(),
                Optional.of(displayInfo),
                AdvancementRewards.EMPTY,
                Map.of(),
                new AdvancementRequirements(List.of()),
                false
        );
        return new AdvancementHolder(MENU_TAB_ID, advancement);
    }

    private org.bukkit.inventory.ItemStack getMenuIcon() {
        org.bukkit.inventory.ItemStack item = new org.bukkit.inventory.ItemStack(Material.PAPER);
        ItemMeta itemMeta = item.getItemMeta();
        assert itemMeta != null;
        itemMeta.setItemModel(NamespacedKey.minecraft("air"));
        itemMeta.setHideTooltip(true);
        item.setItemMeta(itemMeta);
        return item;
    }
}
