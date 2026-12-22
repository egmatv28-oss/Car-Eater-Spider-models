package com.devourers.client;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class ExcavatorModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    private static final float DEG = (float) (Math.PI / 180.0);
    private static final float TURRET_PIVOT_Z = 0.75F;
    // Digging cycle: phase, boom delta, stick delta, bucket delta (radians).
    private static final float[][] DIG_KEYS = {
            {0.00F, 0.00F, 0.00F, 0.00F},
            {0.20F, 0.95F, -0.85F, 0.00F},
            {0.30F, 0.90F, -0.72F, 0.55F},
            {0.48F, 0.20F, -0.10F, 0.60F},
            {0.62F, 0.80F, -0.72F, -0.25F},
            {0.74F, 0.75F, -0.65F, -0.35F},
            {1.00F, 0.00F, 0.00F, 0.00F},
    };
    // Attack: progress, boom delta, stick delta, bucket delta (radians).
    // Rear back, stretch boom + stick to full reach, then chop down.
    private static final float[][] ATTACK_KEYS = {
            {0.00F, 0.00F, 0.00F, 0.00F},
            {0.14F, -0.22F, 0.24F, 0.38F},
            {0.34F, 0.40F, -1.05F, -0.35F},
            {0.56F, 0.60F, -1.08F, -0.36F},
            {0.72F, 0.58F, -1.06F, -0.34F},
            {1.00F, 0.00F, 0.00F, 0.00F},
    };
    private final ModelPart[] boomParts;
    private final ModelPart[] stickParts;
    private final ModelPart[] bucketParts;
    private final ModelPart[] dirtParts;
    private final ModelPart[] boomCylParts;
    private final ModelPart[] upperParts;
    private final ModelPart boomPivot;
    private final ModelPart elbowPivot;
    private final ModelPart bucketPivot;
    private final ModelPart boomCylBase;
    private final Quaternionf yawQ = new Quaternionf();
    private final Quaternionf partQ = new Quaternionf();
    private final Quaternionf composedQ = new Quaternionf();
    private final Matrix3f rotationMatrix = new Matrix3f();
    private final Vector3f turretScratch = new Vector3f();
    private final float[] sampleScratch = new float[3];

    public ExcavatorModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_f1_upper"), root.getChild("leg_r_f1_upper").getChild("leg_r_f1_lower"), true, 0, 8F, 15F, 10F, 19F, -5.2F, 22.0F, 24.0954F, -10.5F);
        addLeg(root.getChild("leg_l_f1_upper"), root.getChild("leg_l_f1_upper").getChild("leg_l_f1_lower"), false, 1, 8F, 15F, -10F, 19F, -5.2F, -22.0F, 24.0954F, -10.5F);
        addLeg(root.getChild("leg_r_f2_upper"), root.getChild("leg_r_f2_upper").getChild("leg_r_f2_lower"), true, 2, 8F, 15F, 10F, 19F, -1.7F, 24.0F, 24.0954F, -4.2F);
        addLeg(root.getChild("leg_l_f2_upper"), root.getChild("leg_l_f2_upper").getChild("leg_l_f2_lower"), false, 3, 8F, 15F, -10F, 19F, -1.7F, -24.0F, 24.0954F, -4.2F);
        addLeg(root.getChild("leg_r_b1_upper"), root.getChild("leg_r_b1_upper").getChild("leg_r_b1_lower"), true, 4, 8F, 15F, 10F, 19F, 1.8F, 24.0F, 24.0954F, 4.2F);
        addLeg(root.getChild("leg_l_b1_upper"), root.getChild("leg_l_b1_upper").getChild("leg_l_b1_lower"), false, 5, 8F, 15F, -10F, 19F, 1.8F, -24.0F, 24.0954F, 4.2F);
        addLeg(root.getChild("leg_r_b2_upper"), root.getChild("leg_r_b2_upper").getChild("leg_r_b2_lower"), true, 6, 8F, 15F, 10F, 19F, 5.3F, 22.0F, 24.0954F, 10.5F);
        addLeg(root.getChild("leg_l_b2_upper"), root.getChild("leg_l_b2_upper").getChild("leg_l_b2_lower"), false, 7, 8F, 15F, -10F, 19F, 5.3F, -22.0F, 24.0954F, 10.5F);
        this.boomParts = new ModelPart[] {
                root.getChild("arm_boom_main"), root.getChild("arm_boom_pin"), root.getChild("arm_boom_hazard"), root.getChild("arm_boom_stickcyl_barrel"), root.getChild("arm_boom_stickcyl_rod"),
                root.getChild("arm_boom_lug_l"), root.getChild("arm_boom_lug_r")
        };
        this.stickParts = new ModelPart[] {
                root.getChild("arm_stick_main"), root.getChild("arm_stick_joint"), root.getChild("arm_stick_stickcyl_lug"), root.getChild("arm_stick_bucketcyl_barrel"), root.getChild("arm_stick_bucketcyl_rod")
        };
        this.bucketParts = new ModelPart[] {
                root.getChild("arm_bucket_back"), root.getChild("arm_bucket_joint"), root.getChild("arm_bucket_floor"), root.getChild("arm_bucket_side_l"), root.getChild("arm_bucket_side_r"),
                root.getChild("arm_bucket_rail_l"), root.getChild("arm_bucket_rail_r"), root.getChild("arm_bucket_edge"), root.getChild("arm_bucket_link_l"), root.getChild("arm_bucket_link_r"),
                root.getChild("arm_bucket_link_pin"), root.getChild("arm_bucket_tooth_0_a"), root.getChild("arm_bucket_tooth_0_b"), root.getChild("arm_bucket_tooth_1_a"), root.getChild("arm_bucket_tooth_1_b"),
                root.getChild("arm_bucket_tooth_2_a"), root.getChild("arm_bucket_tooth_2_b"), root.getChild("arm_bucket_tooth_3_a"), root.getChild("arm_bucket_tooth_3_b"), root.getChild("arm_bucket_tooth_4_a"),
                root.getChild("arm_bucket_tooth_4_b")
        };
        this.dirtParts = new ModelPart[] {
                root.getChild("arm_bucket_dirt_a"), root.getChild("arm_bucket_dirt_b"), root.getChild("arm_bucket_dirt_c")
        };
        this.boomCylParts = new ModelPart[] {
                root.getChild("arm_boomcyl_l_base"), root.getChild("arm_boomcyl_l_barrel"), root.getChild("arm_boomcyl_l_rod"), root.getChild("arm_boomcyl_l_pin"), root.getChild("arm_boomcyl_r_base"),
                root.getChild("arm_boomcyl_r_barrel"), root.getChild("arm_boomcyl_r_rod"), root.getChild("arm_boomcyl_r_pin")
        };
        this.upperParts = new ModelPart[] {
                root.getChild("chassis"), root.getChild("chassis_trim_front"), root.getChild("chassis_trim_left"), root.getChild("chassis_trim_right"), root.getChild("chassis_trim_back"),
                root.getChild("vent_l_0"), root.getChild("vent_l_1"), root.getChild("vent_l_2"), root.getChild("vent_r_0"), root.getChild("vent_r_1"),
                root.getChild("vent_r_2"), root.getChild("rear_weight"), root.getChild("rear_weight_top"), root.getChild("rear_bumper"), root.getChild("tail_light_l"),
                root.getChild("tail_light_r"), root.getChild("rear_hazard_l"), root.getChild("rear_hazard_r"), root.getChild("cab"), root.getChild("cab_roof"),
                root.getChild("cab_roof_top"), root.getChild("cab_windshield"), root.getChild("eye_white_l"), root.getChild("eye_white_r"), root.getChild("eye_pupil_l"),
                root.getChild("eye_pupil_r"), root.getChild("brow_l"), root.getChild("brow_r"), root.getChild("mouth_frame"), root.getChild("mouth_dark"),
                root.getChild("mouth_throat"), root.getChild("fang_top_0_0"), root.getChild("fang_top_0_1"), root.getChild("fang_top_0_2"), root.getChild("fang_top_1_0"),
                root.getChild("fang_top_1_1"), root.getChild("fang_top_1_2"), root.getChild("fang_top_2_0"), root.getChild("fang_top_2_1"), root.getChild("fang_top_2_2"),
                root.getChild("fang_top_3_0"), root.getChild("fang_top_3_1"), root.getChild("fang_top_3_2"), root.getChild("fang_bottom_0_0"), root.getChild("fang_bottom_0_1"),
                root.getChild("fang_bottom_0_2"), root.getChild("fang_bottom_1_0"), root.getChild("fang_bottom_1_1"), root.getChild("fang_bottom_1_2"), root.getChild("fang_bottom_2_0"),
                root.getChild("fang_bottom_2_1"), root.getChild("fang_bottom_2_2"), root.getChild("cab_window_l"), root.getChild("cab_window_r"), root.getChild("cab_window_l_bar"),
                root.getChild("cab_window_r_bar"), root.getChild("roof_beacon_base"), root.getChild("roof_beacon"), root.getChild("exhaust"), root.getChild("exhaust_collar"),
                root.getChild("exhaust_cap"), root.getChild("arm_mount"), root.getChild("arm_mount_plate"), root.getChild("arm_boom_main"), root.getChild("arm_boom_pin"),
                root.getChild("arm_boom_hazard"), root.getChild("arm_boom_stickcyl_barrel"), root.getChild("arm_boom_stickcyl_rod"), root.getChild("arm_boom_lug_l"), root.getChild("arm_boom_lug_r"),
                root.getChild("arm_boomcyl_l_base"), root.getChild("arm_boomcyl_l_barrel"), root.getChild("arm_boomcyl_l_rod"), root.getChild("arm_boomcyl_l_pin"), root.getChild("arm_boomcyl_r_base"),
                root.getChild("arm_boomcyl_r_barrel"), root.getChild("arm_boomcyl_r_rod"), root.getChild("arm_boomcyl_r_pin"), root.getChild("arm_stick_main"), root.getChild("arm_stick_joint"),
                root.getChild("arm_stick_stickcyl_lug"), root.getChild("arm_stick_bucketcyl_barrel"), root.getChild("arm_stick_bucketcyl_rod"), root.getChild("arm_bucket_back"), root.getChild("arm_bucket_joint"),
                root.getChild("arm_bucket_floor"), root.getChild("arm_bucket_side_l"), root.getChild("arm_bucket_side_r"), root.getChild("arm_bucket_rail_l"), root.getChild("arm_bucket_rail_r"),
                root.getChild("arm_bucket_edge"), root.getChild("arm_bucket_link_l"), root.getChild("arm_bucket_link_r"), root.getChild("arm_bucket_link_pin"), root.getChild("arm_bucket_tooth_0_a"),
                root.getChild("arm_bucket_tooth_0_b"), root.getChild("arm_bucket_tooth_1_a"), root.getChild("arm_bucket_tooth_1_b"), root.getChild("arm_bucket_tooth_2_a"), root.getChild("arm_bucket_tooth_2_b"),
                root.getChild("arm_bucket_tooth_3_a"), root.getChild("arm_bucket_tooth_3_b"), root.getChild("arm_bucket_tooth_4_a"), root.getChild("arm_bucket_tooth_4_b"), root.getChild("arm_bucket_dirt_a"),
                root.getChild("arm_bucket_dirt_b"), root.getChild("arm_bucket_dirt_c")
        };
        this.boomPivot = root.getChild("arm_boom_main");
        this.elbowPivot = root.getChild("arm_stick_main");
        this.bucketPivot = root.getChild("arm_bucket_back");
        this.boomCylBase = root.getChild("arm_boomcyl_l_barrel");
        finishSetup();
    }


    @Override
    public void setupAnim(DevourerRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        float attack = Math.max(0.0F, Math.min(1.0F, state.attackProgress));
        float bite = (float) Math.sin(attack * Math.PI);

        float boomDelta;
        float stickDelta;
        float bucketDelta;
        if (state.excavatorDigging) {
            // Synced digging cycle: reach to the ground, scoop, lift, carry,
            // swing the cab to the dump side, unload and return to rest.
            float phase = Math.max(0.0F, Math.min(1.0F, state.excavatorDigPhase));
            sampleKeys(DIG_KEYS, phase);
            boomDelta = this.sampleScratch[0];
            stickDelta = this.sampleScratch[1];
            bucketDelta = this.sampleScratch[2];
        } else {
            // Rest / travel: small arm sway between jobs.
            float wave = age * 0.09F;
            boomDelta = 0.03F * (float) Math.sin(wave);
            stickDelta = 0.04F * (float) Math.sin(wave + 0.9F);
            bucketDelta = 0.06F * (float) Math.sin(wave * 1.15F + 1.4F);
        }
        if (attack > 0.001F) {
            // Bucket slam: rear the bucket up, then drive it forward and down.
            sampleKeys(ATTACK_KEYS, attack);
            boomDelta += this.sampleScratch[0];
            stickDelta += this.sampleScratch[1];
            bucketDelta += this.sampleScratch[2];
        }

        float sy = this.boomPivot.y;
        float sz = this.boomPivot.z;
        float ey = this.elbowPivot.y;
        float ez = this.elbowPivot.z;
        float by = this.bucketPivot.y;
        float bz = this.bucketPivot.z;

        // Forward kinematics in the vertical YZ plane:
        // elbow orbits the shoulder, bucket orbits shoulder then elbow.
        float cb = (float) Math.cos(boomDelta);
        float sb = (float) Math.sin(boomDelta);
        float ey1 = sy + (ey - sy) * cb - (ez - sz) * sb;
        float ez1 = sz + (ey - sy) * sb + (ez - sz) * cb;
        float by1 = sy + (by - sy) * cb - (bz - sz) * sb;
        float bz1 = sz + (by - sy) * sb + (bz - sz) * cb;
        float cs = (float) Math.cos(stickDelta);
        float ss = (float) Math.sin(stickDelta);
        float by2 = ey1 + (by1 - ey1) * cs - (bz1 - ez1) * ss;
        float bz2 = ez1 + (by1 - ey1) * ss + (bz1 - ez1) * cs;

        // Boom cylinders pivot on the chassis and track the moving boom lug.
        float attachRatio = 9.0F / 15.0F;
        float ay0 = sy + (ey - sy) * attachRatio;
        float az0 = sz + (ez - sz) * attachRatio;
        float ay1 = sy + (ay0 - sy) * cb - (az0 - sz) * sb;
        float az1 = sz + (ay0 - sy) * sb + (az0 - sz) * cb;
        float cy = this.boomCylBase.y;
        float cz = this.boomCylBase.z;
        float v0y = ay0 - cy;
        float v0z = az0 - cz;
        float v1y = ay1 - cy;
        float v1z = az1 - cz;
        float cylDelta = (float) Math.atan2(v0y * v1z - v0z * v1y, v0y * v1y + v0z * v1z);
        for (ModelPart part : this.boomCylParts) {
            part.xRot += cylDelta;
        }

        for (ModelPart part : this.boomParts) {
            part.xRot += boomDelta;
        }
        for (ModelPart part : this.stickParts) {
            part.y = ey1;
            part.z = ez1;
            part.xRot += boomDelta + stickDelta;
        }
        for (ModelPart part : this.bucketParts) {
            part.y = by2;
            part.z = bz2;
            part.xRot += boomDelta + stickDelta + bucketDelta;
        }

        boolean carrying = state.excavatorCarrying;
        for (ModelPart part : this.dirtParts) {
            part.y = by2;
            part.z = bz2;
            part.xRot += boomDelta + stickDelta + bucketDelta;
            part.visible = carrying;
        }

        // Swivel the whole upper works (house, cab, counterweight and arm) on the
        // turntable around the crawler platform. Server turret yaw is a world yaw
        // offset relative to the body, so inside the model the upper works rotate
        // by the same angle around the vertical axis.
        float turret = state.excavatorTurretYaw * DEG;
        if (Math.abs(turret) > 1.0E-4F) {
            float lunge = bite * 6.0F;
            float px = state.bodyShiftX;
            float pz = TURRET_PIVOT_Z + state.bodyShiftZ - lunge;
            this.yawQ.rotationY(turret);
            for (ModelPart part : this.upperParts) {
                float dx = part.x - px;
                float dz = part.z - pz;
                this.turretScratch.set(dx, 0.0F, dz).rotate(this.yawQ);
                part.x = px + this.turretScratch.x;
                part.z = pz + this.turretScratch.z;
                // Left-multiply the part's own (and body-tilt) orientation by the
                // rigid vertical yaw so angled face parts (brows) stay glued in
                // the cab plane instead of shearing across the face.
                this.partQ.rotationZYX(part.zRot, part.yRot, part.xRot);
                this.composedQ.set(this.yawQ).mul(this.partQ);
                this.rotationMatrix.rotation(this.composedQ);
                setEulerZYX(part, this.rotationMatrix);
            }
        }
    }

    private void sampleKeys(float[][] keys, float t) {
        int key = 0;
        while (key < keys.length - 2 && t > keys[key + 1][0]) {
            key++;
        }
        float[] a = keys[key];
        float[] b = keys[key + 1];
        float u = (t - a[0]) / Math.max(1.0E-5F, b[0] - a[0]);
        u = Math.max(0.0F, Math.min(1.0F, u));
        u = u * u * (3.0F - 2.0F * u);
        this.sampleScratch[0] = a[1] + (b[1] - a[1]) * u;
        this.sampleScratch[1] = a[2] + (b[2] - a[2]) * u;
        this.sampleScratch[2] = a[3] + (b[3] - a[3]) * u;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("leg_r_f1_upper", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(10F, 19F, -5.2F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_f1_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_f1_upper", CubeListBuilder.create().texOffs(0, 640).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-10F, 19F, -5.2F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_f1_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-15F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_f2_upper", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(10F, 19F, -1.7F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_f2_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_f2_upper", CubeListBuilder.create().texOffs(0, 640).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-10F, 19F, -1.7F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_f2_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-15F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_b1_upper", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(10F, 19F, 1.8F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_b1_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_b1_upper", CubeListBuilder.create().texOffs(0, 640).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-10F, 19F, 1.8F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_b1_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-15F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_b2_upper", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(10F, 19F, 5.3F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_b2_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_b2_upper", CubeListBuilder.create().texOffs(0, 640).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-10F, 19F, 5.3F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_b2_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-15F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("platform_carbody", CubeListBuilder.create().texOffs(0, 128).addBox(-4.8F, -2.15F, -7F, 9.6F, 4.3F, 14F), PartPose.offsetAndRotation(0F, 17.75F, 0.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_carbody_skirt", CubeListBuilder.create().texOffs(0, 960).addBox(-4.3F, -0.45F, -6.2F, 8.6F, 0.9F, 12.4F), PartPose.offsetAndRotation(0F, 20.05F, 0.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_cross_front", CubeListBuilder.create().texOffs(0, 128).addBox(-7F, -1.6F, -1.25F, 14F, 3.2F, 2.5F), PartPose.offsetAndRotation(0F, 17.4F, -6.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_cross_rear", CubeListBuilder.create().texOffs(0, 128).addBox(-7F, -1.6F, -1.35F, 14F, 3.2F, 2.7F), PartPose.offsetAndRotation(0F, 17.4F, 7.55F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_cross_front_rib", CubeListBuilder.create().texOffs(0, 960).addBox(-7.1F, -0.35F, -1.35F, 14.2F, 0.7F, 2.7F), PartPose.offsetAndRotation(0F, 17.3F, -6.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_cross_rear_rib", CubeListBuilder.create().texOffs(0, 960).addBox(-7.1F, -0.35F, -1.45F, 14.2F, 0.7F, 2.9F), PartPose.offsetAndRotation(0F, 17.3F, 7.55F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_ring_base", CubeListBuilder.create().texOffs(0, 960).addBox(-4.9F, -0.7F, -4.9F, 9.8F, 1.4F, 9.8F), PartPose.offsetAndRotation(0F, 14.95F, 0.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_ring", CubeListBuilder.create().texOffs(0, 128).addBox(-4.05F, -0.305F, -4.05F, 8.1F, 0.61F, 8.1F), PartPose.offsetAndRotation(0F, 14.145F, 0.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_ring_rim", CubeListBuilder.create().texOffs(0, 384).addBox(-4.32F, -0.19F, -4.32F, 8.64F, 0.38F, 8.64F), PartPose.offsetAndRotation(0F, 14.01F, 0.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_blade", CubeListBuilder.create().texOffs(0, 128).addBox(-8.4F, -1.6F, -0.5F, 16.8F, 3.2F, 1F), PartPose.offsetAndRotation(0F, 16F, -9.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_blade_insert", CubeListBuilder.create().texOffs(0, 384).addBox(-5.2F, -0.8F, -0.115F, 10.4F, 1.6F, 0.23F), PartPose.offsetAndRotation(0F, 16.25F, -10.035F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_blade_top", CubeListBuilder.create().texOffs(0, 960).addBox(-8.5F, -0.2F, -0.5F, 17F, 0.4F, 1F), PartPose.offsetAndRotation(0F, 14.5F, -9.55F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_blade_arm_l", CubeListBuilder.create().texOffs(0, 128).addBox(-0.55F, -0.6F, -0.7F, 1.1F, 1.2F, 1.4F), PartPose.offsetAndRotation(-4.95F, 16.6F, -8.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_blade_arm_r", CubeListBuilder.create().texOffs(0, 128).addBox(-0.55F, -0.6F, -0.7F, 1.1F, 1.2F, 1.4F), PartPose.offsetAndRotation(4.95F, 16.6F, -8.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_frame", CubeListBuilder.create().texOffs(0, 128).addBox(-0.725F, -2.93F, -9.05F, 1.45F, 5.86F, 18.1F), PartPose.offsetAndRotation(-6.075F, 17.07F, 1.35F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_belt", CubeListBuilder.create().texOffs(0, 192).addBox(-1.65F, -4.05F, -9.4F, 3.3F, 8.1F, 18.8F), PartPose.offsetAndRotation(-8.35F, 19.05F, 1.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_nose", CubeListBuilder.create().texOffs(0, 192).addBox(-1.45F, -3.55F, -0.75F, 2.9F, 7.1F, 1.5F), PartPose.offsetAndRotation(-8.35F, 19F, -8.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_tail", CubeListBuilder.create().texOffs(0, 192).addBox(-1.45F, -3.55F, -0.65F, 2.9F, 7.1F, 1.3F), PartPose.offsetAndRotation(-8.35F, 19F, 11.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_nose_bot_lug", CubeListBuilder.create().texOffs(0, 128).addBox(-1.57F, -0.41F, -0.4F, 3.14F, 0.82F, 0.8F), PartPose.offsetAndRotation(-8.35F, 22.91F, -8.95F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_nose_top_lug", CubeListBuilder.create().texOffs(0, 128).addBox(-1.57F, -0.41F, -0.4F, 3.14F, 0.82F, 0.8F), PartPose.offsetAndRotation(-8.35F, 15.09F, -8.95F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_tail_bot_lug", CubeListBuilder.create().texOffs(0, 128).addBox(-1.57F, -0.41F, -0.4F, 3.14F, 0.82F, 0.8F), PartPose.offsetAndRotation(-8.35F, 22.91F, 11.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_tail_top_lug", CubeListBuilder.create().texOffs(0, 128).addBox(-1.57F, -0.41F, -0.4F, 3.14F, 0.82F, 0.8F), PartPose.offsetAndRotation(-8.35F, 15.09F, 11.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_0", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, -7.19F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_0", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, -7.19F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_1", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, -5.47F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_1", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, -5.47F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_2", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, -3.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_2", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, -3.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_3", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, -2.03F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_3", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, -2.03F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_4", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, -0.31F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_4", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, -0.31F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_5", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, 1.41F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_5", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, 1.41F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_6", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, 3.13F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_6", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, 3.13F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_7", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, 4.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_7", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, 4.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_8", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, 6.57F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_8", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, 6.57F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_9", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, 8.29F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_9", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, 8.29F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_bot_10", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 23.36F, 10.01F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_lug_top_10", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(-8.35F, 14.72F, 10.01F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_idler_wheel", CubeListBuilder.create().texOffs(0, 128).addBox(-0.17F, -2.45F, -1.05F, 0.34F, 4.9F, 2.1F), PartPose.offsetAndRotation(-10.17F, 19F, -7.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_idler_hub", CubeListBuilder.create().texOffs(0, 384).addBox(-0.29F, -0.9F, -0.7F, 0.58F, 1.8F, 1.4F), PartPose.offsetAndRotation(-10.29F, 19F, -7.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_sprocket_wheel", CubeListBuilder.create().texOffs(0, 128).addBox(-0.17F, -2.55F, -1.5F, 0.34F, 5.1F, 3F), PartPose.offsetAndRotation(-10.17F, 19F, 10.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_sprocket_hub", CubeListBuilder.create().texOffs(0, 384).addBox(-0.29F, -1F, -0.65F, 0.58F, 2F, 1.3F), PartPose.offsetAndRotation(-10.29F, 19F, 10.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_tension_roller", CubeListBuilder.create().texOffs(0, 960).addBox(-0.13F, -1.35F, -0.475F, 0.26F, 2.7F, 0.95F), PartPose.offsetAndRotation(-10.13F, 19.5F, 8.325F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_l_tension_hub", CubeListBuilder.create().texOffs(0, 384).addBox(-0.24F, -0.6F, -0.275F, 0.48F, 1.2F, 0.55F), PartPose.offsetAndRotation(-10.24F, 19.5F, 8.325F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_wheel_l_f1", CubeListBuilder.create().texOffs(0, 192).addBox(-0.21F, -1.7F, -1.7F, 0.42F, 3.4F, 3.4F), PartPose.offsetAndRotation(-10.21F, 19F, -5.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_rim_l_f1", CubeListBuilder.create().texOffs(0, 128).addBox(-0.34F, -1.36F, -1.36F, 0.68F, 2.72F, 2.72F), PartPose.offsetAndRotation(-10.34F, 19F, -5.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_hub_l_f1", CubeListBuilder.create().texOffs(0, 384).addBox(-0.46F, -1.18F, -1.18F, 0.92F, 2.36F, 2.36F), PartPose.offsetAndRotation(-10.46F, 19F, -5.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_axle_l_f1", CubeListBuilder.create().texOffs(0, 960).addBox(-0.53F, -0.38F, -0.38F, 1.06F, 0.76F, 0.76F), PartPose.offsetAndRotation(-10.53F, 19F, -5.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_wheel_l_f2", CubeListBuilder.create().texOffs(0, 192).addBox(-0.21F, -1.7F, -1.7F, 0.42F, 3.4F, 3.4F), PartPose.offsetAndRotation(-10.21F, 19F, -1.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_rim_l_f2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.34F, -1.36F, -1.36F, 0.68F, 2.72F, 2.72F), PartPose.offsetAndRotation(-10.34F, 19F, -1.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_hub_l_f2", CubeListBuilder.create().texOffs(0, 384).addBox(-0.46F, -1.18F, -1.18F, 0.92F, 2.36F, 2.36F), PartPose.offsetAndRotation(-10.46F, 19F, -1.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_axle_l_f2", CubeListBuilder.create().texOffs(0, 960).addBox(-0.53F, -0.38F, -0.38F, 1.06F, 0.76F, 0.76F), PartPose.offsetAndRotation(-10.53F, 19F, -1.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_wheel_l_b1", CubeListBuilder.create().texOffs(0, 192).addBox(-0.21F, -1.7F, -1.7F, 0.42F, 3.4F, 3.4F), PartPose.offsetAndRotation(-10.21F, 19F, 1.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_rim_l_b1", CubeListBuilder.create().texOffs(0, 128).addBox(-0.34F, -1.36F, -1.36F, 0.68F, 2.72F, 2.72F), PartPose.offsetAndRotation(-10.34F, 19F, 1.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_hub_l_b1", CubeListBuilder.create().texOffs(0, 384).addBox(-0.46F, -1.18F, -1.18F, 0.92F, 2.36F, 2.36F), PartPose.offsetAndRotation(-10.46F, 19F, 1.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_axle_l_b1", CubeListBuilder.create().texOffs(0, 960).addBox(-0.53F, -0.38F, -0.38F, 1.06F, 0.76F, 0.76F), PartPose.offsetAndRotation(-10.53F, 19F, 1.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_wheel_l_b2", CubeListBuilder.create().texOffs(0, 192).addBox(-0.21F, -1.7F, -1.7F, 0.42F, 3.4F, 3.4F), PartPose.offsetAndRotation(-10.21F, 19F, 5.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_rim_l_b2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.34F, -1.36F, -1.36F, 0.68F, 2.72F, 2.72F), PartPose.offsetAndRotation(-10.34F, 19F, 5.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_hub_l_b2", CubeListBuilder.create().texOffs(0, 384).addBox(-0.46F, -1.18F, -1.18F, 0.92F, 2.36F, 2.36F), PartPose.offsetAndRotation(-10.46F, 19F, 5.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_axle_l_b2", CubeListBuilder.create().texOffs(0, 960).addBox(-0.53F, -0.38F, -0.38F, 1.06F, 0.76F, 0.76F), PartPose.offsetAndRotation(-10.53F, 19F, 5.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_frame", CubeListBuilder.create().texOffs(0, 128).addBox(-0.725F, -2.93F, -9.05F, 1.45F, 5.86F, 18.1F), PartPose.offsetAndRotation(6.075F, 17.07F, 1.35F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_belt", CubeListBuilder.create().texOffs(0, 192).addBox(-1.65F, -4.05F, -9.4F, 3.3F, 8.1F, 18.8F), PartPose.offsetAndRotation(8.35F, 19.05F, 1.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_nose", CubeListBuilder.create().texOffs(0, 192).addBox(-1.45F, -3.55F, -0.75F, 2.9F, 7.1F, 1.5F), PartPose.offsetAndRotation(8.35F, 19F, -8.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_tail", CubeListBuilder.create().texOffs(0, 192).addBox(-1.45F, -3.55F, -0.65F, 2.9F, 7.1F, 1.3F), PartPose.offsetAndRotation(8.35F, 19F, 11.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_nose_bot_lug", CubeListBuilder.create().texOffs(0, 128).addBox(-1.57F, -0.41F, -0.4F, 3.14F, 0.82F, 0.8F), PartPose.offsetAndRotation(8.35F, 22.91F, -8.95F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_nose_top_lug", CubeListBuilder.create().texOffs(0, 128).addBox(-1.57F, -0.41F, -0.4F, 3.14F, 0.82F, 0.8F), PartPose.offsetAndRotation(8.35F, 15.09F, -8.95F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_tail_bot_lug", CubeListBuilder.create().texOffs(0, 128).addBox(-1.57F, -0.41F, -0.4F, 3.14F, 0.82F, 0.8F), PartPose.offsetAndRotation(8.35F, 22.91F, 11.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_tail_top_lug", CubeListBuilder.create().texOffs(0, 128).addBox(-1.57F, -0.41F, -0.4F, 3.14F, 0.82F, 0.8F), PartPose.offsetAndRotation(8.35F, 15.09F, 11.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_0", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, -7.19F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_0", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, -7.19F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_1", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, -5.47F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_1", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, -5.47F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_2", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, -3.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_2", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, -3.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_3", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, -2.03F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_3", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, -2.03F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_4", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, -0.31F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_4", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, -0.31F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_5", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, 1.41F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_5", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, 1.41F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_6", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, 3.13F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_6", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, 3.13F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_7", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, 4.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_7", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, 4.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_8", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, 6.57F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_8", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, 6.57F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_9", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, 8.29F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_9", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, 8.29F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_bot_10", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 23.36F, 10.01F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_lug_top_10", CubeListBuilder.create().texOffs(0, 128).addBox(-1.83F, -0.36F, -0.51F, 3.66F, 0.72F, 1.02F), PartPose.offsetAndRotation(8.35F, 14.72F, 10.01F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_idler_wheel", CubeListBuilder.create().texOffs(0, 128).addBox(-0.17F, -2.45F, -1.05F, 0.34F, 4.9F, 2.1F), PartPose.offsetAndRotation(10.17F, 19F, -7.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_idler_hub", CubeListBuilder.create().texOffs(0, 384).addBox(-0.29F, -0.9F, -0.7F, 0.58F, 1.8F, 1.4F), PartPose.offsetAndRotation(10.29F, 19F, -7.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_sprocket_wheel", CubeListBuilder.create().texOffs(0, 128).addBox(-0.17F, -2.55F, -1.5F, 0.34F, 5.1F, 3F), PartPose.offsetAndRotation(10.17F, 19F, 10.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_sprocket_hub", CubeListBuilder.create().texOffs(0, 384).addBox(-0.29F, -1F, -0.65F, 0.58F, 2F, 1.3F), PartPose.offsetAndRotation(10.29F, 19F, 10.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_tension_roller", CubeListBuilder.create().texOffs(0, 960).addBox(-0.13F, -1.35F, -0.475F, 0.26F, 2.7F, 0.95F), PartPose.offsetAndRotation(10.13F, 19.5F, 8.325F, 0F, 0F, 0F));
        root.addOrReplaceChild("track_r_tension_hub", CubeListBuilder.create().texOffs(0, 384).addBox(-0.24F, -0.6F, -0.275F, 0.48F, 1.2F, 0.55F), PartPose.offsetAndRotation(10.24F, 19.5F, 8.325F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_wheel_r_f1", CubeListBuilder.create().texOffs(0, 192).addBox(-0.21F, -1.7F, -1.7F, 0.42F, 3.4F, 3.4F), PartPose.offsetAndRotation(10.21F, 19F, -5.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_rim_r_f1", CubeListBuilder.create().texOffs(0, 128).addBox(-0.34F, -1.36F, -1.36F, 0.68F, 2.72F, 2.72F), PartPose.offsetAndRotation(10.34F, 19F, -5.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_hub_r_f1", CubeListBuilder.create().texOffs(0, 384).addBox(-0.46F, -1.18F, -1.18F, 0.92F, 2.36F, 2.36F), PartPose.offsetAndRotation(10.46F, 19F, -5.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_axle_r_f1", CubeListBuilder.create().texOffs(0, 960).addBox(-0.53F, -0.38F, -0.38F, 1.06F, 0.76F, 0.76F), PartPose.offsetAndRotation(10.53F, 19F, -5.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_wheel_r_f2", CubeListBuilder.create().texOffs(0, 192).addBox(-0.21F, -1.7F, -1.7F, 0.42F, 3.4F, 3.4F), PartPose.offsetAndRotation(10.21F, 19F, -1.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_rim_r_f2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.34F, -1.36F, -1.36F, 0.68F, 2.72F, 2.72F), PartPose.offsetAndRotation(10.34F, 19F, -1.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_hub_r_f2", CubeListBuilder.create().texOffs(0, 384).addBox(-0.46F, -1.18F, -1.18F, 0.92F, 2.36F, 2.36F), PartPose.offsetAndRotation(10.46F, 19F, -1.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_axle_r_f2", CubeListBuilder.create().texOffs(0, 960).addBox(-0.53F, -0.38F, -0.38F, 1.06F, 0.76F, 0.76F), PartPose.offsetAndRotation(10.53F, 19F, -1.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_wheel_r_b1", CubeListBuilder.create().texOffs(0, 192).addBox(-0.21F, -1.7F, -1.7F, 0.42F, 3.4F, 3.4F), PartPose.offsetAndRotation(10.21F, 19F, 1.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_rim_r_b1", CubeListBuilder.create().texOffs(0, 128).addBox(-0.34F, -1.36F, -1.36F, 0.68F, 2.72F, 2.72F), PartPose.offsetAndRotation(10.34F, 19F, 1.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_hub_r_b1", CubeListBuilder.create().texOffs(0, 384).addBox(-0.46F, -1.18F, -1.18F, 0.92F, 2.36F, 2.36F), PartPose.offsetAndRotation(10.46F, 19F, 1.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_axle_r_b1", CubeListBuilder.create().texOffs(0, 960).addBox(-0.53F, -0.38F, -0.38F, 1.06F, 0.76F, 0.76F), PartPose.offsetAndRotation(10.53F, 19F, 1.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_wheel_r_b2", CubeListBuilder.create().texOffs(0, 192).addBox(-0.21F, -1.7F, -1.7F, 0.42F, 3.4F, 3.4F), PartPose.offsetAndRotation(10.21F, 19F, 5.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_rim_r_b2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.34F, -1.36F, -1.36F, 0.68F, 2.72F, 2.72F), PartPose.offsetAndRotation(10.34F, 19F, 5.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_hub_r_b2", CubeListBuilder.create().texOffs(0, 384).addBox(-0.46F, -1.18F, -1.18F, 0.92F, 2.36F, 2.36F), PartPose.offsetAndRotation(10.46F, 19F, 5.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("platform_leg_axle_r_b2", CubeListBuilder.create().texOffs(0, 960).addBox(-0.53F, -0.38F, -0.38F, 1.06F, 0.76F, 0.76F), PartPose.offsetAndRotation(10.53F, 19F, 5.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("chassis", CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, -3F, -9.3F, 17F, 6F, 18.6F), PartPose.offsetAndRotation(0F, 10.8F, 0.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("chassis_trim_front", CubeListBuilder.create().texOffs(0, 64).addBox(-8.65F, -0.55F, -0.15F, 17.3F, 1.1F, 0.3F), PartPose.offsetAndRotation(0F, 13.35F, -9F, 0F, 0F, 0F));
        root.addOrReplaceChild("chassis_trim_left", CubeListBuilder.create().texOffs(0, 64).addBox(-0.15F, -0.55F, -9.3F, 0.3F, 1.1F, 18.6F), PartPose.offsetAndRotation(-8.5F, 13.35F, 0.45F, 0F, 0F, 0F));
        root.addOrReplaceChild("chassis_trim_right", CubeListBuilder.create().texOffs(0, 64).addBox(-0.15F, -0.55F, -9.3F, 0.3F, 1.1F, 18.6F), PartPose.offsetAndRotation(8.5F, 13.35F, 0.45F, 0F, 0F, 0F));
        root.addOrReplaceChild("chassis_trim_back", CubeListBuilder.create().texOffs(0, 64).addBox(-8.65F, -0.55F, -0.15F, 17.3F, 1.1F, 0.3F), PartPose.offsetAndRotation(0F, 13.35F, 9.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("vent_l_0", CubeListBuilder.create().texOffs(0, 128).addBox(-0.1F, -0.31F, -3.6F, 0.2F, 0.62F, 7.2F), PartPose.offsetAndRotation(-8.56F, 11.49F, -0.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("vent_l_1", CubeListBuilder.create().texOffs(0, 128).addBox(-0.1F, -0.31F, -3.6F, 0.2F, 0.62F, 7.2F), PartPose.offsetAndRotation(-8.56F, 10.34F, -0.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("vent_l_2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.1F, -0.31F, -3.6F, 0.2F, 0.62F, 7.2F), PartPose.offsetAndRotation(-8.56F, 9.19F, -0.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("vent_r_0", CubeListBuilder.create().texOffs(0, 128).addBox(-0.1F, -0.31F, -3.6F, 0.2F, 0.62F, 7.2F), PartPose.offsetAndRotation(8.56F, 11.49F, -0.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("vent_r_1", CubeListBuilder.create().texOffs(0, 128).addBox(-0.1F, -0.31F, -3.6F, 0.2F, 0.62F, 7.2F), PartPose.offsetAndRotation(8.56F, 10.34F, -0.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("vent_r_2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.1F, -0.31F, -3.6F, 0.2F, 0.62F, 7.2F), PartPose.offsetAndRotation(8.56F, 9.19F, -0.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_weight", CubeListBuilder.create().texOffs(0, 64).addBox(-7.8F, -3.25F, -1.4F, 15.6F, 6.5F, 2.8F), PartPose.offsetAndRotation(0F, 9.95F, 10.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_weight_top", CubeListBuilder.create().texOffs(0, 0).addBox(-7.2F, -0.4F, -1.1F, 14.4F, 0.8F, 2.2F), PartPose.offsetAndRotation(0F, 6.3F, 10.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_bumper", CubeListBuilder.create().texOffs(0, 128).addBox(-8F, -0.95F, -0.375F, 16F, 1.9F, 0.75F), PartPose.offsetAndRotation(0F, 12.55F, 12.275F, 0F, 0F, 0F));
        root.addOrReplaceChild("tail_light_l", CubeListBuilder.create().texOffs(0, 576).addBox(-0.5F, -0.55F, -0.175F, 1F, 1.1F, 0.35F), PartPose.offsetAndRotation(-6.7F, 10.05F, 12.375F, 0F, 0F, 0F));
        root.addOrReplaceChild("tail_light_r", CubeListBuilder.create().texOffs(0, 576).addBox(-0.5F, -0.55F, -0.175F, 1F, 1.1F, 0.35F), PartPose.offsetAndRotation(6.7F, 10.05F, 12.375F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_hazard_l", CubeListBuilder.create().texOffs(0, 0).addBox(-0.85F, -0.9F, -0.11F, 1.7F, 1.8F, 0.22F), PartPose.offsetAndRotation(-3.35F, 9.5F, 12.31F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_hazard_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.85F, -0.9F, -0.11F, 1.7F, 1.8F, 0.22F), PartPose.offsetAndRotation(3.35F, 9.5F, 12.31F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -6.4F, -4.7F, 10F, 12.8F, 9.4F), PartPose.offsetAndRotation(-0.5F, 1.8F, -3.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_roof", CubeListBuilder.create().texOffs(0, 64).addBox(-5.8F, -0.7F, -5.4F, 11.6F, 1.4F, 10.8F), PartPose.offsetAndRotation(-0.5F, -5.3F, -3.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_roof_top", CubeListBuilder.create().texOffs(0, 0).addBox(-5.2F, -0.225F, -4.8F, 10.4F, 0.45F, 9.6F), PartPose.offsetAndRotation(-0.5F, -6.225F, -3.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_windshield", CubeListBuilder.create().texOffs(0, 448).addBox(-4.4F, -3.5F, -0.215F, 8.8F, 7F, 0.43F), PartPose.offsetAndRotation(-0.5F, -0.1F, -8.765F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_l", CubeListBuilder.create().texOffs(0, 256).addBox(-1.5F, -2.1F, -0.15F, 3F, 4.2F, 0.3F), PartPose.offsetAndRotation(-3.05F, -0.1F, -9.03F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_r", CubeListBuilder.create().texOffs(0, 256).addBox(-1.5F, -2.1F, -0.15F, 3F, 4.2F, 0.3F), PartPose.offsetAndRotation(2.05F, -0.1F, -9.03F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_l", CubeListBuilder.create().texOffs(0, 320).addBox(-0.57F, -1.35F, -0.14F, 1.14F, 2.7F, 0.28F), PartPose.offsetAndRotation(-3.05F, 0.1F, -9.16F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_r", CubeListBuilder.create().texOffs(0, 320).addBox(-0.57F, -1.35F, -0.14F, 1.14F, 2.7F, 0.28F), PartPose.offsetAndRotation(2.05F, 0.1F, -9.16F, 0F, 0F, 0F));
        root.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(0, 128).addBox(-1.85F, -0.39F, -0.275F, 3.7F, 0.78F, 0.55F), PartPose.offsetAndRotation(-3.05F, -2.95F, -9.08F, 0F, 0F, 0.3142F));
        root.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(0, 128).addBox(-1.85F, -0.39F, -0.275F, 3.7F, 0.78F, 0.55F), PartPose.offsetAndRotation(2.05F, -2.95F, -9.08F, 0F, 0F, -0.3142F));
        root.addOrReplaceChild("mouth_frame", CubeListBuilder.create().texOffs(0, 128).addBox(-4.05F, -1.85F, -0.275F, 8.1F, 3.7F, 0.55F), PartPose.offsetAndRotation(-0.5F, 5.5F, -8.725F, 0F, 0F, 0F));
        root.addOrReplaceChild("mouth_dark", CubeListBuilder.create().texOffs(0, 896).addBox(-3.62F, -1.45F, -0.23F, 7.24F, 2.9F, 0.46F), PartPose.offsetAndRotation(-0.5F, 5.5F, -8.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("mouth_throat", CubeListBuilder.create().texOffs(0, 512).addBox(-2.25F, -0.95F, -0.105F, 4.5F, 1.9F, 0.21F), PartPose.offsetAndRotation(-0.5F, 5.5F, -9.055F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_0_0", CubeListBuilder.create().texOffs(0, 768).addBox(-0.525F, -0.3885F, -0.16F, 1.05F, 0.777F, 0.32F), PartPose.offsetAndRotation(-3.15F, 4.6585F, -9.18F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_0_1", CubeListBuilder.create().texOffs(0, 768).addBox(-0.357F, -0.3145F, -0.14F, 0.714F, 0.629F, 0.28F), PartPose.offsetAndRotation(-3.15F, 5.3015F, -9.26F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_0_2", CubeListBuilder.create().texOffs(0, 768).addBox(-0.1785F, -0.222F, -0.11F, 0.357F, 0.444F, 0.22F), PartPose.offsetAndRotation(-3.15F, 5.778F, -9.33F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_1_0", CubeListBuilder.create().texOffs(0, 768).addBox(-0.525F, -0.3885F, -0.16F, 1.05F, 0.777F, 0.32F), PartPose.offsetAndRotation(-1.35F, 4.6585F, -9.18F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_1_1", CubeListBuilder.create().texOffs(0, 768).addBox(-0.357F, -0.3145F, -0.14F, 0.714F, 0.629F, 0.28F), PartPose.offsetAndRotation(-1.35F, 5.3015F, -9.26F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_1_2", CubeListBuilder.create().texOffs(0, 768).addBox(-0.1785F, -0.222F, -0.11F, 0.357F, 0.444F, 0.22F), PartPose.offsetAndRotation(-1.35F, 5.778F, -9.33F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_2_0", CubeListBuilder.create().texOffs(0, 768).addBox(-0.525F, -0.3885F, -0.16F, 1.05F, 0.777F, 0.32F), PartPose.offsetAndRotation(0.35F, 4.6585F, -9.18F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_2_1", CubeListBuilder.create().texOffs(0, 768).addBox(-0.357F, -0.3145F, -0.14F, 0.714F, 0.629F, 0.28F), PartPose.offsetAndRotation(0.35F, 5.3015F, -9.26F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_2_2", CubeListBuilder.create().texOffs(0, 768).addBox(-0.1785F, -0.222F, -0.11F, 0.357F, 0.444F, 0.22F), PartPose.offsetAndRotation(0.35F, 5.778F, -9.33F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_3_0", CubeListBuilder.create().texOffs(0, 768).addBox(-0.525F, -0.3885F, -0.16F, 1.05F, 0.777F, 0.32F), PartPose.offsetAndRotation(2.15F, 4.6585F, -9.18F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_3_1", CubeListBuilder.create().texOffs(0, 768).addBox(-0.357F, -0.3145F, -0.14F, 0.714F, 0.629F, 0.28F), PartPose.offsetAndRotation(2.15F, 5.3015F, -9.26F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_3_2", CubeListBuilder.create().texOffs(0, 768).addBox(-0.1785F, -0.222F, -0.11F, 0.357F, 0.444F, 0.22F), PartPose.offsetAndRotation(2.15F, 5.778F, -9.33F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_0_0", CubeListBuilder.create().texOffs(0, 768).addBox(-0.525F, -0.336F, -0.16F, 1.05F, 0.672F, 0.32F), PartPose.offsetAndRotation(-2.25F, 6.394F, -9.18F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_0_1", CubeListBuilder.create().texOffs(0, 768).addBox(-0.357F, -0.272F, -0.14F, 0.714F, 0.544F, 0.28F), PartPose.offsetAndRotation(-2.25F, 5.846F, -9.26F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_0_2", CubeListBuilder.create().texOffs(0, 768).addBox(-0.1785F, -0.192F, -0.11F, 0.357F, 0.384F, 0.22F), PartPose.offsetAndRotation(-2.25F, 5.442F, -9.33F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_1_0", CubeListBuilder.create().texOffs(0, 768).addBox(-0.525F, -0.336F, -0.16F, 1.05F, 0.672F, 0.32F), PartPose.offsetAndRotation(-0.5F, 6.394F, -9.18F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_1_1", CubeListBuilder.create().texOffs(0, 768).addBox(-0.357F, -0.272F, -0.14F, 0.714F, 0.544F, 0.28F), PartPose.offsetAndRotation(-0.5F, 5.846F, -9.26F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_1_2", CubeListBuilder.create().texOffs(0, 768).addBox(-0.1785F, -0.192F, -0.11F, 0.357F, 0.384F, 0.22F), PartPose.offsetAndRotation(-0.5F, 5.442F, -9.33F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_2_0", CubeListBuilder.create().texOffs(0, 768).addBox(-0.525F, -0.336F, -0.16F, 1.05F, 0.672F, 0.32F), PartPose.offsetAndRotation(1.25F, 6.394F, -9.18F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_2_1", CubeListBuilder.create().texOffs(0, 768).addBox(-0.357F, -0.272F, -0.14F, 0.714F, 0.544F, 0.28F), PartPose.offsetAndRotation(1.25F, 5.846F, -9.26F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_2_2", CubeListBuilder.create().texOffs(0, 768).addBox(-0.1785F, -0.192F, -0.11F, 0.357F, 0.384F, 0.22F), PartPose.offsetAndRotation(1.25F, 5.442F, -9.33F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_window_l", CubeListBuilder.create().texOffs(0, 448).addBox(-0.11F, -3.1F, -2.7F, 0.22F, 6.2F, 5.4F), PartPose.offsetAndRotation(-5.61F, 0.1F, -4.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_window_r", CubeListBuilder.create().texOffs(0, 448).addBox(-0.11F, -3.1F, -2.7F, 0.22F, 6.2F, 5.4F), PartPose.offsetAndRotation(4.61F, 0.1F, -4.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_window_l_bar", CubeListBuilder.create().texOffs(0, 64).addBox(-0.06F, -0.3F, -2.85F, 0.12F, 0.6F, 5.7F), PartPose.offsetAndRotation(-5.74F, 0F, -4.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_window_r_bar", CubeListBuilder.create().texOffs(0, 64).addBox(-0.06F, -0.3F, -2.85F, 0.12F, 0.6F, 5.7F), PartPose.offsetAndRotation(4.74F, 0F, -4.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_beacon_base", CubeListBuilder.create().texOffs(0, 128).addBox(-0.7F, -0.325F, -0.7F, 1.4F, 0.65F, 1.4F), PartPose.offsetAndRotation(-4.2F, -6.325F, -6.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_beacon", CubeListBuilder.create().texOffs(0, 576).addBox(-0.5F, -0.45F, -0.5F, 1F, 0.9F, 1F), PartPose.offsetAndRotation(-4.2F, -7.1F, -6.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("exhaust", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -0.775F, -0.6F, 1.2F, 1.55F, 1.2F), PartPose.offsetAndRotation(-4.2F, -6.575F, 0.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("exhaust_collar", CubeListBuilder.create().texOffs(0, 960).addBox(-0.8F, -0.35F, -0.8F, 1.6F, 0.7F, 1.6F), PartPose.offsetAndRotation(-4.2F, -7.1F, 0.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("exhaust_cap", CubeListBuilder.create().texOffs(0, 384).addBox(-0.85F, -0.3F, -0.85F, 1.7F, 0.6F, 1.7F), PartPose.offsetAndRotation(-4.2F, -7.65F, 0.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("arm_mount", CubeListBuilder.create().texOffs(0, 64).addBox(-2.65F, -3.15F, -2.7F, 5.3F, 6.3F, 5.4F), PartPose.offsetAndRotation(7.35F, 5.65F, -6.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("arm_mount_plate", CubeListBuilder.create().texOffs(0, 128).addBox(-2.6F, -1.95F, -2.875F, 5.2F, 3.9F, 5.75F), PartPose.offsetAndRotation(7.55F, 5.05F, -6.675F, 0F, 0F, 0F));
        root.addOrReplaceChild("arm_boom_main", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -15F, -1.85F, 4F, 15F, 3.7F), PartPose.offsetAndRotation(6.8F, 5.5F, -6.5F, 0.6109F, 0F, 0F));
        root.addOrReplaceChild("arm_boom_pin", CubeListBuilder.create().texOffs(0, 128).addBox(-2.45F, -2F, -2.25F, 4.9F, 3.2F, 4.5F), PartPose.offsetAndRotation(6.8F, 5.5F, -6.5F, 0.6109F, 0F, 0F));
        root.addOrReplaceChild("arm_boom_hazard", CubeListBuilder.create().texOffs(0, 64).addBox(-2.05F, -12.1F, -1.9F, 4.1F, 1.3F, 3.8F), PartPose.offsetAndRotation(6.8F, 5.5F, -6.5F, 0.6109F, 0F, 0F));
        root.addOrReplaceChild("arm_boom_stickcyl_barrel", CubeListBuilder.create().texOffs(0, 128).addBox(-0.68F, -7.4F, 1.9F, 1.36F, 6.6F, 1.35F), PartPose.offsetAndRotation(6.8F, 5.5F, -6.5F, 0.6109F, 0F, 0F));
        root.addOrReplaceChild("arm_boom_stickcyl_rod", CubeListBuilder.create().texOffs(0, 832).addBox(-0.36F, -14.6F, 2.35F, 0.72F, 7.8F, 0.55F), PartPose.offsetAndRotation(6.8F, 5.5F, -6.5F, 0.6109F, 0F, 0F));
        root.addOrReplaceChild("arm_boom_lug_l", CubeListBuilder.create().texOffs(0, 128).addBox(-2.79F, -9.68F, -0.85F, 0.88F, 1.33F, 1.7F), PartPose.offsetAndRotation(6.8F, 5.5F, -6.5F, 0.6109F, 0F, 0F));
        root.addOrReplaceChild("arm_boom_lug_r", CubeListBuilder.create().texOffs(0, 128).addBox(1.91F, -9.68F, -0.85F, 0.88F, 1.33F, 1.7F), PartPose.offsetAndRotation(6.8F, 5.5F, -6.5F, 0.6109F, 0F, 0F));
        root.addOrReplaceChild("arm_boomcyl_l_base", CubeListBuilder.create().texOffs(0, 64).addBox(-0.78F, -0.9F, -0.9F, 1.56F, 1.7F, 1.8F), PartPose.offsetAndRotation(4.45F, 7.2F, -8.9F, 0.2955F, 0F, 0F));
        root.addOrReplaceChild("arm_boomcyl_l_barrel", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -5.25F, -0.7F, 1.2F, 5.45F, 1.4F), PartPose.offsetAndRotation(4.45F, 7.2F, -8.9F, 0.2955F, 0F, 0F));
        root.addOrReplaceChild("arm_boomcyl_l_rod", CubeListBuilder.create().texOffs(0, 832).addBox(-0.33F, -9.85F, -0.42F, 0.66F, 5.1F, 0.84F), PartPose.offsetAndRotation(4.45F, 7.2F, -8.9F, 0.2955F, 0F, 0F));
        root.addOrReplaceChild("arm_boomcyl_l_pin", CubeListBuilder.create().texOffs(0, 128).addBox(-0.5F, -9.95F, -0.58F, 1F, 0.8F, 1.16F), PartPose.offsetAndRotation(4.45F, 7.2F, -8.9F, 0.2955F, 0F, 0F));
        root.addOrReplaceChild("arm_boomcyl_r_base", CubeListBuilder.create().texOffs(0, 64).addBox(-0.78F, -0.9F, -0.9F, 1.56F, 1.7F, 1.8F), PartPose.offsetAndRotation(9.15F, 7.2F, -8.9F, 0.2955F, 0F, 0F));
        root.addOrReplaceChild("arm_boomcyl_r_barrel", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -5.25F, -0.7F, 1.2F, 5.45F, 1.4F), PartPose.offsetAndRotation(9.15F, 7.2F, -8.9F, 0.2955F, 0F, 0F));
        root.addOrReplaceChild("arm_boomcyl_r_rod", CubeListBuilder.create().texOffs(0, 832).addBox(-0.33F, -9.85F, -0.42F, 0.66F, 5.1F, 0.84F), PartPose.offsetAndRotation(9.15F, 7.2F, -8.9F, 0.2955F, 0F, 0F));
        root.addOrReplaceChild("arm_boomcyl_r_pin", CubeListBuilder.create().texOffs(0, 128).addBox(-0.5F, -9.95F, -0.58F, 1F, 0.8F, 1.16F), PartPose.offsetAndRotation(9.15F, 7.2F, -8.9F, 0.2955F, 0F, 0F));
        root.addOrReplaceChild("arm_stick_main", CubeListBuilder.create().texOffs(0, 0).addBox(-1.25F, 0F, -1.25F, 2.5F, 10.9F, 2.5F), PartPose.offsetAndRotation(6.8F, -6.7873F, -15.1037F, -0.3054F, 0F, 0F));
        root.addOrReplaceChild("arm_stick_joint", CubeListBuilder.create().texOffs(0, 128).addBox(-1.65F, -1.35F, -1.75F, 3.3F, 2.45F, 3.5F), PartPose.offsetAndRotation(6.8F, -6.7873F, -15.1037F, -0.3054F, 0F, 0F));
        root.addOrReplaceChild("arm_stick_stickcyl_lug", CubeListBuilder.create().texOffs(0, 128).addBox(-1.05F, -1.35F, 0.95F, 2.1F, 2.2F, 2.05F), PartPose.offsetAndRotation(6.8F, -6.7873F, -15.1037F, -0.3054F, 0F, 0F));
        root.addOrReplaceChild("arm_stick_bucketcyl_barrel", CubeListBuilder.create().texOffs(0, 128).addBox(-0.65F, 0.4F, 1.25F, 1.3F, 6.6F, 1.2F), PartPose.offsetAndRotation(6.8F, -6.7873F, -15.1037F, -0.3054F, 0F, 0F));
        root.addOrReplaceChild("arm_stick_bucketcyl_rod", CubeListBuilder.create().texOffs(0, 832).addBox(-0.35F, 6.4F, 1.55F, 0.7F, 5.8F, 0.6F), PartPose.offsetAndRotation(6.8F, -6.7873F, -15.1037F, -0.3054F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_back", CubeListBuilder.create().texOffs(0, 192).addBox(-4.3F, -1.25F, -1.25F, 8.6F, 6.55F, 1.4F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_joint", CubeListBuilder.create().texOffs(0, 128).addBox(-2.1F, -1.35F, -1.4F, 4.2F, 2.85F, 2.15F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_floor", CubeListBuilder.create().texOffs(0, 192).addBox(-4.3F, 4.2F, 0F, 8.6F, 1.4F, 4.75F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_side_l", CubeListBuilder.create().texOffs(0, 192).addBox(-4.3F, -0.9F, -0.15F, 1.05F, 5.3F, 5.15F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_side_r", CubeListBuilder.create().texOffs(0, 192).addBox(3.25F, -0.9F, -0.15F, 1.05F, 5.3F, 5.15F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_rail_l", CubeListBuilder.create().texOffs(0, 128).addBox(-4.35F, -1.3F, -0.2F, 1.15F, 0.45F, 5.25F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_rail_r", CubeListBuilder.create().texOffs(0, 128).addBox(3.2F, -1.3F, -0.2F, 1.15F, 0.45F, 5.25F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_edge", CubeListBuilder.create().texOffs(0, 128).addBox(-4.3F, 4.4F, 4.35F, 8.6F, 1.45F, 1.2F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_link_l", CubeListBuilder.create().texOffs(0, 128).addBox(-2.65F, -2.05F, 0.25F, 0.93F, 1.1F, 2.35F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_link_r", CubeListBuilder.create().texOffs(0, 128).addBox(1.72F, -2.05F, 0.25F, 0.93F, 1.1F, 2.35F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_link_pin", CubeListBuilder.create().texOffs(0, 384).addBox(-2.8F, -1.75F, 2.2F, 5.6F, 0.5F, 0.45F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_0_a", CubeListBuilder.create().texOffs(0, 192).addBox(-3.86F, 4.35F, 5.15F, 1.32F, 1.25F, 1.2F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_0_b", CubeListBuilder.create().texOffs(0, 192).addBox(-3.54F, 4.5F, 6.05F, 0.68F, 0.95F, 1.35F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_1_a", CubeListBuilder.create().texOffs(0, 192).addBox(-2.26F, 4.35F, 5.15F, 1.32F, 1.25F, 1.2F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_1_b", CubeListBuilder.create().texOffs(0, 192).addBox(-1.94F, 4.5F, 6.05F, 0.68F, 0.95F, 1.35F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_2_a", CubeListBuilder.create().texOffs(0, 192).addBox(-0.66F, 4.35F, 5.15F, 1.32F, 1.25F, 1.2F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_2_b", CubeListBuilder.create().texOffs(0, 192).addBox(-0.34F, 4.5F, 6.05F, 0.68F, 0.95F, 1.35F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_3_a", CubeListBuilder.create().texOffs(0, 192).addBox(0.94F, 4.35F, 5.15F, 1.32F, 1.25F, 1.2F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_3_b", CubeListBuilder.create().texOffs(0, 192).addBox(1.26F, 4.5F, 6.05F, 0.68F, 0.95F, 1.35F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_4_a", CubeListBuilder.create().texOffs(0, 192).addBox(2.54F, 4.35F, 5.15F, 1.32F, 1.25F, 1.2F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_tooth_4_b", CubeListBuilder.create().texOffs(0, 192).addBox(2.86F, 4.5F, 6.05F, 0.68F, 0.95F, 1.35F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_dirt_a", CubeListBuilder.create().texOffs(0, 704).addBox(-3F, 1.9F, -0.1F, 5.9F, 2.25F, 4F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_dirt_b", CubeListBuilder.create().texOffs(0, 704).addBox(-2.3F, 0.5F, 0.3F, 4.5F, 1.4F, 2.8F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        root.addOrReplaceChild("arm_bucket_dirt_c", CubeListBuilder.create().texOffs(0, 704).addBox(-2.9F, 2F, 2.2F, 1.4F, 1.7F, 1.95F), PartPose.offsetAndRotation(6.8F, 3.7036F, -18.4114F, -0.3142F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
