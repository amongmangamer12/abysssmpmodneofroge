package com.abyssitems;

import com.abyssitems.item.ReapersScytheItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = AbyssItems.MODID)
public class ModEvents {
    private static final ResourceLocation CROWN_HEALTH =
            ResourceLocation.fromNamespaceAndPath(AbyssItems.MODID, "tusu_crown_health");
    private static final String TEMPEST_TAG = "abyssitems_tempest";

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide) return;

        // Tusu's Crown: +10 hearts while on head
        AttributeInstance hp = p.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) {
            boolean wearing = p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.TUSU_CROWN.get());
            boolean has = hp.hasModifier(CROWN_HEALTH);
            if (wearing && !has) {
                hp.addTransientModifier(new AttributeModifier(CROWN_HEALTH, 20.0, AttributeModifier.Operation.ADD_VALUE));
            } else if (!wearing && has) {
                hp.removeModifier(CROWN_HEALTH);
                if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
            }
        }

        // Sorhin's Wings: sneak while gliding to boost
        if (p.isFallFlying() && p.isShiftKeyDown()
                && p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.SORHINS_WINGS.get())) {
            Vec3 v = p.getDeltaMovement();
            if (v.length() < 2.5) {
                p.setDeltaMovement(v.add(p.getLookAngle().scale(0.06)));
                p.hurtMarked = true;
            }
        }
    }

    // Envy collects souls
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (event.getSource().getEntity() instanceof LivingEntity killer) {
            ItemStack held = killer.getMainHandItem();
            if (held.getItem() instanceof ReapersScytheItem s && s.isEnvy()) {
                ItemData.setInt(held, "souls", ItemData.getInt(held, "souls") + 1);
            }
        }
    }

    // Tag arrows fired from the Tempest Bow
    @SubscribeEvent
    public static void onArrowJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() instanceof LivingEntity owner) {
            if (owner.getMainHandItem().is(ModItems.TEMPEST_BOW.get())
                    || owner.getOffhandItem().is(ModItems.TEMPEST_BOW.get())) {
                arrow.addTag(TEMPEST_TAG);
                arrow.setBaseDamage(arrow.getBaseDamage() + 2.0);
            }
        }
    }

    // Lightning on impact (visual bolt + direct damage so you can't zap yourself)
    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow)) return;
        if (!(arrow.level() instanceof ServerLevel sl) || !arrow.getTags().contains(TEMPEST_TAG)) return;
        arrow.removeTag(TEMPEST_TAG);
        Vec3 pos = event.getRayTraceResult().getLocation();
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl);
        if (bolt != null) {
            bolt.moveTo(pos);
            bolt.setVisualOnly(true);
            sl.addFreshEntity(bolt);
        }
        Entity owner = arrow.getOwner();
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(3), x -> x != owner)) {
            e.hurt(sl.damageSources().lightningBolt(), 10f);
            e.igniteForSeconds(4);
        }
    }
}
