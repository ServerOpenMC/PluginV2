package fr.openmc.core.features.dream.milestone.quests;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.dream.DreamUtils;
import fr.openmc.core.features.dream.contents.DreamItemRegistry;
import fr.openmc.core.features.dream.contents.items.orb.Singularity;
import fr.openmc.core.features.dream.milestone.DreamSteps;
import fr.openmc.core.features.dream.models.registry.items.DreamEquipableItem;
import fr.openmc.core.features.dream.models.registry.items.DreamItem;
import fr.openmc.core.features.dream.registries.items.orb.Singularity;
import fr.openmc.core.features.milestones.MilestonesManager;
import fr.openmc.core.features.milestones.models.MilestoneType;
import fr.openmc.core.features.milestones.quests.MilestoneQuest;
import fr.openmc.core.features.quests.objects.QuestTier;
import fr.openmc.core.utils.text.messages.TranslationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;

public class CraftSingularityQuest extends MilestoneQuest implements Listener {
	
	public CraftSingularityQuest() {
		super(
				TranslationManager.translation("feature.dream.milestone.quest.craft_singularity.name"),
				TranslationManager.translationLore("feature.dream.milestone.quest.craft_singularity.description"),
				OMCRegistry.DREAM_ITEM.SINGULARITY,
				MilestoneType.DREAM,
				DreamSteps.CRAFT_SINGULARITY,
				new QuestTier(1),
				TranslationManager.translationLore("feature.dream.milestone.quest.craft_singularity.dialog",
						Component.text(((DreamEquipableItem) OMCRegistry.DREAM_ITEM.DREAM_CHESTPLATE).getAdditionalMaxTime()).color(NamedTextColor.LIGHT_PURPLE)
				)
		);
	}
	
	@EventHandler
	public void onCraft(CraftItemEvent e) {
		if (e.getWhoClicked() instanceof Player player) {
			if (!DreamUtils.isInDreamWorld(player)) return;
			
			ItemStack item = e.getCurrentItem();
			if (item == null) return;
			
			DreamItem dreamItem = OMCRegistry.DREAM_ITEM.getByItemStack(item);
			if (dreamItem == null) return;
			if (dreamItem instanceof Singularity) {
				if (milestonesManager.getPlayerStep(getType(), player) != getStep().ordinal()) return;
				this.incrementProgressInDream(player.getUniqueId());
			}
		}
	}
}
