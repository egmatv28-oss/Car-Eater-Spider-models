package com.devourers.entity;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.devourers.DevourerDebug;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Shared base for devourer mobs.
 *
 * <p>Movement is not "the body slides and the legs catch up". The server runs a
 * small rigid-body simulation per mob: the body has mass and momentum, gravity
 * pulls it down, and every leg that is planted on a block acts as a spring /
 * damper actuator that pushes and steers the body. Feet are chosen predictively
 * ahead of the body and stay glued to the ground while the body travels over
 * them, exactly like a walking robot test rig.</p>
 */
public abstract class Devourer extends Monster {
    public static final int LEG_COUNT = 16;
    private static final int ATTACK_TICKS = 9;

    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Vector3fc>[] FOOT_DATA = new EntityDataAccessor[LEG_COUNT];

    static {
        for (int i = 0; i < LEG_COUNT; i++) {
            FOOT_DATA[i] = SynchedEntityData.defineId(Devourer.class, EntityDataSerializers.VECTOR3);
        }
    }

    private static final EntityDataAccessor<Vector3fc> BODY_SHIFT = SynchedEntityData.defineId(
            Devourer.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(
            Devourer.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3fc> BODY_TILT = SynchedEntityData.defineId(
            Devourer.class, EntityDataSerializers.VECTOR3);

    private WalkerSim walker;
    private boolean walkerMovesBody;
    private boolean compactCollision;
    private int waterTicks;
    private boolean spawnLogged;
    private float walkYaw;
    private float walkYawRate;
    private boolean walkYawStarted;
    private int walkYawTick = -1;

    protected Devourer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        // Entity caches its dimensions in the constructor from the *unscaled* type size.
        // Attributes.SCALE only calls refreshDimensions() when the attribute is changed at
        // runtime, so a scale supplied straight from createAttributes() would render a 4x
        // model inside a normal-sized hitbox (damage only landed near the feet). Rebuild
        // the box once here so hitbox, eye height and reach all match the visible body.
        this.refreshDimensions();
        // These are test/world mobs, not wandering spawns: never despawn just because
        // the nearest player walked away. They still die in combat.
        this.setPersistenceRequired();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    /** Model-space leg layout, three values (x, y, z) per leg, in model units, in model leg order. */
    protected abstract float[] legLayoutModel();

    /** Ground-to-hip distance in model units (model y=24 is the ground). */
    protected abstract float hipHeightModel();

    /** Total two-bone leg length in model units (upper + lower). */
    protected abstract float legLengthModel();

    /** Horizontal distance from the body centre to the hip hinge in model units. */
    protected abstract float hipWidthModel();

    /**
     * Smallest horizontal footprint radius the walker may tuck a foot into, in blocks
     * per unit of scale. Short-legged devourers with hips close to the centre need a
     * smaller value on steps and steep slopes; otherwise every foothold stays so far
     * out that it lands a block below the body and the leg misses/aborts repeatedly.
     */
    protected float minFootRadiusModel() {
        return 1.35F;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        for (EntityDataAccessor<Vector3fc> accessor : FOOT_DATA) {
            builder.define(accessor, new Vector3f(0.0F, 0.0F, 0.0F));
        }
        builder.define(BODY_SHIFT, new Vector3f());
        builder.define(BODY_TILT, new Vector3f());
        builder.define(ATTACK, 0);
    }

    /** On Peaceful, devourers never turn on anyone: neither players nor other mobs. */
    protected boolean isPeacefulProtected(LivingEntity target) {
        return this.level().getDifficulty() == Difficulty.PEACEFUL;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (this.isPeacefulProtected(target)) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (target instanceof LivingEntity living && this.isPeacefulProtected(living)) {
            return false;
        }
        float healthBefore = target instanceof LivingEntity living ? living.getHealth() : 0.0F;
        boolean hit = super.doHurtTarget(level, target);
        float healthAfter = target instanceof LivingEntity living ? living.getHealth() : 0.0F;
        if (hit) {
            this.entityData.set(ATTACK, ATTACK_TICKS);
        }
        if (DevourerDebug.ENABLED) {
            DevourerDebug.log("ATTACK", "t=" + this.tickCount
                    + " id=" + this.getId()
                    + " " + this.getClass().getSimpleName()
                    + " -> " + target.getClass().getSimpleName() + "#" + target.getId()
                    + " dist=" + f(this.distanceTo(target))
                    + " hp=" + f(healthBefore) + "->" + f(healthAfter)
                    + " success=" + hit);
        }
        if (hit) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 1.2F, 0.85F);
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        float before = this.getHealth();
        boolean hurt = super.hurtServer(level, source, amount);
        if (DevourerDebug.ENABLED) {
            DevourerDebug.log("HURT", "t=" + this.tickCount
                    + " id=" + this.getId()
                    + " " + this.getClass().getSimpleName()
                    + " dmg=" + f(amount)
                    + " type=" + source.getMsgId()
                    + " hp=" + f(before) + "->" + f(this.getHealth())
                    + " accepted=" + hurt);
        }
        return hurt;
    }

    @Override
    public void setTarget(LivingEntity target) {
        if (target != null && this.isPeacefulProtected(target)) {
            return;
        }
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target != old && DevourerDebug.ENABLED) {
            DevourerDebug.log("TARGET", "t=" + this.tickCount
                    + " id=" + this.getId()
                    + " " + this.getClass().getSimpleName()
                    + " old=" + describe(old)
                    + " new=" + describe(target)
                    + " dist=" + (target == null ? "-" : f(this.distanceTo(target))));
        }
    }

