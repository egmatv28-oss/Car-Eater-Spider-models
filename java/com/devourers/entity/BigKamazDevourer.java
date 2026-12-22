package com.devourers.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** 4x giant variant of {@link KamazDevourer}; dumps a whole mountain of sand. */
public class BigKamazDevourer extends KamazDevourer {
    public BigKamazDevourer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 55;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 280.0)
                .add(Attributes.MOVEMENT_SPEED, 0.19)
                .add(Attributes.ATTACK_DAMAGE, 18.0)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.STEP_HEIGHT, 3.0)
                .add(Attributes.SCALE, 4.0);
    }
}
