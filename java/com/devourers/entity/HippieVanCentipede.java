package com.devourers.entity;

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

public class HippieVanCentipede extends Devourer {
    private static final float[] LEGS = {
            15.994F, 23.999F, -12.000F,
            -15.994F, 23.999F, -12.000F,
            15.994F, 23.999F, -7.000F,
            -15.994F, 23.999F, -7.000F,
            15.994F, 23.999F, -2.000F,
            -15.994F, 23.999F, -2.000F,
            15.994F, 23.999F, 3.000F,
            -15.994F, 23.999F, 3.000F,
            15.994F, 23.999F, 8.000F,
            -15.994F, 23.999F, 8.000F,
            15.994F, 23.999F, 13.000F,
            -15.994F, 23.999F, 13.000F
    };

    public HippieVanCentipede(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 16;
    }

    @Override
    protected float[] legLayoutModel() {
        return LEGS;
    }

    @Override
    protected float hipHeightModel() {
        return 15.000F;
    }

    @Override
    protected float legLengthModel() {
        // The rest footprint sits ~1.03 blocks from each hip; keep a margin over it so
        // planted contacts stay reachable while standing still.
        return 18.000F;
    }

    @Override
    protected float hipWidthModel() {
        return 9.000F;
    }

    @Override
    protected float minFootRadiusModel() {
        // The van is tall and short-legged: the default 1.35-block forced footprint
        // was farther than the legs can reach, so the walker could never place a foot.
        return 0.60F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 34.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.80));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                (target, level) -> !(target instanceof Devourer other && other.getType() == this.getType())));
    }
}
