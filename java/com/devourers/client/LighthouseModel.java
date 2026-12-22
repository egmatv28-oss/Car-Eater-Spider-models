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

public class LighthouseModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    private final ModelPart[] topParts;
    private final ModelPart[] glowParts;
    private final ModelPart[] tentacleRoots;
    private final ModelPart[] tentacleTips;
    private final ModelPart lampCenter;
    private final Quaternionf yawQ = new Quaternionf();
    private final Quaternionf partQ = new Quaternionf();
    private final Quaternionf composedQ = new Quaternionf();
    private final Matrix3f rotationMatrix = new Matrix3f();
    private final Vector3f scratch = new Vector3f();

    public LighthouseModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_f1_upper"), root.getChild("leg_r_f1_upper").getChild("leg_r_f1_lower"), true, 0, 8F, 16.5F, 4.8F, 12F, -4.4F, 14.5F, 23.5049F, -10.5F);
        addLeg(root.getChild("leg_l_f1_upper"), root.getChild("leg_l_f1_upper").getChild("leg_l_f1_lower"), false, 1, 8F, 16.5F, -4.8F, 12F, -4.4F, -14.5F, 23.5049F, -10.5F);
        addLeg(root.getChild("leg_r_f2_upper"), root.getChild("leg_r_f2_upper").getChild("leg_r_f2_lower"), true, 2, 8F, 16.5F, 4.8F, 12F, -1.5F, 17.3715F, 23.5049F, -4.2F);
        addLeg(root.getChild("leg_l_f2_upper"), root.getChild("leg_l_f2_upper").getChild("leg_l_f2_lower"), false, 3, 8F, 16.5F, -4.8F, 12F, -1.5F, -17.3715F, 23.5049F, -4.2F);
        addLeg(root.getChild("leg_r_b1_upper"), root.getChild("leg_r_b1_upper").getChild("leg_r_b1_lower"), true, 4, 8F, 16.5F, 4.8F, 12F, 1.5F, 17.3715F, 23.5049F, 4.2F);
        addLeg(root.getChild("leg_l_b1_upper"), root.getChild("leg_l_b1_upper").getChild("leg_l_b1_lower"), false, 5, 8F, 16.5F, -4.8F, 12F, 1.5F, -17.3715F, 23.5049F, 4.2F);
        addLeg(root.getChild("leg_r_b2_upper"), root.getChild("leg_r_b2_upper").getChild("leg_r_b2_lower"), true, 6, 8F, 16.5F, 4.8F, 12F, 4.4F, 14.5F, 23.5049F, 10.5F);
        addLeg(root.getChild("leg_l_b2_upper"), root.getChild("leg_l_b2_upper").getChild("leg_l_b2_lower"), false, 7, 8F, 16.5F, -4.8F, 12F, 4.4F, -14.5F, 23.5049F, 10.5F);
        this.topParts = new ModelPart[] {
                root.getChild("lamp_lower_front"), root.getChild("lamp_lower_back"), root.getChild("lamp_lower_right"), root.getChild("lamp_lower_left"), root.getChild("lamp_lower_bevel_fr"),
                root.getChild("lamp_lower_bevel_br"), root.getChild("lamp_lower_bevel_bl"), root.getChild("lamp_lower_bevel_fl"), root.getChild("lamp_mid_front"), root.getChild("lamp_mid_back"),
                root.getChild("lamp_mid_right"), root.getChild("lamp_mid_left"), root.getChild("lamp_mid_bevel_fr"), root.getChild("lamp_mid_bevel_br"), root.getChild("lamp_mid_bevel_bl"),
                root.getChild("lamp_mid_bevel_fl"), root.getChild("lamp_upper_front"), root.getChild("lamp_upper_back"), root.getChild("lamp_upper_right"), root.getChild("lamp_upper_left"),
                root.getChild("lamp_upper_bevel_fr"), root.getChild("lamp_upper_bevel_br"), root.getChild("lamp_upper_bevel_bl"), root.getChild("lamp_upper_bevel_fl"), root.getChild("lamp_core"),
                root.getChild("beacon_outline_top"), root.getChild("beacon_outline_bottom"), root.getChild("beacon_outline_left"), root.getChild("beacon_outline_right"), root.getChild("beacon_frame_top"),
                root.getChild("beacon_frame_bottom"), root.getChild("beacon_frame_left"), root.getChild("beacon_frame_right"), root.getChild("beacon_bezel_top"), root.getChild("beacon_bezel_bottom"),
                root.getChild("beacon_bezel_left"), root.getChild("beacon_bezel_right"), root.getChild("beacon_backdrop"), root.getChild("beacon_ray_up"), root.getChild("beacon_ray_down"),
                root.getChild("beacon_ray_left"), root.getChild("beacon_ray_right"), root.getChild("beacon_ray_diag_tr"), root.getChild("beacon_ray_diag_br"), root.getChild("beacon_ray_diag_bl"),
                root.getChild("beacon_ray_diag_tl"), root.getChild("beacon_halo_a"), root.getChild("beacon_halo_b"), root.getChild("beacon_halo_c"), root.getChild("beacon_core_a"),
                root.getChild("beacon_core_b"), root.getChild("beacon_core_c"), root.getChild("beacon_sparkle"), root.getChild("roof_brim_front"), root.getChild("roof_brim_back"),
                root.getChild("roof_brim_right"), root.getChild("roof_brim_left"), root.getChild("roof_brim_bevel_fr"), root.getChild("roof_brim_bevel_br"), root.getChild("roof_brim_bevel_bl"),
                root.getChild("roof_brim_bevel_fl"), root.getChild("roof_brim_core"), root.getChild("roof_tier1_front"), root.getChild("roof_tier1_back"), root.getChild("roof_tier1_right"),
                root.getChild("roof_tier1_left"), root.getChild("roof_tier1_bevel_fr"), root.getChild("roof_tier1_bevel_br"), root.getChild("roof_tier1_bevel_bl"), root.getChild("roof_tier1_bevel_fl"),
                root.getChild("roof_tier1_core"), root.getChild("roof_tier2_front"), root.getChild("roof_tier2_back"), root.getChild("roof_tier2_right"), root.getChild("roof_tier2_left"),
                root.getChild("roof_tier2_bevel_fr"), root.getChild("roof_tier2_bevel_br"), root.getChild("roof_tier2_bevel_bl"), root.getChild("roof_tier2_bevel_fl"), root.getChild("roof_tier2_core"),
                root.getChild("roof_tier3_front"), root.getChild("roof_tier3_back"), root.getChild("roof_tier3_right"), root.getChild("roof_tier3_left"), root.getChild("roof_tier3_bevel_fr"),
                root.getChild("roof_tier3_bevel_br"), root.getChild("roof_tier3_bevel_bl"), root.getChild("roof_tier3_bevel_fl"), root.getChild("roof_tier3_core"), root.getChild("roof_cap_front"),
                root.getChild("roof_cap_back"), root.getChild("roof_cap_right"), root.getChild("roof_cap_left"), root.getChild("roof_cap_bevel_fr"), root.getChild("roof_cap_bevel_br"),
                root.getChild("roof_cap_bevel_bl"), root.getChild("roof_cap_bevel_fl"), root.getChild("roof_cap_core"), root.getChild("spire_collar"), root.getChild("spire_rod"),
                root.getChild("spire_tip"), root.getChild("spire_tip_point"), root.getChild("tent_front_r_0"), root.getChild("tent_front_r_1"), root.getChild("tent_front_l_0"),
                root.getChild("tent_front_l_1"), root.getChild("tent_front_low_r_0"), root.getChild("tent_front_low_r_1"), root.getChild("tent_front_low_l_0"), root.getChild("tent_front_low_l_1"),
                root.getChild("tent_lower_r_0"), root.getChild("tent_lower_r_1"), root.getChild("tent_lower_l_0"), root.getChild("tent_lower_l_1"), root.getChild("tent_upper_r_0"),
                root.getChild("tent_upper_r_1"), root.getChild("tent_upper_l_0"), root.getChild("tent_upper_l_1"), root.getChild("tent_upper_mid_r_0"), root.getChild("tent_upper_mid_r_1"),
                root.getChild("tent_upper_mid_l_0"), root.getChild("tent_upper_mid_l_1"), root.getChild("tent_back_low_r_0"), root.getChild("tent_back_low_r_1"), root.getChild("tent_back_low_l_0"),
                root.getChild("tent_back_low_l_1"), root.getChild("tent_upper_back_r_0"), root.getChild("tent_upper_back_r_1"), root.getChild("tent_upper_back_l_0"), root.getChild("tent_upper_back_l_1"),
                root.getChild("tent_back_crown_r_0"), root.getChild("tent_back_crown_r_1"), root.getChild("tent_back_crown_l_0"), root.getChild("tent_back_crown_l_1")
        };
        this.glowParts = new ModelPart[] {
                root.getChild("beacon_backdrop"), root.getChild("beacon_ray_up"), root.getChild("beacon_ray_down"), root.getChild("beacon_ray_left"), root.getChild("beacon_ray_right"),
                root.getChild("beacon_ray_diag_tr"), root.getChild("beacon_ray_diag_br"), root.getChild("beacon_ray_diag_bl"), root.getChild("beacon_ray_diag_tl"), root.getChild("beacon_halo_a"),
                root.getChild("beacon_halo_b"), root.getChild("beacon_halo_c"), root.getChild("beacon_core_a"), root.getChild("beacon_core_b"), root.getChild("beacon_core_c"),
                root.getChild("beacon_sparkle")
        };
        this.tentacleRoots = new ModelPart[] {
                root.getChild("tent_back_crown_l_0"), root.getChild("tent_back_crown_r_0"), root.getChild("tent_back_low_l_0"), root.getChild("tent_back_low_r_0"), root.getChild("tent_front_l_0"),
                root.getChild("tent_front_low_l_0"), root.getChild("tent_front_low_r_0"), root.getChild("tent_front_r_0"), root.getChild("tent_lower_l_0"), root.getChild("tent_lower_r_0"),
                root.getChild("tent_upper_back_l_0"), root.getChild("tent_upper_back_r_0"), root.getChild("tent_upper_l_0"), root.getChild("tent_upper_mid_l_0"), root.getChild("tent_upper_mid_r_0"),
                root.getChild("tent_upper_r_0")
        };
        this.tentacleTips = new ModelPart[] {
                root.getChild("tent_back_crown_l_1"), root.getChild("tent_back_crown_r_1"), root.getChild("tent_back_low_l_1"), root.getChild("tent_back_low_r_1"), root.getChild("tent_front_l_1"),
                root.getChild("tent_front_low_l_1"), root.getChild("tent_front_low_r_1"), root.getChild("tent_front_r_1"), root.getChild("tent_lower_l_1"), root.getChild("tent_lower_r_1"),
                root.getChild("tent_upper_back_l_1"), root.getChild("tent_upper_back_r_1"), root.getChild("tent_upper_l_1"), root.getChild("tent_upper_mid_l_1"), root.getChild("tent_upper_mid_r_1"),
                root.getChild("tent_upper_r_1")
        };
        this.lampCenter = root.getChild("lamp_core");
        finishSetup();
    }


    @Override
    public void setupAnim(DevourerRenderState state) {
        // A lighthouse tower stays upright: ignore walker roll/pitch so the lantern
        // room and roof never lean while the body turns or its legs step.
        state.bodyRoll = 0.0F;
        state.bodyPitch = 0.0F;
        super.setupAnim(state);
        float age = state.ageInTicks;
        float charge = Math.clamp(state.lighthouseCharge, 0.0F, 1.0F);

        // Writhing upper tentacles: each pair is a two-segment chain.
        for (int i = 0; i < this.tentacleRoots.length; i++) {
            ModelPart tentacleRoot = this.tentacleRoots[i];
            ModelPart tentacleTip = this.tentacleTips[i];
            // Keep the phase tied to a constant per-tentacle frequency: scaling
            // phase by a changing charge makes it jump every tick while charging.
            float speed = 0.18F + 0.024F * (i % 3);
            float phase = age * speed * (1.0F + 0.10F * (i % 2)) + i * 1.37F;
            float rootSwing = (0.20F + 0.035F * (i % 3)) * (float) Math.sin(phase);
            float tipSwing = (0.34F + 0.07F * (i % 2)) * (float) Math.sin(phase + 0.9F);
            tentacleRoot.zRot += rootSwing;
            float dx = tentacleTip.x - tentacleRoot.x;
            float dy = tentacleTip.y - tentacleRoot.y;
            float c = (float) Math.cos(rootSwing);
            float s = (float) Math.sin(rootSwing);
            tentacleTip.x = tentacleRoot.x + dx * c - dy * s;
            tentacleTip.y = tentacleRoot.y + dx * s + dy * c;
            tentacleTip.zRot += rootSwing + tipSwing;
        }

        // Charging the lamp: the glowing beacon glass pulses and swells.
        float beamBoost = state.lighthouseBeamActive ? 0.20F : 0.0F;
        float pulse = charge * (0.62F + 0.38F * (float) Math.sin(age * 1.25F));
        float glowScale = 1.0F + 0.30F * pulse + beamBoost;
        for (ModelPart part : this.glowParts) {
            part.xScale = glowScale;
            part.yScale = glowScale;
            part.zScale = glowScale;
        }

        // Rotate the whole lantern room, glowing lamp, roof, spire and upper
        // tentacles around the vertical lighthouse axis by the synced top yaw.
        float pivotX = this.lampCenter.x;
        float pivotZ = this.lampCenter.z;
        float spin = state.lighthouseTopYaw * 0.017453292F;
        this.yawQ.rotationY(spin);
        for (ModelPart part : this.topParts) {
            float dx = part.x - pivotX;
            float dz = part.z - pivotZ;
            this.scratch.set(dx, 0.0F, dz).rotate(this.yawQ);
            part.x = pivotX + this.scratch.x;
            part.z = pivotZ + this.scratch.z;

            this.partQ.rotationZYX(part.zRot, part.yRot, part.xRot);
            this.composedQ.set(this.yawQ).mul(this.partQ);
            this.rotationMatrix.rotation(this.composedQ).getEulerAnglesZYX(this.scratch);
            part.setRotation(this.scratch.x, this.scratch.y, this.scratch.z);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("leg_r_f1_upper", CubeListBuilder.create().texOffs(0, 576).addBox(0F, -1F, -1F, 8F, 2F, 2F), PartPose.offsetAndRotation(4.8F, 12F, -4.4F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_f1_lower", CubeListBuilder.create().texOffs(0, 512).addBox(0F, -0.775F, -0.775F, 16.5F, 1.55F, 1.55F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_f1_upper", CubeListBuilder.create().texOffs(0, 576).addBox(-8F, -1F, -1F, 8F, 2F, 2F), PartPose.offsetAndRotation(-4.8F, 12F, -4.4F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_f1_lower", CubeListBuilder.create().texOffs(0, 512).addBox(-16.5F, -0.775F, -0.775F, 16.5F, 1.55F, 1.55F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_f2_upper", CubeListBuilder.create().texOffs(0, 576).addBox(0F, -1F, -1F, 8F, 2F, 2F), PartPose.offsetAndRotation(4.8F, 12F, -1.5F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_f2_lower", CubeListBuilder.create().texOffs(0, 512).addBox(0F, -0.775F, -0.775F, 16.5F, 1.55F, 1.55F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_f2_upper", CubeListBuilder.create().texOffs(0, 576).addBox(-8F, -1F, -1F, 8F, 2F, 2F), PartPose.offsetAndRotation(-4.8F, 12F, -1.5F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_f2_lower", CubeListBuilder.create().texOffs(0, 512).addBox(-16.5F, -0.775F, -0.775F, 16.5F, 1.55F, 1.55F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_b1_upper", CubeListBuilder.create().texOffs(0, 576).addBox(0F, -1F, -1F, 8F, 2F, 2F), PartPose.offsetAndRotation(4.8F, 12F, 1.5F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_b1_lower", CubeListBuilder.create().texOffs(0, 512).addBox(0F, -0.775F, -0.775F, 16.5F, 1.55F, 1.55F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_b1_upper", CubeListBuilder.create().texOffs(0, 576).addBox(-8F, -1F, -1F, 8F, 2F, 2F), PartPose.offsetAndRotation(-4.8F, 12F, 1.5F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_b1_lower", CubeListBuilder.create().texOffs(0, 512).addBox(-16.5F, -0.775F, -0.775F, 16.5F, 1.55F, 1.55F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_b2_upper", CubeListBuilder.create().texOffs(0, 576).addBox(0F, -1F, -1F, 8F, 2F, 2F), PartPose.offsetAndRotation(4.8F, 12F, 4.4F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_b2_lower", CubeListBuilder.create().texOffs(0, 512).addBox(0F, -0.775F, -0.775F, 16.5F, 1.55F, 1.55F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_b2_upper", CubeListBuilder.create().texOffs(0, 576).addBox(-8F, -1F, -1F, 8F, 2F, 2F), PartPose.offsetAndRotation(-4.8F, 12F, 4.4F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_b2_lower", CubeListBuilder.create().texOffs(0, 512).addBox(-16.5F, -0.775F, -0.775F, 16.5F, 1.55F, 1.55F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("stripe_00_front", CubeListBuilder.create().texOffs(0, 0).addBox(-4.8479F, -1.5F, -0.5F, 9.6959F, 3F, 1F), PartPose.offsetAndRotation(0F, 12.5F, -5.4363F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_00_back", CubeListBuilder.create().texOffs(0, 0).addBox(-4.8479F, -1.5F, -0.5F, 9.6959F, 3F, 1F), PartPose.offsetAndRotation(0F, 12.5F, 5.4363F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_00_right", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.5F, -4.1554F, 1F, 3F, 8.3108F), PartPose.offsetAndRotation(5.4363F, 12.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_00_left", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.5F, -4.1554F, 1F, 3F, 8.3108F), PartPose.offsetAndRotation(-5.4363F, 12.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_00_bevel_fr", CubeListBuilder.create().texOffs(0, 0).addBox(-1.1235F, -1.5F, -0.5F, 2.2471F, 3F, 1F), PartPose.offsetAndRotation(4.9654F, 12.5F, -4.7851F, 0F, -1.0222F, 0F));
        root.addOrReplaceChild("stripe_00_bevel_br", CubeListBuilder.create().texOffs(0, 0).addBox(-1.1235F, -1.5F, -0.5F, 2.2471F, 3F, 1F), PartPose.offsetAndRotation(4.9654F, 12.5F, 4.7851F, 0F, -2.1193F, 0F));
        root.addOrReplaceChild("stripe_00_bevel_bl", CubeListBuilder.create().texOffs(0, 0).addBox(-1.1236F, -1.5F, -0.5F, 2.2471F, 3F, 1F), PartPose.offsetAndRotation(-4.9654F, 12.5F, 4.7851F, 0F, 2.1193F, 0F));
        root.addOrReplaceChild("stripe_00_bevel_fl", CubeListBuilder.create().texOffs(0, 0).addBox(-1.1236F, -1.5F, -0.5F, 2.2471F, 3F, 1F), PartPose.offsetAndRotation(-4.9654F, 12.5F, -4.7851F, 0F, 1.0222F, 0F));
        root.addOrReplaceChild("stripe_00_core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.8963F, -1.5F, -4.8963F, 9.7925F, 3F, 9.7925F), PartPose.offsetAndRotation(0F, 12.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_01_front", CubeListBuilder.create().texOffs(0, 64).addBox(-4.7438F, -1.5F, -0.5F, 9.4876F, 3F, 1F), PartPose.offsetAndRotation(0F, 9.5F, -5.3087F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_01_back", CubeListBuilder.create().texOffs(0, 64).addBox(-4.7438F, -1.5F, -0.5F, 9.4876F, 3F, 1F), PartPose.offsetAndRotation(0F, 9.5F, 5.3087F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_01_right", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -1.5F, -4.0661F, 1F, 3F, 8.1323F), PartPose.offsetAndRotation(5.3087F, 9.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_01_left", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -1.5F, -4.0661F, 1F, 3F, 8.1323F), PartPose.offsetAndRotation(-5.3087F, 9.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_01_bevel_fr", CubeListBuilder.create().texOffs(0, 64).addBox(-1.1011F, -1.5F, -0.5F, 2.2023F, 3F, 1F), PartPose.offsetAndRotation(4.8496F, 9.5F, -4.6767F, 0F, -1.0222F, 0F));
        root.addOrReplaceChild("stripe_01_bevel_br", CubeListBuilder.create().texOffs(0, 64).addBox(-1.1011F, -1.5F, -0.5F, 2.2023F, 3F, 1F), PartPose.offsetAndRotation(4.8496F, 9.5F, 4.6767F, 0F, -2.1193F, 0F));
        root.addOrReplaceChild("stripe_01_bevel_bl", CubeListBuilder.create().texOffs(0, 64).addBox(-1.1011F, -1.5F, -0.5F, 2.2023F, 3F, 1F), PartPose.offsetAndRotation(-4.8496F, 9.5F, 4.6767F, 0F, 2.1193F, 0F));
        root.addOrReplaceChild("stripe_01_bevel_fl", CubeListBuilder.create().texOffs(0, 64).addBox(-1.1011F, -1.5F, -0.5F, 2.2023F, 3F, 1F), PartPose.offsetAndRotation(-4.8496F, 9.5F, -4.6767F, 0F, 1.0222F, 0F));
        root.addOrReplaceChild("stripe_01_core", CubeListBuilder.create().texOffs(0, 64).addBox(-4.7687F, -1.5F, -4.7687F, 9.5375F, 3F, 9.5375F), PartPose.offsetAndRotation(0F, 9.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_02_front", CubeListBuilder.create().texOffs(0, 0).addBox(-4.6397F, -1.5F, -0.5F, 9.2794F, 3F, 1F), PartPose.offsetAndRotation(0F, 6.5F, -5.1813F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_02_back", CubeListBuilder.create().texOffs(0, 0).addBox(-4.6397F, -1.5F, -0.5F, 9.2794F, 3F, 1F), PartPose.offsetAndRotation(0F, 6.5F, 5.1813F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_02_right", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.5F, -3.9769F, 1F, 3F, 7.9538F), PartPose.offsetAndRotation(5.1813F, 6.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_02_left", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.5F, -3.9769F, 1F, 3F, 7.9538F), PartPose.offsetAndRotation(-5.1813F, 6.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_02_bevel_fr", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0787F, -1.5F, -0.5F, 2.1574F, 3F, 1F), PartPose.offsetAndRotation(4.7338F, 6.5F, -4.5683F, 0F, -1.0222F, 0F));
        root.addOrReplaceChild("stripe_02_bevel_br", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0787F, -1.5F, -0.5F, 2.1574F, 3F, 1F), PartPose.offsetAndRotation(4.7338F, 6.5F, 4.5683F, 0F, -2.1193F, 0F));
        root.addOrReplaceChild("stripe_02_bevel_bl", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0787F, -1.5F, -0.5F, 2.1574F, 3F, 1F), PartPose.offsetAndRotation(-4.7338F, 6.5F, 4.5683F, 0F, 2.1193F, 0F));
        root.addOrReplaceChild("stripe_02_bevel_fl", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0787F, -1.5F, -0.5F, 2.1574F, 3F, 1F), PartPose.offsetAndRotation(-4.7338F, 6.5F, -4.5683F, 0F, 1.0222F, 0F));
        root.addOrReplaceChild("stripe_02_core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.6413F, -1.5F, -4.6413F, 9.2825F, 3F, 9.2825F), PartPose.offsetAndRotation(0F, 6.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_03_front", CubeListBuilder.create().texOffs(0, 64).addBox(-4.5356F, -1.5F, -0.5F, 9.0711F, 3F, 1F), PartPose.offsetAndRotation(0F, 3.5F, -5.0537F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_03_back", CubeListBuilder.create().texOffs(0, 64).addBox(-4.5356F, -1.5F, -0.5F, 9.0711F, 3F, 1F), PartPose.offsetAndRotation(0F, 3.5F, 5.0537F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_03_right", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -1.5F, -3.8876F, 1F, 3F, 7.7753F), PartPose.offsetAndRotation(5.0537F, 3.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_03_left", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -1.5F, -3.8876F, 1F, 3F, 7.7753F), PartPose.offsetAndRotation(-5.0537F, 3.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_03_bevel_fr", CubeListBuilder.create().texOffs(0, 64).addBox(-1.0563F, -1.5F, -0.5F, 2.1126F, 3F, 1F), PartPose.offsetAndRotation(4.618F, 3.5F, -4.46F, 0F, -1.0222F, 0F));
        root.addOrReplaceChild("stripe_03_bevel_br", CubeListBuilder.create().texOffs(0, 64).addBox(-1.0563F, -1.5F, -0.5F, 2.1126F, 3F, 1F), PartPose.offsetAndRotation(4.618F, 3.5F, 4.46F, 0F, -2.1193F, 0F));
        root.addOrReplaceChild("stripe_03_bevel_bl", CubeListBuilder.create().texOffs(0, 64).addBox(-1.0563F, -1.5F, -0.5F, 2.1126F, 3F, 1F), PartPose.offsetAndRotation(-4.618F, 3.5F, 4.46F, 0F, 2.1193F, 0F));
        root.addOrReplaceChild("stripe_03_bevel_fl", CubeListBuilder.create().texOffs(0, 64).addBox(-1.0563F, -1.5F, -0.5F, 2.1126F, 3F, 1F), PartPose.offsetAndRotation(-4.618F, 3.5F, -4.46F, 0F, 1.0222F, 0F));
        root.addOrReplaceChild("stripe_03_core", CubeListBuilder.create().texOffs(0, 64).addBox(-4.5137F, -1.5F, -4.5137F, 9.0275F, 3F, 9.0275F), PartPose.offsetAndRotation(0F, 3.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_04_front", CubeListBuilder.create().texOffs(0, 0).addBox(-4.4314F, -1.5F, -0.5F, 8.8629F, 3F, 1F), PartPose.offsetAndRotation(0F, 0.5F, -4.9262F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_04_back", CubeListBuilder.create().texOffs(0, 0).addBox(-4.4314F, -1.5F, -0.5F, 8.8629F, 3F, 1F), PartPose.offsetAndRotation(0F, 0.5F, 4.9262F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_04_right", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.5F, -3.7984F, 1F, 3F, 7.5968F), PartPose.offsetAndRotation(4.9262F, 0.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_04_left", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.5F, -3.7984F, 1F, 3F, 7.5968F), PartPose.offsetAndRotation(-4.9262F, 0.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_04_bevel_fr", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0339F, -1.5F, -0.5F, 2.0678F, 3F, 1F), PartPose.offsetAndRotation(4.5022F, 0.5F, -4.3516F, 0F, -1.0222F, 0F));
        root.addOrReplaceChild("stripe_04_bevel_br", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0339F, -1.5F, -0.5F, 2.0678F, 3F, 1F), PartPose.offsetAndRotation(4.5022F, 0.5F, 4.3516F, 0F, -2.1193F, 0F));
        root.addOrReplaceChild("stripe_04_bevel_bl", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0339F, -1.5F, -0.5F, 2.0678F, 3F, 1F), PartPose.offsetAndRotation(-4.5022F, 0.5F, 4.3516F, 0F, 2.1193F, 0F));
        root.addOrReplaceChild("stripe_04_bevel_fl", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0339F, -1.5F, -0.5F, 2.0678F, 3F, 1F), PartPose.offsetAndRotation(-4.5022F, 0.5F, -4.3516F, 0F, 1.0222F, 0F));
        root.addOrReplaceChild("stripe_04_core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.3863F, -1.5F, -4.3863F, 8.7725F, 3F, 8.7725F), PartPose.offsetAndRotation(0F, 0.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_05_front", CubeListBuilder.create().texOffs(0, 64).addBox(-4.3273F, -1.5F, -0.5F, 8.6546F, 3F, 1F), PartPose.offsetAndRotation(0F, -2.5F, -4.7988F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_05_back", CubeListBuilder.create().texOffs(0, 64).addBox(-4.3273F, -1.5F, -0.5F, 8.6546F, 3F, 1F), PartPose.offsetAndRotation(0F, -2.5F, 4.7988F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_05_right", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -1.5F, -3.7091F, 1F, 3F, 7.4182F), PartPose.offsetAndRotation(4.7988F, -2.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_05_left", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -1.5F, -3.7091F, 1F, 3F, 7.4182F), PartPose.offsetAndRotation(-4.7988F, -2.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_05_bevel_fr", CubeListBuilder.create().texOffs(0, 64).addBox(-1.0115F, -1.5F, -0.5F, 2.023F, 3F, 1F), PartPose.offsetAndRotation(4.3864F, -2.5F, -4.2432F, 0F, -1.0222F, 0F));
        root.addOrReplaceChild("stripe_05_bevel_br", CubeListBuilder.create().texOffs(0, 64).addBox(-1.0115F, -1.5F, -0.5F, 2.023F, 3F, 1F), PartPose.offsetAndRotation(4.3864F, -2.5F, 4.2432F, 0F, -2.1193F, 0F));
        root.addOrReplaceChild("stripe_05_bevel_bl", CubeListBuilder.create().texOffs(0, 64).addBox(-1.0115F, -1.5F, -0.5F, 2.023F, 3F, 1F), PartPose.offsetAndRotation(-4.3864F, -2.5F, 4.2432F, 0F, 2.1193F, 0F));
        root.addOrReplaceChild("stripe_05_bevel_fl", CubeListBuilder.create().texOffs(0, 64).addBox(-1.0115F, -1.5F, -0.5F, 2.023F, 3F, 1F), PartPose.offsetAndRotation(-4.3864F, -2.5F, -4.2432F, 0F, 1.0222F, 0F));
        root.addOrReplaceChild("stripe_05_core", CubeListBuilder.create().texOffs(0, 64).addBox(-4.2588F, -1.5F, -4.2588F, 8.5175F, 3F, 8.5175F), PartPose.offsetAndRotation(0F, -2.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_06_front", CubeListBuilder.create().texOffs(0, 0).addBox(-4.2232F, -1.5F, -0.5F, 8.4464F, 3F, 1F), PartPose.offsetAndRotation(0F, -5.5F, -4.6712F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_06_back", CubeListBuilder.create().texOffs(0, 0).addBox(-4.2232F, -1.5F, -0.5F, 8.4464F, 3F, 1F), PartPose.offsetAndRotation(0F, -5.5F, 4.6712F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_06_right", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.5F, -3.6199F, 1F, 3F, 7.2397F), PartPose.offsetAndRotation(4.6712F, -5.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_06_left", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.5F, -3.6199F, 1F, 3F, 7.2397F), PartPose.offsetAndRotation(-4.6712F, -5.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_06_bevel_fr", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9891F, -1.5F, -0.5F, 1.9781F, 3F, 1F), PartPose.offsetAndRotation(4.2706F, -5.5F, -4.1348F, 0F, -1.0222F, 0F));
        root.addOrReplaceChild("stripe_06_bevel_br", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9891F, -1.5F, -0.5F, 1.9781F, 3F, 1F), PartPose.offsetAndRotation(4.2706F, -5.5F, 4.1348F, 0F, -2.1193F, 0F));
        root.addOrReplaceChild("stripe_06_bevel_bl", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9891F, -1.5F, -0.5F, 1.9781F, 3F, 1F), PartPose.offsetAndRotation(-4.2706F, -5.5F, 4.1348F, 0F, 2.1193F, 0F));
        root.addOrReplaceChild("stripe_06_bevel_fl", CubeListBuilder.create().texOffs(0, 0).addBox(-0.9891F, -1.5F, -0.5F, 1.9781F, 3F, 1F), PartPose.offsetAndRotation(-4.2706F, -5.5F, -4.1348F, 0F, 1.0222F, 0F));
        root.addOrReplaceChild("stripe_06_core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.1312F, -1.5F, -4.1312F, 8.2625F, 3F, 8.2625F), PartPose.offsetAndRotation(0F, -5.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_07_front", CubeListBuilder.create().texOffs(0, 64).addBox(-4.1191F, -1.5F, -0.5F, 8.2381F, 3F, 1F), PartPose.offsetAndRotation(0F, -8.5F, -4.5438F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_07_back", CubeListBuilder.create().texOffs(0, 64).addBox(-4.1191F, -1.5F, -0.5F, 8.2381F, 3F, 1F), PartPose.offsetAndRotation(0F, -8.5F, 4.5438F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_07_right", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -1.5F, -3.5306F, 1F, 3F, 7.0613F), PartPose.offsetAndRotation(4.5438F, -8.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_07_left", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -1.5F, -3.5306F, 1F, 3F, 7.0613F), PartPose.offsetAndRotation(-4.5438F, -8.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("stripe_07_bevel_fr", CubeListBuilder.create().texOffs(0, 64).addBox(-0.9667F, -1.5F, -0.5F, 1.9333F, 3F, 1F), PartPose.offsetAndRotation(4.1548F, -8.5F, -4.0265F, 0F, -1.0222F, 0F));
        root.addOrReplaceChild("stripe_07_bevel_br", CubeListBuilder.create().texOffs(0, 64).addBox(-0.9667F, -1.5F, -0.5F, 1.9333F, 3F, 1F), PartPose.offsetAndRotation(4.1548F, -8.5F, 4.0265F, 0F, -2.1193F, 0F));
        root.addOrReplaceChild("stripe_07_bevel_bl", CubeListBuilder.create().texOffs(0, 64).addBox(-0.9666F, -1.5F, -0.5F, 1.9333F, 3F, 1F), PartPose.offsetAndRotation(-4.1548F, -8.5F, 4.0265F, 0F, 2.1193F, 0F));
        root.addOrReplaceChild("stripe_07_bevel_fl", CubeListBuilder.create().texOffs(0, 64).addBox(-0.9666F, -1.5F, -0.5F, 1.9333F, 3F, 1F), PartPose.offsetAndRotation(-4.1548F, -8.5F, -4.0265F, 0F, 1.0222F, 0F));
        root.addOrReplaceChild("stripe_07_core", CubeListBuilder.create().texOffs(0, 64).addBox(-4.0038F, -1.5F, -4.0038F, 8.0075F, 3F, 8.0075F), PartPose.offsetAndRotation(0F, -8.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_red_base_front", CubeListBuilder.create().texOffs(0, 256).addBox(-5.35F, -0.5F, -0.5F, 10.7F, 1F, 1F), PartPose.offsetAndRotation(0F, 14.3F, -6.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_red_base_back", CubeListBuilder.create().texOffs(0, 256).addBox(-5.35F, -0.5F, -0.5F, 10.7F, 1F, 1F), PartPose.offsetAndRotation(0F, 14.3F, 6.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_red_base_right", CubeListBuilder.create().texOffs(0, 256).addBox(-0.5F, -0.5F, -4.55F, 1F, 1F, 9.1F), PartPose.offsetAndRotation(6.15F, 14.3F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_red_base_left", CubeListBuilder.create().texOffs(0, 256).addBox(-0.5F, -0.5F, -4.55F, 1F, 1F, 9.1F), PartPose.offsetAndRotation(-6.15F, 14.3F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_red_base_bevel_fr", CubeListBuilder.create().texOffs(0, 256).addBox(-1.3149F, -0.5F, -0.5F, 2.6298F, 1F, 1F), PartPose.offsetAndRotation(5.5749F, 14.3F, -5.3368F, 0F, -1.0165F, 0F));
        root.addOrReplaceChild("tower_red_base_bevel_br", CubeListBuilder.create().texOffs(0, 256).addBox(-1.3149F, -0.5F, -0.5F, 2.6298F, 1F, 1F), PartPose.offsetAndRotation(5.5749F, 14.3F, 5.3368F, 0F, -2.1251F, 0F));
        root.addOrReplaceChild("tower_red_base_bevel_bl", CubeListBuilder.create().texOffs(0, 256).addBox(-1.3149F, -0.5F, -0.5F, 2.6298F, 1F, 1F), PartPose.offsetAndRotation(-5.5749F, 14.3F, 5.3368F, 0F, 2.1251F, 0F));
        root.addOrReplaceChild("tower_red_base_bevel_fl", CubeListBuilder.create().texOffs(0, 256).addBox(-1.3149F, -0.5F, -0.5F, 2.6298F, 1F, 1F), PartPose.offsetAndRotation(-5.5749F, 14.3F, -5.3368F, 0F, 1.0165F, 0F));
        root.addOrReplaceChild("tower_red_base_core", CubeListBuilder.create().texOffs(0, 256).addBox(-5.45F, -0.5F, -5.45F, 10.9F, 1F, 10.9F), PartPose.offsetAndRotation(0F, 14.3F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_base_front", CubeListBuilder.create().texOffs(0, 640).addBox(-5.95F, -0.4F, -0.5F, 11.9F, 0.8F, 1F), PartPose.offsetAndRotation(0F, 15.2F, -6.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_base_back", CubeListBuilder.create().texOffs(0, 640).addBox(-5.95F, -0.4F, -0.5F, 11.9F, 0.8F, 1F), PartPose.offsetAndRotation(0F, 15.2F, 6.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_base_right", CubeListBuilder.create().texOffs(0, 640).addBox(-0.5F, -0.4F, -5.05F, 1F, 0.8F, 10.1F), PartPose.offsetAndRotation(6.75F, 15.2F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_base_left", CubeListBuilder.create().texOffs(0, 640).addBox(-0.5F, -0.4F, -5.05F, 1F, 0.8F, 10.1F), PartPose.offsetAndRotation(-6.75F, 15.2F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_base_bevel_fr", CubeListBuilder.create().texOffs(0, 640).addBox(-1.3577F, -0.4F, -0.5F, 2.7154F, 0.8F, 1F), PartPose.offsetAndRotation(6.1695F, 15.2F, -5.8956F, 0F, -1.0371F, 0F));
        root.addOrReplaceChild("tower_base_bevel_br", CubeListBuilder.create().texOffs(0, 640).addBox(-1.3577F, -0.4F, -0.5F, 2.7154F, 0.8F, 1F), PartPose.offsetAndRotation(6.1695F, 15.2F, 5.8956F, 0F, -2.1045F, 0F));
        root.addOrReplaceChild("tower_base_bevel_bl", CubeListBuilder.create().texOffs(0, 640).addBox(-1.3577F, -0.4F, -0.5F, 2.7154F, 0.8F, 1F), PartPose.offsetAndRotation(-6.1695F, 15.2F, 5.8956F, 0F, 2.1045F, 0F));
        root.addOrReplaceChild("tower_base_bevel_fl", CubeListBuilder.create().texOffs(0, 640).addBox(-1.3577F, -0.4F, -0.5F, 2.7154F, 0.8F, 1F), PartPose.offsetAndRotation(-6.1695F, 15.2F, -5.8956F, 0F, 1.0371F, 0F));
        root.addOrReplaceChild("tower_base_core", CubeListBuilder.create().texOffs(0, 640).addBox(-6.05F, -0.4F, -6.05F, 12.1F, 0.8F, 12.1F), PartPose.offsetAndRotation(0F, 15.2F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tower_bottom_cap", CubeListBuilder.create().texOffs(0, 640).addBox(-5.95F, -0.2F, -5.95F, 11.9F, 0.4F, 11.9F), PartPose.offsetAndRotation(0F, 15.55F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_f1", CubeListBuilder.create().texOffs(0, 896).addBox(-0.325F, -0.5F, -0.06F, 0.65F, 1F, 0.12F), PartPose.offsetAndRotation(1.475F, -7.7F, -5.0977F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_f2", CubeListBuilder.create().texOffs(0, 896).addBox(-0.325F, -0.5F, -0.06F, 0.65F, 1F, 0.12F), PartPose.offsetAndRotation(-1.975F, -2.05F, -5.3379F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_f3", CubeListBuilder.create().texOffs(0, 896).addBox(-0.3F, -0.4F, -0.06F, 0.6F, 0.8F, 0.12F), PartPose.offsetAndRotation(0.65F, -2.1F, -5.3357F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_f4", CubeListBuilder.create().texOffs(0, 896).addBox(-0.275F, -0.475F, -0.06F, 0.55F, 0.95F, 0.12F), PartPose.offsetAndRotation(-0.775F, 3.975F, -5.5939F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_f5", CubeListBuilder.create().texOffs(0, 896).addBox(-0.25F, -0.475F, -0.06F, 0.5F, 0.95F, 0.12F), PartPose.offsetAndRotation(1.05F, 10.075F, -5.8532F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_r1", CubeListBuilder.create().texOffs(0, 896).addBox(-0.06F, -0.5F, -0.35F, 0.12F, 1F, 0.7F), PartPose.offsetAndRotation(5.3379F, -2.05F, -1.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_r2", CubeListBuilder.create().texOffs(0, 896).addBox(-0.06F, -0.475F, -0.4F, 0.12F, 0.95F, 0.8F), PartPose.offsetAndRotation(5.5939F, 3.975F, 1.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_l1", CubeListBuilder.create().texOffs(0, 896).addBox(-0.06F, -0.475F, -0.375F, 0.12F, 0.95F, 0.75F), PartPose.offsetAndRotation(-5.3389F, -2.025F, 1.125F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_l2", CubeListBuilder.create().texOffs(0, 896).addBox(-0.06F, -0.475F, -0.35F, 0.12F, 0.95F, 0.7F), PartPose.offsetAndRotation(-5.5939F, 3.975F, -1.1F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_r3", CubeListBuilder.create().texOffs(0, 896).addBox(-0.06F, -0.45F, -0.35F, 0.12F, 0.9F, 0.7F), PartPose.offsetAndRotation(5.8543F, 10.1F, -1.05F, 0F, 0F, 0F));
        root.addOrReplaceChild("smudge_l3", CubeListBuilder.create().texOffs(0, 896).addBox(-0.06F, -0.45F, -0.35F, 0.12F, 0.9F, 0.7F), PartPose.offsetAndRotation(-5.0956F, -7.75F, 0.95F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_lower_front", CubeListBuilder.create().texOffs(0, 384).addBox(-4F, -0.65F, -0.5F, 8F, 1.3F, 1F), PartPose.offsetAndRotation(0F, -10.65F, -4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_lower_back", CubeListBuilder.create().texOffs(0, 384).addBox(-4F, -0.65F, -0.5F, 8F, 1.3F, 1F), PartPose.offsetAndRotation(0F, -10.65F, 4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_lower_right", CubeListBuilder.create().texOffs(0, 384).addBox(-0.5F, -0.65F, -3.4F, 1F, 1.3F, 6.8F), PartPose.offsetAndRotation(4.25F, -10.65F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_lower_left", CubeListBuilder.create().texOffs(0, 384).addBox(-0.5F, -0.65F, -3.4F, 1F, 1.3F, 6.8F), PartPose.offsetAndRotation(-4.25F, -10.65F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_lower_bevel_fr", CubeListBuilder.create().texOffs(0, 384).addBox(-0.9635F, -0.65F, -0.5F, 1.9271F, 1.3F, 1F), PartPose.offsetAndRotation(3.9223F, -10.65F, -3.9878F, 0F, -1.1325F, 0F));
        root.addOrReplaceChild("lamp_lower_bevel_br", CubeListBuilder.create().texOffs(0, 384).addBox(-0.9635F, -0.65F, -0.5F, 1.9271F, 1.3F, 1F), PartPose.offsetAndRotation(3.9223F, -10.65F, 3.9878F, 0F, -2.0091F, 0F));
        root.addOrReplaceChild("lamp_lower_bevel_bl", CubeListBuilder.create().texOffs(0, 384).addBox(-0.9635F, -0.65F, -0.5F, 1.9271F, 1.3F, 1F), PartPose.offsetAndRotation(-3.9223F, -10.65F, 3.9878F, 0F, 2.0091F, 0F));
        root.addOrReplaceChild("lamp_lower_bevel_fl", CubeListBuilder.create().texOffs(0, 384).addBox(-0.9635F, -0.65F, -0.5F, 1.9271F, 1.3F, 1F), PartPose.offsetAndRotation(-3.9223F, -10.65F, -3.9878F, 0F, 1.1325F, 0F));
        root.addOrReplaceChild("lamp_mid_front", CubeListBuilder.create().texOffs(0, 384).addBox(-4.5F, -2.35F, -0.55F, 9F, 4.7F, 1.1F), PartPose.offsetAndRotation(0F, -13.65F, -5.05F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_mid_back", CubeListBuilder.create().texOffs(0, 384).addBox(-4.5F, -2.35F, -0.55F, 9F, 4.7F, 1.1F), PartPose.offsetAndRotation(0F, -13.65F, 5.05F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_mid_right", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -2.35F, -3.9F, 1.1F, 4.7F, 7.8F), PartPose.offsetAndRotation(4.75F, -13.65F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_mid_left", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -2.35F, -3.9F, 1.1F, 4.7F, 7.8F), PartPose.offsetAndRotation(-4.75F, -13.65F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_mid_bevel_fr", CubeListBuilder.create().texOffs(0, 384).addBox(-1.0194F, -2.35F, -0.55F, 2.0388F, 4.7F, 1.1F), PartPose.offsetAndRotation(4.4024F, -13.65F, -4.5158F, 0F, -1.131F, 0F));
        root.addOrReplaceChild("lamp_mid_bevel_br", CubeListBuilder.create().texOffs(0, 384).addBox(-1.0194F, -2.35F, -0.55F, 2.0388F, 4.7F, 1.1F), PartPose.offsetAndRotation(4.4024F, -13.65F, 4.5158F, 0F, -2.0106F, 0F));
        root.addOrReplaceChild("lamp_mid_bevel_bl", CubeListBuilder.create().texOffs(0, 384).addBox(-1.0194F, -2.35F, -0.55F, 2.0388F, 4.7F, 1.1F), PartPose.offsetAndRotation(-4.4024F, -13.65F, 4.5158F, 0F, 2.0106F, 0F));
        root.addOrReplaceChild("lamp_mid_bevel_fl", CubeListBuilder.create().texOffs(0, 384).addBox(-1.0194F, -2.35F, -0.55F, 2.0388F, 4.7F, 1.1F), PartPose.offsetAndRotation(-4.4024F, -13.65F, -4.5158F, 0F, 1.131F, 0F));
        root.addOrReplaceChild("lamp_upper_front", CubeListBuilder.create().texOffs(0, 384).addBox(-4F, -0.6F, -0.5F, 8F, 1.2F, 1F), PartPose.offsetAndRotation(0F, -16.6F, -4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_upper_back", CubeListBuilder.create().texOffs(0, 384).addBox(-4F, -0.6F, -0.5F, 8F, 1.2F, 1F), PartPose.offsetAndRotation(0F, -16.6F, 4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_upper_right", CubeListBuilder.create().texOffs(0, 384).addBox(-0.5F, -0.6F, -3.4F, 1F, 1.2F, 6.8F), PartPose.offsetAndRotation(4.25F, -16.6F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_upper_left", CubeListBuilder.create().texOffs(0, 384).addBox(-0.5F, -0.6F, -3.4F, 1F, 1.2F, 6.8F), PartPose.offsetAndRotation(-4.25F, -16.6F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("lamp_upper_bevel_fr", CubeListBuilder.create().texOffs(0, 384).addBox(-0.9635F, -0.6F, -0.5F, 1.9271F, 1.2F, 1F), PartPose.offsetAndRotation(3.9223F, -16.6F, -3.9878F, 0F, -1.1325F, 0F));
        root.addOrReplaceChild("lamp_upper_bevel_br", CubeListBuilder.create().texOffs(0, 384).addBox(-0.9635F, -0.6F, -0.5F, 1.9271F, 1.2F, 1F), PartPose.offsetAndRotation(3.9223F, -16.6F, 3.9878F, 0F, -2.0091F, 0F));
        root.addOrReplaceChild("lamp_upper_bevel_bl", CubeListBuilder.create().texOffs(0, 384).addBox(-0.9635F, -0.6F, -0.5F, 1.9271F, 1.2F, 1F), PartPose.offsetAndRotation(-3.9223F, -16.6F, 3.9878F, 0F, 2.0091F, 0F));
        root.addOrReplaceChild("lamp_upper_bevel_fl", CubeListBuilder.create().texOffs(0, 384).addBox(-0.9635F, -0.6F, -0.5F, 1.9271F, 1.2F, 1F), PartPose.offsetAndRotation(-3.9223F, -16.6F, -3.9878F, 0F, 1.1325F, 0F));
        root.addOrReplaceChild("lamp_core", CubeListBuilder.create().texOffs(0, 384).addBox(-4.15F, -3.6F, -4.15F, 8.3F, 7.2F, 8.3F), PartPose.offsetAndRotation(0F, -13.6F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_outline_top", CubeListBuilder.create().texOffs(0, 832).addBox(-2.9068F, -0.086F, -0.37F, 5.8136F, 0.172F, 0.74F), PartPose.offsetAndRotation(0F, -16.3708F, -5.95F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_outline_bottom", CubeListBuilder.create().texOffs(0, 832).addBox(-2.9068F, -0.086F, -0.37F, 5.8136F, 0.172F, 0.74F), PartPose.offsetAndRotation(0F, -10.7292F, -5.95F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_outline_left", CubeListBuilder.create().texOffs(0, 832).addBox(-0.086F, -2.7348F, -0.37F, 0.172F, 5.4696F, 0.74F), PartPose.offsetAndRotation(-2.8208F, -13.55F, -5.95F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_outline_right", CubeListBuilder.create().texOffs(0, 832).addBox(-0.086F, -2.7348F, -0.37F, 0.172F, 5.4696F, 0.74F), PartPose.offsetAndRotation(2.8208F, -13.55F, -5.95F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_frame_top", CubeListBuilder.create().texOffs(0, 128).addBox(-2.752F, -0.3354F, -0.665F, 5.504F, 0.6708F, 1.33F), PartPose.offsetAndRotation(0F, -15.9666F, -6.215F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_frame_bottom", CubeListBuilder.create().texOffs(0, 128).addBox(-2.752F, -0.3354F, -0.665F, 5.504F, 0.6708F, 1.33F), PartPose.offsetAndRotation(0F, -11.1334F, -6.215F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_frame_left", CubeListBuilder.create().texOffs(0, 128).addBox(-0.3354F, -2.0812F, -0.665F, 0.6708F, 4.1624F, 1.33F), PartPose.offsetAndRotation(-2.4166F, -13.55F, -6.215F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_frame_right", CubeListBuilder.create().texOffs(0, 128).addBox(-0.3354F, -2.0812F, -0.665F, 0.6708F, 4.1624F, 1.33F), PartPose.offsetAndRotation(2.4166F, -13.55F, -6.215F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_bezel_top", CubeListBuilder.create().texOffs(0, 768).addBox(-2.0812F, -0.0602F, -0.54F, 4.1624F, 0.1204F, 1.08F), PartPose.offsetAndRotation(0F, -15.571F, -6.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_bezel_bottom", CubeListBuilder.create().texOffs(0, 768).addBox(-2.0812F, -0.0602F, -0.54F, 4.1624F, 0.1204F, 1.08F), PartPose.offsetAndRotation(0F, -11.529F, -6.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_bezel_left", CubeListBuilder.create().texOffs(0, 768).addBox(-0.0602F, -1.9608F, -0.54F, 0.1204F, 3.9216F, 1.08F), PartPose.offsetAndRotation(-2.021F, -13.55F, -6.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_bezel_right", CubeListBuilder.create().texOffs(0, 768).addBox(-0.0602F, -1.9608F, -0.54F, 0.1204F, 3.9216F, 1.08F), PartPose.offsetAndRotation(2.021F, -13.55F, -6.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_backdrop", CubeListBuilder.create().texOffs(0, 448).addBox(-1.9694F, -1.9694F, -0.23F, 3.9388F, 3.9388F, 0.46F), PartPose.offsetAndRotation(0F, -13.55F, -5.83F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_ray_up", CubeListBuilder.create().texOffs(0, 960).addBox(-0.2408F, -0.5418F, -0.145F, 0.4816F, 1.0836F, 0.29F), PartPose.offsetAndRotation(0F, -14.9518F, -5.985F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_ray_down", CubeListBuilder.create().texOffs(0, 960).addBox(-0.2408F, -0.5418F, -0.145F, 0.4816F, 1.0836F, 0.29F), PartPose.offsetAndRotation(0F, -12.1482F, -5.985F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_ray_left", CubeListBuilder.create().texOffs(0, 960).addBox(-0.5418F, -0.2408F, -0.145F, 1.0836F, 0.4816F, 0.29F), PartPose.offsetAndRotation(-1.4018F, -13.55F, -5.985F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_ray_right", CubeListBuilder.create().texOffs(0, 960).addBox(-0.5418F, -0.2408F, -0.145F, 1.0836F, 0.4816F, 0.29F), PartPose.offsetAndRotation(1.4018F, -13.55F, -5.985F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_ray_diag_tr", CubeListBuilder.create().texOffs(0, 960).addBox(-0.5934F, -0.1462F, -0.13F, 1.1868F, 0.2924F, 0.26F), PartPose.offsetAndRotation(1.1266F, -14.6766F, -5.99F, 0F, 0F, -0.7854F));
        root.addOrReplaceChild("beacon_ray_diag_br", CubeListBuilder.create().texOffs(0, 960).addBox(-0.5934F, -0.1462F, -0.13F, 1.1868F, 0.2924F, 0.26F), PartPose.offsetAndRotation(1.1266F, -12.4234F, -5.99F, 0F, 0F, 0.7854F));
        root.addOrReplaceChild("beacon_ray_diag_bl", CubeListBuilder.create().texOffs(0, 960).addBox(-0.5934F, -0.1462F, -0.13F, 1.1868F, 0.2924F, 0.26F), PartPose.offsetAndRotation(-1.1266F, -12.4234F, -5.99F, 0F, 0F, -0.7854F));
        root.addOrReplaceChild("beacon_ray_diag_tl", CubeListBuilder.create().texOffs(0, 960).addBox(-0.5934F, -0.1462F, -0.13F, 1.1868F, 0.2924F, 0.26F), PartPose.offsetAndRotation(-1.1266F, -14.6766F, -5.99F, 0F, 0F, 0.7854F));
        root.addOrReplaceChild("beacon_halo_a", CubeListBuilder.create().texOffs(0, 960).addBox(-1.333F, -0.903F, -0.215F, 2.666F, 1.806F, 0.43F), PartPose.offsetAndRotation(0F, -13.55F, -5.995F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_halo_b", CubeListBuilder.create().texOffs(0, 960).addBox(-0.903F, -1.333F, -0.215F, 1.806F, 2.666F, 0.43F), PartPose.offsetAndRotation(0F, -13.55F, -5.995F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_halo_c", CubeListBuilder.create().texOffs(0, 960).addBox(-1.1696F, -1.1696F, -0.225F, 2.3392F, 2.3392F, 0.45F), PartPose.offsetAndRotation(0F, -13.55F, -6.005F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_core_a", CubeListBuilder.create().texOffs(0, 704).addBox(-0.817F, -0.5332F, -0.245F, 1.634F, 1.0664F, 0.49F), PartPose.offsetAndRotation(0F, -13.55F, -6.045F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_core_b", CubeListBuilder.create().texOffs(0, 704).addBox(-0.5332F, -0.817F, -0.245F, 1.0664F, 1.634F, 0.49F), PartPose.offsetAndRotation(0F, -13.55F, -6.045F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_core_c", CubeListBuilder.create().texOffs(0, 704).addBox(-0.7052F, -0.7052F, -0.255F, 1.4104F, 1.4104F, 0.51F), PartPose.offsetAndRotation(0F, -13.55F, -6.055F, 0F, 0F, 0F));
        root.addOrReplaceChild("beacon_sparkle", CubeListBuilder.create().texOffs(0, 704).addBox(-0.2924F, -1.6082F, -0.12F, 0.5848F, 3.2164F, 0.24F), PartPose.offsetAndRotation(0F, -13.55F, -6.04F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_brim_front", CubeListBuilder.create().texOffs(0, 320).addBox(-4.9F, -0.45F, -0.45F, 9.8F, 0.9F, 0.9F), PartPose.offsetAndRotation(0F, -17.45F, -5.45F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_brim_back", CubeListBuilder.create().texOffs(0, 320).addBox(-4.9F, -0.45F, -0.45F, 9.8F, 0.9F, 0.9F), PartPose.offsetAndRotation(0F, -17.45F, 5.45F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_brim_right", CubeListBuilder.create().texOffs(0, 320).addBox(-0.45F, -0.45F, -4.4F, 0.9F, 0.9F, 8.8F), PartPose.offsetAndRotation(5.45F, -17.45F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_brim_left", CubeListBuilder.create().texOffs(0, 320).addBox(-0.45F, -0.45F, -4.4F, 0.9F, 0.9F, 8.8F), PartPose.offsetAndRotation(-5.45F, -17.45F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_brim_bevel_fr", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9814F, -0.45F, -0.45F, 1.9628F, 0.9F, 0.9F), PartPose.offsetAndRotation(5.0256F, -17.45F, -4.9004F, 0F, -0.9828F, 0F));
        root.addOrReplaceChild("roof_brim_bevel_br", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9814F, -0.45F, -0.45F, 1.9628F, 0.9F, 0.9F), PartPose.offsetAndRotation(5.0256F, -17.45F, 4.9004F, 0F, -2.1588F, 0F));
        root.addOrReplaceChild("roof_brim_bevel_bl", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9814F, -0.45F, -0.45F, 1.9628F, 0.9F, 0.9F), PartPose.offsetAndRotation(-5.0256F, -17.45F, 4.9004F, 0F, 2.1588F, 0F));
        root.addOrReplaceChild("roof_brim_bevel_fl", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9814F, -0.45F, -0.45F, 1.9628F, 0.9F, 0.9F), PartPose.offsetAndRotation(-5.0256F, -17.45F, -4.9004F, 0F, 0.9828F, 0F));
        root.addOrReplaceChild("roof_brim_core", CubeListBuilder.create().texOffs(0, 320).addBox(-4.1F, -0.45F, -4.1F, 8.2F, 0.9F, 8.2F), PartPose.offsetAndRotation(0F, -17.45F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier1_front", CubeListBuilder.create().texOffs(0, 320).addBox(-4.2F, -0.6F, -0.45F, 8.4F, 1.2F, 0.9F), PartPose.offsetAndRotation(0F, -18.5F, -4.55F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier1_back", CubeListBuilder.create().texOffs(0, 320).addBox(-4.2F, -0.6F, -0.45F, 8.4F, 1.2F, 0.9F), PartPose.offsetAndRotation(0F, -18.5F, 4.55F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier1_right", CubeListBuilder.create().texOffs(0, 320).addBox(-0.45F, -0.6F, -3.6F, 0.9F, 1.2F, 7.2F), PartPose.offsetAndRotation(4.55F, -18.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier1_left", CubeListBuilder.create().texOffs(0, 320).addBox(-0.45F, -0.6F, -3.6F, 0.9F, 1.2F, 7.2F), PartPose.offsetAndRotation(-4.55F, -18.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier1_bevel_fr", CubeListBuilder.create().texOffs(0, 320).addBox(-0.8862F, -0.6F, -0.45F, 1.7725F, 1.2F, 0.9F), PartPose.offsetAndRotation(4.2093F, -18.5F, -4.0767F, 0F, -1.0517F, 0F));
        root.addOrReplaceChild("roof_tier1_bevel_br", CubeListBuilder.create().texOffs(0, 320).addBox(-0.8862F, -0.6F, -0.45F, 1.7725F, 1.2F, 0.9F), PartPose.offsetAndRotation(4.2093F, -18.5F, 4.0767F, 0F, -2.0899F, 0F));
        root.addOrReplaceChild("roof_tier1_bevel_bl", CubeListBuilder.create().texOffs(0, 320).addBox(-0.8862F, -0.6F, -0.45F, 1.7725F, 1.2F, 0.9F), PartPose.offsetAndRotation(-4.2093F, -18.5F, 4.0767F, 0F, 2.0899F, 0F));
        root.addOrReplaceChild("roof_tier1_bevel_fl", CubeListBuilder.create().texOffs(0, 320).addBox(-0.8862F, -0.6F, -0.45F, 1.7725F, 1.2F, 0.9F), PartPose.offsetAndRotation(-4.2093F, -18.5F, -4.0767F, 0F, 1.0517F, 0F));
        root.addOrReplaceChild("roof_tier1_core", CubeListBuilder.create().texOffs(0, 320).addBox(-3.4F, -0.6F, -3.4F, 6.8F, 1.2F, 6.8F), PartPose.offsetAndRotation(0F, -18.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier2_front", CubeListBuilder.create().texOffs(0, 640).addBox(-3.2F, -0.55F, -0.4F, 6.4F, 1.1F, 0.8F), PartPose.offsetAndRotation(0F, -19.65F, -3.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier2_back", CubeListBuilder.create().texOffs(0, 640).addBox(-3.2F, -0.55F, -0.4F, 6.4F, 1.1F, 0.8F), PartPose.offsetAndRotation(0F, -19.65F, 3.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier2_right", CubeListBuilder.create().texOffs(0, 640).addBox(-0.4F, -0.55F, -2.7F, 0.8F, 1.1F, 5.4F), PartPose.offsetAndRotation(3.5F, -19.65F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier2_left", CubeListBuilder.create().texOffs(0, 640).addBox(-0.4F, -0.55F, -2.7F, 0.8F, 1.1F, 5.4F), PartPose.offsetAndRotation(-3.5F, -19.65F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier2_bevel_fr", CubeListBuilder.create().texOffs(0, 640).addBox(-0.7746F, -0.55F, -0.4F, 1.5492F, 1.1F, 0.8F), PartPose.offsetAndRotation(3.2045F, -19.65F, -3.0985F, 0F, -1.0427F, 0F));
        root.addOrReplaceChild("roof_tier2_bevel_br", CubeListBuilder.create().texOffs(0, 640).addBox(-0.7746F, -0.55F, -0.4F, 1.5492F, 1.1F, 0.8F), PartPose.offsetAndRotation(3.2045F, -19.65F, 3.0985F, 0F, -2.0989F, 0F));
        root.addOrReplaceChild("roof_tier2_bevel_bl", CubeListBuilder.create().texOffs(0, 640).addBox(-0.7746F, -0.55F, -0.4F, 1.5492F, 1.1F, 0.8F), PartPose.offsetAndRotation(-3.2045F, -19.65F, 3.0985F, 0F, 2.0989F, 0F));
        root.addOrReplaceChild("roof_tier2_bevel_fl", CubeListBuilder.create().texOffs(0, 640).addBox(-0.7746F, -0.55F, -0.4F, 1.5492F, 1.1F, 0.8F), PartPose.offsetAndRotation(-3.2045F, -19.65F, -3.0985F, 0F, 1.0427F, 0F));
        root.addOrReplaceChild("roof_tier2_core", CubeListBuilder.create().texOffs(0, 640).addBox(-2.5F, -0.55F, -2.5F, 5F, 1.1F, 5F), PartPose.offsetAndRotation(0F, -19.65F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier3_front", CubeListBuilder.create().texOffs(0, 320).addBox(-2F, -0.5F, -0.35F, 4F, 1F, 0.7F), PartPose.offsetAndRotation(0F, -20.7F, -2.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier3_back", CubeListBuilder.create().texOffs(0, 320).addBox(-2F, -0.5F, -0.35F, 4F, 1F, 0.7F), PartPose.offsetAndRotation(0F, -20.7F, 2.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier3_right", CubeListBuilder.create().texOffs(0, 320).addBox(-0.35F, -0.5F, -1.7F, 0.7F, 1F, 3.4F), PartPose.offsetAndRotation(2.15F, -20.7F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier3_left", CubeListBuilder.create().texOffs(0, 320).addBox(-0.35F, -0.5F, -1.7F, 0.7F, 1F, 3.4F), PartPose.offsetAndRotation(-2.15F, -20.7F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_tier3_bevel_fr", CubeListBuilder.create().texOffs(0, 320).addBox(-0.5517F, -0.5F, -0.35F, 1.1034F, 1F, 0.7F), PartPose.offsetAndRotation(1.9532F, -20.7F, -1.9145F, 0F, -1.0122F, 0F));
        root.addOrReplaceChild("roof_tier3_bevel_br", CubeListBuilder.create().texOffs(0, 320).addBox(-0.5517F, -0.5F, -0.35F, 1.1034F, 1F, 0.7F), PartPose.offsetAndRotation(1.9532F, -20.7F, 1.9145F, 0F, -2.1294F, 0F));
        root.addOrReplaceChild("roof_tier3_bevel_bl", CubeListBuilder.create().texOffs(0, 320).addBox(-0.5517F, -0.5F, -0.35F, 1.1034F, 1F, 0.7F), PartPose.offsetAndRotation(-1.9532F, -20.7F, 1.9145F, 0F, 2.1294F, 0F));
        root.addOrReplaceChild("roof_tier3_bevel_fl", CubeListBuilder.create().texOffs(0, 320).addBox(-0.5517F, -0.5F, -0.35F, 1.1034F, 1F, 0.7F), PartPose.offsetAndRotation(-1.9532F, -20.7F, -1.9145F, 0F, 1.0122F, 0F));
        root.addOrReplaceChild("roof_tier3_core", CubeListBuilder.create().texOffs(0, 320).addBox(-1.5F, -0.5F, -1.5F, 3F, 1F, 3F), PartPose.offsetAndRotation(0F, -20.7F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_cap_front", CubeListBuilder.create().texOffs(0, 640).addBox(-0.95F, -0.325F, -0.2F, 1.9F, 0.65F, 0.4F), PartPose.offsetAndRotation(0F, -21.525F, -1F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_cap_back", CubeListBuilder.create().texOffs(0, 640).addBox(-0.95F, -0.325F, -0.2F, 1.9F, 0.65F, 0.4F), PartPose.offsetAndRotation(0F, -21.525F, 1F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_cap_right", CubeListBuilder.create().texOffs(0, 640).addBox(-0.2F, -0.325F, -0.85F, 0.4F, 0.65F, 1.7F), PartPose.offsetAndRotation(1F, -21.525F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_cap_left", CubeListBuilder.create().texOffs(0, 640).addBox(-0.2F, -0.325F, -0.85F, 0.4F, 0.65F, 1.7F), PartPose.offsetAndRotation(-1F, -21.525F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_cap_bevel_fr", CubeListBuilder.create().texOffs(0, 640).addBox(-0.2951F, -0.325F, -0.2F, 0.5901F, 0.65F, 0.4F), PartPose.offsetAndRotation(0.9123F, -21.525F, -0.9087F, 0F, -0.9505F, 0F));
        root.addOrReplaceChild("roof_cap_bevel_br", CubeListBuilder.create().texOffs(0, 640).addBox(-0.2951F, -0.325F, -0.2F, 0.5901F, 0.65F, 0.4F), PartPose.offsetAndRotation(0.9123F, -21.525F, 0.9087F, 0F, -2.191F, 0F));
        root.addOrReplaceChild("roof_cap_bevel_bl", CubeListBuilder.create().texOffs(0, 640).addBox(-0.2951F, -0.325F, -0.2F, 0.5901F, 0.65F, 0.4F), PartPose.offsetAndRotation(-0.9123F, -21.525F, 0.9087F, 0F, 2.191F, 0F));
        root.addOrReplaceChild("roof_cap_bevel_fl", CubeListBuilder.create().texOffs(0, 640).addBox(-0.2951F, -0.325F, -0.2F, 0.5901F, 0.65F, 0.4F), PartPose.offsetAndRotation(-0.9123F, -21.525F, -0.9087F, 0F, 0.9505F, 0F));
        root.addOrReplaceChild("roof_cap_core", CubeListBuilder.create().texOffs(0, 640).addBox(-0.6F, -0.325F, -0.6F, 1.2F, 0.65F, 1.2F), PartPose.offsetAndRotation(0F, -21.525F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("spire_collar", CubeListBuilder.create().texOffs(0, 640).addBox(-0.62F, -0.4F, -0.62F, 1.24F, 0.8F, 1.24F), PartPose.offsetAndRotation(0F, -22.15F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("spire_rod", CubeListBuilder.create().texOffs(0, 896).addBox(-0.36F, -2.6F, -0.36F, 0.72F, 5.2F, 0.72F), PartPose.offsetAndRotation(0F, -24.8F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("spire_tip", CubeListBuilder.create().texOffs(0, 896).addBox(-0.21F, -0.45F, -0.21F, 0.42F, 0.9F, 0.42F), PartPose.offsetAndRotation(0F, -27.85F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("spire_tip_point", CubeListBuilder.create().texOffs(0, 704).addBox(-0.1F, -0.25F, -0.1F, 0.2F, 0.5F, 0.2F), PartPose.offsetAndRotation(0F, -28.55F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tent_front_r_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.29F, -0.29F, 2.42F, 0.58F, 0.58F), PartPose.offsetAndRotation(4.55F, -12.5F, -4.25F, 0F, 0F, -0.1396F));
        root.addOrReplaceChild("tent_front_r_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.24F, -0.24F, 1.77F, 0.48F, 0.48F), PartPose.offsetAndRotation(6.6296F, -12.7923F, -4.25F, 0F, 0F, 0.5236F));
        root.addOrReplaceChild("tent_front_l_0", CubeListBuilder.create().texOffs(0, 320).addBox(-2.26F, -0.29F, -0.29F, 2.42F, 0.58F, 0.58F), PartPose.offsetAndRotation(-4.55F, -12.5F, -4.25F, 0F, 0F, 0.1396F));
        root.addOrReplaceChild("tent_front_l_1", CubeListBuilder.create().texOffs(0, 320).addBox(-1.61F, -0.24F, -0.24F, 1.77F, 0.48F, 0.48F), PartPose.offsetAndRotation(-6.6296F, -12.7923F, -4.25F, 0F, 0F, -0.5236F));
        root.addOrReplaceChild("tent_front_low_r_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.31F, -0.31F, 2.62F, 0.62F, 0.62F), PartPose.offsetAndRotation(4.78F, -12.1F, -3.25F, 0F, 0F, 0.3142F));
        root.addOrReplaceChild("tent_front_low_r_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.26F, -0.26F, 1.87F, 0.52F, 0.52F), PartPose.offsetAndRotation(6.9674F, -11.3893F, -3.25F, 0F, 0F, 1.0123F));
        root.addOrReplaceChild("tent_front_low_l_0", CubeListBuilder.create().texOffs(0, 320).addBox(-2.46F, -0.31F, -0.31F, 2.62F, 0.62F, 0.62F), PartPose.offsetAndRotation(-4.78F, -12.1F, -3.25F, 0F, 0F, -0.3142F));
        root.addOrReplaceChild("tent_front_low_l_1", CubeListBuilder.create().texOffs(0, 320).addBox(-1.71F, -0.26F, -0.26F, 1.87F, 0.52F, 0.52F), PartPose.offsetAndRotation(-6.9674F, -11.3893F, -3.25F, 0F, 0F, -1.0123F));
        root.addOrReplaceChild("tent_lower_r_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.32F, -0.32F, 2.87F, 0.64F, 0.64F), PartPose.offsetAndRotation(4.95F, -13.3F, -2.3F, 0F, 0F, 0.1745F));
        root.addOrReplaceChild("tent_lower_r_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.27F, -0.27F, 2.07F, 0.54F, 0.54F), PartPose.offsetAndRotation(7.4613F, -12.8572F, -2.3F, 0F, 0F, 0.8029F));
        root.addOrReplaceChild("tent_lower_l_0", CubeListBuilder.create().texOffs(0, 320).addBox(-2.71F, -0.32F, -0.32F, 2.87F, 0.64F, 0.64F), PartPose.offsetAndRotation(-4.95F, -13.3F, -2.3F, 0F, 0F, -0.1745F));
        root.addOrReplaceChild("tent_lower_l_1", CubeListBuilder.create().texOffs(0, 320).addBox(-1.91F, -0.27F, -0.27F, 2.07F, 0.54F, 0.54F), PartPose.offsetAndRotation(-7.4613F, -12.8572F, -2.3F, 0F, 0F, -0.8029F));
        root.addOrReplaceChild("tent_upper_r_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.31F, -0.31F, 2.57F, 0.62F, 0.62F), PartPose.offsetAndRotation(4.35F, -15.55F, -0.9F, 0F, 0F, -0.6632F));
        root.addOrReplaceChild("tent_upper_r_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.26F, -0.26F, 1.97F, 0.52F, 0.52F), PartPose.offsetAndRotation(6.123F, -16.9352F, -0.9F, 0F, 0F, -1.1868F));
        root.addOrReplaceChild("tent_upper_l_0", CubeListBuilder.create().texOffs(0, 320).addBox(-2.41F, -0.31F, -0.31F, 2.57F, 0.62F, 0.62F), PartPose.offsetAndRotation(-4.35F, -15.55F, -0.9F, 0F, 0F, 0.6632F));
        root.addOrReplaceChild("tent_upper_l_1", CubeListBuilder.create().texOffs(0, 320).addBox(-1.81F, -0.26F, -0.26F, 1.97F, 0.52F, 0.52F), PartPose.offsetAndRotation(-6.123F, -16.9352F, -0.9F, 0F, 0F, 1.1868F));
        root.addOrReplaceChild("tent_upper_mid_r_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.3F, -0.3F, 2.37F, 0.6F, 0.6F), PartPose.offsetAndRotation(4.55F, -15.95F, 0.55F, 0F, 0F, -0.6981F));
        root.addOrReplaceChild("tent_upper_mid_r_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.25F, -0.25F, 1.82F, 0.5F, 0.5F), PartPose.offsetAndRotation(6.1204F, -17.2677F, 0.55F, 0F, 0F, -1.117F));
        root.addOrReplaceChild("tent_upper_mid_l_0", CubeListBuilder.create().texOffs(0, 320).addBox(-2.21F, -0.3F, -0.3F, 2.37F, 0.6F, 0.6F), PartPose.offsetAndRotation(-4.55F, -15.95F, 0.55F, 0F, 0F, 0.6981F));
        root.addOrReplaceChild("tent_upper_mid_l_1", CubeListBuilder.create().texOffs(0, 320).addBox(-1.66F, -0.25F, -0.25F, 1.82F, 0.5F, 0.5F), PartPose.offsetAndRotation(-6.1204F, -17.2677F, 0.55F, 0F, 0F, 1.117F));
        root.addOrReplaceChild("tent_back_low_r_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.31F, -0.31F, 2.67F, 0.62F, 0.62F), PartPose.offsetAndRotation(4.85F, -12.75F, 1.35F, 0F, 0F, 0.0349F));
        root.addOrReplaceChild("tent_back_low_r_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.26F, -0.26F, 1.92F, 0.52F, 0.52F), PartPose.offsetAndRotation(7.1986F, -12.668F, 1.35F, 0F, 0F, 0.733F));
        root.addOrReplaceChild("tent_back_low_l_0", CubeListBuilder.create().texOffs(0, 320).addBox(-2.51F, -0.31F, -0.31F, 2.67F, 0.62F, 0.62F), PartPose.offsetAndRotation(-4.85F, -12.75F, 1.35F, 0F, 0F, -0.0349F));
        root.addOrReplaceChild("tent_back_low_l_1", CubeListBuilder.create().texOffs(0, 320).addBox(-1.76F, -0.26F, -0.26F, 1.92F, 0.52F, 0.52F), PartPose.offsetAndRotation(-7.1986F, -12.668F, 1.35F, 0F, 0F, -0.733F));
        root.addOrReplaceChild("tent_upper_back_r_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.33F, -0.33F, 2.77F, 0.66F, 0.66F), PartPose.offsetAndRotation(4.65F, -15.2F, 2.2F, 0F, 0F, -0.4538F));
        root.addOrReplaceChild("tent_upper_back_r_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.27F, -0.27F, 2.07F, 0.54F, 0.54F), PartPose.offsetAndRotation(6.8521F, -16.274F, 2.2F, 0F, 0F, -1.0821F));
        root.addOrReplaceChild("tent_upper_back_l_0", CubeListBuilder.create().texOffs(0, 320).addBox(-2.61F, -0.33F, -0.33F, 2.77F, 0.66F, 0.66F), PartPose.offsetAndRotation(-4.65F, -15.2F, 2.2F, 0F, 0F, 0.4538F));
        root.addOrReplaceChild("tent_upper_back_l_1", CubeListBuilder.create().texOffs(0, 320).addBox(-1.91F, -0.27F, -0.27F, 2.07F, 0.54F, 0.54F), PartPose.offsetAndRotation(-6.8521F, -16.274F, 2.2F, 0F, 0F, 1.0821F));
        root.addOrReplaceChild("tent_back_crown_r_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.3F, -0.3F, 2.42F, 0.6F, 0.6F), PartPose.offsetAndRotation(4.45F, -15.7F, 3.65F, 0F, 0F, -0.6283F));
        root.addOrReplaceChild("tent_back_crown_r_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.16F, -0.25F, -0.25F, 1.77F, 0.5F, 0.5F), PartPose.offsetAndRotation(6.1489F, -16.9344F, 3.65F, 0F, 0F, -1.1519F));
        root.addOrReplaceChild("tent_back_crown_l_0", CubeListBuilder.create().texOffs(0, 320).addBox(-2.26F, -0.3F, -0.3F, 2.42F, 0.6F, 0.6F), PartPose.offsetAndRotation(-4.45F, -15.7F, 3.65F, 0F, 0F, 0.6283F));
        root.addOrReplaceChild("tent_back_crown_l_1", CubeListBuilder.create().texOffs(0, 320).addBox(-1.61F, -0.25F, -0.25F, 1.77F, 0.5F, 0.5F), PartPose.offsetAndRotation(-6.1489F, -16.9344F, 3.65F, 0F, 0F, 1.1519F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
