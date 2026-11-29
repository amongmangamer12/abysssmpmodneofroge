package com.abyssitems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.abyssitems.item.*;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AbyssItems.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AbyssItems.MODID);

    private static Item.Properties mythic() {
        return new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                .component(DataComponents.UNBREAKABLE, new Unbreakable(true));
    }

    public static final DeferredItem<Item> REAPERS_SCYTHE = ITEMS.register("reapers_scythe",
            () -> new ReapersScytheItem(false, mythic().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 5, -2.8f))));

    public static final DeferredItem<Item> ENVY = ITEMS.register("envy",
            () -> new ReapersScytheItem(true, mythic().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 7, -2.7f))));

    public static final DeferredItem<Item> MAZEHEART = ITEMS.register("mazeheart",
            () -> new MazeheartItem(mythic().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 8, -3.0f))));

    public static final DeferredItem<Item> TUSU_CROWN = ITEMS.register("tusu_crown",
            () -> new TusuCrownItem(mythic().stacksTo(1)));

    public static final DeferredItem<Item> SORHINS_WINGS = ITEMS.register("sorhins_wings",
            () -> new SorhinsWingsItem(mythic().stacksTo(1)));

    public static final DeferredItem<Item> REDLINE = ITEMS.register("redline",
            () -> new RedlineSpearItem(mythic().attributes(RedlineSpearItem.attributes())));

    public static final DeferredItem<Item> TEMPEST_BOW = ITEMS.register("tempest_bow",
            () -> new TempestBowItem(mythic().durability(1500)));

    public static final java.util.function.Supplier<CreativeModeTab> TAB = TABS.register("abyssal_items",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.abyssitems"))
                    .icon(() -> new ItemStack(REAPERS_SCYTHE.get()))
                    .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                    .build());
}
