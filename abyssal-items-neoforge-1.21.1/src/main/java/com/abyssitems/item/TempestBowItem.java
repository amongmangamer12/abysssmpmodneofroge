package com.abyssitems.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Arrows are tagged in ModEvents and call down lightning where they land. */
public class TempestBowItem extends BowItem {
    public TempestBowItem(Properties props) { super(props); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Arrows call down lightning").withStyle(ChatFormatting.YELLOW));
    }
}
