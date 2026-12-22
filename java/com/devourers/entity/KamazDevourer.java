package com.devourers.entity;

import java.util.List;

import com.devourers.Devourers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Kamaz dump-truck devourer: toothy mouth in the grille, headlight eyes and a
 * dump bed full of sand. It turns its back to the target, raises the bed and
 * pours sand on everything in the landing zone; the sand is suffocating damage.
 * The giant variant dumps a whole mountain of sand and leaves a real sand mound.
 */
public class KamazDevourer extends Devourer {
    private static final float[] LEGS = {
            35.000F, 24.000F, -28.000F,
            -35.000F, 24.000F, -28.000F,
            35.000F, 24.000F, -15.000F,
            -35.000F, 24.000F, -15.000F,
            35.000F, 24.000F, 8.000F,
            -35.000F, 24.000F, 8.000F,
            35.000F, 24.000F, 20.000F,
            -35.000F, 24.000F, 20.000F
    };

    private static final float DEG = (float) (Math.PI / 180.0);

    public static final int DUMP_IDLE = 0;
    public static final int DUMP_RAISE = 1;
    public static final int DUMP_POUR = 2;
    public static final int DUMP_LOWER = 3;
    private static final int RAISE_TICKS = 18;
    private static final int LOWER_TICKS = 16;
    private static final int NORMAL_POUR_TICKS = 30;
    private static final int BIG_POUR_TICKS = 40;
    private static final int DUMP_COOLDOWN_TICKS = 80;
    private static final int[] NORMAL_PULSE_TICKS = {2, 9, 16, 23};
    private static final int[] BIG_PULSE_TICKS = {2, 8, 14, 20, 26, 32};
    private static final float DUMP_RANGE_PER_SCALE = 5.0F;
    private static final float DUMP_TURN_SPEED = 12.0F;
    private static final double SAND_RADIUS_BASE = 1.8D;
    private static final double SAND_RADIUS_PER_SCALE = 1.2D;
    private static final float SAND_DAMAGE_FACTOR = 0.4F;
    private static final double BIG_MOUND_RADIUS = 3.6D;

