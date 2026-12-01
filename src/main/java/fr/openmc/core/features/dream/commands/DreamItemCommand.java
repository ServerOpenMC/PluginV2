package fr.openmc.core.features.dream.commands;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.dream.commands.autocomplete.DreamItemAutoComplete;
import fr.openmc.core.features.dream.contents.DreamItemRegistry;
import fr.openmc.core.features.dream.models.registry.items.DreamItem;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Optional;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.annotation.SuggestWith;
import revxrsal.commands.bukkit.annotation.CommandPermission;

@Command("admdream")
@CommandPermission("omc.admins.commands.admindream")
public class DreamItemCommand {
    @Subcommand("item get")
    @CommandPermission("omc.admins.commands.admindream.item.get")
    public void get(
            Player player,
            @SuggestWith(DreamItemAutoComplete.class) String name,
            @Optional Integer amount
    ) {
        DreamItem item = OMCRegistry.DREAM_ITEM.getByName(name);

        if (item == null) {
            MessagesManager.sendMessage(player, TranslationManager.translation("feature.dream.commands.item.not_found"), Prefix.STAFF, MessageType.ERROR, false);
            return;
        }

        ItemStack finalItem = item.getBest();
        if (amount != null && amount > 1) {
            finalItem.setAmount(amount);
        }

        player.getInventory().addItem(finalItem);
    }
}