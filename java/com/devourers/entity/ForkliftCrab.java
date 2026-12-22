package com.devourers.entity;

import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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

public class ForkliftCrab extends Devourer {
    private static final float[] LEGS = {
            17.792F, 23.500F, -6.000F,
            -17.792F, 23.500F, -6.000F,
            17.792F, 23.500F, -1.000F,
            -17.792F, 23.500F, -1.000F,
            17.792F, 23.500F, 4.000F,
            -17.792F, 23.500F, 4.000F,
            17.792F, 23.500F, 9.000F,
            -17.792F, 23.500F, 9.000F
    };

    // Fork lightning attack: raise the forklift forks, then slam them down while
    // an electric arc flashes between the prongs and jumps to nearby mobs.
    public static final int SHOCK_IDLE = 0;
    public static final int SHOCK_CHARGE = 1;
    public static final int SHOCK_ZAP = 2;
    public static final int SHOCK_CHARGE_TICKS = 14;
    public static final int SHOCK_ZAP_TICKS = 10;
    private static final int SHOCK_COOLDOWN_TICKS = 55;
    private static final int SHOCK_SECOND_PULSE_TICK = 5;
    private static final float SHOCK_RADIUS_PER_SCALE = 3.0F;
    private static final float SHOCK_DAMAGE_FACTOR = 0.8F;
    /** The discharge comes from the forks at the front: only a frontal cone is hit. */
    private static final double SHOCK_FRONT_HALF_ANGLE_DEG = 65.0D;
    private static final double SHOCK_FRONT_COS = Math.cos(Math.toRadians(SHOCK_FRONT_HALF_ANGLE_DEG));
    private static final float SHOCK_TURN_SPEED = 10.0F;
    private static final EntityDataAccessor<Integer> DATA_SHOCK_STATE = SynchedEntityData.defineId(
            ForkliftCrab.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_FORK_LIFT = SynchedEntityData.defineId(
            ForkliftCrab.class, EntityDataSerializers.FLOAT);

    private int shockState = SHOCK_IDLE;
    private int shockTicks;
    private int shockCooldown = 20;
    private float forkLiftPrev;
    private float forkLiftCur;

    public ForkliftCrab(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    @Override
    protected float[] legLayoutModel() {
        return LEGS;
    }

    @Override
    protected float hipHeightModel() {
        return 8.000F;
    }

    @Override
    protected float legLengthModel() {
        return 22.517F;
    }

    @Override
    protected float hipWidthModel() {
        return 6.000F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.90));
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
        builder.define(DATA_SHOCK_STATE, SHOCK_IDLE);
        builder.define(DATA_FORK_LIFT, 0.0F);
    }

    /** True while the forks are discharging lightning (rendered between the prongs and to targets). */
    public boolean isShocking() {
        return this.entityData.get(DATA_SHOCK_STATE) == SHOCK_ZAP;
    }

    public boolean isShockCharging() {
        return this.entityData.get(DATA_SHOCK_STATE) == SHOCK_CHARGE;
    }

    /** Interpolated fork lift, 0 = lowered (rest), 1 = fully raised. */
    public float getForkLift(float partialTicks) {
        float t = Math.clamp(partialTicks, 0.0F, 1.0F);
        return this.forkLiftPrev + (this.forkLiftCur - this.forkLiftPrev) * t;
    }

    /** Radius of the fork discharge in blocks around the body (scales with giant variants). */
    public double getShockRadius() {
        return SHOCK_RADIUS_PER_SCALE * Math.max(0.5F, this.getScale());
    }

    /** Shared (server + client-renderer) test for entities the discharge can hit. */
    public boolean canShockHit(LivingEntity candidate) {
        if (candidate == this || !candidate.isAlive() || candidate.isSpectator()) {
            return false;
        }
        if (candidate instanceof Devourer other && other.getType() == this.getType()) {
            return false;
        }
        if (candidate instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        if (this.isPeacefulProtected(candidate)) {
            return false;
        }
        double radius = this.getShockRadius() + candidate.getBbWidth() * 0.5D;
        double dx = candidate.getX() - this.getX();
        double dy = candidate.getY() + candidate.getBbHeight() * 0.5D
                - (this.getY() + this.getBbHeight() * 0.5D);
        double dz = candidate.getZ() - this.getZ();
        if (dx * dx + dy * dy + dz * dz > radius * radius) {
            return false;
        }
        // The forks point forward: entities behind the Forklift's back are not hit.
        double horizontal = Math.hypot(dx, dz);
        if (horizontal > 1.0E-4D) {
            double yaw = this.yBodyRot * (Math.PI / 180.0D);
            double fx = -Math.sin(yaw);
            double fz = Math.cos(yaw);
            double dot = (dx * fx + dz * fz) / horizontal;
            if (dot < SHOCK_FRONT_COS) {
                return false;
            }
        }
        return true;
    }

    private List<LivingEntity> collectShockVictims() {
        double radius = this.getShockRadius();
        List<LivingEntity> victims = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(radius), this::canShockHit);
        // The discharge arcs through the air, not through solid walls.
        victims.removeIf(victim -> !this.getSensing().hasLineOfSight(victim));
        return victims;
    }

