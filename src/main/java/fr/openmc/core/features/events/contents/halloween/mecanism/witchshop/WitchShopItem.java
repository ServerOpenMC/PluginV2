package fr.openmc.core.features.events.contents.halloween.mecanism.witchshop;

import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.TerrorHouseManager;
import fr.openmc.core.features.events.contents.halloween.mecanism.terrorhouse.advancement.floor.Floors;
import fr.openmc.core.features.events.contents.halloween.registry.HalloweenRegistry;
import fr.openmc.core.registry.items.CustomItem;
import lombok.Getter;
import net.kyori.adventure.text.Component;

public class WitchShopItem {
    private static final TerrorHouseManager terrorHouseManager = HalloweenRegistry.HALLOWEEN_FEATURES.TERROR_HOUSE;

    @Getter public final Floors advancements;
    @Getter public final CustomItem item;
    public final Component name;
    @Getter public final ShopMoney shopMoney;
    @Getter public final int price;


    public WitchShopItem(Floors advancements, CustomItem item, Component name, ShopMoney moneyItem, int price) {
        this.advancements = advancements;
        this.item = item;
        this.name = name;
        this.shopMoney = moneyItem;
        this.price = price;
    }
    public WitchShopItem(Floors advancements, CustomItem item, Component name, int price) {
        this(advancements, item, name, ShopMoney.MONSTER_CANDY, price);
    }

    public WitchShopItem(Floors advancements, CustomItem item, ShopMoney moneyItem, int price) {
        this(advancements, item, item.getBest().effectiveName().asHoverEvent().value(), moneyItem, price);
    }

    public WitchShopItem(Floors advancements, CustomItem item, int price) {
        this(advancements, item, item.getBest().effectiveName().asHoverEvent().value(), price);
    }

    public Component getName() {
        if (terrorHouseManager.enabledFloors.contains(advancements))
            return name;
        return Component.text("§knotunlockyet");
    }
}
