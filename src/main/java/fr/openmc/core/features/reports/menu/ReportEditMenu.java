package fr.openmc.core.features.reports.menu;

import fr.openmc.api.menulib.Menu;
import fr.openmc.api.menulib.MenuLib;
import fr.openmc.api.menulib.template.ItemMenuTemplate;
import fr.openmc.api.menulib.utils.InventorySize;
import fr.openmc.api.menulib.utils.ItemMenuBuilder;
import fr.openmc.core.features.reports.Report;
import fr.openmc.core.features.reports.ReportState;
import fr.openmc.core.features.reports.ReportsManager;
import fr.openmc.core.utils.text.messages.TranslationManager;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class ReportEditMenu extends Menu {

    private final Report report;

    protected ReportEditMenu(Player owner, Report report) {
        super(owner);
        this.report = report;
    }

    @Override
    public @NotNull Component getName() {
        return TranslationManager.translation("feature.report.edit.menu.name");
    }

    @Override
    public String getTexture() {
        return "";
    }

    @Override
    public @NotNull InventorySize getInventorySize() {
        return InventorySize.SMALLEST;
    }

    @Override
    public void onInventoryClick(InventoryClickEvent e) {

    }

    @Override
    public void onClose(InventoryCloseEvent event) {

    }

    @Override
    public @NotNull Map<Integer, ItemMenuBuilder> getContent() {
        Map<Integer, ItemMenuBuilder> content = new HashMap<>();
        Material statut = Material.LIME_DYE;
        Component itemName = TranslationManager.translation("feature.report.statut.open");
        if (report.getState().equals(ReportState.IN_PROGRESS)) {
            statut = Material.ORANGE_DYE;
            itemName = TranslationManager.translation("feature.report.statut.inprogress");
        }else if (report.getState().equals(ReportState.CLOSED)) {
            statut = Material.RED_DYE;
            itemName = TranslationManager.translation("feature.report.statut.close");
        }
        Component finalItemName = itemName;
        content.put(2, new ItemMenuBuilder(this, statut, meta -> {
            meta.displayName(finalItemName);
            meta.lore(List.of());
        }));
        content.put(4, new ItemMenuBuilder(this, Material.WRITABLE_BOOK, meta -> {
            meta.displayName(TranslationManager.translation("feature.report.edit.menu.editdesc"));
            List<Component> lore = new ArrayList<>();
            String description = report.getDescription();
            for (int i = 0; i < description.length(); i += 40) {
                lore.add(
                        Component.text(description.substring(i, Math.min(i + 40, description.length())))
                                .color(NamedTextColor.GRAY)
                );
            }
            meta.lore(lore);
        }).setOnClick(_ -> {
            Dialog dialog = Dialog.create(builder -> builder.empty()
                    .base(DialogBase.builder(TranslationManager.translation("feature.report.edit.menu.dialog.name"))
                            .inputs(List.of(
                                    DialogInput.text("description", TranslationManager.translation("feature.report.edit.menu.dialog.description"))
                                            .initial(report.getDescription())
                                            .maxLength(256)
                                            .width(300)
                                            .build()
                            ))
                            .build()
                        )
                    .type(DialogType.notice(
                            ActionButton.create(
                                    TranslationManager.translation("feature.report.edit.menu.dialog.validate"),
                                    null,
                                    150,
                                    DialogAction.customClick((response, _) -> {
                                       if(!report.editDescription(response.getText("description"), getOwner()))
                                           getOwner().closeInventory();
                                    }, ClickCallback.Options.builder().build())
                            )
                    ))
            );
            getOwner().showDialog(dialog);
        }));
        content.put(6, new ItemMenuBuilder(this, Material.BARRIER, meta -> meta.displayName(TranslationManager.translation("feature.report.edit.menu.delete"))).setOnClick(_ -> {
            if (ReportsManager.deleteReport(report, getOwner()))
                Objects.requireNonNull(MenuLib.getLastMenu(getOwner())).open();
            else
                getOwner().closeInventory();
        }));
        content.put(8, ItemMenuTemplate.BTN_PREVIOUS_PAGE_ORANGE.apply(this).setBackButton());
        return content;
    }

    @Override
    public List<Integer> getTakableSlot() {
        return List.of();
    }
}