    @Override
    protected boolean holdingPosition() {
        return this.shockState != SHOCK_IDLE;
    }

    @Override
    public void tick() {
        super.tick();
        this.forkLiftPrev = this.forkLiftCur;
        this.forkLiftCur = this.entityData.get(DATA_FORK_LIFT);
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.shockCooldown > 0) {
            this.shockCooldown--;
        }
        switch (this.shockState) {
            case SHOCK_CHARGE -> this.tickCharge(level);
            case SHOCK_ZAP -> this.tickZap(level);
            default -> this.tickIdle(level);
        }
    }

    private void tickIdle(ServerLevel level) {
        if (this.shockCooldown > 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.isPeacefulProtected(target)) {
            return;
        }
        double scale = Math.max(0.5F, this.getScale());
        double trigger = this.getShockRadius() + 1.0D * scale;
        if (this.distanceToSqr(target) > trigger * trigger) {
            return;
        }
        if (this.collectShockVictims().isEmpty()) {
            return;
        }
        this.shockState = SHOCK_CHARGE;
        this.shockTicks = 0;
        this.shockCooldown = 0;
        this.getNavigation().stop();
        this.entityData.set(DATA_SHOCK_STATE, SHOCK_CHARGE);
        this.entityData.set(DATA_FORK_LIFT, 0.0F);
        level.playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ(),
                SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 0.9F, 1.35F);
    }

    private void tickCharge(ServerLevel level) {
        this.getNavigation().stop();
        // Turn the forks toward the target while charging (the discharge only hits
        // the frontal cone in front of the body).
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            if (dx * dx + dz * dz > 0.04D) {
                float aimYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                this.pointBodyAt(aimYaw, SHOCK_TURN_SPEED);
            }
        }
        this.shockTicks++;
        float progress = Math.min(1.0F, this.shockTicks / (float) SHOCK_CHARGE_TICKS);
        if ((this.shockTicks % 4) == 0) {
            // Rising electric whine while the forks charge up.
            level.playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.65D, this.getZ(),
                    SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 0.55F, 0.9F + 0.8F * progress);
        }
        float lift = progress * progress * (3.0F - 2.0F * progress);
        this.entityData.set(DATA_FORK_LIFT, lift);
        if (this.shockTicks >= SHOCK_CHARGE_TICKS) {
            this.shockState = SHOCK_ZAP;
            this.shockTicks = 0;
            this.entityData.set(DATA_SHOCK_STATE, SHOCK_ZAP);
            this.entityData.set(DATA_FORK_LIFT, 1.0F);
            level.playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.7D, this.getZ(),
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.7F, 1.3F + this.random.nextFloat() * 0.1F);
        }
    }

    private void tickZap(ServerLevel level) {
        this.getNavigation().stop();
        if (this.shockTicks == 0 || this.shockTicks == SHOCK_SECOND_PULSE_TICK) {
            this.dischargeForks(level);
        }
        this.shockTicks++;
        // The forks slam back down over the first few ticks of the discharge.
        float drop = Math.min(1.0F, this.shockTicks / 4.0F);
        this.entityData.set(DATA_FORK_LIFT, 1.0F - drop);
        if (this.shockTicks >= SHOCK_ZAP_TICKS) {
            this.shockState = SHOCK_IDLE;
            this.shockTicks = 0;
            this.shockCooldown = SHOCK_COOLDOWN_TICKS;
            this.entityData.set(DATA_SHOCK_STATE, SHOCK_IDLE);
            this.entityData.set(DATA_FORK_LIFT, 0.0F);
        }
    }

    private void dischargeForks(ServerLevel level) {
        float scale = Math.max(0.5F, this.getScale());
        double cx = this.getX();
        double cy = this.getY() + this.getBbHeight() * 0.55D;
        double cz = this.getZ();
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * SHOCK_DAMAGE_FACTOR;
        DamageSource source = this.damageSources().source(DamageTypes.LIGHTNING_BOLT, this);
        for (LivingEntity victim : this.collectShockVictims()) {
            if (victim.hurtServer(level, source, damage)) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        victim.getX(), victim.getY() + victim.getBbHeight() * 0.6D, victim.getZ(),
                        8, 0.25D, 0.4D, 0.25D, 0.08D);
            }
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, cx, cy, cz,
                16, 0.5D * scale, 0.35D * scale, 0.5D * scale, 0.12D);
        level.playSound(null, cx, cy, cz,
                SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.9F, 1.25F);
    }
}
