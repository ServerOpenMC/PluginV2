package fr.openmc.core.registry.enchantments;

import fr.openmc.core.OMCPlugin;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.bootstrap.registries.KeyedRegistry;
import fr.openmc.core.bootstrap.registries.Registry;
import fr.openmc.core.features.dream.contents.enchantements.DreamSleeper;
import fr.openmc.core.features.dream.contents.enchantements.Experientastic;
import fr.openmc.core.features.dream.contents.enchantements.Soulbound;
import fr.openmc.core.features.dream.registries.enchantements.DreamSleeper;
import fr.openmc.core.features.dream.registries.enchantements.Experientastic;
import fr.openmc.core.features.dream.registries.enchantements.Soulbound;
import fr.openmc.core.features.events.contents.dailyevents.contents.bloodynight.contents.enchantments.Vampirism;
import fr.openmc.core.features.events.contents.dailyevents.contents.goldenharvest.contents.enchantments.Plantation;
import fr.openmc.core.lifecycle.registries.KeyedRegistry;
import fr.openmc.core.lifecycle.registries.Registry;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import net.kyori.adventure.key.Key;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.Listener;
import org.bukkit.inventory.EquipmentSlotGroup;

@SuppressWarnings("UnstableApiUsage")
public class CustomEnchantmentRegistry extends Registry<Key, CustomEnchantment> implements KeyedRegistry<Key, CustomEnchantment> {

    @Override
    public Key key(CustomEnchantment registryObject) {
        return registryObject.getKey();
    }

    // ** REGISTER ENCHANTMENT **
    public final CustomEnchantment SOULBOUND = register(new Soulbound());
    public final CustomEnchantment EXPERIENTASTIC = register(new Experientastic());
    public final CustomEnchantment DREAM_SLEEPER = register(new DreamSleeper());

    public final CustomEnchantment VAMPIRISM = register(new Vampirism());
    public final CustomEnchantment PLANTATION = register(new Plantation());

    @Override
    public void bootstrap(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(RegistryEvents.ENCHANTMENT.compose()
                .newHandler(this::loadEnchantmentInBootstrap));

    }

    private void loadEnchantmentInBootstrap(RegistryComposeEvent<Enchantment, EnchantmentRegistryEntry.Builder> event) {
        for (CustomEnchantment customEnchantment : values()) {
            event.registry().register(
                    EnchantmentKeys.create(customEnchantment.getKey()),
                    b -> b.description(customEnchantment.getName())
                            .supportedItems(event.getOrCreateTag(customEnchantment.getSupportedItems()))
                            .anvilCost(customEnchantment.getAnvilCost())
                            .maxLevel(customEnchantment.getMaxLevel())
                            .weight(customEnchantment.getWeight())
                            .minimumCost(customEnchantment.getMinimumCost())
                            .maximumCost(customEnchantment.getMaximalmCost())
                            .activeSlots(EquipmentSlotGroup.ANY)
            );
        }
    }

    @Override
    public void postInit() {
        for (CustomEnchantment e : values()) {

            for (int level = 1; level <= e.getMaxLevel(); level++) {
                OMCRegistry.CUSTOM_ITEMS.register(
                        e.getKey().asMinimalString() + level,
                        e.getEnchantedBookItem(level)
                );
            }

            if (e instanceof Listener listener) {
                OMCPlugin.registerEvents(() -> listener);
            }
        }
    }
}