package fr.openmc.core.features.milestones.tutorial.quests;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.mailboxes.events.ClaimLetterEvent;
import fr.openmc.core.features.milestones.models.MilestoneType;
import fr.openmc.core.features.milestones.quests.MilestoneQuest;
import fr.openmc.core.features.milestones.tutorial.TutorialSteps;
import fr.openmc.core.features.quests.objects.QuestTier;
import fr.openmc.core.features.quests.rewards.QuestMethodsReward;
import fr.openmc.core.features.quests.rewards.QuestMoneyReward;
import fr.openmc.core.features.quests.rewards.QuestTextReward;
import fr.openmc.core.features.toor.DiscordLinkManager;
import fr.openmc.core.utils.text.messages.MessageType;
import fr.openmc.core.utils.text.messages.Prefix;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ClaimLetterQuest extends MilestoneQuest implements Listener {
    private static final DiscordLinkManager DISCORD_LINK_MANAGER = OMCRegistry.FEATURES.DISCORD_LINK.get();

    public ClaimLetterQuest() {
        super(
                TranslationManager.translation("feature.milestones.tutorial.quest.claim_letter.name"),
                TranslationManager.translationLore("feature.milestones.tutorial.quest.claim_letter.description"),
                Material.PAPER,
                MilestoneType.TUTORIAL,
                TutorialSteps.CLAIM_LETTER,
                new QuestTier(
                        1,
                        new QuestMoneyReward(500),
                        new QuestTextReward(
                                TranslationManager.translation(
                                        "feature.milestones.tutorial.quest.claim_letter.reward",
                                        Component.text(TutorialSteps.CLAIM_LETTER.ordinal() + 1).color(NamedTextColor.GOLD)
                                ),
                                Prefix.MILLESTONE,
                                MessageType.SUCCESS
                        ),
                        new QuestMethodsReward(
                                player -> {
                                    if (DISCORD_LINK_MANAGER.isLinked(player.getUniqueId())) {
                                        TutorialSteps.CONNECT_TO_DISCORD.getQuest().incrementProgress(player.getUniqueId());
                                    }
                                }
                        )
                )
        );
    }

    @EventHandler
    public void onClaimLetter(ClaimLetterEvent event) {
        Player player = event.getPlayer();

        if (milestonesManager.getPlayerStep(type, player) != step.ordinal()) return;

        this.incrementProgress(player.getUniqueId());
    }

}
