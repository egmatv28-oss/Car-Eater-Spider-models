package com.devourers.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ExcavatorDevourer extends Devourer {
    private static final int DIG_PERIOD = 120;
    private static final int DIG_PICKUP_TICK = 25;
    private static final int DIG_DUMP_TICK = 78;
    private static final float[] DIG_ANGLES = {
            0.0F, 30.0F, -30.0F, 60.0F, -60.0F, 90.0F, -90.0F,
            120.0F, -120.0F, 150.0F, -150.0F, 180.0F
    };
    private static final float[] DUMP_DELTAS = {90.0F, -90.0F};
    private static final int[] DIG_Y_OFFSETS = {0, 1, -1};
    private static final EntityDataAccessor<Boolean> DATA_DIGGING = SynchedEntityData.defineId(
            ExcavatorDevourer.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_DIG_TICKS = SynchedEntityData.defineId(
            ExcavatorDevourer.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CARRYING = SynchedEntityData.defineId(
            ExcavatorDevourer.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_TURRET_YAW = SynchedEntityData.defineId(
            ExcavatorDevourer.class, EntityDataSerializers.FLOAT);

    private boolean diggingActive;
    private boolean digHoldYaw;
    private int digTicks;
    private int digIdleTicks;
    private float digYaw;
    private float digTurretYaw;
    private float dumpTurretYaw;
    private float restTurretYaw;
    private float serverTurretYaw;
    private float turretYawPrev;
    private float turretYawCur;
    private BlockPos digPos;
    private BlockPos dumpPlacePos;
    private BlockState carriedBlock;

    // Wide crawler footprint: legs hinge on hubs at the middle of the tracks.
    private static final float[] LEGS = {
            22.000F, 24.095F, -10.500F,
            -22.000F, 24.095F, -10.500F,
            24.000F, 24.095F, -4.200F,
            -24.000F, 24.095F, -4.200F,
            24.000F, 24.095F, 4.200F,
            -24.000F, 24.095F, 4.200F,
            22.000F, 24.095F, 10.500F,
            -22.000F, 24.095F, 10.500F
    };

    public ExcavatorDevourer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 22;
    }

    @Override
    protected float[] legLayoutModel() {
        return LEGS;
    }

    @Override
    protected float hipHeightModel() {
        return 5.000F;
    }

    @Override
    protected float legLengthModel() {
        return 23.000F;
    }

    @Override
    protected float hipWidthModel() {
        return 10.000F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 75.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.FOLLOW_RANGE, 38.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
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
        builder.define(DATA_DIGGING, false);
        builder.define(DATA_DIG_TICKS, 0);
        builder.define(DATA_CARRYING, false);
        builder.define(DATA_TURRET_YAW, 0.0F);
    }

    public boolean isDigging() {
        return this.entityData.get(DATA_DIGGING);
    }

    public boolean isCarryingDirt() {
        return this.entityData.get(DATA_CARRYING);
    }

    public float getDigProgress(float partialTick) {
        if (!this.isDigging()) {
            return 0.0F;
        }
        return Math.min(1.0F, (this.entityData.get(DATA_DIG_TICKS) + partialTick) / (float) DIG_PERIOD);
    }

    /** Upper-works yaw relative to the crawler platform, interpolated for rendering. */
    public float getTurretYaw(float partialTick) {
        float delta = Mth.wrapDegrees(this.turretYawCur - this.turretYawPrev);
        return this.turretYawPrev + delta * Math.clamp(partialTick, 0.0F, 1.0F);
    }

    /**
     * The excavator fights with its boom: the fully stretched arm reaches about
     * 2.1 blocks past the tracks, so it can strike from much further away than a
     * normal bite. Only strike once the turret is roughly aimed at the target.
     */
    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        if (target instanceof Devourer && this.getBoundingBox().intersects(target.getBoundingBox())) {
            return false;
        }
        if (!this.getSensing().hasLineOfSight(target)) {
            return false;
        }
        if (Math.abs(target.getY() - this.getY()) > 1.0) {
            return false;
        }
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double horizontal = Math.hypot(dx, dz);
        if (horizontal > 0.5D) {
            float aimYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float turretYaw = this.yBodyRot + this.entityData.get(DATA_TURRET_YAW);
            if (Math.abs(Mth.wrapDegrees(aimYaw - turretYaw)) > 30.0F) {
                return false;
            }
        }
        double scale = Math.max(0.5D, this.getScale());
        return horizontal <= 2.25D * scale + target.getBbWidth() * 0.5D;
    }

    @Override
    public void tick() {
        super.tick();
        this.turretYawPrev = this.turretYawCur;
        this.turretYawCur = this.entityData.get(DATA_TURRET_YAW);
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (!this.diggingActive && this.carriedBlock != null) {
            // Restored from NBT after a reload while carrying a block: put it back
            // instead of starting a new dig (which would silently discard it).
            this.returnCarriedBlock(level);
            this.entityData.set(DATA_CARRYING, false);
        }
        if (this.diggingActive) {
            boolean interrupted = this.getTarget() != null || this.hurtTime > 0 || !this.onGround()
                    || this.isInWater() || this.isInLava() || this.isPassenger();
            if (interrupted) {
                this.abortDigging(level);
                this.digIdleTicks = 0;
                this.aimTurretAtTarget();
                this.publishTurret();
                return;
            }
            this.tickDigging(level);
            this.publishTurret();
            return;
        }
        if (this.getTarget() != null || this.hurtTime > 0) {
            this.digIdleTicks = 0;
            this.digHoldYaw = false;
            this.aimTurretAtTarget();
            this.publishTurret();
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        boolean free = this.onGround() && !this.isInWater() && !this.isInLava() && !this.isPassenger()
                && motion.x * motion.x + motion.z * motion.z < 0.03D;
        if (!free) {
            this.digIdleTicks = 0;
            this.digHoldYaw = false;
            this.approachTurret(0.0F, 10.0F);
            this.publishTurret();
            return;
        }
        // Idle with nothing to hunt: keep the tracks planted and work the bucket.
        if (this.digHoldYaw) {
            this.forceBodyYaw(this.digYaw);
        }
        this.approachTurret(this.restTurretYaw, 12.0F);
        this.publishTurret();
        if (++this.digIdleTicks >= 20) {
            if (this.tryStartDigging(level)) {
                this.digIdleTicks = 0;
                this.publishTurret();
            } else {
                this.digIdleTicks = 10;
                this.digHoldYaw = false;
                this.restTurretYaw = 0.0F;
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.carriedBlock != null) {
            output.store("CarriedBlock", BlockState.CODEC, this.carriedBlock);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.carriedBlock = input.read("CarriedBlock", BlockState.CODEC).orElse(null);
        this.entityData.set(DATA_CARRYING, this.carriedBlock != null);
    }

    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel level) {
            this.abortDigging(level);
        }
        super.die(source);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        // Only give the block back when the entity is actually destroyed. On chunk
        // unload the block is persisted to NBT by addAdditionalSaveData instead of
        // mutating the world during entity removal.
        if (reason.shouldDestroy() && this.level() instanceof ServerLevel level) {
            this.abortDigging(level);
        }
        super.remove(reason);
    }

    private void forceBodyYaw(float yaw) {
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    private void publishTurret() {
        this.entityData.set(DATA_TURRET_YAW, Mth.wrapDegrees(this.serverTurretYaw));
    }

    private void approachTurret(float targetDeg, float maxStep) {
        float delta = Mth.wrapDegrees(targetDeg - this.serverTurretYaw);
        if (Math.abs(delta) <= maxStep) {
            this.serverTurretYaw = Mth.wrapDegrees(targetDeg);
        } else {
            this.serverTurretYaw = Mth.wrapDegrees(this.serverTurretYaw + Math.copySign(maxStep, delta));
        }
    }

    private void aimTurretAtTarget() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            this.approachTurret(0.0F, 14.0F);
            return;
        }
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        if (dx * dx + dz * dz < 0.04D) {
            return;
        }
        // World yaw that points the front of the cab at the target, minus body yaw
        // so the upper works swing on the turntable while the tracks stay planted.
        float aimYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        this.approachTurret(Mth.wrapDegrees(aimYaw - this.yBodyRot), 16.0F);
    }

    private static float smoothStep(float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }

    private float digTurretAt(int ticks) {
        float p = ticks / (float) DIG_PERIOD;
        float swing = Mth.wrapDegrees(this.dumpTurretYaw - this.digTurretYaw);
        if (p <= 0.42F) {
            return this.digTurretYaw;
        }
        if (p < 0.58F) {
            return this.digTurretYaw + swing * smoothStep((p - 0.42F) / 0.16F);
        }
        if (p <= 0.78F) {
            return this.dumpTurretYaw;
        }
        if (p < 0.94F) {
            return this.dumpTurretYaw - swing * smoothStep((p - 0.78F) / 0.16F);
        }
        return this.digTurretYaw;
    }

    private boolean tryStartDigging(ServerLevel level) {
        if (this.carriedBlock != null) {
            this.returnCarriedBlock(level);
            this.entityData.set(DATA_CARRYING, false);
        }
        float yaw = this.digHoldYaw ? this.digYaw : this.getYRot();
        int groundY = Mth.floor(this.getY() - 0.5D);
        float base = Mth.wrapDegrees(this.serverTurretYaw);
        for (float offset : DIG_ANGLES) {
            float digTurret = Mth.wrapDegrees(base + offset);
            BlockPos dig = this.findDigTarget(level, yaw + digTurret, groundY);
            if (dig == null) {
                continue;
            }
            for (float dumpDelta : DUMP_DELTAS) {
                float dumpTurret = Mth.wrapDegrees(digTurret + dumpDelta);
                BlockPos dump = this.findDumpSpot(level, yaw + dumpTurret, groundY, dig);
                if (dump == null) {
                    continue;
                }
                this.diggingActive = true;
                this.digHoldYaw = true;
                this.digTicks = 0;
                this.digYaw = yaw;
                this.digTurretYaw = digTurret;
                this.dumpTurretYaw = dumpTurret;
                this.restTurretYaw = digTurret;
                this.digPos = dig;
                this.dumpPlacePos = dump;
                this.carriedBlock = null;
                this.entityData.set(DATA_DIGGING, true);
                this.entityData.set(DATA_DIG_TICKS, 0);
                this.entityData.set(DATA_CARRYING, false);
                this.getNavigation().stop();
                this.forceBodyYaw(yaw);
                level.playSound(null, dig.getX() + 0.5D, dig.getY() + 0.5D, dig.getZ() + 0.5D,
                        SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 1.0F, 0.8F);
                return true;
            }
        }
        return false;
    }

    private void tickDigging(ServerLevel level) {
        this.getNavigation().stop();
        this.forceBodyYaw(this.digYaw);
        int t = this.digTicks;
        this.approachTurret(this.digTurretAt(t), 18.0F);
        this.entityData.set(DATA_DIG_TICKS, Math.min(t, DIG_PERIOD - 1));
        if (t < DIG_PICKUP_TICK && (t % 8) == 0 && this.digPos != null) {
            // Bucket teeth scraping the ground while lowering onto the target block.
            level.getBlockState(this.digPos).playStepSound(level, this.digPos, this, 1.2F, 0.62F);
        }

        if (t == DIG_PICKUP_TICK && this.digPos != null) {
            BlockState state = level.getBlockState(this.digPos);
            BlockPos abovePos = this.digPos.above();
            BlockState above = level.getBlockState(abovePos);
            if (isDiggableGround(state) && isClearAbove(above)) {
                if (!above.isAir()) {
                    level.destroyBlock(abovePos, true);
                }
                this.carriedBlock = state;
                level.destroyBlock(this.digPos, false);
                float soundX = this.digPos.getX() + 0.5F;
                float soundY = this.digPos.getY() + 0.5F;
                float soundZ = this.digPos.getZ() + 0.5F;
                state.getSounds(level).breakSound().ifPresent(sound -> level.playSound(null,
                        soundX, soundY, soundZ, sound, SoundSource.HOSTILE, 1.2F, 0.75F));
                this.entityData.set(DATA_CARRYING, true);
            } else {
                this.abortDigging(level);
                return;
            }
        }
        if (t == DIG_DUMP_TICK && this.carriedBlock != null) {
            int groundY = Mth.floor(this.getY() - 0.5D);
            BlockPos place = this.dumpPlacePos;
            if (place == null || !level.getBlockState(place).canBeReplaced()
                    || !isClearAbove(level.getBlockState(place))) {
                place = this.findDumpSpot(level, this.digYaw + this.dumpTurretYaw, groundY, this.digPos);
            }
            if (place != null) {
                BlockState dumped = this.carriedBlock;
                BlockPos dumpTarget = place;
                level.setBlock(dumpTarget, dumped, 3);
                dumped.getSounds(level).placeSound().ifPresent(sound -> level.playSound(null,
                        dumpTarget.getX() + 0.5D, dumpTarget.getY() + 0.5D, dumpTarget.getZ() + 0.5D,
                        sound, SoundSource.HOSTILE, 1.1F, 0.75F));
                this.carriedBlock = null;
            } else {
                this.returnCarriedBlock(level);
            }
            this.entityData.set(DATA_CARRYING, false);
        }

        this.digTicks++;
        if (this.digTicks >= DIG_PERIOD) {
            this.forceBodyYaw(this.digYaw);
            this.diggingActive = false;
            this.digPos = null;
            this.dumpPlacePos = null;
            this.returnCarriedBlock(level);
            this.entityData.set(DATA_DIGGING, false);
            this.entityData.set(DATA_DIG_TICKS, 0);
            this.entityData.set(DATA_CARRYING, false);
            this.restTurretYaw = this.digTurretYaw;
            this.digIdleTicks = 10;
            level.playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.6D, this.getZ(),
                    SoundEvents.PISTON_CONTRACT, SoundSource.HOSTILE, 1.0F, 0.8F);
        }
    }

    private void abortDigging(ServerLevel level) {
        this.returnCarriedBlock(level);
        this.diggingActive = false;
        this.digPos = null;
        this.dumpPlacePos = null;
        this.entityData.set(DATA_DIGGING, false);
        this.entityData.set(DATA_DIG_TICKS, 0);
        this.entityData.set(DATA_CARRYING, false);
    }

    /** Puts a held block back into its hole or drops it, so digging never deletes blocks. */
    private boolean returnCarriedBlock(ServerLevel level) {
        if (this.carriedBlock == null) {
            return false;
        }
        BlockState block = this.carriedBlock;
        this.carriedBlock = null;
        if (this.digPos != null && level.getBlockState(this.digPos).canBeReplaced()) {
            level.setBlock(this.digPos, block, 3);
            return true;
        }
        ItemStack stack = new ItemStack(block.getBlock().asItem());
        if (!stack.isEmpty()) {
            ItemEntity item = new ItemEntity(level, this.getX(), this.getY() + 1.0D, this.getZ(), stack);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
            return true;
        }
        return false;
    }

    private Vec3 bucketContact(float yawDeg, double forward, double side) {
        double yaw = Math.toRadians(yawDeg);
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        // Model +X (where the boom is mounted) maps to world (cos yaw, sin yaw).
        double ux = Math.cos(yaw);
        double uz = Math.sin(yaw);
        return new Vec3(this.getX() + fx * forward + ux * side, this.getY(),
                this.getZ() + fz * forward + uz * side);
    }

    private static boolean isClearAbove(BlockState state) {
        return state.isAir() || (state.canBeReplaced() && state.getFluidState().isEmpty());
    }

    private static boolean isDiggableGround(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND)
                || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM) || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY) || state.is(Blocks.MUD)
                || state.is(Blocks.FARMLAND) || state.is(Blocks.MOSS_BLOCK);
    }

    private BlockPos findDigTarget(ServerLevel level, float yawDeg, int groundY) {
        double scale = Math.max(0.5D, this.getScale());
        Vec3 contact = this.bucketContact(yawDeg, 1.30D * scale, 0.425D * scale);
        int bx0 = Mth.floor(contact.x);
        int bz0 = Mth.floor(contact.z);
        // Footprint of the crawler tracks: never dig a block that holds the machine up.
        double selfMinX = this.getX() - 0.58D * scale;
        double selfMaxX = this.getX() + 0.58D * scale;
        double selfMinZ = this.getZ() - 0.72D * scale;
        double selfMaxZ = this.getZ() + 0.49D * scale;
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int bx = bx0 + dx;
                int bz = bz0 + dz;
                if (bx + 1 > selfMinX && bx < selfMaxX && bz + 1 > selfMinZ && bz < selfMaxZ) {
                    continue;
                }
                double ddx = bx + 0.5D - contact.x;
                double ddz = bz + 0.5D - contact.z;
                double dist = Math.sqrt(ddx * ddx + ddz * ddz);
                if (dist > 1.6D) {
                    continue;
                }
                for (int dy : DIG_Y_OFFSETS) {
                    BlockPos pos = new BlockPos(bx, groundY + dy, bz);
                    BlockState state = level.getBlockState(pos);
                    if (!isDiggableGround(state)) {
                        continue;
                    }
                    if (!isClearAbove(level.getBlockState(pos.above()))) {
                        continue;
                    }
                    double score = dist + Math.abs(dy) * 1.25D;
                    if (score < bestScore) {
                        bestScore = score;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }

    private BlockPos findDumpSpot(ServerLevel level, float yawDeg, int groundY, BlockPos digPos) {
        double scale = Math.max(0.5D, this.getScale());
        Vec3 contact = this.bucketContact(yawDeg, 1.30D * scale, 0.425D * scale);
        int bx0 = Mth.floor(contact.x);
        int bz0 = Mth.floor(contact.z);
        AABB box = this.getBoundingBox();
        double clearMinX = box.minX - 0.25D;
        double clearMaxX = box.maxX + 0.25D;
        double clearMinZ = box.minZ - 0.25D;
        double clearMaxZ = box.maxZ + 0.25D;
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int bx = bx0 + dx;
                int bz = bz0 + dz;
                // Never drop a block into the excavator's own hitbox.
                if (bx + 1 > clearMinX && bx < clearMaxX && bz + 1 > clearMinZ && bz < clearMaxZ) {
                    continue;
                }
                double ddx = bx + 0.5D - contact.x;
                double ddz = bz + 0.5D - contact.z;
                double dist = Math.sqrt(ddx * ddx + ddz * ddz);
                if (dist > 2.0D) {
                    continue;
                }
                int topY = Integer.MIN_VALUE;
                for (int y = groundY + 4; y >= groundY - 1; y--) {
                    BlockPos p = new BlockPos(bx, y, bz);
                    BlockState s = level.getBlockState(p);
                    if (!s.isAir() && !s.canBeReplaced()) {
                        topY = y;
                        break;
                    }
                }
                if (topY == Integer.MIN_VALUE) {
                    continue;
                }
                BlockPos place = new BlockPos(bx, topY + 1, bz);
                if (digPos != null && bx == digPos.getX() && bz == digPos.getZ()) {
                    continue;
                }
                if (!level.getBlockState(place).canBeReplaced()) {
                    continue;
                }
                // Never drop a solid block into another entity (players, mobs, animals).
                AABB placeBox = new AABB(bx, place.getY(), bz, bx + 1.0D, place.getY() + 1.0D, bz + 1.0D);
                if (!level.getEntitiesOfClass(LivingEntity.class, placeBox,
                        e -> e.isAlive() && !e.isSpectator()).isEmpty()) {
                    continue;
                }
                int pile = Math.max(0, topY - groundY);
                double score = dist + pile * 0.9D;
                if (score < bestScore) {
                    bestScore = score;
                    best = place;
                }
            }
        }
        return best;
    }

}
