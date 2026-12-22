package com.devourers.entity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.devourers.DevourerDebug;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class HarvesterCombine extends Devourer {
    // Reel (мотовило) pivot in the Java model: root is 24 units above the feet.
    private static final float REEL_MODEL_Y = 11.5F;
    private static final float REEL_MODEL_Z = -20.9F;
    // Generous sweep volume around the spinning reel (model units, before scale).
    private static final float REEL_RADIUS_MODEL = 7.8F;
    private static final float REEL_HALF_LENGTH_MODEL = 17.0F;
    private static final int REEL_HIT_INTERVAL = 10;
    private static final float REEL_DAMAGE_SCALE = 0.4F;

    private static final float[] LEGS = {
            23.395F, 23.500F, -7.000F,
            -23.395F, 23.500F, -7.000F,
            23.395F, 23.500F, -2.000F,
            -23.395F, 23.500F, -2.000F,
            23.395F, 23.500F, 3.000F,
            -23.395F, 23.500F, 3.000F,
            23.395F, 23.500F, 8.000F,
            -23.395F, 23.500F, 8.000F
    };

    private final Map<Integer, Integer> reelHitCooldowns = new HashMap<>();
    private int reelSoundTicks;
    private int reelActiveTicks;

    public HarvesterCombine(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 18;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel) {
            this.tickReelContact(serverLevel);
            this.tickReelSound(serverLevel);
        }
    }

    /** Spinning reel drone while working (chasing, moving or recently cutting something). */
    private void tickReelSound(ServerLevel level) {
        LivingEntity target = this.getTarget();
        boolean chasing = target != null && target.isAlive();
        boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 4.0E-4D;
        boolean cutting = !this.reelHitCooldowns.isEmpty();
        if (chasing || moving || cutting) {
            if (this.reelActiveTicks < 30) {
                this.reelActiveTicks++;
            }
        } else if (this.reelActiveTicks > 0) {
            this.reelActiveTicks = Math.max(0, this.reelActiveTicks - 2);
        }
        if (this.reelActiveTicks <= 0) {
            this.reelSoundTicks = 0;
            return;
        }
        if (this.reelSoundTicks > 0) {
            this.reelSoundTicks--;
            return;
        }
        float scale = Math.max(0.5F, this.getScale());
        float pitch = (0.62F + this.random.nextFloat() * 0.10F) / (float) Math.sqrt(scale);
        float volume = Math.min(2.2F, 0.85F * (float) Math.sqrt(scale));
        level.playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.75D, this.getZ(),
                SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, volume, pitch);
        this.reelSoundTicks = 8 + this.random.nextInt(4);
    }

    private void tickReelContact(ServerLevel level) {
        if (!this.reelHitCooldowns.isEmpty()) {
            Iterator<Map.Entry<Integer, Integer>> iterator = this.reelHitCooldowns.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Integer, Integer> entry = iterator.next();
                int left = entry.getValue() - 1;
                if (left <= 0) {
                    iterator.remove();
                } else {
                    entry.setValue(left);
                }
            }
        }

        float scale = this.getScale();
        if (scale <= 0.0F || !this.isAlive()) {
            return;
        }
        float yaw = this.yBodyRot * (float) (Math.PI / 180.0);
        float cos = (float) Math.cos(yaw);
        float sin = (float) Math.sin(yaw);

        // Mirror the body-rig transform from DevourerModel so the damage cylinder
        // sits on the rendered reel despite weight shift, tilt and attack lunge.
        Vector3fc shift = this.getBodyShift();
        float invScale = 1.0F / scale;
        float sx = shift.x() * invScale;
        float sy = shift.y() * invScale;
        float sz = shift.z() * invScale;
        float shiftModelX = (cos * sx + sin * sz) * 16.0F;
        float shiftModelZ = (sin * sx - cos * sz) * 16.0F;
        float shiftModelY = -sy * 16.0F;

        float attack = Math.max(0.0F, Math.min(1.0F, this.getAttackProgress(0.0F)));
        float lunge = (float) Math.sin(attack * Math.PI) * 6.0F;
        Vector3f centerModel = new Vector3f(shiftModelX, REEL_MODEL_Y + shiftModelY,
                REEL_MODEL_Z + shiftModelZ - lunge);
        Vector3f axisModel = new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3fc tilt = this.getBodyTilt();
        if (Math.abs(tilt.x()) > 1.0E-4F || Math.abs(tilt.y()) > 1.0E-4F) {
            Quaternionf bodyTilt = new Quaternionf().rotationZYX(tilt.x(), tilt.y(), 0.0F);
            centerModel.sub(0.0F, 8.0F, 0.0F).rotate(bodyTilt).add(0.0F, 8.0F, 0.0F);
            axisModel.rotate(bodyTilt);
        }

        // World mapping matching LivingEntityRenderer + DevourerModel.
        double centerX = this.getX() + scale * (cos * centerModel.x + sin * centerModel.z) / 16.0;
        double centerY = this.getY() + scale * (1.5 - centerModel.y / 16.0);
        double centerZ = this.getZ() + scale * (sin * centerModel.x - cos * centerModel.z) / 16.0;

        double axisX = cos * axisModel.x + sin * axisModel.z;
        double axisY = -axisModel.y;
        double axisZ = sin * axisModel.x - cos * axisModel.z;
        double axisLength = Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
        if (axisLength < 1.0E-4) {
            axisX = cos;
            axisY = 0.0;
            axisZ = sin;
            axisLength = 1.0;
        }
        axisX /= axisLength;
        axisY /= axisLength;
        axisZ /= axisLength;

        // Radial basis: radial is horizontal (forward when the reel is level), up is
        // perpendicular to both radial and the reel axis.
        double radialX = -axisZ;
        double radialZ = axisX;
        double radialLength = Math.sqrt(radialX * radialX + radialZ * radialZ);
        if (radialLength < 1.0E-4) {
            radialX = -sin;
            radialZ = cos;
            radialLength = 1.0;
        }
        radialX /= radialLength;
        radialZ /= radialLength;
        double upX = -radialZ * axisY;
        double upY = radialZ * axisX - radialX * axisZ;
        double upZ = radialX * axisY;
        double upLength = Math.sqrt(upX * upX + upY * upY + upZ * upZ);
        if (upLength > 1.0E-6) {
            upX /= upLength;
            upY /= upLength;
            upZ /= upLength;
        }

        double radius = REEL_RADIUS_MODEL * scale / 16.0;
        double halfLength = REEL_HALF_LENGTH_MODEL * scale / 16.0;
        double search = halfLength + radius + 4.0 * scale + 2.0;
        AABB area = new AABB(centerX - search, centerY - search, centerZ - search,
                centerX + search, centerY + search, centerZ + search);
        float damage = (float) Math.max(2.0,
                this.getAttributeValue(Attributes.ATTACK_DAMAGE) * REEL_DAMAGE_SCALE);
        DamageSource source = this.damageSources().mobAttack(this);
        Vec3 reelCenter = new Vec3(centerX, centerY, centerZ);

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, this::canReelHit)) {
            if (this.reelHitCooldowns.containsKey(target.getId())) {
                continue;
            }
            AABB box = target.getBoundingBox();
            double halfX = (box.maxX - box.minX) * 0.5;
            double halfY = (box.maxY - box.minY) * 0.5;
            double halfZ = (box.maxZ - box.minZ) * 0.5;
            double dx = (box.minX + box.maxX) * 0.5 - centerX;
            double dy = (box.minY + box.maxY) * 0.5 - centerY;
            double dz = (box.minZ + box.maxZ) * 0.5 - centerZ;

            double axial = dx * axisX + dy * axisY + dz * axisZ;
            double axialHalf = halfX * Math.abs(axisX) + halfY * Math.abs(axisY) + halfZ * Math.abs(axisZ);
            if (Math.abs(axial) > halfLength + axialHalf) {
                continue;
            }
            double radial = dx * radialX + dz * radialZ;
            double radialHalf = halfX * Math.abs(radialX) + halfZ * Math.abs(radialZ);
            double vertical = dx * upX + dy * upY + dz * upZ;
            double verticalHalf = halfX * Math.abs(upX) + halfY * Math.abs(upY) + halfZ * Math.abs(upZ);
            double missRadial = Math.max(0.0, Math.abs(radial) - radialHalf);
            double missVertical = Math.max(0.0, Math.abs(vertical) - verticalHalf);
            if (missRadial * missRadial + missVertical * missVertical > radius * radius) {
                continue;
            }

            // The spinning reel is not a projectile: solid terrain between the reel
            // and the target must block the hit.
            Vec3 targetCenter = new Vec3((box.minX + box.maxX) * 0.5, (box.minY + box.maxY) * 0.5,
                    (box.minZ + box.maxZ) * 0.5);
            BlockHitResult clip = level.clip(new ClipContext(reelCenter, targetCenter,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (clip.getType() != HitResult.Type.MISS) {
                continue;
            }

            boolean hurt = target.hurtServer(level, source, damage);
            if (hurt) {
                this.reelHitCooldowns.put(target.getId(), REEL_HIT_INTERVAL);
            }
            if (hurt) {
                this.reelSoundTicks = Math.min(this.reelSoundTicks, 2);
                level.playSound(null, target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(),
                        SoundEvents.SHEEP_SHEAR, SoundSource.HOSTILE, 0.9F, 0.72F + this.random.nextFloat() * 0.16F);
                level.playSound(null, target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(),
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.8F, 0.70F + this.random.nextFloat() * 0.1F);
            }
            if (DevourerDebug.ENABLED) {
                DevourerDebug.log("REEL", "t=" + this.tickCount
                        + " id=" + this.getId()
                        + " -> " + target.getClass().getSimpleName() + "#" + target.getId()
                        + " dmg=" + damage + " hurt=" + hurt);
            }
        }
    }

    private boolean canReelHit(LivingEntity target) {
        // Every other living creature is fair game, including another Harvester combine
        // (except on Peaceful: never anyone).
        return target != this && target.isAlive() && !target.isSpectator()
                && !target.isInvulnerable() && !this.isPeacefulProtected(target);
    }

    @Override
    protected float[] legLayoutModel() {
        return LEGS;
    }

    @Override
    protected float hipHeightModel() {
        return 14.000F;
    }

    @Override
    protected float legLengthModel() {
        return 24.570F;
    }

    @Override
    protected float hipWidthModel() {
        return 10.000F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FOLLOW_RANGE, 36.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.75));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                (target, level) -> !(target instanceof Devourer other && other.getType() == this.getType())));
    }
}