    private static final ResourceKey<DamageType> SAND_SUFFOCATION_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Devourers.MODID, "sand_suffocation"));

    private static final EntityDataAccessor<Integer> DATA_DUMP_STATE = SynchedEntityData.defineId(
            KamazDevourer.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_BED_LIFT = SynchedEntityData.defineId(
            KamazDevourer.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_SAND = SynchedEntityData.defineId(
            KamazDevourer.class, EntityDataSerializers.BOOLEAN);

    private int dumpState = DUMP_IDLE;
    private int dumpTicks;
    private int dumpCooldown = 25;
    private double pourX;
    private double pourY;
    private double pourZ;
    private double spoutX;
    private double spoutY;
    private double spoutZ;
    private float bedLiftPrev;
    private float bedLiftCur;

    public KamazDevourer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    @Override
    protected float[] legLayoutModel() {
        return LEGS;
    }

    @Override
    protected float hipHeightModel() {
        // Hips sit at the raised wheel centers (model y = 15 after the 4px body lift, ground y = 24).
        return 9.000F;
    }

    @Override
    protected float legLengthModel() {
        // Longer legs: 11 + 26 model pixels.
        return 37.000F;
    }

    @Override
    protected float hipWidthModel() {
        // Leg hinges sit at the outer tips of the black sockets protruding from the wheels.
        return 16.000F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 70.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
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

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DUMP_STATE, DUMP_IDLE);
        builder.define(DATA_BED_LIFT, 0.0F);
        builder.define(DATA_SAND, true);
    }

    /** Interpolated dump bed lift, 0 = lowered, 1 = fully raised. */
    public float getBedLift(float partialTicks) {
        float t = Math.clamp(partialTicks, 0.0F, 1.0F);
        return this.bedLiftPrev + (this.bedLiftCur - this.bedLiftPrev) * t;
    }

    public boolean isSandVisible() {
        return this.entityData.get(DATA_SAND);
    }

    public boolean isDumping() {
        return this.entityData.get(DATA_DUMP_STATE) != DUMP_IDLE;
    }

    public boolean isBigDump() {
        return this.getScale() > 1.5F;
    }

    /** Radius of the sand landing zone in blocks. */
    public double getSandRadius() {
        return SAND_RADIUS_BASE + SAND_RADIUS_PER_SCALE * Math.max(0.5F, this.getScale());
    }

    @Override
    protected boolean holdingPosition() {
        return this.dumpState != DUMP_IDLE;
    }

    @Override
    public void tick() {
        super.tick();
        this.bedLiftPrev = this.bedLiftCur;
        this.bedLiftCur = this.entityData.get(DATA_BED_LIFT);
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.dumpCooldown > 0) {
            this.dumpCooldown--;
            if (this.dumpCooldown == 0 && !this.entityData.get(DATA_SAND)) {
                // A fresh load of sand is ready.
                this.entityData.set(DATA_SAND, true);
            }
        }
        switch (this.dumpState) {
            case DUMP_RAISE -> this.tickRaise(level);
            case DUMP_POUR -> this.tickPour(level);
            case DUMP_LOWER -> this.tickLower(level);
            default -> this.tickIdle(level);
        }
    }

    private void tickIdle(ServerLevel level) {
        if (this.dumpCooldown > 0 || !this.entityData.get(DATA_SAND)) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.isPeacefulProtected(target)) {
            return;
        }
        double scale = Math.max(0.5F, this.getScale());
        double range = Math.min(this.getAttributeValue(Attributes.FOLLOW_RANGE), DUMP_RANGE_PER_SCALE * scale);
        if (this.distanceToSqr(target) > range * range) {
            return;
        }
        if (!this.getSensing().hasLineOfSight(target)) {
            return;
        }
        this.dumpState = DUMP_RAISE;
        this.dumpTicks = 0;
        this.pourX = target.getX();
        this.pourY = target.getY();
        this.pourZ = target.getZ();
        this.getNavigation().stop();
        this.entityData.set(DATA_DUMP_STATE, DUMP_RAISE);
        this.entityData.set(DATA_BED_LIFT, 0.0F);
        level.playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.6D, this.getZ(),
                SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 1.0F, 0.85F);
    }

    private void tickRaise(ServerLevel level) {
        this.getNavigation().stop();
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            if (dx * dx + dz * dz > 0.04D) {
                // Face away from the target so the rear dump bed points at it.
                float awayYaw = (float) Math.toDegrees(Math.atan2(dx, -dz));
                this.pointBodyAt(awayYaw, DUMP_TURN_SPEED);
            }
        }
        this.dumpTicks++;
        float p = Math.min(1.0F, this.dumpTicks / (float) RAISE_TICKS);
        this.entityData.set(DATA_BED_LIFT, p * p * (3.0F - 2.0F * p));
        if (this.dumpTicks >= RAISE_TICKS) {
            this.dumpState = DUMP_POUR;
            this.dumpTicks = 0;
            this.entityData.set(DATA_DUMP_STATE, DUMP_POUR);
            this.entityData.set(DATA_BED_LIFT, 1.0F);
            if (target != null && target.isAlive()) {
                this.pourX = target.getX();
                this.pourY = target.getY();
                this.pourZ = target.getZ();
            }
        }
    }

    private int pourTicks() {
        return this.isBigDump() ? BIG_POUR_TICKS : NORMAL_POUR_TICKS;
    }

    private void tickPour(ServerLevel level) {
        this.getNavigation().stop();
        this.spawnSandStream(level);
        int[] pulses = this.isBigDump() ? BIG_PULSE_TICKS : NORMAL_PULSE_TICKS;
        for (int pulse : pulses) {
            if (this.dumpTicks == pulse) {
                this.suffocateZone(level);
                break;
            }
        }
        boolean big = this.isBigDump();
        BlockSoundSet sandSounds = Blocks.SAND.defaultBlockState().getSounds(level);
        if ((this.dumpTicks % 2) == 0) {
            // Pouring stream: crunchy dig-sand sound at the spout behind the truck.
            float volume = big ? 1.35F : 0.9F;
            float pitch = 0.55F + this.random.nextFloat() * 0.2F;
            sandSounds.placeSound().ifPresent(sound -> level.playSound(null,
                    this.spoutX, this.spoutY, this.spoutZ, sound, SoundSource.HOSTILE, volume, pitch));
        }
        if ((this.dumpTicks % 3) == 0) {
            // Sand hitting the ground: soft sandy thud at the landing zone.
            float volume = big ? 1.45F : 0.95F;
            float pitch = 0.58F + this.random.nextFloat() * 0.22F;
            sandSounds.fallSound().ifPresent(sound -> level.playSound(null,
                    this.pourX, this.pourY + 0.15D, this.pourZ, sound, SoundSource.HOSTILE, volume, pitch));
        }
        if ((this.dumpTicks % 8) == 0) {
            float volume = big ? 1.25F : 0.85F;
            float pitch = 0.55F + this.random.nextFloat() * 0.15F;
            sandSounds.breakSound().ifPresent(sound -> level.playSound(null,
                    this.pourX, this.pourY + 0.2D, this.pourZ, sound, SoundSource.HOSTILE, volume, pitch));
        }
        this.dumpTicks++;
        if (this.dumpTicks >= this.pourTicks()) {
            this.dumpState = DUMP_LOWER;
            this.dumpTicks = 0;
            this.entityData.set(DATA_DUMP_STATE, DUMP_LOWER);
            this.entityData.set(DATA_SAND, false);
            if (big) {
                this.placeSandMound(level);
                sandSounds.placeSound().ifPresent(sound -> level.playSound(null,
                        this.pourX, this.pourY + 0.3D, this.pourZ, sound, SoundSource.HOSTILE, 1.7F, 0.5F));
                sandSounds.fallSound().ifPresent(sound -> level.playSound(null,
                        this.pourX, this.pourY + 0.2D, this.pourZ, sound, SoundSource.HOSTILE, 1.8F, 0.5F));
            }
        }
    }

    private void tickLower(ServerLevel level) {
        this.getNavigation().stop();
        this.dumpTicks++;
        float p = Math.min(1.0F, this.dumpTicks / (float) LOWER_TICKS);
        this.entityData.set(DATA_BED_LIFT, 1.0F - p * p * (3.0F - 2.0F * p));
        if (this.dumpTicks >= LOWER_TICKS) {
            this.dumpState = DUMP_IDLE;
            this.dumpTicks = 0;
            this.dumpCooldown = DUMP_COOLDOWN_TICKS;
            this.entityData.set(DATA_DUMP_STATE, DUMP_IDLE);
            this.entityData.set(DATA_BED_LIFT, 0.0F);
            level.playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.6D, this.getZ(),
                    SoundEvents.PISTON_CONTRACT, SoundSource.HOSTILE, 1.0F, 0.9F);
        }
    }

    /** Visual sand stream from the raised bed's rear edge down to the landing zone. */
    private void spawnSandStream(ServerLevel level) {
        float scale = Math.max(0.5F, this.getScale());
        boolean big = this.isBigDump();
        float yaw = this.yBodyRot * DEG;
        double rearX = Math.sin(yaw);
        double rearZ = -Math.cos(yaw);
        double sx = this.getX() + rearX * 2.2D * scale;
        double sy = this.getY() + (1.0D + 0.55D * this.bedLiftCur) * scale;
        double sz = this.getZ() + rearZ * 2.2D * scale;
        double ex = this.pourX;
        double ey = this.pourY + 0.2D;
        double ez = this.pourZ;
        this.spoutX = sx;
        this.spoutY = sy;
        this.spoutZ = sz;
        BlockParticleOption sandParticle = new BlockParticleOption(
                ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        int streamCount = big ? 10 : 4;
        for (int i = 0; i < streamCount; i++) {
            double t = this.random.nextDouble();
            double x = sx + (ex - sx) * t + (this.random.nextDouble() - 0.5D) * 0.25D * scale;
            double z = sz + (ez - sz) * t + (this.random.nextDouble() - 0.5D) * 0.25D * scale;
            double y = sy + (ey - sy) * t * t;
            level.sendParticles(sandParticle, x, y, z, 1, 0.05D, 0.05D, 0.05D, 0.02D);
        }
        double radius = this.getSandRadius();
        level.sendParticles(sandParticle, ex, ey + 0.15D, ez, big ? 14 : 5,
                radius * 0.45D, 0.25D, radius * 0.45D, 0.03D);
        if ((this.dumpTicks & 3) == 0) {
            level.sendParticles(ParticleTypes.CLOUD, ex, ey + 0.2D, ez, big ? 8 : 3,
                    radius * 0.4D, 0.15D, radius * 0.4D, 0.01D);
        }
    }

    private boolean canSandHit(LivingEntity candidate) {
        if (candidate == this || !candidate.isAlive() || candidate.isSpectator()) {
            return false;
        }
        if (candidate instanceof Devourer other && other.getType() == this.getType()) {
            return false;
        }
        if (candidate instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        return !this.isPeacefulProtected(candidate);
    }

    /** Suffocation pulse: sand fills the lungs of everything in the landing zone. */
    private void suffocateZone(ServerLevel level) {
        double radius = this.getSandRadius();
        double cx = this.pourX;
        double cy = this.pourY + 0.5D;
        double cz = this.pourZ;
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * SAND_DAMAGE_FACTOR;
        DamageSource source = this.damageSources().source(SAND_SUFFOCATION_DAMAGE, this);
        AABB area = new AABB(cx - radius - 1.0D, cy - radius, cz - radius - 1.0D,
                cx + radius + 1.0D, cy + radius, cz + radius + 1.0D);
        BlockParticleOption sandParticle = new BlockParticleOption(
                ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area, this::canSandHit)) {
            double reach = radius + victim.getBbWidth() * 0.5D;
            double dx = victim.getX() - cx;
            double dy = victim.getY() + victim.getBbHeight() * 0.5D - cy;
            double dz = victim.getZ() - cz;
            if (dx * dx + dy * dy + dz * dz > reach * reach) {
                continue;
            }
            victim.hurtServer(level, source, damage);
            level.sendParticles(sandParticle,
                    victim.getX(), victim.getY() + victim.getBbHeight() * 0.6D, victim.getZ(),
                    4, 0.25D, 0.3D, 0.25D, 0.02D);
        }
    }

    /**
     * Giant variant only: the dumped sand stays in the world as a real mound
     * (only air/replaceable cells above solid ground, never inside entities or
     * the truck itself).
     */
    private void placeSandMound(ServerLevel level) {
        int cx = Mth.floor(this.pourX);
        int cz = Mth.floor(this.pourZ);
        int baseY = Mth.floor(this.pourY);
        BlockState sand = Blocks.SAND.defaultBlockState();
        AABB own = this.getBoundingBox().inflate(0.2D);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > BIG_MOUND_RADIUS) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                int groundY = Integer.MIN_VALUE;
                for (int y = baseY + 4; y >= baseY - 5; y--) {
                    BlockPos p = new BlockPos(bx, y, bz);
                    BlockState st = level.getBlockState(p);
                    if (!st.isAir() && !st.canBeReplaced() && st.getFluidState().isEmpty()) {
                        groundY = y;
                        break;
                    }
                }
                if (groundY == Integer.MIN_VALUE) {
                    continue;
                }
                int height = dist <= 1.2D ? 3 : dist <= 2.4D ? 2 : 1;
                for (int h = 0; h < height; h++) {
                    BlockPos place = new BlockPos(bx, groundY + 1 + h, bz);
                    if (!level.getBlockState(place).canBeReplaced()) {
                        break;
                    }
                    AABB cell = new AABB(place.getX(), place.getY(), place.getZ(),
                            place.getX() + 1.0D, place.getY() + 1.0D, place.getZ() + 1.0D);
                    if (cell.intersects(own)) {
                        break;
                    }
                    if (!level.getEntitiesOfClass(LivingEntity.class, cell,
                            e -> e.isAlive() && !e.isSpectator()).isEmpty()) {
                        break;
                    }
                    if (!level.setBlock(place, sand, 3)) {
                        break;
                    }
                }
            }
        }
    }
}
