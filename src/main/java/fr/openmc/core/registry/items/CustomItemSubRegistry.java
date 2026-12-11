package fr.openmc.core.registry.items;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.lifecycle.registries.models.registry.SubRegistry;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public abstract class CustomItemSubRegistry extends SubRegistry<String, CustomItem> {
    @Override
    public CustomItemRegistry getParentRegistry() {
        return OMCRegistry.CUSTOM_ITEMS;
    }

    protected CustomItem register(String id, Material material) {
        return register(id, new ItemStack(material));
    }

    protected CustomItem register(String id, ItemStack item) {
        return register(new CustomItem(id) {
            @Override
            public @NotNull ItemStack getVanilla() {
                return item;
            }
        });
    }
}
