package com.devourers.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DevourerRenderState extends LivingEntityRenderState {
    public int entityId;
    public String debugType = "?";
    public float attackProgress;
    public int legCount;
    public float bodyShiftX;
    public float bodyShiftY;
    public float bodyShiftZ;
    public float bodyRoll;
    public float bodyPitch;
    public boolean excavatorDigging;
    public float excavatorDigPhase;
    public boolean excavatorCarrying;
    public float excavatorTurretYaw;
    public float lighthouseTopYaw;
    public float lighthouseCharge;
    public boolean lighthouseBeamActive;
    public float lighthouseBeamEndX;
    public float lighthouseBeamEndY;
    public float lighthouseBeamEndZ;
    public boolean towHookActive;
    public float towHookEndX;
    public float towHookEndY;
    public float towHookEndZ;
    public float towBoomPitch;
    public float forkliftLift;
    public boolean forkliftShocking;
    public int forkliftZapCount;
    public final float[] forkliftZapX = new float[4];
    public final float[] forkliftZapY = new float[4];
    public final float[] forkliftZapZ = new float[4];
    public float kamazBedLift;
    public boolean kamazSandVisible;
    public final float[] legX = new float[16];
    public final float[] legY = new float[16];
    public final float[] legZ = new float[16];
}
