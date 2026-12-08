package fr.openmc.core.features.events.contents.weeklyevents.contents.contest.menu;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import fr.openmc.api.menulib.Menu;
import fr.openmc.api.menulib.template.ConfirmMenuTemplate;
import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.managers.ContestManager;
import fr.openmc.core.features.events.contents.weeklyevents.contents.contest.models.ContestPlayer;
import fr.openmc.core.features.events.contents.weeklyevents.registry.WeeklyEventsRegistryLoader;
import fr.openmc.core.utils.text.ColorUtils;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VoteMenu extends Menu {
    private final ContestManager contestManager = WeeklyEventsRegistryLoader.WEEKLY_EVENTS.CONTEST.feature();

    public VoteMenu(Player owner) {
        super(owner);
    }

    @Override
    public @NotNull Component getName() {
        return TranslationManager.translation("feature.events.contest.vote.menu.title");
    }

    @Override
    public String getTexture() {
        return FontImageWrapper.replaceFontImages("§r§f:offset_-48::contest_menu:");
    }

    @Override
    public @NotNull InventorySize getInventorySize() {
        return InventorySize.LARGE;
    }

    @Override
    public void onInventoryClick(InventoryClickEvent event) {
        // empty
    }


    @Override
    public @NotNull Map<Integer, ItemMenuBuilder> getContent() {
        Player player = getOwner();
        Map<Integer, ItemMenuBuilder> inventory = new HashMap<>();

        Component camp1Name = contestManager.getData().getCamp1();
        Component camp2Name = contestManager.getData().getCamp2();

        String camp1Color = contestManager.getData().getColor1();
        String camp2Color = contestManager.getData().getColor2();

        NamedTextColor color1 = ColorUtils.getNamedTextColor(camp1Color);
        NamedTextColor color2 = ColorUtils.getNamedTextColor(camp2Color);
        Material m1 = ColorUtils.getMaterialFromColor(color1);
        Material m2 = ColorUtils.getMaterialFromColor(color2);

        int camp1Slot = 11;
        int camp2Slot = 15;

        List<Component> lore1 = new ArrayList<>();
        List<Component> lore2 = new ArrayList<>();
        boolean ench1;
        boolean ench2;

        ContestPlayer playerData = contestManager.getDataPlayer().get(player.getUniqueId());
        
        if (playerData == null) {
            ench1 = false;
            ench2 = false;
            lore1.add(TranslationManager.translation(
                    "feature.events.contest.vote.lore.vote_team",
                    camp1Name
            ));
            lore1.add(TranslationManager.translation("feature.events.contest.vote.lore.win"));
            lore1.add(TranslationManager.translation("feature.events.contest.vote.lore.warning_choice"));


            lore2.add(TranslationManager.translation(
                    "feature.events.contest.vote.lore.vote_team",
                    camp2Name
            ));
            lore2.add(TranslationManager.translation("feature.events.contest.vote.lore.win"));
            lore2.add(TranslationManager.translation("feature.events.contest.vote.lore.warning_choice"));
        } else {
            if (playerData.getCamp() <= 0) {
                ench1 = false;
                ench2 = false;
                lore1.add(TranslationManager.translation(
                        "feature.events.contest.vote.lore.vote_team",
                        camp1Name
                ));
                lore1.add(TranslationManager.translation("feature.events.contest.vote.lore.win"));
                lore1.add(TranslationManager.translation("feature.events.contest.vote.lore.warning_choice"));

                lore2.add(TranslationManager.translation(
                        "feature.events.contest.vote.lore.vote_team",
                        camp2Name
                ));
                lore2.add(TranslationManager.translation("feature.events.contest.vote.lore.win"));
                lore2.add(TranslationManager.translation("feature.events.contest.vote.lore.warning_choice"));

            } else if (playerData.getCamp() == 1) {
                lore1.add(TranslationManager.translation(
                        "feature.events.contest.vote.lore.voted_for",
                        camp1Name
                ));
                lore1.add(TranslationManager.translation("feature.events.contest.vote.lore.win_exclaim"));
                ench1 = true;

                lore2.add(TranslationManager.translation(
                        "feature.events.contest.vote.lore.lose_team",
                        camp2Name
                ));
                lore2.add(TranslationManager.translation("feature.events.contest.vote.lore.lose_detail"));
                ench2 = false;
            } else if (playerData.getCamp() == 2) {
                lore1.add(TranslationManager.translation(
                        "feature.events.contest.vote.lore.lose_team",
                        camp1Name
                ));
                lore1.add(TranslationManager.translation("feature.events.contest.vote.lore.lose_detail"));
                ench1 = false;

                lore2.add(TranslationManager.translation(
                        "feature.events.contest.vote.lore.voted_for",
                        camp2Name
                ));
                lore2.add(TranslationManager.translation("feature.events.contest.vote.lore.win_exclaim"));
                ench2 = true;
            } else {
                ench1 = false;
                ench2 = false;
            }
        }

        List<Component> loreInfo = TranslationManager.translationLore("feature.events.contest.vote.info.lore");

        inventory.put(camp1Slot, new ItemMenuBuilder(this, m1, itemMeta -> {
            itemMeta.displayName(camp1Name);
            itemMeta.lore(lore1);
            itemMeta.setEnchantmentGlintOverride(ench1);
        }).setOnClick(inventoryClickEvent -> {
            if (playerData == null || playerData.getCamp() <= 0) {
                String campColor = contestManager.getData().getColor1();

                NamedTextColor colorFinal = ColorUtils.getNamedTextColor(campColor);
                Component teamComponent = TranslationManager.translation(
                        "feature.events.contest.team.label",
                        contestManager.getData().getCamp1()
                ).color(colorFinal);
                List<Component> loreAccept = TranslationManager.translationLore(
                        "feature.events.contest.vote.confirm.join.lore",
                        teamComponent
                );

                List<Component> loreDeny = TranslationManager.translationLore(
                        "feature.events.contest.vote.confirm.cancel.lore",
                        teamComponent
                );

                ConfirmMenuTemplate menu = new ConfirmMenuTemplate(
                        player,
                        () -> {
                            contestManager.addContestPlayer(player, 1, colorFinal);
                            player.playSound(player.getEyeLocation(), Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1.0F, 0.2F);
                            MessagesManager.sendMessage(
                                    player,
                                    TranslationManager.translation(
                                            "feature.events.contest.vote.joined",
                                            teamComponent
                                    ),
                                    Prefix.CONTEST,
                                    MessageType.SUCCESS,
                                    false
                            );

                            player.closeInventory();
                        },
                        () -> new VoteMenu(player).open(),
                        loreAccept,
                        loreDeny,
                        FontImageWrapper.replaceFontImages("§r§f:offset_-48::contest_menu:"),
                        InventorySize.LARGE,
                        15,
                        11
                );
                menu.open();
            }
        }));

        inventory.put(camp2Slot, new ItemMenuBuilder(this, m2, itemMeta -> {
            itemMeta.displayName(camp2Name);
            itemMeta.lore(lore2);
            itemMeta.setEnchantmentGlintOverride(ench2);
        }).setOnClick(_ -> {
            if (playerData == null || playerData.getCamp() <= 0) {
                String campColor = contestManager.getData().getColor2();

                NamedTextColor colorFinal = ColorUtils.getNamedTextColor(campColor);
                Component teamComponent = TranslationManager.translation(
                        "feature.events.contest.team.label",
                        contestManager.getData().getCamp2()
                ).color(colorFinal);
                List<Component> loreAccept = TranslationManager.translationLore(
                        "feature.events.contest.vote.confirm.join.lore",
                        teamComponent
                );

                List<Component> loreDeny = TranslationManager.translationLore(
                        "feature.events.contest.vote.confirm.cancel.lore",
                        teamComponent
                );

                ConfirmMenuTemplate menu = new ConfirmMenuTemplate(
                        player,
                        () -> {
                            contestManager.addContestPlayer(player, 2, colorFinal);
                            player.playSound(player.getEyeLocation(), Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1.0F, 0.2F);
                            MessagesManager.sendMessage(
                                    player,
                                    TranslationManager.translation(
                                            "feature.events.contest.vote.joined",
                                            teamComponent
                                    ),
                                    Prefix.CONTEST,
                                    MessageType.SUCCESS,
                                    false
                            );

                            player.closeInventory();
                        },
                        () -> new VoteMenu(player).open(),
                        loreAccept,
                        loreDeny,
                        FontImageWrapper.replaceFontImages("§r§f:offset_-48::contest_menu:"),
                        InventorySize.LARGE,
                        15,
                        11
                );
                menu.open();
            }
        }));

        inventory.put(35, new ItemMenuBuilder(this, Material.EMERALD, itemMeta -> {
            itemMeta.displayName(TranslationManager.translation("feature.events.contest.vote.info.name"));
            itemMeta.lore(loreInfo);
        }).setOnClick(_ -> new MoreInfoMenu(player).open()));

        return inventory;
    }

    @Override
    public void onClose(InventoryCloseEvent event) {
        //empty
    }

    @Override
    public List<Integer> getTakableSlot() {
        return List.of();
    }
}
