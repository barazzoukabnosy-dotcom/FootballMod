package com.abnosy.footballmod.entity;

import com.abnosy.footballmod.FootballMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Quaternionf;

public class FootballEntity extends Entity {
    /** Client-side rolling orientation. */
    public final Quaternionf rolling = new Quaternionf();
    private double lastX, lastZ;
    private boolean seen;
    private Vec3 home;
    private int kickCooldown, redGoalHits, blueGoalHits;

    public FootballEntity(EntityType<? extends FootballEntity> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData() {}

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) { roll(); return; }
        if (home == null) home = position();
        if (kickCooldown > 0) kickCooldown--;
        else touch();

        Vec3 v = getDeltaMovement().add(0, -0.04, 0);
        Vec3 before = position();
        move(MoverType.SELF, v);
        Vec3 done = position().subtract(before);
        double x = v.x, y = v.y, z = v.z;
        if (Math.abs(done.x - v.x) > 1.0E-6) x = -x * 0.7;
        if (Math.abs(done.z - v.z) > 1.0E-6) z = -z * 0.7;
        if (Math.abs(done.y - v.y) > 1.0E-6) y = y < -0.15 ? -y * 0.6 : 0;
        double drag = onGround() ? 0.93 : 0.99;
        setDeltaMovement(x * drag, y * 0.98, z * drag);

        checkGoal();
        if (position().distanceTo(home) > 40) kickoff();
    }

    private void roll() {
        if (seen) {
            double dx = getX() - lastX, dz = getZ() - lastZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 0.001 && dist < 3) {
                rolling.premul(new Quaternionf().rotationAxis((float) (dist / 0.25), (float) (dz / dist), 0F, (float) (-dx / dist))).normalize();
            }
        }
        seen = true;
        lastX = getX();
        lastZ = getZ();
    }

    private void touch() {
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.15))) {
            if (!e.isAlive() || e.isSpectator()) continue;
            Vec3 dir;
            double power;
            if (e instanceof FootballBot bot) {
                dir = bot.aim(this);
                power = 0.55;
            } else {
                dir = new Vec3(getX() - e.getX(), 0, getZ() - e.getZ()).normalize();
                power = e.isSprinting() ? 0.65 : 0.35;
            }
            kick(dir.x * power, e.isSprinting() ? 0.2 : 0.1, dir.z * power);
            return;
        }
    }

    private void kick(double x, double y, double z) {
        setDeltaMovement(x, y, z);
        kickCooldown = 6;
        level().playSound(null, blockPosition(), SoundEvents.WOOL_HIT, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    private void checkGoal() {
        for (int k = 0; k <= 3; k++) {
            BlockState state = level().getBlockState(blockPosition().below(k));
            boolean red = state.is(Blocks.RED_CONCRETE);
            if (red || state.is(Blocks.BLUE_CONCRETE)) {
                if (red) redGoalHits++; else blueGoalHits++;
                Component msg = Component.translatable("message.footballmod.goal", redGoalHits, blueGoalHits);
                for (Player p : level().players()) {
                    if (p.distanceToSqr(this) < 64 * 64) p.displayClientMessage(msg, false);
                }
                level().playSound(null, blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
                kickoff();
                return;
            }
        }
    }

    private void kickoff() {
        setPos(home.x, home.y, home.z);
        setDeltaMovement(Vec3.ZERO);
        kickCooldown = 20;
        for (FootballBot bot : level().getEntitiesOfClass(FootballBot.class, getBoundingBox().inflate(48))) {
            bot.goHome();
        }
    }

    public BlockPos homePos() { return home == null ? blockPosition() : BlockPos.containing(home); }

    /** Left click shoots; sneaking and left click picks the ball up. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved()) return true;
        if (source.getEntity() instanceof Player player) {
            if (player.isShiftKeyDown()) {
                if (!player.getAbilities().instabuild) spawnAtLocation(FootballMod.FOOTBALL.get());
                discard();
            } else {
                Vec3 look = player.getLookAngle();
                kick(look.x * 1.1, Math.max(0.15, Math.min(0.5, look.y + 0.35)), look.z * 1.1);
            }
        }
        return true;
    }

    @Override public boolean isPickable() { return !isRemoved(); }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Red", redGoalHits);
        tag.putInt("Blue", blueGoalHits);
        if (home != null) {
            tag.putDouble("HomeX", home.x);
            tag.putDouble("HomeY", home.y);
            tag.putDouble("HomeZ", home.z);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        redGoalHits = tag.getInt("Red");
        blueGoalHits = tag.getInt("Blue");
        if (tag.contains("HomeX")) home = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ"));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
