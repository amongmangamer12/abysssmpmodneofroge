package com.abyssitems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Tiny helpers for storing counters on an ItemStack. */
public final class ItemData {
    private ItemData() {}

    public static int getInt(ItemStack s, String k) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(k);
    }

    public static void setInt(ItemStack s, String k, int v) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putInt(k, v));
    }

    public static long getLong(ItemStack s, String k) {
        return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getLong(k);
    }

    public static void setLong(ItemStack s, String k, long v) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putLong(k, v));
    }
}
