package fr.openmc.core.features.reports.commands;

import fr.openmc.api.omcplayer.OMCOfflinePlayer;
import fr.openmc.core.commands.autocomplete.AllPlayersAutoComplete;
import fr.openmc.core.features.reports.ReportType;
import fr.openmc.core.features.reports.ReportsManager;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.MessagesManager;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.CommandPlaceholder;
import revxrsal.commands.annotation.Optional;
import revxrsal.commands.annotation.SuggestWith;

@Command({"report", "rpt"})
public class ReportCommand {
    
    @CommandPlaceholder
    void mainCommand(CommandSender sender, @Optional @SuggestWith(AllPlayersAutoComplete.class) OMCOfflinePlayer target, @Optional ReportType type, @Optional String description){
        if(sender instanceof Player p) {
            if (target != null) {
                if(target.getUniqueId().equals(p.getUniqueId())){
                    MessagesManager.sendMessage(p, TranslationManager.translation("feature.report.commands.report_creation_autoreport"), Prefix.REPORT, MessageType.ERROR, true);
                    return;
                }
                if(!ReportsManager.canCreateReport(p)){
                    MessagesManager.sendMessage(p, TranslationManager.translation("feature.report.commands.report_creation_delay"), Prefix.REPORT, MessageType.ERROR, true);
                    return;
                }
                if(type == null){
                    MessagesManager.sendMessage(p, TranslationManager.translation("feature.report.commands.report_creation_missing_type"), Prefix.REPORT, MessageType.ERROR, true);
                    return;
                }
                if (description == null || description.isEmpty()) {
                    //On autorise les descriptions vide pour les insults comme le modo regardera juste le chat
                    if (type == ReportType.INSULT){
                        description = "";
                    }else {
                        MessagesManager.sendMessage(p, TranslationManager.translation("feature.report.commands.report_creation_missing_desc"), Prefix.REPORT, MessageType.ERROR, true);
                        return;
                    }
                }
                ReportsManager.createReport(p,target,description,type);
            }else{
                    ReportsManager.openMenu(p);
            }
        }
    }


}
