package fr.openmc.core.features.reports.menu;

import fr.openmc.api.menulib.PaginatedMenu;
import fr.openmc.api.menulib.template.ItemMenuTemplate;
import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.api.menulib.utils.StaticSlots;
import fr.openmc.core.features.reports.Report;
import fr.openmc.core.features.reports.ReportState;
import fr.openmc.core.features.reports.ReportsManager;
import fr.openmc.core.utils.cache.CacheOfflinePlayer;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

//TODO : Menu qui affiche les report des joueurs (Les joueurs peuvent voir leur propre report et le status)
public class ReportMenu extends PaginatedMenu {

    public ReportMenu(Player owner) {
        super(owner);
    }

    @Override
    public @Nullable Material getBorderMaterial() {
        return Material.RED_STAINED_GLASS_PANE;
    }

    @Override
    public @NotNull List<Integer> getStaticSlots() {
        return StaticSlots.getStaticSlots(getInventorySize(), StaticSlots.Type.STANDARD);
    }

    @Override
    public List<ItemStack> getItems() {
        List<ItemStack> items = new ArrayList<>();
        int n = 1;
        for (Report report : ReportsManager.getPlayerReports(this.getOwner())) {
            int java_merde = n; // SINON CA VEUT PAS
            Component statut  = TranslationManager.translation("feature.report.statut.open");
            if (report.getState().equals(ReportState.IN_PROGRESS))
                statut = TranslationManager.translation("feature.report.statut.inprogress");
            else if (report.getState().equals(ReportState.CLOSED))
                statut = TranslationManager.translation("feature.report.statut.close");
            Component finalStatut = statut;
            ItemMenuBuilder item = new ItemMenuBuilder(this, Material.PAPER, meta -> {
                meta.displayName(TranslationManager.translation("report.menu.report_name", Component.text(java_merde)));
                meta.lore(List.of(TranslationManager.translation("report.menu.report_lore_1",
                                Component.text(Objects.requireNonNull(CacheOfflinePlayer.getOfflinePlayer(report.getTarget()).getName())).color(NamedTextColor.GOLD)),
                                finalStatut,
                        Component.text(report.getDescription().substring(0, Math.min(report.getDescription().length(), 30))).color(NamedTextColor.GRAY),
                        Component.text(report.getDescription().substring(Math.min(30, report.getDescription().length()), Math.min(report.getDescription().length(), 60))).color(NamedTextColor.GRAY)));
            });
            item.setOnClick(_ -> new ReportEditMenu(this.getOwner(),report).open());
            items.add(item);
            n++;
        }
        return items;
    }

    @Override
    public Map<Integer, ItemMenuBuilder> getButtons() {
        Map<Integer, ItemMenuBuilder> map = new HashMap<>();
        map.put(51, ItemMenuTemplate.BTN_NEXT_PAGE_ORANGE.apply(this).setNextPageButton());
        map.put(47, ItemMenuTemplate.BTN_PREVIOUS_PAGE_ORANGE.apply(this).setPreviousPageButton());
        map.put(8, ItemMenuTemplate.BTN_CLOSE.apply(this).setCloseButton());
        return map;
    }

    @Override
    public @NotNull InventorySize getInventorySize() {
        return InventorySize.LARGEST;
    }

    @Override
    public void onInventoryClick(InventoryClickEvent e) {

    }

    @Override
    public void onClose(InventoryCloseEvent event) {

    }

    @Override
    public List<Integer> getTakableSlot() {
        return List.of();
    }

    @Override
    public int getSizeOfItems() {
        return 0;
    }

    @Override
    public @NotNull Component getName() {
        return TranslationManager.translation("feature.report.menu.name");
    }

    @Override
    public String getTexture() {
        return "";
    }
}
