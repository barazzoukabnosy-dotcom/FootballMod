package com.abnosy.footballmod.entity;

import com.abnosy.footballmod.FootballMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;

public class FootballEntity extends ThrowableItemProjectile {
    public FootballEntity(EntityType<? extends FootballEntity> type, Level level) {
        super(type, level);
    }

    public FootballEntity(Level level, net.minecraft.world.entity.LivingEntity shooter) {
        super(FootballMod.FOOTBALL_ENTITY.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return FootballMod.FOOTBALL.get();
    }

    @Override
    protected void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.BLOCK) {
            onHitBlock((BlockHitResult) result);
            return;
        }
        if (!level().isClientSide) {
            level().broadcastEntityEvent(this, (byte) 3);
            discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!level().isClientSide) {
            Vec3 motion = getDeltaMovement();
            Vec3 normal = Vec3.atLowerCornerOf(result.getDirection().getNormal());
            Vec3 bounced = motion.subtract(normal.scale(2.0D * motion.dot(normal))).scale(0.65D);
            setDeltaMovement(bounced);
            setPos(getX() + normal.x * 0.03D, getY() + normal.y * 0.03D, getZ() + normal.z * 0.03D);
            if (bounced.lengthSqr() < 0.025D) {
                discard();
            }
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            for (int i = 0; i < 8; i++) {
                level().addParticle(ParticleTypes.CLOUD,
                        getX(), getY(), getZ(), 0.0D, 0.02D, 0.0D);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }
}