    @Override
    public void die(DamageSource source) {
        if (DevourerDebug.ENABLED) {
            DevourerDebug.log("DEATH", "t=" + this.tickCount
                    + " id=" + this.getId()
                    + " " + this.getClass().getSimpleName()
                    + " cause=" + source.getMsgId()
                    + " pos=" + pos());
        }
        super.die(source);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide()) {
            // The attack animation timer is authoritative on the server only; the client just
            // reads the synced value (decrementing it on both sides raced the sync packet).
            int attack = this.entityData.get(ATTACK);
            if (attack > 0) {
                this.entityData.set(ATTACK, attack - 1);
            }
        }
        if (!this.level().isClientSide() && this.level().getDifficulty() == Difficulty.PEACEFUL) {
            // Switching to Peaceful mid-fight must immediately drop player/devourer grudges.
            LivingEntity target = this.getTargetUnchecked();
            if (target != null && this.isPeacefulProtected(target)) {
                this.setTarget(null);
            }
            LivingEntity hurtBy = this.getLastHurtByMob();
            if (hurtBy != null && this.isPeacefulProtected(hurtBy)) {
                this.setLastHurtByMob(null);
            }
        }
        super.tick();
        this.updateWalkYaw();
        if (!this.level().isClientSide() && !this.spawnLogged) {
            this.spawnLogged = true;
            if (DevourerDebug.ENABLED) {
                DevourerDebug.log("SPAWN", "t=" + this.tickCount
                        + " id=" + this.getId()
                        + " " + this.getClass().getSimpleName()
                        + " pos=" + pos()
                        + " scale=" + f(this.getScale())
                        + " box=" + box());
            }
        }
    }

    private void updateWalkYaw() {
        if (this.walkYawTick != this.tickCount) {
            this.walkYawTick = this.tickCount;
            float target = this.getYRot();
            if (!this.walkYawStarted) {
                this.walkYaw = target;
                this.walkYawRate = 0.0F;
                this.walkYawStarted = true;
            } else {
                float delta = Mth.wrapDegrees(target - this.walkYaw);
                float maxTurn = 4.5F / (float) Math.sqrt(Math.max(0.5F, this.getScale()));
                // A body with mass cannot jump straight to its maximum turn rate. Ramp the
                // angular velocity in and out; otherwise the first and last tick of every
                // turn kick the whole leg rig sideways.
                float wantedRate = Math.clamp(delta * 0.30F, -maxTurn, maxTurn);
                float maxAccel = Math.max(0.10F, maxTurn * 0.5F);
                this.walkYawRate += Math.clamp(wantedRate - this.walkYawRate, -maxAccel, maxAccel);
                if (Math.abs(this.walkYawRate) > Math.abs(delta)) {
                    this.walkYawRate = delta;
                }
                this.walkYaw = Mth.wrapDegrees(this.walkYaw + this.walkYawRate);
                if (Math.abs(delta) < 0.05F) {
                    this.walkYaw = target;
                    this.walkYawRate = 0.0F;
                }
            }
        }
        // Re-assert every call: vanilla's head-turn controller may have rewritten
        // yBodyRot after our smoothing ran inside travel().
        this.yBodyRot = this.walkYaw;
    }

    /**
     * The walking simulation owns the body orientation. Vanilla's controller rotates
     * the body toward the movement direction and, when the head yaw is more than
     * {@code getMaxHeadRotationRelativeToBody()} away, snaps it by the whole excess in
     * a single tick. On a 4x giant that is a 50-130 degree body jump, which tears the
     * planted feet and the IK apart. So we replace it with our own rate-limited turn.
     */
    @Override
    protected void tickHeadTurn(float bodyRotation) {
    }

    /**
     * The pathfinder is allowed to see the real step height (a stair must be a
     * valid path node), but the physical body is never allowed to auto-step.
     * Walkers climb with their feet; vanilla's step-up would teleport the whole
     * torso onto the next block and rip every planted contact apart.
     */
    @Override
    public float maxUpStep() {
        return this.walkerMovesBody ? 0.0F : super.maxUpStep();
    }

    /**
     * The visible giant body is eight blocks wide, but the part that actually has
     * to fit between blocks is the torso core. Colliding with the full ragdoll
     * bounding box made a giant that stepped off a roof embed its rear half in the
     * roof and freeze there. While the walker moves, collide with a narrow central
     * box; restore the full combat hitbox before the next AI/attack tick.
     */
    @Override
    protected EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        EntityDimensions full = super.getDefaultDimensions(pose);
        if (!this.compactCollision) {
            return full;
        }
        // getDefaultDimensions() is unscaled: LivingEntity#getDimensions applies
        // getScale() afterwards. Keep the world-space core at 0.9 * scale.
        float width = Math.min(full.width(), 0.9F);
        return EntityDimensions.scalable(width, full.height()).withEyeHeight(full.eyeHeight());
    }

    /**
     * Restoring the full combat box next to a wall must not teleport the body
     * back out of the wall (vanilla fudgePositionAfterSizeChange does exactly
     * that for small mobs, which pinned the Forklift to the full-box boundary and made
     * the compact box look useless).
     */
    @Override
    public boolean fudgePositionAfterSizeChange(EntityDimensions previousDimensions) {
        return false;
    }

    /** A giant's ragdoll can straddle a roof/wall; it must not suffocate on it. */
    @Override
    public boolean isInWall() {
        return false;
    }

    void beginLeggedMove() {
        this.walkerMovesBody = true;
        if (!this.compactCollision) {
            this.compactCollision = true;
            this.refreshDimensions();
        }
    }

    void endLeggedMove() {
        if (this.compactCollision) {
            this.compactCollision = false;
            this.refreshDimensions();
        }
        this.walkerMovesBody = false;
    }

    private String describe(LivingEntity entity) {
        return entity == null ? "-" : entity.getClass().getSimpleName() + "#" + entity.getId();
    }

    private String pos() {
        return "(" + f(this.getX()) + "," + f(this.getY()) + "," + f(this.getZ()) + ")";
    }

    private String box() {
        AABB box = this.getBoundingBox();
        return "(" + f(box.getXsize()) + "x" + f(box.getYsize()) + "x" + f(box.getZsize()) + ")";
    }

    private static String f(double value) {
        return String.format(java.util.Locale.ROOT, "%.3f", value);
    }

    @Override
    public void travel(Vec3 input) {
        // Large walkers turn with a finite angular speed. The AI's yaw can snap by tens
        // of degrees in one tick; copying it directly made the body and feet jerk.
        this.updateWalkYaw();
        boolean inWater = this.isInWater();
        boolean inLava = this.isInLava();
        // Only use fluid physics while actually afloat/submerged. A giant standing
        // in shallows (or with part of its huge hitbox still overlapping the shore)
        // must keep the leg walker so it can simply step out of the water.
        boolean swimming = inLava || (inWater && (!this.onGround() || this.isUnderWater()));
        if (swimming) {
            this.waterTicks = 6;
            super.travel(input);
            if (!this.level().isClientSide() && !this.isPassenger()) {
                // Vanilla water physics handles buoyancy and drag, then the swim
                // assist keeps chases moving at leg speed and lifts them out onto
                // banks. The walker publishes a calm paddling pose meanwhile.
                this.applySwimAssist(input);
                this.separateFromPeers();
                this.ensureWalker().simulateWater();
            } else if (this.walker != null) {
                this.walker.invalidate();
            }
            return;
        }
        if (this.waterTicks > 0) {
            this.waterTicks--;
        }
        if (this.level().isClientSide() || this.isPassenger()) {
            super.travel(input);
            if (this.walker != null) {
                this.walker.invalidate();
            }
            return;
        }
        this.ensureWalker().simulate(input);
        this.separateFromPeers();
    }

    /**
     * Keeps a swimming devourer moving toward its target at a useful speed and
     * lets it climb onto a bank instead of bobbing helplessly against the shore.
     */
    private void applySwimAssist(Vec3 input) {
        double scale = Math.max(0.5D, this.getScale());
        double targetSpeed = 0.115D * scale;
        Vec3 velocity = this.getDeltaMovement();
        double vx = velocity.x;
        double vy = velocity.y;
        double vz = velocity.z;
        LivingEntity target = this.getTarget();
        boolean hasTarget = target != null && target.isAlive();
        // Scripted attacks (the Tow Truck's hook) can hold the devourer rooted in place.
        boolean inAttackRange = hasTarget && (this.holdingPosition() || this.isWithinMeleeAttackRange(target));
        double dirX = 0.0D;
        double dirZ = 0.0D;
        boolean pursuing = false;
        if (hasTarget && !inAttackRange) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 0.35D) {
                dirX = dx / dist;
                dirZ = dz / dist;
            }
            pursuing = true;
        }
        if (!pursuing && !inAttackRange) {
            double inputLen = Math.hypot(input.x, input.z);
            if (inputLen > 0.05D) {
                float yaw = this.getYRot() * ((float) Math.PI / 180.0F);
                double nx = input.x / inputLen;
                double nz = input.z / inputLen;
                dirX = nx * Math.cos(yaw) - nz * Math.sin(yaw);
                dirZ = nz * Math.cos(yaw) + nx * Math.sin(yaw);
            }
        }
        if (inAttackRange) {
            // Hold position at bite distance instead of driving both bodies into
            // the same spot (that used to stack devourers inside each other).
            vx *= 0.45D;
            vz *= 0.45D;
        } else if (dirX != 0.0D || dirZ != 0.0D) {
            double accel = 0.35D;
            vx += (dirX * targetSpeed - vx) * accel;
            vz += (dirZ * targetSpeed - vz) * accel;
        }
        if (pursuing && target != null && !target.isInWater() && !target.isInLava()
                && target.getY() > this.getY() - 0.25D) {
            // Chase onto dry ground: swim upward like holding jump so the body
            // rises over the bank instead of pressing into its side forever.
            if (vy < 0.075D) {
                vy += 0.055D;
            }
            if (vy > 0.10D) {
                vy = 0.10D;
            }
        }
        this.setDeltaMovement(vx, vy, vz);
    }

    /** Overridden by devourers that need to stay rooted while performing a special attack. */
    protected boolean holdingPosition() {
        return false;
    }

    /**
     * Extra-fast body yaw steering for scripted attacks. Keeps the walker rig in
     * sync instead of waiting for the normal walking turn limiter.
     */
    protected void pointBodyAt(float targetYaw, float maxStepDegrees) {
        float delta = Mth.wrapDegrees(targetYaw - this.walkYaw);
        float step = Math.max(0.25F, maxStepDegrees);
        if (Math.abs(delta) <= step) {
            this.walkYaw = targetYaw;
        } else {
            this.walkYaw = Mth.wrapDegrees(this.walkYaw + Math.copySign(step, delta));
        }
        this.walkYawRate = 0.0F;
        this.walkYawTick = this.tickCount;
        this.yBodyRot = this.walkYaw;
        this.setYRot(this.walkYaw);
    }

    private WalkerSim ensureWalker() {
        if (this.walker == null) {
            this.walker = new WalkerSim(this, this.legLayoutModel(), this.hipHeightModel(),
                    this.legLengthModel(), this.hipWidthModel());
        }
        return this.walker;
    }

    /**
     * Vanilla movement only collides with blocks; entity-vs-entity separation is a weak
     * velocity push that a 4x giant simply overruns. Resolve the actual AABB penetration
     * so two devourers can never be inside each other's bodies. Runs both on land and
     * while swimming so water fights cannot stack bodies inside each other.
     */
    private void separateFromPeers() {
        AABB own = this.getBoundingBox();
        java.util.List<Devourer> peers = this.level().getEntitiesOfClass(Devourer.class,
                own.inflate(1.0), e -> e != this && e.isAlive());
        if (peers.isEmpty()) {
            return;
        }
        // Use the compact core box for the whole separation pass instead of
        // refreshing the entity dimensions around every individual push.
        this.beginLeggedMove();
        try {
            for (Devourer other : peers) {
                AABB otherBox = other.getBoundingBox();
                if (own.maxY <= otherBox.minY || own.minY >= otherBox.maxY) {
                    continue;
                }
                double overlapX = Math.min(own.maxX, otherBox.maxX) - Math.max(own.minX, otherBox.minX);
                double overlapZ = Math.min(own.maxZ, otherBox.maxZ) - Math.max(own.minZ, otherBox.minZ);
                if (overlapX <= 0.0 || overlapZ <= 0.0) {
                    continue;
                }
                double signX = this.getX() >= other.getX() ? 1.0 : -1.0;
                double signZ = this.getZ() >= other.getZ() ? 1.0 : -1.0;
                // Push out along the axis with the smaller penetration, half by each body.
                // If terrain blocks that axis, try the other one.
                Vec3 moved;
                if (overlapX < overlapZ) {
                    moved = this.tryPush(signX * (overlapX * 0.5 + 0.01), 0.0);
                    if (moved == Vec3.ZERO) {
                        moved = this.tryPush(0.0, signZ * (overlapZ * 0.5 + 0.01));
                    }
                } else {
                    moved = this.tryPush(0.0, signZ * (overlapZ * 0.5 + 0.01));
                    if (moved == Vec3.ZERO) {
                        moved = this.tryPush(signX * (overlapX * 0.5 + 0.01), 0.0);
                    }
                }
                own = own.move(moved.x, moved.y, moved.z);
            }
        } finally {
            this.endLeggedMove();
        }
    }

    private Vec3 tryPush(double x, double z) {
        Vec3 start = this.position();
        this.move(MoverType.SELF, new Vec3(x, 0.0, z));
        Vec3 delta = this.position().subtract(start);
        return Math.abs(delta.x) + Math.abs(delta.z) > 1.0E-4 ? delta : Vec3.ZERO;
    }

    /**
     * A giant's vanilla melee box is the whole 8-block-wide torso inflated by one
     * block, so it "reaches" a player standing several blocks away and even below
     * a roof. The attack goal then has no reason to path down and the mob poses on
     * the shingles. Require actual 3D proximity instead: the target's vertical
     * span must overlap the body and the centres must be within bite distance.
     */
    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        // A roof or wall between the mouth and the target is not a valid bite.
        // Without this the tall bodies thought a player on the floor above was
        // already in melee range and never tried to climb up.
        if (!this.getSensing().hasLineOfSight(target)) {
            return false;
        }

        // Compare foot levels instead of the full 8-block-tall torso. A target on
        // the floor above (or down a ledge) is not in melee range until the legs
        // actually carry the body up/down to it.
        if (Math.abs(target.getY() - this.getY()) > 0.9) {
            return false;
        }

        double horizontal = Math.hypot(target.getX() - this.getX(), target.getZ() - this.getZ());
        double reach = 0.55 * this.getBbWidth() + 0.6 + target.getBbWidth() * 0.5;
        return horizontal <= reach;
    }

    public float getAttackProgress(float partialTick) {
        int attack = this.entityData.get(ATTACK);
        if (attack <= 0) {
            return 0.0F;
        }
        return Math.min(1.0F, (ATTACK_TICKS - attack + partialTick) / ATTACK_TICKS);
    }

    double gravity() {
        return this.getEffectiveGravity();
    }

    void setFootData(int index, double x, double y, double z) {
        this.entityData.set(FOOT_DATA[index], new Vector3f((float) x, (float) y, (float) z));
    }

    void setBodyShiftData(float x, float y, float z) {
        this.entityData.set(BODY_SHIFT, new Vector3f(x, y, z));
    }

    void setBodyTiltData(float roll, float pitch) {
        this.entityData.set(BODY_TILT, new Vector3f(roll, pitch, 0.0F));
    }

    public Vector3fc getBodyTilt() {
        return this.entityData.get(BODY_TILT);
    }

    public Vector3fc getFootOffset(int index) {
        return this.entityData.get(FOOT_DATA[index]);
    }

    public Vector3fc getBodyShift() {
        return this.entityData.get(BODY_SHIFT);
    }
}

