package fr.openmc.core.features.dream.registry;

import fr.openmc.core.CommandsManager;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.dream.commands.DreamItemCommand;
import fr.openmc.core.features.dream.contents.items.armors.cloud.CloudBoots;
import fr.openmc.core.features.dream.contents.items.armors.cloud.CloudChestplate;
import fr.openmc.core.features.dream.contents.items.armors.cloud.CloudHelmet;
import fr.openmc.core.features.dream.contents.items.armors.cloud.CloudLeggings;
import fr.openmc.core.features.dream.contents.items.armors.cold.ColdBoots;
import fr.openmc.core.features.dream.contents.items.armors.cold.ColdChestplate;
import fr.openmc.core.features.dream.contents.items.armors.cold.ColdHelmet;
import fr.openmc.core.features.dream.contents.items.armors.cold.ColdLeggings;
import fr.openmc.core.features.dream.contents.items.armors.creaking.OldCreakingBoots;
import fr.openmc.core.features.dream.contents.items.armors.creaking.OldCreakingChestplate;
import fr.openmc.core.features.dream.contents.items.armors.creaking.OldCreakingHelmet;
import fr.openmc.core.features.dream.contents.items.armors.creaking.OldCreakingLeggings;
import fr.openmc.core.features.dream.contents.items.armors.dream.DreamBoots;
import fr.openmc.core.features.dream.contents.items.armors.dream.DreamChestplate;
import fr.openmc.core.features.dream.contents.items.armors.dream.DreamHelmet;
import fr.openmc.core.features.dream.contents.items.armors.dream.DreamLeggings;
import fr.openmc.core.features.dream.contents.items.armors.pyjama.PyjamaBoots;
import fr.openmc.core.features.dream.contents.items.armors.pyjama.PyjamaChestplate;
import fr.openmc.core.features.dream.contents.items.armors.pyjama.PyjamaHelmet;
import fr.openmc.core.features.dream.contents.items.armors.pyjama.PyjamaLeggings;
import fr.openmc.core.features.dream.contents.items.armors.soul.SoulBoots;
import fr.openmc.core.features.dream.contents.items.armors.soul.SoulChestplate;
import fr.openmc.core.features.dream.contents.items.armors.soul.SoulHelmet;
import fr.openmc.core.features.dream.contents.items.armors.soul.SoulLeggings;
import fr.openmc.core.features.dream.contents.items.blocks.*;
import fr.openmc.core.features.dream.contents.items.consumable.*;
import fr.openmc.core.features.dream.contents.items.fishes.*;
import fr.openmc.core.features.dream.contents.items.loots.*;
import fr.openmc.core.features.dream.contents.items.orb.*;
import fr.openmc.core.features.dream.contents.items.tools.*;
import fr.openmc.core.features.dream.listeners.registry.DreamItemConvertorListener;
import fr.openmc.core.features.dream.listeners.registry.DreamItemDropsListener;
import fr.openmc.core.features.dream.models.registry.items.DreamItem;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import fr.openmc.core.registry.items.CustomItem;
import fr.openmc.core.registry.items.CustomItemRegistry;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class DreamItemRegistry extends SubRegistry<String, DreamItem> {
    public final DominationOrb DOMINATION_ORB = register(new DominationOrb());
    public final SoulOrb SOUL_ORB = register(new SoulOrb());
    public final MudOrb MUD_ORB = register(new MudOrb());
    public final CloudOrb CLOUD_ORB = register(new CloudOrb());
    public final GlaciteOrb GLACITE_ORB = register(new GlaciteOrb());
    public final Singularity SINGULARITY = register(new Singularity());

    public final CorruptedString CORRUPTED_STRING = register(new CorruptedString());
    public final CreakingHeart CREAKING_HEART = register(new CreakingHeart());
    public final Soul SOUL = register(new Soul());
    public final CloudKey CLOUD_KEY = register(new CloudKey());

    public final CorruptedSculk CORRUPTED_SCULK = register(new CorruptedSculk());
    public final OldPaleOakWood OLD_PALE_OAK_WOOD = register(new OldPaleOakWood());
    public final Glacite GLACITE = register(new Glacite());
    public final BurnCoal BURN_COAL = register(new BurnCoal());
    public final HardStone HARD_STONE = register(new HardStone());
    public final CraftingTable CRAFTING_TABLE = register(new CraftingTable());
    public final EternalCampFire ETERNAL_CAMPFIRE = register(new EternalCampFire());
    public final Ewenite EWENITE = register(new Ewenite());
    public final EweniteBlock EWENITE_BLOCK = register(new EweniteBlock());

    public final Somnifere SOMNIFERE = register(new Somnifere());
    public final ChipsAywen CHIPS_AYWEN = register(new ChipsAywen());
    public final ChipsDihydrogene CHIPS_DIHYDROGENE = register(new ChipsDihydrogene());
    public final ChipsJimmy CHIPS_JIMMY = register(new ChipsJimmy());
    public final ChipsLait2Margouta CHIPS_LAIT_2_MARGOUTA = register(new ChipsLait2Margouta());
    public final ChipsNature CHIPS_NATURE = register(new ChipsNature());
    public final ChipsSansPlomb CHIPS_SANS_PLOMB = register(new ChipsSansPlomb());
    public final ChipsTerre CHIPS_TERRE = register(new ChipsTerre());
    public final CokkedPoissonion COCKED_POISSONION = register(new CokkedPoissonion());
    public final Poissonion POISSONION = register(new Poissonion());
    public final MoonFish MOON_FISH = register(new MoonFish());
    public final SunFish SUN_FISH = register(new SunFish());
    public final DockerFish DOCKER_FISH = register(new DockerFish());

    public final OldCreakingHelmet OLD_CREAKING_HELMET = register(new OldCreakingHelmet());
    public final OldCreakingChestplate OLD_CREAKING_CHESTPLATE = register(new OldCreakingChestplate());
    public final OldCreakingLeggings OLD_CREAKING_LEGGINGS = register(new OldCreakingLeggings());
    public final OldCreakingBoots OLD_CREAKING_BOOTS = register(new OldCreakingBoots());

    public final SoulHelmet SOUL_HELMET = register(new SoulHelmet());
    public final SoulChestplate SOUL_CHESTPLATE = register(new SoulChestplate());
    public final SoulLeggings SOUL_LEGGINGS = register(new SoulLeggings());
    public final SoulBoots SOUL_BOOTS = register(new SoulBoots());

    public final CloudHelmet CLOUD_HELMET = register(new CloudHelmet());
    public final CloudChestplate CLOUD_CHESTPLATE = register(new CloudChestplate());
    public final CloudLeggings CLOUD_LEGGINGS = register(new CloudLeggings());
    public final CloudBoots CLOUD_BOOTS = register(new CloudBoots());

    public final ColdHelmet COLD_HELMET = register(new ColdHelmet());
    public final ColdChestplate COLD_CHESTPLATE = register(new ColdChestplate());
    public final ColdLeggings COLD_LEGGINGS = register(new ColdLeggings());
    public final ColdBoots COLD_BOOTS = register(new ColdBoots());

    public final DreamHelmet DREAM_HELMET = register(new DreamHelmet());
    public final DreamChestplate DREAM_CHESTPLATE = register(new DreamChestplate());
    public final DreamLeggings DREAM_LEGGINGS = register(new DreamLeggings());
    public final DreamBoots DREAM_BOOTS = register(new DreamBoots());

    public final PyjamaHelmet PYJAMA_HELMET = register(new PyjamaHelmet());
    public final PyjamaChestplate PYJAMA_CHESTPLATE = register(new PyjamaChestplate());
    public final PyjamaLeggings PYJAMA_LEGGINGS = register(new PyjamaLeggings());
    public final PyjamaBoots PYJAMA_BOOTS = register(new PyjamaBoots());

    public final OldCreakingAxe OLD_CREAKING_AXE = register(new OldCreakingAxe());
    public final SoulAxe SOUL_AXE = register(new SoulAxe());
    public final CloudFishingRod CLOUD_FISHING_ROD = register(new CloudFishingRod());
    public final MeteoWand METEO_WAND = register(new MeteoWand());
    public final MetalDetector METAL_DETECTOR = register(new MetalDetector());
    public final CrystalizedPickaxe CRYSTALIZED_PICKAXE = register(new CrystalizedPickaxe());
    public final MecanicPickaxe MECHANIC_PICKAXE = register(new MecanicPickaxe());

    @Override
    public CustomItemRegistry getParentRegistry() {
        return OMCRegistry.CUSTOM_ITEMS;
    }

    private HashMap<String, DreamItem> DREAM_ITEM_BY_NAME_REGISTRY = null;

    @Override
    public void postInit() {
        CommandsManager.getHandler().register(
                new DreamItemCommand()
        );

        OMCPlugin.registerEvents(
                DreamItemConvertorListener::new,
                DreamItemDropsListener::new
        );

        OMCRegistry.CUSTOM_ITEMS.values().forEach(CustomItem::updateSprite);
    }

    public Map<String, DreamItem> getBootstrapRegistry() {
        if (DREAM_ITEM_BY_NAME_REGISTRY == null) {
            DREAM_ITEM_BY_NAME_REGISTRY = new HashMap<>();

            for (DreamItem item : getRegistry()) {
                DREAM_ITEM_BY_NAME_REGISTRY.put(item.getId(), item);
            }
        }

        return DREAM_ITEM_BY_NAME_REGISTRY;
    }

    @Nullable
    public DreamItem getByName(String name) {
        if (!name.startsWith("omc_dream:")) name = "omc_dream:" + name;

        Optional<CustomItem> ci = OMCRegistry.CUSTOM_ITEMS.get(name);
        if (ci.isEmpty()) return null;
        if (!(ci.get() instanceof DreamItem di)) return null;

        return di;
    }

    @Nullable
    public DreamItem getByItemStack(ItemStack stack) {
        if (stack == null) return null;
        Optional<CustomItem> ci = OMCRegistry.CUSTOM_ITEMS.get(stack);

        if (ci.isEmpty()) return null;
        if (!(ci.get() instanceof DreamItem di)) return null;

        return di;
    }
}
