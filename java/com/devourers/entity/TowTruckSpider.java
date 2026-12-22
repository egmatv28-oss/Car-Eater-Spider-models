package com.devourers.entity;

import java.util.EnumSet;
import java.util.Set;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.devourers.DevourerDebug;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TowTruckSpider extends Devourer {
    private static final float[] LEGS = {
            26.655F, 23.590F, -13.000F,
            -26.655F, 23.590F, -13.000F,
            26.655F, 23.590F, -5.000F,
            -26.655F, 23.590F, -5.000F,
            26.655F, 23.590F, 3.000F,
            -26.655F, 23.590F, 3.000F,
            26.655F, 23.590F, 11.000F,
            -26.655F, 23.590F, 11.000F
    };

    // Boom hook attack states.
    private static final int HOOK_IDLE = 0;
    private static final int HOOK_FLYING = 1;
    private static final int HOOK_REELING = 2;
    private static final int HOOK_RETURNING = 3;
    private static final int HOOK_COOLDOWN_TICKS = 24;
    private static final int HOOK_MAX_FLIGHT_TICKS = 100;
    private static final int HOOK_MAX_REEL_TICKS = 100;
    private static final double HOOK_RANGE_PER_ROOT_SCALE = 14.0D;
    private static final double HOOK_FLIGHT_SPEED = 1.25D;
    private static final double HOOK_PULL_SPEED_BASE = 0.40D;
    private static final double HOOK_PULL_SPEED_PER_ROOT = 0.10D;
    private static final float HOOK_TURN_SPEED = 16.0F;
    // Hanging hook rest point in blocks relative to the entity (from the Tow Truck model).
    private static final float HOOK_REST_REAR = 21.7F / 16.0F;
    private static final float HOOK_REST_UP = 1.501F - 5.7F / 16.0F;
    // Boom arm is hinged at its mount. Rest points 30 degrees up and backward;
    // flight raises it by at most 90 degrees, so it swings up over the truck
    // toward the throw instead of passing through the body. Reeling lowers it.
    public static final float BOOM_REST_PITCH_DEG = 30.0F;
    public static final float BOOM_MAX_OFFSET_DEG = 90.0F;
    private static final float BOOM_SWING_FACTOR = 0.55F;
    private static final float BOOM_RETURN_FACTOR = 0.60F;
    private static final float BOOM_SNAP_DEG = 0.5F;
    /** Extra vertical lifts tried when the direct pull runs into terrain (blocks). */
    private static final double[] REEL_STEP_UP = {0.6D, 1.0D, 1.25D};
    /** Ticks the reel may stay fully blocked before it gives up and returns. */
    private static final int REEL_BLOCKED_GIVE_UP_TICKS = 20;

    private static final EntityDataAccessor<Integer> DATA_HOOK_STATE = SynchedEntityData.defineId(
            TowTruckSpider.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3fc> DATA_HOOK_END = SynchedEntityData.defineId(
            TowTruckSpider.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> DATA_BOOM_PITCH = SynchedEntityData.defineId(
            TowTruckSpider.class, EntityDataSerializers.FLOAT);

    private int hookState = HOOK_IDLE;
    private int hookTicks;
    private int hookCooldown;
    private int reelBlockedTicks;
    private LivingEntity hookVictim;
    private Vec3 hookPos = Vec3.ZERO;
    private float boomPitchDeg = BOOM_REST_PITCH_DEG;

    // Client render interpolation for the hook tip and boom arm.
    private Vec3 hookEndPrev = Vec3.ZERO;
    private Vec3 hookEndCur = Vec3.ZERO;
    private float boomPitchPrev = BOOM_REST_PITCH_DEG;
    private float boomPitchCur = BOOM_REST_PITCH_DEG;
    private boolean clientHookActive;
    private boolean clientBoomInit;

    public TowTruckSpider(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 14;
    }

    @Override
    protected float[] legLayoutModel() {
        return LEGS;
    }

    @Override
    protected float hipHeightModel() {
        return 16.000F;
    }

    @Override
    protected float legLengthModel() {
        return 35.188F;
    }

    @Override
    protected float hipWidthModel() {
        return 14.000F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 44.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 30.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new TowTruckCombatGoal());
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
        builder.define(DATA_HOOK_STATE, HOOK_IDLE);
        builder.define(DATA_HOOK_END, new Vector3f());
        builder.define(DATA_BOOM_PITCH, BOOM_REST_PITCH_DEG);
    }

    /** True while the boom hook, cable and flying hook should be rendered. */
    public boolean isHookActive() {
        return this.entityData.get(DATA_HOOK_STATE) != HOOK_IDLE;
    }

    /** Interpolated world-space point where the flying hook/cable ends. */
    public Vec3 getHookEnd(float partialTick) {
        float t = Math.clamp(partialTick, 0.0F, 1.0F);
        return this.hookEndPrev.lerp(this.hookEndCur, t);
    }

    /** Interpolated boom arm pitch (model X rotation) in degrees. */
    public float getBoomPitchDeg(float partialTick) {
        float t = Math.clamp(partialTick, 0.0F, 1.0F);
        return Mth.lerp(t, this.boomPitchPrev, this.boomPitchCur);
    }

    private boolean isHookBusy() {
        return this.hookState == HOOK_FLYING || this.hookState == HOOK_REELING;
    }

    @Override
    protected boolean holdingPosition() {
        return this.isHookBusy();
    }

    private float hookScale() {
        return Math.max(0.5F, this.getScale());
    }

    private double hookRange() {
        return Math.min(this.getAttributeValue(Attributes.FOLLOW_RANGE),
                HOOK_RANGE_PER_ROOT_SCALE * Math.sqrt(Math.max(1.0D, this.getScale())));
    }

    private double hookFlightSpeed() {
        return HOOK_FLIGHT_SPEED * Math.sqrt(Math.max(1.0D, this.getScale()));
    }

    private double hookPullSpeed() {
        return HOOK_PULL_SPEED_BASE + HOOK_PULL_SPEED_PER_ROOT * Math.sqrt(Math.max(1.0D, this.getScale()));
    }

    /** Distance in front of the mouth where the reeled victim is held for the bite. */
    private double hookHoldDistance(LivingEntity target) {
        double scale = Math.max(0.5D, this.getScale());
        double targetHalf = target.getBbWidth() * 0.5D;
        double desired = 1.22D * scale + targetHalf + 0.10D * scale;
        double minStandoff = (this.getBbWidth() + target.getBbWidth()) * 0.5D + 0.15D * scale;
        double reach = 0.55D * this.getBbWidth() + 0.6D + targetHalf;
        double maxStandoff = Math.max(minStandoff, reach - 0.15D * scale);
        return Math.max(minStandoff, Math.min(desired, maxStandoff));
    }

    private Vec3 hookHoldPoint(LivingEntity target) {
        float yaw = this.yBodyRot * ((float) Math.PI / 180.0F);
        double d = this.hookHoldDistance(target);
        return new Vec3(this.getX() - Mth.sin(yaw) * d, target.getY(), this.getZ() + Mth.cos(yaw) * d);
    }

    private Vec3 hookRestPoint() {
        float scale = this.hookScale();
        float yaw = this.yBodyRot * ((float) Math.PI / 180.0F);
        double rear = HOOK_REST_REAR * scale;
        double up = HOOK_REST_UP * scale;
        return new Vec3(this.getX() + Mth.sin(yaw) * rear, this.getY() + up, this.getZ() - Mth.cos(yaw) * rear);
    }

    private void faceHookTarget(LivingEntity target) {
        float yaw = (float) Math.toDegrees(Math.atan2(-(target.getX() - this.getX()), target.getZ() - this.getZ()));
        float speed = HOOK_TURN_SPEED / (float) Math.sqrt(Math.max(1.0F, this.getScale()));
        this.pointBodyAt(yaw, speed);
    }

    private void syncHookData() {
        if (this.entityData.get(DATA_HOOK_STATE) != this.hookState) {
            this.entityData.set(DATA_HOOK_STATE, this.hookState);
        }
        float endX = (float) this.hookPos.x;
        float endY = (float) this.hookPos.y;
        float endZ = (float) this.hookPos.z;
        Vector3fc syncedEnd = this.entityData.get(DATA_HOOK_END);
        if (syncedEnd.x() != endX || syncedEnd.y() != endY || syncedEnd.z() != endZ) {
            this.entityData.set(DATA_HOOK_END, new Vector3f(endX, endY, endZ));
        }
        float syncedBoom = this.entityData.get(DATA_BOOM_PITCH);
        if (Math.abs(syncedBoom - this.boomPitchDeg) > 1.0E-3F) {
            this.entityData.set(DATA_BOOM_PITCH, this.boomPitchDeg);
        }
    }

    /**
     * Hinges the boom up toward the target while the hook is in flight. Rotation
     * from the rest pose is capped at 90 degrees so the arm stays above the truck
     * instead of cutting through the body; reeling lowers it back to rest.
     */
    private void updateBoomRotation() {
        float targetPitch = BOOM_REST_PITCH_DEG;
        LivingEntity aimTarget = this.hookState == HOOK_FLYING ? this.hookVictim : null;
        if (aimTarget != null && aimTarget.isAlive()) {
            double scale = this.hookScale();
            float bodyYaw = this.yBodyRot * ((float) Math.PI / 180.0F);
            double sinBody = Mth.sin(bodyYaw);
            double cosBody = Mth.cos(bodyYaw);
            // Boom arm pivot: model pixel (0, 4, 8) -> 0.5 blocks behind, 1.251 up.
            double pivotX = this.getX() + 0.5D * scale * sinBody;
            double pivotY = this.getY() + (1.501D - 4.0D / 16.0D) * scale;
            double pivotZ = this.getZ() - 0.5D * scale * cosBody;
            double aimY = aimTarget.getY() + aimTarget.getBbHeight() * 0.55D;
            double wx = aimTarget.getX() - pivotX;
            double wy = aimY - pivotY;
            double wz = aimTarget.getZ() - pivotZ;
            // Hinge plane: +rear is the model's +Z axis and +up is world up.
            double rear = wx * sinBody - wz * cosBody;
            double up = wy;
            if (Math.hypot(rear, up) > 1.0E-4D) {
                double angle = Math.toDegrees(Math.atan2(up, rear));
                if (angle < 0.0D) {
                    angle += 360.0D;
                }
                double hinge = Math.clamp(angle - BOOM_REST_PITCH_DEG, 0.0D, (double) BOOM_MAX_OFFSET_DEG);
                targetPitch = BOOM_REST_PITCH_DEG + (float) hinge;
            }
        }
        float factor = this.hookState == HOOK_FLYING ? BOOM_SWING_FACTOR : BOOM_RETURN_FACTOR;
        this.boomPitchDeg = approachBoomPitch(this.boomPitchDeg, targetPitch, factor);
    }

    private static float approachBoomPitch(float current, float target, float factor) {
        float delta = target - current;
        if (Math.abs(delta) <= BOOM_SNAP_DEG) {
            return target;
        }
        return current + delta * factor;
    }

    private boolean boomAtRest() {
        return Math.abs(this.boomPitchDeg - BOOM_REST_PITCH_DEG) <= 0.01F;
    }

    /** A Tow Truck's hook cannot drag another devourer that is bigger than itself. */
    private boolean hookTooHeavy(LivingEntity target) {
        if (!(target instanceof Devourer other)) {
            return false;
        }
        float myScale = Math.max(0.5F, this.getScale());
        float otherScale = Math.max(0.5F, other.getScale());
        if (otherScale > myScale * 1.05F) {
            return true;
        }
        double myWidth = this.getType().getWidth() * myScale;
        double myHeight = this.getType().getHeight() * myScale;
        double otherWidth = other.getType().getWidth() * otherScale;
        double otherHeight = other.getType().getHeight() * otherScale;
        return otherWidth > myWidth * 1.10D || otherHeight > myHeight * 1.10D;
    }

    private boolean tryStartHook(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level) || this.hookState != HOOK_IDLE || this.hookCooldown > 0) {
            return false;
        }
        if (target == null || !target.isAlive() || target.isSpectator() || target.isPassenger() || target == this) {
            return false;
        }
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        if (this.isPeacefulProtected(target)) {
            return false;
        }
        if (this.hookTooHeavy(target)) {
            return false;
        }
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double dy = target.getY() - this.getY();
        double dist3 = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double horizontal = Math.hypot(dx, dz);
        if (dist3 > this.hookRange()) {
            return false;
        }
        if (horizontal <= this.hookHoldDistance(target) + 0.65D * this.hookScale()) {
            return false;
        }
        if (!this.getSensing().hasLineOfSight(target)) {
            return false;
        }
        this.hookVictim = target;
        this.hookState = HOOK_FLYING;
        this.hookTicks = 0;
        this.reelBlockedTicks = 0;
        this.hookPos = this.hookRestPoint();
        this.faceHookTarget(target);
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.getNavigation().stop();
        level.playSound(null, this.hookPos.x, this.hookPos.y, this.hookPos.z,
                SoundEvents.FISHING_BOBBER_THROW, SoundSource.HOSTILE, 1.0F, 0.85F + this.random.nextFloat() * 0.1F);
        if (DevourerDebug.ENABLED) {
            DevourerDebug.log("HOOK", "t=" + this.tickCount + " id=" + this.getId() + " start -> "
                    + target.getClass().getSimpleName() + "#" + target.getId() + " dist=" + String.format(java.util.Locale.ROOT, "%.2f", dist3));
        }
        return true;
    }

    private boolean hookTargetValid(ServerLevel level, LivingEntity target) {
        if (target == null || !target.isAlive() || target.isRemoved() || target.level() != level) {
            return false;
        }
        if (target.isSpectator() || target.isPassenger()) {
            return false;
        }
        if (this.isPeacefulProtected(target)) {
            return false;
        }
        if (this.hookTooHeavy(target)) {
            return false;
        }
        return !(target instanceof Player player && (player.isCreative() || player.isSpectator()));
    }

    private void startHookReturn() {
        this.hookVictim = null;
        if (this.hookState != HOOK_IDLE) {
            this.hookState = HOOK_RETURNING;
            this.hookTicks = 0;
        }
    }

    private void movePulledTarget(ServerLevel level, LivingEntity target, double x, double y, double z) {
        // Use the regular teleport path (fires NeoForge teleport hooks, keeps client
        // and server position in sync) instead of poking connection.teleport/setPos.
        target.teleportTo(level, x, y, z, Set.of(), target.getYRot(), target.getXRot(), false);
        target.setDeltaMovement(Vec3.ZERO);
        target.fallDistance = 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        boolean activeNow = this.isHookActive();
        Vector3fc endSync = this.entityData.get(DATA_HOOK_END);
        Vec3 syncedEnd = new Vec3(endSync.x(), endSync.y(), endSync.z());
        if (activeNow && !this.clientHookActive) {
            this.hookEndPrev = syncedEnd;
            this.hookEndCur = syncedEnd;
        } else {
            this.hookEndPrev = this.hookEndCur;
            this.hookEndCur = syncedEnd;
        }
        this.clientHookActive = activeNow;
        float boomSync = this.entityData.get(DATA_BOOM_PITCH);
        if (!this.clientBoomInit) {
            this.boomPitchPrev = boomSync;
            this.boomPitchCur = boomSync;
            this.clientBoomInit = true;
        } else {
            this.boomPitchPrev = this.boomPitchCur;
            this.boomPitchCur = boomSync;
        }
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.hookCooldown > 0) {
            this.hookCooldown--;
        }
        // Update the boom before ticking the hook so on the latch tick it still
        // holds its flight pose, and starts lowering on the first pull tick.
        this.updateBoomRotation();
        this.tickHook(level);
        if (this.hookState == HOOK_RETURNING && this.boomAtRest()
                && this.hookPos.distanceToSqr(this.hookRestPoint()) <= 1.0E-4D) {
            this.hookPos = this.hookRestPoint();
            this.hookState = HOOK_IDLE;
            this.hookTicks = 0;
            this.hookCooldown = HOOK_COOLDOWN_TICKS;
        }
        this.syncHookData();
    }

    private void tickHook(ServerLevel level) {
        if (this.hookState == HOOK_FLYING) {
            LivingEntity victim = this.hookVictim;
            if (!this.hookTargetValid(level, victim) || this.hookTicks++ > HOOK_MAX_FLIGHT_TICKS) {
                this.startHookReturn();
                return;
            }
            this.faceHookTarget(victim);
            this.getLookControl().setLookAt(victim, 30.0F, 30.0F);
            this.getNavigation().stop();
            Vec3 targetPoint = new Vec3(victim.getX(), victim.getY() + victim.getBbHeight() * 0.55D, victim.getZ());
            Vec3 delta = targetPoint.subtract(this.hookPos);
            double dist = delta.length();
            double step = this.hookFlightSpeed();
            if (dist <= step + 0.25D) {
                this.hookPos = targetPoint;
                this.hookState = HOOK_REELING;
                this.hookTicks = 0;
                this.reelBlockedTicks = 0;
                level.playSound(null, this.hookPos.x, this.hookPos.y, this.hookPos.z,
                        SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.HOSTILE, 0.9F, 1.25F + this.random.nextFloat() * 0.1F);
                level.playSound(null, this.hookPos.x, this.hookPos.y, this.hookPos.z,
                        SoundEvents.CROSSBOW_HIT, SoundSource.HOSTILE, 1.0F, 1.05F + this.random.nextFloat() * 0.1F);
                level.sendParticles(ParticleTypes.CRIT, this.hookPos.x, this.hookPos.y, this.hookPos.z,
                        6, 0.15D, 0.15D, 0.15D, 0.06D);
                if (DevourerDebug.ENABLED) {
                    DevourerDebug.log("HOOK", "t=" + this.tickCount + " id=" + this.getId() + " latched "
                            + victim.getClass().getSimpleName() + "#" + victim.getId());
                }
            } else {
                this.hookPos = this.hookPos.add(delta.scale(step / dist));
            }
        } else if (this.hookState == HOOK_REELING) {
            LivingEntity victim = this.hookVictim;
            if (!this.hookTargetValid(level, victim) || this.hookTicks > HOOK_MAX_REEL_TICKS) {
                this.startHookReturn();
                return;
            }
            this.faceHookTarget(victim);
            this.getLookControl().setLookAt(victim, 30.0F, 30.0F);
            this.getNavigation().stop();
            Vec3 hold = this.hookHoldPoint(victim);
            double dx = hold.x - victim.getX();
            double dz = hold.z - victim.getZ();
            double dist = Math.hypot(dx, dz);
            double step = this.hookPullSpeed();
            double nx = victim.getX();
            double nz = victim.getZ();
            if (dist <= step) {
                nx = hold.x;
                nz = hold.z;
            } else if (dist > 1.0E-4D) {
                nx += dx / dist * step;
                nz += dz / dist * step;
            }
            double ny = victim.getY();
            double dy = this.getY() - ny;
            if (Math.abs(dy) > 0.10D) {
                double maxY = 0.25D * this.hookScale();
                ny += Math.clamp(dy, -maxY, maxY) * 0.5D;
            }
            double mx = nx - victim.getX();
            double my = ny - victim.getY();
            double mz = nz - victim.getZ();
            boolean needsMove = mx * mx + my * my + mz * mz > 1.0E-8D;
            boolean moved = false;
            double targetY = victim.getY();
            if (needsMove) {
                // Try the direct pull first (including the vertical correction). If
                // terrain blocks it, try keeping the victim's own height (pulling
                // horizontally along its ledge), then let it climb small steps
                // (up to ~1.25 blocks) instead of letting go on the first bump.
                if (level.noCollision(victim,
                        victim.getBoundingBox().move(mx, my, mz).deflate(1.0E-3D))) {
                    targetY = ny;
                    moved = true;
                } else if (level.noCollision(victim,
                        victim.getBoundingBox().move(mx, 0.0D, mz).deflate(1.0E-3D))) {
                    targetY = victim.getY();
                    moved = true;
                } else {
                    for (double lift : REEL_STEP_UP) {
                        double dyMove = my + lift;
                        if (level.noCollision(victim,
                                victim.getBoundingBox().move(mx, dyMove, mz).deflate(1.0E-3D))) {
                            targetY = victim.getY() + dyMove;
                            moved = true;
                            break;
                        }
                    }
                }
            }
            if (moved) {
                this.reelBlockedTicks = 0;
                this.movePulledTarget(level, victim, victim.getX() + mx, targetY, victim.getZ() + mz);
            } else if (needsMove) {
                this.reelBlockedTicks++;
                if (this.reelBlockedTicks > REEL_BLOCKED_GIVE_UP_TICKS) {
                    // Truly wedged behind a wall: only then let go.
                    this.startHookReturn();
                    return;
                }
            }
            this.hookPos = new Vec3(victim.getX(), victim.getY() + victim.getBbHeight() * 0.55D, victim.getZ());
            this.hookTicks++;
            if ((this.hookTicks & 7) == 0) {
                // Winch ratchet while reeling the victim in.
                level.playSound(null, this.hookPos.x, this.hookPos.y, this.hookPos.z, SoundEvents.FISHING_BOBBER_RETRIEVE,
                        SoundSource.HOSTILE, 0.6F, 1.45F + this.random.nextFloat() * 0.15F);
            }
            if ((this.hookTicks & 3) == 0) {
                level.sendParticles(ParticleTypes.SMOKE, this.hookPos.x, this.hookPos.y, this.hookPos.z,
                        1, 0.05D, 0.05D, 0.05D, 0.0D);
            }
            double remaining = Math.hypot(hold.x - victim.getX(), hold.z - victim.getZ());
            if (remaining <= Math.max(0.12D, step * 0.4D)) {
                if (victim.isAlive()) {
                    this.getLookControl().setLookAt(victim, 30.0F, 30.0F);
                    this.doHurtTarget(level, victim);
                    level.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + victim.getBbHeight() * 0.6D,
                            victim.getZ(), 8, 0.2D, 0.2D, 0.2D, 0.1D);
                    if (DevourerDebug.ENABLED) {
                        DevourerDebug.log("HOOK", "t=" + this.tickCount + " id=" + this.getId() + " bite "
                                + victim.getClass().getSimpleName() + "#" + victim.getId());
                    }
                }
                this.startHookReturn();
                return;
            }
        } else if (this.hookState == HOOK_RETURNING) {
            Vec3 rest = this.hookRestPoint();
            Vec3 delta = rest.subtract(this.hookPos);
            double dist = delta.length();
            double step = this.hookFlightSpeed() * 1.8D;
            if (dist <= step + 0.05D) {
                this.hookPos = rest;
            } else {
                this.hookPos = this.hookPos.add(delta.scale(step / dist));
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide()) {
            this.hookState = HOOK_IDLE;
            this.hookVictim = null;
            this.hookPos = this.hookRestPoint();
            this.boomPitchDeg = BOOM_REST_PITCH_DEG;
            this.entityData.set(DATA_HOOK_STATE, HOOK_IDLE);
            this.syncHookData();
        }
        super.die(source);
    }

    /** Melee combat plus the long-range boom hook that reels a victim in for a bite. */
    private final class TowTruckCombatGoal extends Goal {
        private int repathCooldown;
        private int attackCooldown;

        private TowTruckCombatGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = TowTruckSpider.this.getTarget();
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
            this.attackCooldown = 0;
        }

        @Override
        public void stop() {
            TowTruckSpider.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = TowTruckSpider.this.getTarget();
            if (target == null || !target.isAlive()) {
                return;
            }
            TowTruckSpider.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (TowTruckSpider.this.isHookBusy()) {
                this.attackCooldown = Math.max(this.attackCooldown, 20);
                TowTruckSpider.this.getNavigation().stop();
                return;
            }
            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }
            if (TowTruckSpider.this.tryStartHook(target)) {
                TowTruckSpider.this.getNavigation().stop();
                return;
            }
            if (TowTruckSpider.this.isWithinMeleeAttackRange(target) && TowTruckSpider.this.getSensing().hasLineOfSight(target)) {
                TowTruckSpider.this.getNavigation().stop();
                if (this.attackCooldown <= 0) {
                    this.attackCooldown = 20;
                    if (TowTruckSpider.this.level() instanceof ServerLevel level) {
                        TowTruckSpider.this.doHurtTarget(level, target);
                    }
                }
            } else if (--this.repathCooldown <= 0) {
                this.repathCooldown = 8;
                TowTruckSpider.this.getNavigation().moveTo(target, 1.0D);
            }
        }
    }
}
