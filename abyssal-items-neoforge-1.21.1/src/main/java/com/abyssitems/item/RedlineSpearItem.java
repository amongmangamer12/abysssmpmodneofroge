package com.abyssitems.item;

import com.abyssitems.AbyssItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

/** Gopg's Redline: long-reach spear that ignores armor, right-click to lunge. */
public class RedlineSpearItem extends SwordItem {
    public static final float PIERCE_DAMAGE = 5f;

    public RedlineSpearItem(Properties props) { super(Tiers.NETHERITE, props); }

    public static ItemAttributeModifiers attributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                        ResourceLocation.withDefaultNamespace("base_attack_damage"), 6.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(
                        ResourceLocation.withDefaultNamespace("base_attack_speed"), -2.6, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(
                        ResourceLocation.fromNamespaceAndPath(AbyssItems.MODID, "redline_reach"), 2.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel sl) {
            target.invulnerableTime = 0;
            // indirect magic damage bypasses armor
            target.hurt(sl.damageSources().indirectMagic(attacker, attacker), PIERCE_DAMAGE);
            sl.sendParticles(new DustParticleOptions(new Vector3f(1f, 0f, 0f), 1.4f),
                    target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(), 25, 0.3, 0.5, 0.3, 0.02);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * 1.6, Math.max(look.y * 1.6, 0.25), look.z * 1.6);
        player.hurtMarked = true;
        player.fallDistance = 0;
        if (level instanceof ServerLevel sl) {
            sl.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.PLAYERS, 1f, 1.2f);
            sl.sendParticles(new DustParticleOptions(new Vector3f(1f, 0f, 0f), 1.6f),
                    player.getX(), player.getY() + 1, player.getZ(), 30, 0.4, 0.6, 0.4, 0.05);
        }
        player.getCooldowns().addCooldown(this, 60);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Extra reach, +" + (int) PIERCE_DAMAGE + " armor-piercing damage").withStyle(ChatFormatting.RED));
        tip.add(Component.literal("Right-click: Lunge").withStyle(ChatFormatting.GRAY));
    }
}
