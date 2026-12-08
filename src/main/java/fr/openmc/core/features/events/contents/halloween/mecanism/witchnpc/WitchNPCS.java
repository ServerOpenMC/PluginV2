package fr.openmc.core.features.events.contents.halloween.mecanism.witchnpc;

import de.oliver.fancynpcs.api.FancyNpcsPlugin;
import de.oliver.fancynpcs.api.Npc;
import de.oliver.fancynpcs.api.NpcData;
import de.oliver.fancynpcs.api.data.property.NpcVisibility;
import de.oliver.fancynpcs.api.events.NpcInteractEvent;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseEventManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.witchshop.menu.WitchShopMainMenu;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.registry.features.Feature;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WitchNPCS extends Feature implements Listener {

    private TerrorHouseEventManager terrorHouseEventManager;

    public List<Npc> witchNPCS = new ArrayList<>();

    private static final Sound WITCH_MENU_OPEN = Sound.ENTITY_WITCH_CELEBRATE;

    @Override
    public void onEnable() {
        terrorHouseEventManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE_EVENT;

        // fetch les npcs apres 30 secondes le temps que fancy npc s'initialise.
        Bukkit.getScheduler().runTaskLater(OMCPlugin.getInstance(), () -> {
            FancyNpcsPlugin.get().getNpcManager().getAllNpcs().forEach(npc -> {
                if (npc.getData().getName().startsWith("witch-")) {
                    witchNPCS.add(npc);
                }
            });
        }, 20L * 30);
    }

    public boolean createNPC(Location location) {
        if (!OMCRegistry.HOOKS.FANCY_NPCS.isEnable()) return false;

        UUID uuid = UUID.randomUUID();

        NpcData dataCorpse = new NpcData("witch-" + uuid, uuid, location);
        dataCorpse.setType(EntityType.WITCH);
        dataCorpse.setDisplayName("<dark_purple><lang:feature.events.halloween.festival.npc.name.0:></dark_purple>");
        dataCorpse.setVisibility(NpcVisibility.ALL);

        Npc npcWitch = FancyNpcsPlugin.get().getNpcAdapter().apply(dataCorpse);

        FancyNpcsPlugin.get().getNpcManager().registerNpc(npcWitch);
        npcWitch.create();
        Bukkit.getScheduler().runTaskAsynchronously(OMCPlugin.getInstance(), npcWitch::spawnForAll);

        witchNPCS.add(npcWitch);

        return true;
    }

    public void removeNPCS() {
        if (!OMCRegistry.HOOKS.FANCY_NPCS.isEnable()) return;

        witchNPCS.forEach(npc -> FancyNpcsPlugin.get().getNpcManager().removeNpc(npc));
        witchNPCS.clear();
    }

    @EventHandler
    public void onNPCInteract(NpcInteractEvent event) {
        if (!event.getNpc().getData().getName().startsWith("witch-")) return;

        if (!terrorHouseEventManager.isActive()) return;

        Player player = event.getPlayer();
        player.playSound(player, WITCH_MENU_OPEN, 1f, 1f);

        new WitchShopMainMenu(player).open();
    }
}
