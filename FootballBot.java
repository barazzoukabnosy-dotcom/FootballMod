package com.abnosy.footballmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FootballBot extends PathfinderMob {
    private Vec3 home, target;
    private int wait;

    public FootballBot(EntityType<? extends FootballBot> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.26D);
    }

    @Override
    protected void customServerAiStep() {
        if (home == null) home = position();
        if (wait > 0) { wait--; return; }
        List<FootballEntity> balls = level().getEntitiesOfClass(FootballEntity.class, getBoundingBox().inflate(48));
        if (balls.isEmpty()) return;
        FootballEntity ball = balls.get(0);
        if (target == null || tickCount % 100 == 0) target = findGoal(ball.homePos());

        Vec3 dir = aim(ball);
        Vec3 behind = ball.position().subtract(dir.scale(0.9));
        boolean ready = position().distanceTo(behind) < 1.0;
        Vec3 go = ready ? ball.position() : behind;
        if (position().distanceTo(go) < 1.5) getMoveControl().setWantedPosition(go.x, go.y, go.z, 1.0);
        else getNavigation().moveTo(go.x, go.y, go.z, 1.0);
        getLookControl().setLookAt(ball, 30.0F, 30.0F);
    }

    /** Horizontal direction from the ball to the goal the bot attacks (blue). */
    public Vec3 aim(FootballEntity ball) {
        Vec3 to = target;
        if (to == null) {
            Player p = level().getNearestPlayer(this, 48);
            to = p != null ? p.position() : position().add(getLookAngle());
        }
        return new Vec3(to.x - ball.getX(), 0, to.z - ball.getZ()).normalize();
    }

    private Vec3 findGoal(BlockPos center) {
        double x = 0, z = 0;
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-20, -1, -20), center.offset(20, -1, 20))) {
            if (level().getBlockState(p).is(Blocks.BLUE_CONCRETE)) {
                x += p.getX() + 0.5;
                z += p.getZ() + 0.5;
                n++;
            }
        }
        return n == 0 ? null : new Vec3(x / n, center.getY(), z / n);
    }

    public void goHome() {
        if (home != null) teleportTo(home.x, home.y, home.z);
        getNavigation().stop();
        wait = 40;
    }

    /** Sneak and hit to remove the bot; nothing else harms it. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && source.getEntity() instanceof Player p && p.isShiftKeyDown()) discard();
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) {
            tag.putDouble("HomeX", home.x);
            tag.putDouble("HomeY", home.y);
            tag.putDouble("HomeZ", home.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeX")) home = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ"));
    }
}
