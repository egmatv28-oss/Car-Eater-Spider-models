package com.devourers.entity;

import java.util.EnumSet;
import com.devourers.Devourers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class LighthouseDevourer extends Devourer {
    private static final int BEAM_CHARGE_TICKS = 20;
    private static final int BEAM_DURATION_TICKS = 60;
    private static final int BEAM_COOLDOWN_TICKS = 30;
    private static final int BEAM_HIT_INTERVAL = 12;
    private static final float AIM_TURN_SPEED = 12.0F;
    private static final float BEAM_AIM_TURN_SPEED = 18.0F;
    private static final float BEAM_BREAK_ANGLE = 45.0F;
    /**
     * Steepest downward pitch of the beam relative to horizontal, in degrees.
     * Targets sitting in that cone under the tower are not beamed; this keeps
     * the laser from firing almost straight down at its own feet.
     */
    private static final float BEAM_MAX_DOWN_PITCH = 60.0F;
    /** Custom fire damage type; tagged to also hurt the Ender Dragon with the beam. */
    private static final ResourceKey<DamageType> LIGHTHOUSE_BEAM_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Devourers.MODID, "lighthouse_beam"));
    private static final EntityDataAccessor<Float> DATA_TOP_YAW = SynchedEntityData.defineId(
            LighthouseDevourer.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_CHARGE = SynchedEntityData.defineId(
            LighthouseDevourer.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_BEAM_ACTIVE = SynchedEntityData.defineId(
            LighthouseDevourer.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Vector3fc> DATA_BEAM_END = SynchedEntityData.defineId(
            LighthouseDevourer.class, EntityDataSerializers.VECTOR3);

    private float serverTopYaw;
    private float topYawPrev;
    private float topYawCur;
    private float chargePrev;
    private float chargeCur;
    private float idleTurnRemaining;
    private float idleTurnSpeed = 2.0F;
    private int idleTurnDir = 1;
    private int idlePauseTicks;
    private int chargeTicks;
    private int beamTicksLeft;
    private int beamHitTimer;
    private int shootCooldown;
    private Vec3 beamEndPrev = Vec3.ZERO;
    private Vec3 beamEndCur = Vec3.ZERO;

    // Rounded octopus-like footprint: front/back tentacles reach less sideways.
    private static final float[] LEGS = {
            14.500F, 23.505F, -10.500F,
            -14.500F, 23.505F, -10.500F,
            17.372F, 23.505F, -4.200F,
            -17.372F, 23.505F, -4.200F,
            17.372F, 23.505F, 4.200F,
            -17.372F, 23.505F, 4.200F,
            14.500F, 23.505F, 10.500F,
            -14.500F, 23.505F, 10.500F
    };

    public LighthouseDevourer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 18;
    }

    @Override
    protected float[] legLayoutModel() {
        return LEGS;
    }

    @Override
    protected float hipHeightModel() {
        return 12.000F;
    }

    @Override
    protected float legLengthModel() {
        return 24.500F;
    }

    @Override
    protected float hipWidthModel() {
        return 4.800F;
    }

    @Override
    protected float minFootRadiusModel() {
        // The lamp tower has short legs around a narrow hip ring; a wide forced
        // footprint lands on a lower block on every stair, so allow the feet to
        // tuck closer under the tower when needed.
        return 0.60F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FOLLOW_RANGE, 36.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LighthouseCombatGoal());
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.80));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                (target, level) -> !(target instanceof Devourer other && other.getType() == this.getType())));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TOP_YAW, 0.0F);
        builder.define(DATA_CHARGE, 0.0F);
        builder.define(DATA_BEAM_ACTIVE, false);
        builder.define(DATA_BEAM_END, new Vector3f());
    }

    /** Lantern-room yaw relative to the tower body, interpolated for rendering. */
    public float getTopYaw(float partialTick) {
        float delta = Mth.wrapDegrees(this.topYawCur - this.topYawPrev);
        return this.topYawPrev + delta * Math.clamp(partialTick, 0.0F, 1.0F);
    }

    /** Lamp charge progress 0..1 for the pulsing beacon glow. */
    public float getChargeProgress(float partialTick) {
        float t = Math.clamp(partialTick, 0.0F, 1.0F);
        return this.chargePrev + (this.chargeCur - this.chargePrev) * t;
    }

    public boolean isBeaming() {
        return this.entityData.get(DATA_BEAM_ACTIVE);
    }

    /** World-space point where the burning beam currently lands, interpolated. */
    public Vec3 getBeamEnd(float partialTick) {
        float t = Math.clamp(partialTick, 0.0F, 1.0F);
        return this.beamEndPrev.lerp(this.beamEndCur, t);
    }

    private double shootRange() {
        return Math.min(this.getAttributeValue(Attributes.FOLLOW_RANGE),
                22.0D * Math.sqrt(Math.max(1.0D, this.getScale())));
    }

    // Used by WalkerSim's pursuit fallback: once the target is inside beam range
    // with line of sight, the lighthouse holds its ground instead of walking in.
    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        double range = this.shootRange();
        return target.distanceToSqr(this) <= range * range && this.getSensing().hasLineOfSight(target);
    }

    @Override
    public void tick() {
        super.tick();
        this.topYawPrev = this.topYawCur;
        this.topYawCur = this.entityData.get(DATA_TOP_YAW);
        this.chargePrev = this.chargeCur;
        this.chargeCur = this.entityData.get(DATA_CHARGE);
        Vector3fc beamSync = this.entityData.get(DATA_BEAM_END);
        this.beamEndPrev = this.beamEndCur;
        this.beamEndCur = new Vec3(beamSync.x(), beamSync.y(), beamSync.z());
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.shootCooldown > 0) {
            this.shootCooldown--;
        }
        LivingEntity target = this.getTarget();
        boolean canShoot = false;
        float desiredYaw = 0.0F;
        if (target != null && target.isAlive()) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double range = this.shootRange();
            if (dx * dx + dz * dz <= range * range
                    && this.getSensing().hasLineOfSight(target)
                    && this.beamPitchAllowed(target)) {
                canShoot = true;
                float aimYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                desiredYaw = Mth.wrapDegrees(aimYaw - this.yBodyRot);
            }
        }
        boolean beaming = this.beamTicksLeft > 0;
        float turnSpeed = beaming ? BEAM_AIM_TURN_SPEED : AIM_TURN_SPEED;
        float aimError = 180.0F;
        if (canShoot) {
            float delta = Mth.wrapDegrees(desiredYaw - this.serverTopYaw);
            if (Math.abs(delta) <= turnSpeed) {
                this.serverTopYaw = desiredYaw;
            } else {
                this.serverTopYaw = Mth.wrapDegrees(this.serverTopYaw + Math.copySign(turnSpeed, delta));
            }
            this.idleTurnRemaining = 0.0F;
            this.idlePauseTicks = 8;
            aimError = Math.abs(Mth.wrapDegrees(desiredYaw - this.serverTopYaw));
        } else {
            this.tickIdleScan();
        }
        if (beaming) {
            if (!canShoot || target == null || aimError > BEAM_BREAK_ANGLE) {
                this.stopBeam(level, BEAM_COOLDOWN_TICKS);
            } else {
                this.beamTicksLeft--;
                if ((this.beamTicksLeft % 8) == 0) {
                    float scale = Math.max(0.5F, this.getScale());
                    level.playSound(null, this.getX(), this.getEyeY(), this.getZ(), SoundEvents.BEACON_AMBIENT,
                            SoundSource.HOSTILE, Math.min(1.6F, 0.7F * (float) Math.sqrt(scale)), 1.65F);
                }
                Vec3 hit = this.beamHitPoint(target);
                this.entityData.set(DATA_BEAM_END, new Vector3f((float) hit.x, (float) hit.y, (float) hit.z));
                this.entityData.set(DATA_BEAM_ACTIVE, true);
                if (--this.beamHitTimer <= 0) {
                    this.burnBeamTarget(level, target, hit);
                    this.beamHitTimer = BEAM_HIT_INTERVAL;
                }
                if (this.beamTicksLeft <= 0) {
                    this.stopBeam(level, BEAM_COOLDOWN_TICKS);
                }
            }
        } else if (canShoot && target != null) {
            if (this.chargeTicks <= 0) {
                if (this.shootCooldown <= 0) {
                    this.chargeTicks = 1;
                    level.playSound(null, this.getX(), this.getY() + this.getEyeHeight() * 0.75D, this.getZ(),
                            SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 0.8F, 1.55F);
                }
            } else {
                this.chargeTicks++;
                if ((this.chargeTicks % 5) == 0) {
                    float charge = Math.min(1.0F, this.chargeTicks / (float) BEAM_CHARGE_TICKS);
                    level.playSound(null, this.getX(), this.getEyeY(), this.getZ(), SoundEvents.BEACON_AMBIENT,
                            SoundSource.HOSTILE, 0.55F, 0.9F + 0.55F * charge);
                }
                if (this.chargeTicks >= BEAM_CHARGE_TICKS && aimError <= 10.0F) {
                    this.startBeam(level, target);
                }
            }
        } else {
            this.chargeTicks = 0;
        }
        this.entityData.set(DATA_TOP_YAW, Mth.wrapDegrees(this.serverTopYaw));
        float charge;
        if (this.beamTicksLeft > 0) {
            charge = 1.0F;
        } else if (this.chargeTicks > 0) {
            charge = Math.min(1.0F, this.chargeTicks / (float) BEAM_CHARGE_TICKS);
        } else {
            charge = 0.0F;
        }
        this.entityData.set(DATA_CHARGE, charge);
    }

    private void tickIdleScan() {
        if (this.idlePauseTicks > 0) {
            this.idlePauseTicks--;
            return;
        }
        if (Math.abs(this.idleTurnRemaining) > 0.01F) {
            float step = Math.min(this.idleTurnSpeed, Math.abs(this.idleTurnRemaining));
            float move = this.idleTurnDir >= 0 ? step : -step;
            this.serverTopYaw = Mth.wrapDegrees(this.serverTopYaw + move);
            this.idleTurnRemaining -= move;
            if (Math.abs(this.idleTurnRemaining) <= 0.05F) {
                this.idleTurnRemaining = 0.0F;
                this.idlePauseTicks = 20 + this.random.nextInt(45);
            }
            return;
        }
        // Pick a new random sweep: random turning direction, angle and speed.
        this.idleTurnDir = this.random.nextBoolean() ? 1 : -1;
        float angle = 55.0F + this.random.nextFloat() * 270.0F;
        this.idleTurnSpeed = 1.2F + this.random.nextFloat() * 2.2F;
        this.idleTurnRemaining = this.idleTurnDir * angle;
    }

    private Vec3 beamHitPoint(LivingEntity target) {
        return new Vec3(target.getX(),
                target.getY() + target.getBbHeight() * 0.55D,
                target.getZ());
    }

    /**
     * The lamp fires from the front of the lantern room, so the final beam line
     * starts slightly ahead of the body. Check the downward pitch of that line:
     * a target almost directly underneath would otherwise be hit through the
     * tower's own feet.
     */
    private boolean beamPitchAllowed(LivingEntity target) {
        Vec3 hit = this.beamHitPoint(target);
        double horizontal = Math.hypot(hit.x - this.getX(), hit.z - this.getZ());
        double lampOffset = 6.25D / 16.0D * Math.max(0.5D, this.getScale());
        horizontal = Math.max(0.0D, horizontal - lampOffset);
        double drop = this.getEyeY() - hit.y;
        if (drop <= 0.0D) {
            return true;
        }
        return Math.atan2(drop, horizontal) <= Math.toRadians(BEAM_MAX_DOWN_PITCH);
    }

    private void startBeam(ServerLevel level, LivingEntity target) {
        this.chargeTicks = 0;
        this.beamTicksLeft = BEAM_DURATION_TICKS;
        this.beamHitTimer = 1;
        Vec3 hit = this.beamHitPoint(target);
        this.entityData.set(DATA_BEAM_END, new Vector3f((float) hit.x, (float) hit.y, (float) hit.z));
        this.entityData.set(DATA_BEAM_ACTIVE, true);
        double yaw = Math.toRadians(this.yBodyRot + this.serverTopYaw);
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double lampDistance = 6.25D / 16.0D * Math.max(0.5D, this.getScale());
        double sx = this.getX() + fx * lampDistance;
        double sy = this.getEyeY();
        double sz = this.getZ() + fz * lampDistance;
        level.playSound(null, sx, sy, sz, SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE,
                1.0F, 1.72F + this.random.nextFloat() * 0.08F);
    }

    private void stopBeam(ServerLevel level, int cooldown) {
        if (cooldown > 0) {
            level.playSound(null, this.getX(), this.getEyeY(), this.getZ(), SoundEvents.BEACON_DEACTIVATE,
                    SoundSource.HOSTILE, 0.7F, 1.55F);
        }
        this.beamTicksLeft = 0;
        this.beamHitTimer = 0;
        this.chargeTicks = 0;
        this.shootCooldown = cooldown;
        this.entityData.set(DATA_BEAM_ACTIVE, false);
    }

    private void burnBeamTarget(ServerLevel level, LivingEntity target, Vec3 hit) {
        if (this.isPeacefulProtected(target)) {
            return;
        }
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6F;
        target.igniteForSeconds(4.0F);
        DamageSource beamSource = this.damageSources().source(LIGHTHOUSE_BEAM_DAMAGE, this);
        target.hurtServer(level, beamSource, damage);
        level.sendParticles(ParticleTypes.FLAME, hit.x, hit.y, hit.z, 4, 0.22D, 0.35D, 0.22D, 0.015D);
        level.playSound(null, hit.x, hit.y, hit.z, SoundEvents.FIRE_AMBIENT, SoundSource.HOSTILE, 0.45F, 1.25F);
    }

    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel level) {
            this.stopBeam(level, 0);
        }
        super.die(source);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (this.level() instanceof ServerLevel level) {
            this.stopBeam(level, 0);
        }
        super.remove(reason);
    }

    /** Ranged combat: approach until the lamp has line of sight, then stand and fire the beam. */
    private final class LighthouseCombatGoal extends Goal {
        private int repathCooldown;

        private LighthouseCombatGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = LighthouseDevourer.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.repathCooldown = 0;
        }

        @Override
        public void stop() {
            LighthouseDevourer.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = LighthouseDevourer.this.getTarget();
            if (target == null) {
                return;
            }
            LighthouseDevourer.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double range = LighthouseDevourer.this.shootRange();
            boolean inRange = LighthouseDevourer.this.distanceToSqr(target) <= range * range;
            if (inRange && LighthouseDevourer.this.getSensing().hasLineOfSight(target)) {
                LighthouseDevourer.this.getNavigation().stop();
                return;
            }
            if (--this.repathCooldown <= 0) {
                this.repathCooldown = 8;
                LighthouseDevourer.this.getNavigation().moveTo(target, 1.0D);
            }
        }
    }

}
