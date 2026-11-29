package com.abyssitems.item;

import com.abyssitems.ItemData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;

/** Reaper's Scythe (envy=false) and its upgraded form Envy (envy=true). */
public class ReapersScytheItem extends SwordItem {
    public static final int STUN_HITS = 15;      // consecutive hits needed for the chain stun
    public static final int STUN_TICKS = 60;     // 3 seconds
    public static final int COMBO_WINDOW = 100;  // ticks allowed between hits

    private final boolean envy;

    public ReapersScytheItem(boolean envy, Properties props) {
        super(Tiers.NETHERITE, props);
        this.envy = envy;
    }

    public boolean isEnvy() { return envy; }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel sl) {
            long now = sl.getGameTime();
            int hits = ItemData.getInt(stack, "hits");
            if (now - ItemData.getLong(stack, "last") > COMBO_WINDOW) hits = 0;
            hits++;
            if (hits >= STUN_HITS) {
                hits = 0;
                chainStun(sl, target, attacker);
            }
            ItemData.setInt(stack, "hits", hits);
            ItemData.setLong(stack, "last", now);
            if (attacker instanceof Player p) {
                p.displayClientMessage(Component.literal("Chain " + hits + "/" + STUN_HITS)
                        .withStyle(envy ? ChatFormatting.GREEN : ChatFormatting.DARK_PURPLE), true);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    private void chainStun(ServerLevel sl, LivingEntity target, LivingEntity attacker) {
        List<LivingEntity> victims = envy
                ? sl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(4),
                        e -> e != attacker && e.isAlive())
                : List.of(target);
        for (LivingEntity e : victims) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, STUN_TICKS, 10, false, false));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, STUN_TICKS, 5, false, false));
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, STUN_TICKS, 0, false, false));
            // chain "square" around the victim
            double w = e.getBbWidth() / 2 + 0.6;
            for (int i = 0; i < 40; i++) {
                double t = i / 40.0 * 4;
                double dx, dz;
                int side = (int) t;
                double f = t - side;
                switch (side) {
                    case 0 -> { dx = -w + 2 * w * f; dz = -w; }
                    case 1 -> { dx = w; dz = -w + 2 * w * f; }
                    case 2 -> { dx = w - 2 * w * f; dz = w; }
                    default -> { dx = -w; dz = w - 2 * w * f; }
                }
                for (double h = 0.2; h < e.getBbHeight(); h += 0.6) {
                    sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, e.getX() + dx, e.getY() + h, e.getZ() + dz, 1, 0, 0, 0, 0);
                }
            }
        }
        sl.playSound(null, target.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 2f, 0.6f);
        sl.playSound(null, target.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.4f, 1.5f);
    }

    /** Envy only: uppercut that launches everything around you. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!envy) return InteractionResultHolder.pass(stack);
        if (level instanceof ServerLevel sl) {
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(3.5),
                    x -> x != player && x.isAlive())) {
                e.hurt(sl.damageSources().playerAttack(player), 6f);
                e.setDeltaMovement(e.getDeltaMovement().add(0, 1.2, 0));
                e.hurtMarked = true;
            }
            sl.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 0.2, player.getZ(), 40, 1.5, 0.2, 1.5, 0.05);
            sl.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 1f, 0.8f);
        }
        player.getCooldowns().addCooldown(this, 100);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal(STUN_HITS + " consecutive hits: chain stun" + (envy ? " (area)" : "")).withStyle(ChatFormatting.GRAY));
        if (envy) {
            tip.add(Component.literal("Right-click: Uppercut").withStyle(ChatFormatting.GRAY));
            tip.add(Component.literal("Souls: " + ItemData.getInt(stack, "souls")).withStyle(ChatFormatting.GREEN));
        } else {
            tip.add(Component.literal("Upgrade to Envy in a crafting table").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}
