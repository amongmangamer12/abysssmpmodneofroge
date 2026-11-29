package com.abyssitems.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;

/** Unbreakable elytra. Hold sneak while gliding for a speed boost (see ModEvents). */
public class SorhinsWingsItem extends Item implements Equipable {
    public SorhinsWingsItem(Properties props) { super(props); }

    @Override
    public EquipmentSlot getEquipmentSlot() { return EquipmentSlot.CHEST; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }

    @Override
    public boolean canElytraFly(ItemStack stack, LivingEntity entity) { return true; }

    @Override
    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) { return true; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Unbreakable elytra").withStyle(ChatFormatting.GRAY));
        tip.add(Component.literal("Sneak while gliding: boost").withStyle(ChatFormatting.GRAY));
    }
}
