package com.arin.deadstormcompat.dread;

import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.capability.concentrationrank.CapabilityConcentrationRank;
import mods.flammpfeil.slashblade.capability.slashblade.CapabilitySlashBlade;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.entity.EntitySlashEffect;
import mods.flammpfeil.slashblade.util.KnockBacks;
import mods.flammpfeil.slashblade.util.VectorHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 从 The 28th Blade 移植的攻击辅助方法，仅保留本模组用到的部分。
 *
 * <p>原始代码遵循 MIT 协议，作者 mrqx0195。
 */
public final class AttackUtils {

    private AttackUtils() {
    }

    /** 无影（No Shadow）攻击：生成一枚带玻璃碎裂音效与击退的斩击实体。 */
    public static EntitySlashEffect doNoShadowAttack(LivingEntity living, double damage, int lifetime, float roll) {
        if (living.level().isClientSide()) {
            return null;
        }

        Vec3 pos = living.position().add(0.0D, (double) living.getEyeHeight() * 0.75D, 0.0D)
                .add(living.getLookAngle().scale(0.3f));

        pos = pos.add(VectorHelper.getVectorForRotation(-90.0F, living.getViewYRot(0)).scale(Vec3.ZERO.y))
                .add(VectorHelper.getVectorForRotation(0, living.getViewYRot(0) + 90).scale(Vec3.ZERO.z))
                .add(living.getLookAngle().scale(Vec3.ZERO.z));

        EntitySlashEffect jc = getNoShadowEffect(living, pos);

        jc.setDamage(damage);
        jc.setKnockBack(KnockBacks.cancel);
        jc.setRank(living.getCapability(CapabilityConcentrationRank.RANK_POINT)
                .map(rank -> rank.getRankLevel(living.level().getGameTime())).orElse(0.0F));
        jc.setLifetime(lifetime);

        jc.setRotationRoll(roll);
        jc.setYRot(living.getYRot());
        jc.setXRot(0);

        living.level().addFreshEntity(jc);

        return jc;
    }

    private static EntitySlashEffect getNoShadowEffect(LivingEntity living, Vec3 pos) {
        EntitySlashEffect jc = new EntitySlashEffect(SlashBlade.RegistryEvents.SlashEffect, living.level()) {

            @Override
            public SoundEvent getSlashSound() {
                return SoundEvents.BLAZE_HURT;
            }

            @Override
            protected void tryDespawn() {
                if (!this.level().isClientSide()) {
                    if (this.getLifetime() < this.tickCount) {
                        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F,
                                0.625F + 0.1f * this.random.nextFloat());
                        ((ServerLevel) this.level()).sendParticles(ParticleTypes.ENCHANTED_HIT,
                                this.getX(), this.getY(), this.getZ(), 16, 0.7, 0.7, 0.7, 0.02);
                        this.getAlreadyHits().stream().filter(Entity::isAlive).forEach(entity -> {
                            float yRot = this.getOwner() != null ? this.getOwner().getYRot() : 0;
                            entity.addDeltaMovement(new Vec3(
                                    Math.sin(yRot * (float) Math.PI / 180.0F) * 0.5,
                                    0.05D,
                                    -Math.cos(yRot * (float) Math.PI / 180.0F) * 0.5));
                        });
                        this.remove(RemovalReason.DISCARDED);
                    }
                }
            }
        };
        jc.setPos(pos.x, pos.y, pos.z);

        jc.setOwner(living);

        int colorCode = DreadStormCompat.bladeState(living.getMainHandItem())
                .map(ISlashBladeState::getColorCode).orElse(0xFFFFFF);
        jc.setColor(colorCode);

        jc.setMute(false);
        jc.setIsCritical(false);

        return jc;
    }
}
