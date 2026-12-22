package com.devourers.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class CarEaterSpiderModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    private final List<ModelPart> upperJaw = new ArrayList<>();
    private final List<ModelPart> lowerJaw = new ArrayList<>();

    public CarEaterSpiderModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_f1_upper"), root.getChild("leg_r_f1_upper").getChild("leg_r_f1_lower"), true, 0, 8F, 17.5F, 12F, 16F, -14.8F, 26.2984F, 24.006F, -14.8F);
        addLeg(root.getChild("leg_l_f1_upper"), root.getChild("leg_l_f1_upper").getChild("leg_l_f1_lower"), false, 1, 8F, 17.5F, -12F, 16F, -14.8F, -26.2984F, 24.006F, -14.8F);
        addLeg(root.getChild("leg_r_f2_upper"), root.getChild("leg_r_f2_upper").getChild("leg_r_f2_lower"), true, 2, 8F, 17.5F, 12F, 16F, -4.6F, 26.2984F, 24.006F, -4.6F);
        addLeg(root.getChild("leg_l_f2_upper"), root.getChild("leg_l_f2_upper").getChild("leg_l_f2_lower"), false, 3, 8F, 17.5F, -12F, 16F, -4.6F, -26.2984F, 24.006F, -4.6F);
        addLeg(root.getChild("leg_r_b1_upper"), root.getChild("leg_r_b1_upper").getChild("leg_r_b1_lower"), true, 4, 8F, 17.5F, 12F, 16F, 6.6F, 26.2984F, 24.006F, 6.6F);
        addLeg(root.getChild("leg_l_b1_upper"), root.getChild("leg_l_b1_upper").getChild("leg_l_b1_lower"), false, 5, 8F, 17.5F, -12F, 16F, 6.6F, -26.2984F, 24.006F, 6.6F);
        addLeg(root.getChild("leg_r_b2_upper"), root.getChild("leg_r_b2_upper").getChild("leg_r_b2_lower"), true, 6, 8F, 17.5F, 12F, 16F, 18.8F, 26.2984F, 24.006F, 18.8F);
        addLeg(root.getChild("leg_l_b2_upper"), root.getChild("leg_l_b2_upper").getChild("leg_l_b2_lower"), false, 7, 8F, 17.5F, -12F, 16F, 18.8F, -26.2984F, 24.006F, 18.8F);
        // Bite animation: the upper lip/palate/teeth and the lower lip/chin/tongue
        // close together, while the car body stays put (no lunge or per-part tilt,
        // which used to make the front face slide apart). The mouth corners
        // (lip_outer_0/11, lip_inner_0/7) stay fixed so the lip ring pinches shut.
        this.upperJaw.add(root.getChild("mouth_palate"));
        for (int i = 0; i < 8; i++) {
            this.upperJaw.add(root.getChild("fang_top_" + i));
        }
        for (int i = 1; i <= 10; i++) {
            this.upperJaw.add(root.getChild("lip_outer_" + i));
        }
        for (int i = 1; i <= 6; i++) {
            this.upperJaw.add(root.getChild("lip_inner_" + i));
        }
        this.lowerJaw.add(root.getChild("jaw_chin"));
        for (int i = 0; i < 8; i++) {
            this.lowerJaw.add(root.getChild("fang_bottom_" + i));
        }
        for (int i = 12; i <= 21; i++) {
            this.lowerJaw.add(root.getChild("lip_outer_" + i));
        }
        for (int i = 8; i <= 13; i++) {
            this.lowerJaw.add(root.getChild("lip_inner_" + i));
        }
        this.lowerJaw.add(root.getChild("tongue_root"));
        this.lowerJaw.add(root.getChild("tongue_seg_0"));
        this.lowerJaw.add(root.getChild("tongue_seg_1"));
        this.lowerJaw.add(root.getChild("tongue_seg_2"));
        this.lowerJaw.add(root.getChild("tongue_tip"));
        finishSetup();
    }

    /** The car does not slide its whole body forward when biting. */
    @Override
    protected float attackLunge() {
        return 0.0F;
    }

    /** No per-part body tilt: the bite is animated by closing the jaws instead. */
    @Override
    protected float biteTilt() {
        return 0.0F;
    }

    @Override
    public void setupAnim(DevourerRenderState state) {
        super.setupAnim(state);
        float attack = Math.max(0.0F, Math.min(1.0F, state.attackProgress));
        float bite = (float) Math.sin(attack * Math.PI);
        if (bite <= 1.0E-4F) {
            return;
        }
        float upperDrop = bite * 1.6F;
        float lowerRise = bite * 1.2F;
        for (ModelPart part : this.upperJaw) {
            part.y += upperDrop;
        }
        for (ModelPart part : this.lowerJaw) {
            part.y -= lowerRise;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("leg_r_f1_upper", CubeListBuilder.create().texOffs(0, 896).addBox(0F, -1.6F, -1.6F, 8F, 3.2F, 3.2F), PartPose.offsetAndRotation(12F, 16F, -14.8F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_f1_lower", CubeListBuilder.create().texOffs(0, 960).addBox(0F, -1.35F, -1.35F, 17.5F, 2.7F, 2.7F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_f1_upper", CubeListBuilder.create().texOffs(0, 896).addBox(-8F, -1.6F, -1.6F, 8F, 3.2F, 3.2F), PartPose.offsetAndRotation(-12F, 16F, -14.8F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_f1_lower", CubeListBuilder.create().texOffs(0, 960).addBox(-17.5F, -1.35F, -1.35F, 17.5F, 2.7F, 2.7F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_f2_upper", CubeListBuilder.create().texOffs(0, 896).addBox(0F, -1.6F, -1.6F, 8F, 3.2F, 3.2F), PartPose.offsetAndRotation(12F, 16F, -4.6F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_f2_lower", CubeListBuilder.create().texOffs(0, 960).addBox(0F, -1.35F, -1.35F, 17.5F, 2.7F, 2.7F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_f2_upper", CubeListBuilder.create().texOffs(0, 896).addBox(-8F, -1.6F, -1.6F, 8F, 3.2F, 3.2F), PartPose.offsetAndRotation(-12F, 16F, -4.6F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_f2_lower", CubeListBuilder.create().texOffs(0, 960).addBox(-17.5F, -1.35F, -1.35F, 17.5F, 2.7F, 2.7F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_b1_upper", CubeListBuilder.create().texOffs(0, 896).addBox(0F, -1.6F, -1.6F, 8F, 3.2F, 3.2F), PartPose.offsetAndRotation(12F, 16F, 6.6F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_b1_lower", CubeListBuilder.create().texOffs(0, 960).addBox(0F, -1.35F, -1.35F, 17.5F, 2.7F, 2.7F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_b1_upper", CubeListBuilder.create().texOffs(0, 896).addBox(-8F, -1.6F, -1.6F, 8F, 3.2F, 3.2F), PartPose.offsetAndRotation(-12F, 16F, 6.6F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_b1_lower", CubeListBuilder.create().texOffs(0, 960).addBox(-17.5F, -1.35F, -1.35F, 17.5F, 2.7F, 2.7F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_b2_upper", CubeListBuilder.create().texOffs(0, 896).addBox(0F, -1.6F, -1.6F, 8F, 3.2F, 3.2F), PartPose.offsetAndRotation(12F, 16F, 18.8F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_b2_lower", CubeListBuilder.create().texOffs(0, 960).addBox(0F, -1.35F, -1.35F, 17.5F, 2.7F, 2.7F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_b2_upper", CubeListBuilder.create().texOffs(0, 896).addBox(-8F, -1.6F, -1.6F, 8F, 3.2F, 3.2F), PartPose.offsetAndRotation(-12F, 16F, 18.8F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_b2_lower", CubeListBuilder.create().texOffs(0, 960).addBox(-17.5F, -1.35F, -1.35F, 17.5F, 2.7F, 2.7F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("wheel_front_r_tire_mid", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -3.3F, -3.55F, 1.8F, 6.6F, 7.1F), PartPose.offsetAndRotation(14.05F, 19.55F, -13.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_front_r_tire_top", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -0.4F, -2.55F, 1.8F, 0.8F, 5.1F), PartPose.offsetAndRotation(14.05F, 15.85F, -13.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_front_r_tire_bottom", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -0.4F, -2.55F, 1.8F, 0.8F, 5.1F), PartPose.offsetAndRotation(14.05F, 23.25F, -13.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_front_r_rim_plate", CubeListBuilder.create().texOffs(0, 384).addBox(-0.105F, -1.85F, -1.9F, 0.21F, 3.7F, 3.8F), PartPose.offsetAndRotation(15.055F, 19.55F, -13.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_rear_r_tire_mid", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -3.3F, -3.55F, 1.8F, 6.6F, 7.1F), PartPose.offsetAndRotation(14.05F, 19.55F, 19.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_rear_r_tire_top", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -0.4F, -2.55F, 1.8F, 0.8F, 5.1F), PartPose.offsetAndRotation(14.05F, 15.85F, 19.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_rear_r_tire_bottom", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -0.4F, -2.55F, 1.8F, 0.8F, 5.1F), PartPose.offsetAndRotation(14.05F, 23.25F, 19.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_rear_r_rim_plate", CubeListBuilder.create().texOffs(0, 384).addBox(-0.105F, -1.85F, -1.9F, 0.21F, 3.7F, 3.8F), PartPose.offsetAndRotation(15.055F, 19.55F, 19.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_front_l_tire_mid", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -3.3F, -3.55F, 1.8F, 6.6F, 7.1F), PartPose.offsetAndRotation(-14.05F, 19.55F, -13.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_front_l_tire_top", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -0.4F, -2.55F, 1.8F, 0.8F, 5.1F), PartPose.offsetAndRotation(-14.05F, 15.85F, -13.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_front_l_tire_bottom", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -0.4F, -2.55F, 1.8F, 0.8F, 5.1F), PartPose.offsetAndRotation(-14.05F, 23.25F, -13.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_front_l_rim_plate", CubeListBuilder.create().texOffs(0, 384).addBox(-0.105F, -1.85F, -1.9F, 0.21F, 3.7F, 3.8F), PartPose.offsetAndRotation(-15.055F, 19.55F, -13.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_rear_l_tire_mid", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -3.3F, -3.55F, 1.8F, 6.6F, 7.1F), PartPose.offsetAndRotation(-14.05F, 19.55F, 19.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_rear_l_tire_top", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -0.4F, -2.55F, 1.8F, 0.8F, 5.1F), PartPose.offsetAndRotation(-14.05F, 15.85F, 19.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_rear_l_tire_bottom", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -0.4F, -2.55F, 1.8F, 0.8F, 5.1F), PartPose.offsetAndRotation(-14.05F, 23.25F, 19.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_rear_l_rim_plate", CubeListBuilder.create().texOffs(0, 384).addBox(-0.105F, -1.85F, -1.9F, 0.21F, 3.7F, 3.8F), PartPose.offsetAndRotation(-15.055F, 19.55F, 19.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("underbody", CubeListBuilder.create().texOffs(0, 192).addBox(-12.55F, -0.775F, -23.4962F, 25.1F, 1.55F, 46.9925F), PartPose.offsetAndRotation(0F, 18.075F, 3.9447F, 0F, 0F, 0F));
        root.addOrReplaceChild("body_lower", CubeListBuilder.create().texOffs(0, 128).addBox(-13.35F, -1.15F, -24.1533F, 26.7F, 2.3F, 48.3066F), PartPose.offsetAndRotation(0F, 16.35F, 4.0467F, 0F, 0F, 0F));
        root.addOrReplaceChild("body_mid", CubeListBuilder.create().texOffs(0, 0).addBox(-13.55F, -1.775F, -24.3041F, 27.1F, 3.55F, 48.6082F), PartPose.offsetAndRotation(0F, 13.425F, 4.0741F, 0F, 0F, 0F));
        root.addOrReplaceChild("body_beltline", CubeListBuilder.create().texOffs(0, 128).addBox(-13.7F, -0.2F, -24.2287F, 27.4F, 0.4F, 48.4574F), PartPose.offsetAndRotation(0F, 11.65F, 4.0604F, 0F, 0F, 0F));
        root.addOrReplaceChild("rocker_strip", CubeListBuilder.create().texOffs(0, 192).addBox(-13.62F, -0.275F, -7.5372F, 27.24F, 0.55F, 15.0743F), PartPose.offsetAndRotation(0F, 17.625F, 0.0737F, 0F, 0F, 0F));
        root.addOrReplaceChild("fender_front_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.85F, -2.05F, -7.1525F, 1.7F, 4.1F, 14.305F), PartPose.offsetAndRotation(14.3F, 13.4F, -14.1225F, 0F, 0F, 0F));
        root.addOrReplaceChild("fender_front_lip_r", CubeListBuilder.create().texOffs(0, 128).addBox(-0.835F, -0.25F, -6.8791F, 1.67F, 0.5F, 13.7583F), PartPose.offsetAndRotation(14.385F, 15.5F, -14.0959F, 0F, 0F, 0F));
        root.addOrReplaceChild("fender_rear_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.85F, -2.05F, -11.1731F, 1.7F, 4.1F, 22.3462F), PartPose.offsetAndRotation(14.3F, 13.4F, 17.8289F, 0F, 0F, 0F));
        root.addOrReplaceChild("fender_rear_lip_r", CubeListBuilder.create().texOffs(0, 128).addBox(-0.835F, -0.25F, -10.8584F, 1.67F, 0.5F, 21.7169F), PartPose.offsetAndRotation(14.385F, 15.5F, 17.7871F, 0F, 0F, 0F));
        root.addOrReplaceChild("fender_front_l", CubeListBuilder.create().texOffs(0, 0).addBox(-0.85F, -2.05F, -7.1525F, 1.7F, 4.1F, 14.305F), PartPose.offsetAndRotation(-14.3F, 13.4F, -14.1225F, 0F, 0F, 0F));
        root.addOrReplaceChild("fender_front_lip_l", CubeListBuilder.create().texOffs(0, 128).addBox(-0.835F, -0.25F, -6.8791F, 1.67F, 0.5F, 13.7583F), PartPose.offsetAndRotation(-14.385F, 15.5F, -14.0959F, 0F, 0F, 0F));
        root.addOrReplaceChild("fender_rear_l", CubeListBuilder.create().texOffs(0, 0).addBox(-0.85F, -2.05F, -11.1731F, 1.7F, 4.1F, 22.3462F), PartPose.offsetAndRotation(-14.3F, 13.4F, 17.8289F, 0F, 0F, 0F));
        root.addOrReplaceChild("fender_rear_lip_l", CubeListBuilder.create().texOffs(0, 128).addBox(-0.835F, -0.25F, -10.8584F, 1.67F, 0.5F, 21.7169F), PartPose.offsetAndRotation(-14.385F, 15.5F, 17.7871F, 0F, 0F, 0F));
        root.addOrReplaceChild("hood_main", CubeListBuilder.create().texOffs(0, 0).addBox(-12.35F, -0.55F, -6.902F, 24.7F, 1.1F, 13.8039F), PartPose.offsetAndRotation(0F, 11.1F, -13.143F, 0F, 0F, 0F));
        root.addOrReplaceChild("hood_front_lip", CubeListBuilder.create().texOffs(0, 0).addBox(-12.7F, -0.65F, -0.5242F, 25.4F, 1.3F, 1.0485F), PartPose.offsetAndRotation(0F, 11.15F, -20.0758F, 0F, 0F, 0F));
        root.addOrReplaceChild("hood_center_bulge", CubeListBuilder.create().texOffs(0, 64).addBox(-4.6F, -0.25F, -6.3216F, 9.2F, 0.5F, 12.6432F), PartPose.offsetAndRotation(0F, 10.3F, -13.0449F, 0F, 0F, 0F));
        root.addOrReplaceChild("cowl_vent", CubeListBuilder.create().texOffs(0, 448).addBox(-10.1F, -0.15F, -0.4262F, 20.2F, 0.3F, 0.8524F), PartPose.offsetAndRotation(0F, 10.5F, -6.6672F, 0F, 0F, 0F));
        root.addOrReplaceChild("cabin_base", CubeListBuilder.create().texOffs(0, 128).addBox(-10.9F, -0.625F, -10.3534F, 21.8F, 1.25F, 20.7067F), PartPose.offsetAndRotation(0F, 10.975F, 3.8559F, 0F, 0F, 0F));
        root.addOrReplaceChild("windshield_frame", CubeListBuilder.create().texOffs(0, 448).addBox(-9.9F, -4.1606F, -0.325F, 19.8F, 8.3212F, 0.65F), PartPose.offsetAndRotation(0F, 6.988F, -5.2151F, -0.4367F, 0F, 0F));
        root.addOrReplaceChild("windshield_glass", CubeListBuilder.create().texOffs(0, 256).addBox(-9.2F, -3.5232F, -0.175F, 18.4F, 7.0464F, 0.35F), PartPose.offsetAndRotation(0F, 6.8438F, -5.6867F, -0.4213F, 0F, 0F));
        root.addOrReplaceChild("a_pillar_r", CubeListBuilder.create().texOffs(0, 128).addBox(-0.525F, -4.1804F, -0.575F, 1.05F, 8.3608F, 1.15F), PartPose.offsetAndRotation(10.05F, 6.8931F, -5.515F, -0.4337F, 0F, 0F));
        root.addOrReplaceChild("a_pillar_l", CubeListBuilder.create().texOffs(0, 128).addBox(-0.525F, -4.1804F, -0.575F, 1.05F, 8.3608F, 1.15F), PartPose.offsetAndRotation(-10.05F, 6.8931F, -5.515F, -0.4337F, 0F, 0F));
        root.addOrReplaceChild("cabin_wall_r", CubeListBuilder.create().texOffs(0, 128).addBox(-0.5F, -3.45F, -8.5953F, 1F, 6.9F, 17.1907F), PartPose.offsetAndRotation(10.35F, 7F, 3.9954F, 0F, 0F, 0F));
        root.addOrReplaceChild("side_window_front_frame_r", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1F, -2.75F, -3.8202F, 0.2F, 5.5F, 7.6403F), PartPose.offsetAndRotation(10.88F, 6.9F, 0.0388F, 0F, 0F, 0F));
        root.addOrReplaceChild("side_window_front_r", CubeListBuilder.create().texOffs(0, 320).addBox(-0.07F, -2.35F, -3.2062F, 0.14F, 4.7F, 6.4124F), PartPose.offsetAndRotation(11.01F, 6.9F, 0.107F, 0F, 0F, 0F));
        root.addOrReplaceChild("side_window_rear_frame_r", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1F, -2.5F, -3.6837F, 0.2F, 5F, 7.3674F), PartPose.offsetAndRotation(10.88F, 6.95F, 8.0884F, 0F, 0F, 0F));
        root.addOrReplaceChild("side_window_rear_r", CubeListBuilder.create().texOffs(0, 320).addBox(-0.07F, -2.1F, -3.1039F, 0.14F, 4.2F, 6.2078F), PartPose.offsetAndRotation(11.01F, 6.95F, 8.1225F, 0F, 0F, 0F));
        root.addOrReplaceChild("b_pillar_r", CubeListBuilder.create().texOffs(0, 128).addBox(-0.13F, -3.2F, -0.3138F, 0.26F, 6.4F, 0.6276F), PartPose.offsetAndRotation(10.99F, 7.05F, 4.1318F, 0F, 0F, 0F));
        root.addOrReplaceChild("belt_trim_r", CubeListBuilder.create().texOffs(0, 384).addBox(-0.095F, -0.275F, -8.2543F, 0.19F, 0.55F, 16.5085F), PartPose.offsetAndRotation(11.045F, 10.025F, 3.9954F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_rail_r", CubeListBuilder.create().texOffs(0, 448).addBox(-0.3F, -0.4F, -8.2543F, 0.6F, 0.8F, 16.5085F), PartPose.offsetAndRotation(9.65F, 3.25F, 3.9954F, 0F, 0F, 0F));
        root.addOrReplaceChild("mirror_shell_r", CubeListBuilder.create().texOffs(0, 448).addBox(-0.7F, -0.9F, -0.4872F, 1.4F, 1.8F, 0.9744F), PartPose.offsetAndRotation(11.65F, 8.8F, -5.0872F, 0F, 0F, 0F));
        root.addOrReplaceChild("cabin_wall_l", CubeListBuilder.create().texOffs(0, 128).addBox(-0.5F, -3.45F, -8.5953F, 1F, 6.9F, 17.1907F), PartPose.offsetAndRotation(-10.35F, 7F, 3.9954F, 0F, 0F, 0F));
        root.addOrReplaceChild("side_window_front_frame_l", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1F, -2.75F, -3.8202F, 0.2F, 5.5F, 7.6403F), PartPose.offsetAndRotation(-10.88F, 6.9F, 0.0388F, 0F, 0F, 0F));
        root.addOrReplaceChild("side_window_front_l", CubeListBuilder.create().texOffs(0, 320).addBox(-0.07F, -2.35F, -3.2062F, 0.14F, 4.7F, 6.4124F), PartPose.offsetAndRotation(-11.01F, 6.9F, 0.107F, 0F, 0F, 0F));
        root.addOrReplaceChild("side_window_rear_frame_l", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1F, -2.5F, -3.6837F, 0.2F, 5F, 7.3674F), PartPose.offsetAndRotation(-10.88F, 6.95F, 8.0884F, 0F, 0F, 0F));
        root.addOrReplaceChild("side_window_rear_l", CubeListBuilder.create().texOffs(0, 320).addBox(-0.07F, -2.1F, -3.1039F, 0.14F, 4.2F, 6.2078F), PartPose.offsetAndRotation(-11.01F, 6.95F, 8.1225F, 0F, 0F, 0F));
        root.addOrReplaceChild("b_pillar_l", CubeListBuilder.create().texOffs(0, 128).addBox(-0.13F, -3.2F, -0.3138F, 0.26F, 6.4F, 0.6276F), PartPose.offsetAndRotation(-10.99F, 7.05F, 4.1318F, 0F, 0F, 0F));
        root.addOrReplaceChild("belt_trim_l", CubeListBuilder.create().texOffs(0, 384).addBox(-0.095F, -0.275F, -8.2543F, 0.19F, 0.55F, 16.5085F), PartPose.offsetAndRotation(-11.045F, 10.025F, 3.9954F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_rail_l", CubeListBuilder.create().texOffs(0, 448).addBox(-0.3F, -0.4F, -8.2543F, 0.6F, 0.8F, 16.5085F), PartPose.offsetAndRotation(-9.65F, 3.25F, 3.9954F, 0F, 0F, 0F));
        root.addOrReplaceChild("mirror_shell_l", CubeListBuilder.create().texOffs(0, 448).addBox(-0.7F, -0.9F, -0.4872F, 1.4F, 1.8F, 0.9744F), PartPose.offsetAndRotation(-11.65F, 8.8F, -5.0872F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_main", CubeListBuilder.create().texOffs(0, 128).addBox(-9.95F, -0.7F, -8.8F, 19.9F, 1.4F, 17.6F), PartPose.offsetAndRotation(0F, 2.95F, 4.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_crown", CubeListBuilder.create().texOffs(0, 0).addBox(-8.6F, -0.3F, -7.9132F, 17.2F, 0.6F, 15.8264F), PartPose.offsetAndRotation(0F, 1.95F, 4.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_front_brow", CubeListBuilder.create().texOffs(0, 128).addBox(-9.6F, -0.375F, -0.3928F, 19.2F, 0.75F, 0.7857F), PartPose.offsetAndRotation(0F, 3.475F, -4.72F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_rear_brow", CubeListBuilder.create().texOffs(0, 128).addBox(-9.6F, -0.375F, -0.4581F, 19.2F, 0.75F, 0.9163F), PartPose.offsetAndRotation(0F, 3.475F, 12.8442F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_window_frame", CubeListBuilder.create().texOffs(0, 448).addBox(-8.95F, -3.5771F, -0.325F, 17.9F, 7.1541F, 0.65F), PartPose.offsetAndRotation(0F, 6.7103F, 14.2727F, 0.5238F, 0F, 0F));
        root.addOrReplaceChild("rear_window_glass", CubeListBuilder.create().texOffs(0, 320).addBox(-8.35F, -2.8915F, -0.16F, 16.7F, 5.783F, 0.32F), PartPose.offsetAndRotation(0F, 6.8533F, 13.7271F, 0.4933F, 0F, 0F));
        root.addOrReplaceChild("c_pillar_r_mid", CubeListBuilder.create().texOffs(0, 128).addBox(-0.55F, -1.3F, -0.7643F, 1.1F, 2.6F, 1.5287F), PartPose.offsetAndRotation(8.95F, 8.4F, 13.0822F, 0F, 0F, 0F));
        root.addOrReplaceChild("c_pillar_r_top", CubeListBuilder.create().texOffs(0, 128).addBox(-0.55F, -1.625F, -1.0574F, 1.1F, 3.25F, 2.1147F), PartPose.offsetAndRotation(8.95F, 5.475F, 11.6698F, 0F, 0F, 0F));
        root.addOrReplaceChild("c_pillar_l_mid", CubeListBuilder.create().texOffs(0, 128).addBox(-0.55F, -1.3F, -0.7643F, 1.1F, 2.6F, 1.5287F), PartPose.offsetAndRotation(-8.95F, 8.4F, 13.0822F, 0F, 0F, 0F));
        root.addOrReplaceChild("c_pillar_l_top", CubeListBuilder.create().texOffs(0, 128).addBox(-0.55F, -1.625F, -1.0574F, 1.1F, 3.25F, 2.1147F), PartPose.offsetAndRotation(-8.95F, 5.475F, 11.6698F, 0F, 0F, 0F));
        root.addOrReplaceChild("trunk_main", CubeListBuilder.create().texOffs(0, 0).addBox(-12.5F, -0.525F, -7.3884F, 25F, 1.05F, 14.7767F), PartPose.offsetAndRotation(0F, 11.075F, 20.8116F, 0F, 0F, 0F));
        root.addOrReplaceChild("trunk_spoiler_lip", CubeListBuilder.create().texOffs(0, 128).addBox(-12.7F, -0.325F, -1.3168F, 25.4F, 0.65F, 2.6335F), PartPose.offsetAndRotation(0F, 10.325F, 27.2397F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_panel", CubeListBuilder.create().texOffs(0, 128).addBox(-13.2F, -1.9F, -0.3297F, 26.4F, 3.8F, 0.6594F), PartPose.offsetAndRotation(0F, 13.4F, 28.5832F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_taillight_l_panel", CubeListBuilder.create().texOffs(0, 448).addBox(-3.3F, -1F, -0.2852F, 6.6F, 2F, 0.5703F), PartPose.offsetAndRotation(-9.7F, 13.3F, 29.1089F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_taillight_r_panel", CubeListBuilder.create().texOffs(0, 448).addBox(-3.3F, -1F, -0.2852F, 6.6F, 2F, 0.5703F), PartPose.offsetAndRotation(9.7F, 13.3F, 29.1089F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_taillight_l_a", CubeListBuilder.create().texOffs(0, 640).addBox(-2.95F, -0.265F, -0.1782F, 5.9F, 0.53F, 0.3564F), PartPose.offsetAndRotation(-9.7F, 12.785F, 29.501F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_taillight_l_b", CubeListBuilder.create().texOffs(0, 640).addBox(-2.95F, -0.265F, -0.1782F, 5.9F, 0.53F, 0.3564F), PartPose.offsetAndRotation(-9.7F, 13.615F, 29.501F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_taillight_r_a", CubeListBuilder.create().texOffs(0, 640).addBox(-2.95F, -0.265F, -0.1782F, 5.9F, 0.53F, 0.3564F), PartPose.offsetAndRotation(9.7F, 12.785F, 29.501F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_taillight_r_b", CubeListBuilder.create().texOffs(0, 640).addBox(-2.95F, -0.265F, -0.1782F, 5.9F, 0.53F, 0.3564F), PartPose.offsetAndRotation(9.7F, 13.615F, 29.501F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_bumper_bar", CubeListBuilder.create().texOffs(0, 384).addBox(-13.65F, -0.85F, -0.8779F, 27.3F, 1.7F, 1.7558F), PartPose.offsetAndRotation(0F, 16.5F, 28.9261F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_bumper_rubber", CubeListBuilder.create().texOffs(0, 448).addBox(-10.4F, -0.35F, -0.1426F, 20.8F, 0.7F, 0.2852F), PartPose.offsetAndRotation(0F, 16.5F, 29.8574F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_plate_frame", CubeListBuilder.create().texOffs(0, 448).addBox(-2.6F, -0.9F, -0.3386F, 5.2F, 1.8F, 0.6772F), PartPose.offsetAndRotation(0F, 14.55F, 29.1624F, 0F, 0F, 0F));
        root.addOrReplaceChild("rear_plate", CubeListBuilder.create().texOffs(0, 768).addBox(-2.25F, -0.67F, -0.1248F, 4.5F, 1.34F, 0.2495F), PartPose.offsetAndRotation(0F, 14.55F, 29.5723F, 0F, 0F, 0F));
        root.addOrReplaceChild("exhaust_r", CubeListBuilder.create().texOffs(0, 448).addBox(-0.65F, -0.45F, -2.0809F, 1.3F, 0.9F, 4.1619F), PartPose.offsetAndRotation(4.95F, 18.5F, 28.3074F, 0F, 0F, 0F));
        root.addOrReplaceChild("exhaust_l", CubeListBuilder.create().texOffs(0, 448).addBox(-0.65F, -0.45F, -2.0809F, 1.3F, 0.9F, 4.1619F), PartPose.offsetAndRotation(-4.95F, 18.5F, 28.3074F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_r_housing_h", CubeListBuilder.create().texOffs(0, 448).addBox(-2.1F, -1.35F, -0.7059F, 4.2F, 2.7F, 1.4117F), PartPose.offsetAndRotation(11.75F, 11.25F, -20.6891F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_r_housing_v", CubeListBuilder.create().texOffs(0, 448).addBox(-1.35F, -2.1F, -0.7059F, 2.7F, 4.2F, 1.4117F), PartPose.offsetAndRotation(11.75F, 11.25F, -20.6891F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_r_lens_h", CubeListBuilder.create().texOffs(0, 832).addBox(-1.42F, -0.88F, -0.165F, 2.84F, 1.76F, 0.33F), PartPose.offsetAndRotation(11.75F, 11.25F, -21.74F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_r_lens_v", CubeListBuilder.create().texOffs(0, 832).addBox(-0.88F, -1.42F, -0.165F, 1.76F, 2.84F, 0.33F), PartPose.offsetAndRotation(11.75F, 11.25F, -21.74F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_r_core", CubeListBuilder.create().texOffs(0, 768).addBox(-0.62F, -0.62F, -0.0975F, 1.24F, 1.24F, 0.195F), PartPose.offsetAndRotation(11.75F, 11.25F, -21.9425F, 0F, 0F, 0F));
        root.addOrReplaceChild("indicator_r_red", CubeListBuilder.create().texOffs(0, 640).addBox(-0.52F, -0.7F, -0.2517F, 1.04F, 1.4F, 0.5034F), PartPose.offsetAndRotation(13.35F, 14.25F, -20.5433F, 0F, 0F, 0F));
        root.addOrReplaceChild("indicator_r_clear", CubeListBuilder.create().texOffs(0, 768).addBox(-0.52F, -0.315F, -0.2244F, 1.04F, 0.63F, 0.4487F), PartPose.offsetAndRotation(13.35F, 13.165F, -20.5406F, 0F, 0F, 0F));
        root.addOrReplaceChild("bumper_pod_r", CubeListBuilder.create().texOffs(0, 384).addBox(-2.75F, -0.975F, -1.1817F, 5.5F, 1.95F, 2.3634F), PartPose.offsetAndRotation(12.5F, 18.875F, -20.9183F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_l_housing_h", CubeListBuilder.create().texOffs(0, 448).addBox(-2.1F, -1.35F, -0.7059F, 4.2F, 2.7F, 1.4117F), PartPose.offsetAndRotation(-11.75F, 11.25F, -20.6891F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_l_housing_v", CubeListBuilder.create().texOffs(0, 448).addBox(-1.35F, -2.1F, -0.7059F, 2.7F, 4.2F, 1.4117F), PartPose.offsetAndRotation(-11.75F, 11.25F, -20.6891F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_l_lens_h", CubeListBuilder.create().texOffs(0, 832).addBox(-1.42F, -0.88F, -0.165F, 2.84F, 1.76F, 0.33F), PartPose.offsetAndRotation(-11.75F, 11.25F, -21.74F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_l_lens_v", CubeListBuilder.create().texOffs(0, 832).addBox(-0.88F, -1.42F, -0.165F, 1.76F, 2.84F, 0.33F), PartPose.offsetAndRotation(-11.75F, 11.25F, -21.74F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_l_core", CubeListBuilder.create().texOffs(0, 768).addBox(-0.62F, -0.62F, -0.0975F, 1.24F, 1.24F, 0.195F), PartPose.offsetAndRotation(-11.75F, 11.25F, -21.9425F, 0F, 0F, 0F));
        root.addOrReplaceChild("indicator_l_red", CubeListBuilder.create().texOffs(0, 640).addBox(-0.52F, -0.7F, -0.2517F, 1.04F, 1.4F, 0.5034F), PartPose.offsetAndRotation(-13.35F, 14.25F, -20.5433F, 0F, 0F, 0F));
        root.addOrReplaceChild("indicator_l_clear", CubeListBuilder.create().texOffs(0, 768).addBox(-0.52F, -0.315F, -0.2244F, 1.04F, 0.63F, 0.4487F), PartPose.offsetAndRotation(-13.35F, 13.165F, -20.5406F, 0F, 0F, 0F));
        root.addOrReplaceChild("bumper_pod_l", CubeListBuilder.create().texOffs(0, 384).addBox(-2.75F, -0.975F, -1.1817F, 5.5F, 1.95F, 2.3634F), PartPose.offsetAndRotation(-12.5F, 18.875F, -20.9183F, 0F, 0F, 0F));
        root.addOrReplaceChild("mouth_back", CubeListBuilder.create().texOffs(0, 512).addBox(-8.35F, -4.45F, -0.525F, 16.7F, 8.9F, 1.05F), PartPose.offsetAndRotation(0F, 15.5F, -21.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("mouth_throat", CubeListBuilder.create().texOffs(0, 320).addBox(-5.6F, -3.2F, -0.4875F, 11.2F, 6.4F, 0.975F), PartPose.offsetAndRotation(0F, 15.6F, -21.0875F, 0F, 0F, 0F));
        root.addOrReplaceChild("mouth_palate", CubeListBuilder.create().texOffs(0, 576).addBox(-6.4F, -0.55F, -0.4875F, 12.8F, 1.1F, 0.975F), PartPose.offsetAndRotation(0F, 12.2F, -22.2125F, 0F, 0F, 0F));
        root.addOrReplaceChild("lip_outer_0", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(9.35F, 15.55F, -23.6F, 0F, 0F, -1.5708F));
        root.addOrReplaceChild("lip_outer_1", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(8.9713F, 14.1554F, -23.6F, 0F, 0F, -2.0772F));
        root.addOrReplaceChild("lip_outer_2", CubeListBuilder.create().texOffs(0, 960).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(7.8657F, 12.8738F, -23.6F, 0F, 0F, -2.4525F));
        root.addOrReplaceChild("lip_outer_3", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(6.123F, 11.809F, -23.6F, 0F, 0F, -2.7115F));
        root.addOrReplaceChild("lip_outer_4", CubeListBuilder.create().texOffs(0, 192).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(3.8841F, 11.0473F, -23.6F, 0F, 0F, -2.9044F));
        root.addOrReplaceChild("lip_outer_5", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(1.3306F, 10.6504F, -23.6F, 0F, 0F, -3.0656F));
        root.addOrReplaceChild("lip_outer_6", CubeListBuilder.create().texOffs(0, 960).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-1.3306F, 10.6504F, -23.6F, 0F, 0F, 3.0656F));
        root.addOrReplaceChild("lip_outer_7", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-3.8841F, 11.0473F, -23.6F, 0F, 0F, 2.9044F));
        root.addOrReplaceChild("lip_outer_8", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2782F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-6.123F, 11.809F, -23.6F, 0F, 0F, 2.7115F));
        root.addOrReplaceChild("lip_outer_9", CubeListBuilder.create().texOffs(0, 960).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-7.8657F, 12.8738F, -23.6F, 0F, 0F, 2.4525F));
        root.addOrReplaceChild("lip_outer_10", CubeListBuilder.create().texOffs(0, 192).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-8.9713F, 14.1554F, -23.6F, 0F, 0F, 2.0772F));
        root.addOrReplaceChild("lip_outer_11", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-9.35F, 15.55F, -23.6F, 0F, 0F, 1.5708F));
        root.addOrReplaceChild("lip_outer_12", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-8.9713F, 16.9446F, -23.6F, 0F, 0F, 1.0644F));
        root.addOrReplaceChild("lip_outer_13", CubeListBuilder.create().texOffs(0, 960).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-7.8657F, 18.2262F, -23.6F, 0F, 0F, 0.6891F));
        root.addOrReplaceChild("lip_outer_14", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2782F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-6.123F, 19.291F, -23.6F, 0F, 0F, 0.4301F));
        root.addOrReplaceChild("lip_outer_15", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-3.8841F, 20.0527F, -23.6F, 0F, 0F, 0.2372F));
        root.addOrReplaceChild("lip_outer_16", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(-1.3306F, 20.4496F, -23.6F, 0F, 0F, 0.076F));
        root.addOrReplaceChild("lip_outer_17", CubeListBuilder.create().texOffs(0, 960).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(1.3306F, 20.4496F, -23.6F, 0F, 0F, -0.076F));
        root.addOrReplaceChild("lip_outer_18", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(3.8841F, 20.0527F, -23.6F, 0F, 0F, -0.2372F));
        root.addOrReplaceChild("lip_outer_19", CubeListBuilder.create().texOffs(0, 192).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(6.123F, 19.291F, -23.6F, 0F, 0F, -0.4301F));
        root.addOrReplaceChild("lip_outer_20", CubeListBuilder.create().texOffs(0, 576).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(7.8657F, 18.2262F, -23.6F, 0F, 0F, -0.6891F));
        root.addOrReplaceChild("lip_outer_21", CubeListBuilder.create().texOffs(0, 960).addBox(-1.2783F, -0.69F, -1.2F, 2.5565F, 1.38F, 2.4F), PartPose.offsetAndRotation(8.9713F, 16.9446F, -23.6F, 0F, 0F, -1.0644F));
        root.addOrReplaceChild("lip_inner_0", CubeListBuilder.create().texOffs(0, 576).addBox(-1.7045F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(8.3083F, 15.1357F, -23.075F, 0F, 0F, -1.77F));
        root.addOrReplaceChild("lip_inner_1", CubeListBuilder.create().texOffs(0, 640).addBox(-1.7046F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(7.1238F, 13.3851F, -23.075F, 0F, 0F, -2.4591F));
        root.addOrReplaceChild("lip_inner_2", CubeListBuilder.create().texOffs(0, 576).addBox(-1.7045F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(4.5284F, 12.0633F, -23.075F, 0F, 0F, -2.8312F));
        root.addOrReplaceChild("lip_inner_3", CubeListBuilder.create().texOffs(0, 576).addBox(-1.7046F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(1.0361F, 11.4321F, -23.075F, 0F, 0F, -3.0795F));
        root.addOrReplaceChild("lip_inner_4", CubeListBuilder.create().texOffs(0, 640).addBox(-1.7045F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(-2.6615F, 11.6165F, -23.075F, 0F, 0F, 2.976F));
        root.addOrReplaceChild("lip_inner_5", CubeListBuilder.create().texOffs(0, 576).addBox(-1.7045F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(-5.8319F, 12.5799F, -23.075F, 0F, 0F, 2.69F));
        root.addOrReplaceChild("lip_inner_6", CubeListBuilder.create().texOffs(0, 576).addBox(-1.7045F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(-7.8472F, 14.1317F, -23.075F, 0F, 0F, 2.2025F));
        root.addOrReplaceChild("lip_inner_7", CubeListBuilder.create().texOffs(0, 640).addBox(-1.7045F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(-8.3083F, 15.9643F, -23.075F, 0F, 0F, 1.3716F));
        root.addOrReplaceChild("lip_inner_8", CubeListBuilder.create().texOffs(0, 576).addBox(-1.7045F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(-7.1238F, 17.7149F, -23.075F, 0F, 0F, 0.6825F));
        root.addOrReplaceChild("lip_inner_9", CubeListBuilder.create().texOffs(0, 640).addBox(-1.7046F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(-4.5284F, 19.0367F, -23.075F, 0F, 0F, 0.3104F));
        root.addOrReplaceChild("lip_inner_10", CubeListBuilder.create().texOffs(0, 576).addBox(-1.7046F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(-1.0361F, 19.6679F, -23.075F, 0F, 0F, 0.0621F));
        root.addOrReplaceChild("lip_inner_11", CubeListBuilder.create().texOffs(0, 576).addBox(-1.7046F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(2.6615F, 19.4836F, -23.075F, 0F, 0F, -0.1656F));
        root.addOrReplaceChild("lip_inner_12", CubeListBuilder.create().texOffs(0, 640).addBox(-1.7046F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(5.8319F, 18.5201F, -23.075F, 0F, 0F, -0.4516F));
        root.addOrReplaceChild("lip_inner_13", CubeListBuilder.create().texOffs(0, 576).addBox(-1.7046F, -0.475F, -1.05F, 3.4091F, 0.95F, 2.1F), PartPose.offsetAndRotation(7.8472F, 16.9683F, -23.075F, 0F, 0F, -0.9391F));
        root.addOrReplaceChild("jaw_chin", CubeListBuilder.create().texOffs(0, 576).addBox(-6.2F, -0.39F, -1.0125F, 12.4F, 0.78F, 2.025F), PartPose.offsetAndRotation(0F, 20.89F, -22.4375F, 0F, 0F, 0F));
        root.addOrReplaceChild("jaw_cheek_r", CubeListBuilder.create().texOffs(0, 576).addBox(-0.95F, -2.4F, -1.2392F, 1.9F, 4.8F, 2.4784F), PartPose.offsetAndRotation(9.15F, 15.35F, -21.1608F, 0F, 0F, 0F));
        root.addOrReplaceChild("jaw_cheek_l", CubeListBuilder.create().texOffs(0, 576).addBox(-0.95F, -2.4F, -1.2392F, 1.9F, 4.8F, 2.4784F), PartPose.offsetAndRotation(-9.15F, 15.35F, -21.1608F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_0", CubeListBuilder.create().texOffs(0, 768).addBox(-0.48F, -0.85F, -0.51F, 0.96F, 1.7F, 1.02F), PartPose.offsetAndRotation(6.3797F, 14.4449F, -23.495F, 0F, 0F, -2.4028F));
        root.addOrReplaceChild("fang_top_1", CubeListBuilder.create().texOffs(0, 768).addBox(-0.48F, -1.125F, -0.51F, 0.96F, 2.25F, 1.02F), PartPose.offsetAndRotation(5.0036F, 13.8902F, -23.495F, 0F, 0F, -2.7041F));
        root.addOrReplaceChild("fang_top_2", CubeListBuilder.create().texOffs(0, 768).addBox(-0.48F, -0.95F, -0.51F, 0.96F, 1.9F, 1.02F), PartPose.offsetAndRotation(3.2437F, 13.1115F, -23.495F, 0F, 0F, -2.9096F));
        root.addOrReplaceChild("fang_top_3", CubeListBuilder.create().texOffs(0, 768).addBox(-0.48F, -1.225F, -0.51F, 0.96F, 2.45F, 1.02F), PartPose.offsetAndRotation(1.0165F, 13.0594F, -23.495F, 0F, 0F, -3.0736F));
        root.addOrReplaceChild("fang_top_4", CubeListBuilder.create().texOffs(0, 768).addBox(-0.48F, -1.225F, -0.51F, 0.96F, 2.45F, 1.02F), PartPose.offsetAndRotation(-1.0165F, 13.0594F, -23.495F, 0F, 0F, 3.0736F));
        root.addOrReplaceChild("fang_top_5", CubeListBuilder.create().texOffs(0, 768).addBox(-0.48F, -0.95F, -0.51F, 0.96F, 1.9F, 1.02F), PartPose.offsetAndRotation(-3.2437F, 13.1115F, -23.495F, 0F, 0F, 2.9096F));
        root.addOrReplaceChild("fang_top_6", CubeListBuilder.create().texOffs(0, 768).addBox(-0.48F, -1.125F, -0.51F, 0.96F, 2.25F, 1.02F), PartPose.offsetAndRotation(-5.0036F, 13.8902F, -23.495F, 0F, 0F, 2.7041F));
        root.addOrReplaceChild("fang_top_7", CubeListBuilder.create().texOffs(0, 768).addBox(-0.48F, -0.85F, -0.51F, 0.96F, 1.7F, 1.02F), PartPose.offsetAndRotation(-6.3797F, 14.4449F, -23.495F, 0F, 0F, 2.4028F));
        root.addOrReplaceChild("fang_bottom_0", CubeListBuilder.create().texOffs(0, 768).addBox(-0.44F, -0.675F, -0.465F, 0.88F, 1.35F, 0.93F), PartPose.offsetAndRotation(-6.2672F, 16.9776F, -23.495F, 0F, 0F, 0.6593F));
        root.addOrReplaceChild("fang_bottom_1", CubeListBuilder.create().texOffs(0, 768).addBox(-0.44F, -0.8F, -0.465F, 0.88F, 1.6F, 0.93F), PartPose.offsetAndRotation(-4.9599F, 17.5861F, -23.495F, 0F, 0F, 0.4112F));
        root.addOrReplaceChild("fang_bottom_2", CubeListBuilder.create().texOffs(0, 768).addBox(-0.44F, -0.7F, -0.465F, 0.88F, 1.4F, 0.93F), PartPose.offsetAndRotation(-3.1836F, 18.2589F, -23.495F, 0F, 0F, 0.2221F));
        root.addOrReplaceChild("fang_bottom_3", CubeListBuilder.create().texOffs(0, 768).addBox(-0.44F, -0.6F, -0.465F, 0.88F, 1.2F, 0.93F), PartPose.offsetAndRotation(-1.1901F, 18.6547F, -23.495F, 0F, 0F, 0.0766F));
        root.addOrReplaceChild("fang_bottom_4", CubeListBuilder.create().texOffs(0, 768).addBox(-0.44F, -0.6F, -0.465F, 0.88F, 1.2F, 0.93F), PartPose.offsetAndRotation(1.1901F, 18.6547F, -23.495F, 0F, 0F, -0.0766F));
        root.addOrReplaceChild("fang_bottom_5", CubeListBuilder.create().texOffs(0, 768).addBox(-0.44F, -0.7F, -0.465F, 0.88F, 1.4F, 0.93F), PartPose.offsetAndRotation(3.1836F, 18.2589F, -23.495F, 0F, 0F, -0.2221F));
        root.addOrReplaceChild("fang_bottom_6", CubeListBuilder.create().texOffs(0, 768).addBox(-0.44F, -0.8F, -0.465F, 0.88F, 1.6F, 0.93F), PartPose.offsetAndRotation(4.9599F, 17.5861F, -23.495F, 0F, 0F, -0.4112F));
        root.addOrReplaceChild("fang_bottom_7", CubeListBuilder.create().texOffs(0, 768).addBox(-0.44F, -0.675F, -0.465F, 0.88F, 1.35F, 0.93F), PartPose.offsetAndRotation(6.2672F, 16.9776F, -23.495F, 0F, 0F, -0.6593F));
        root.addOrReplaceChild("tongue_root", CubeListBuilder.create().texOffs(0, 640).addBox(-2.35F, -0.5F, -1.1509F, 4.7F, 1F, 2.3018F), PartPose.offsetAndRotation(0F, 18.15F, -20.9491F, 0F, 0F, 0F));
        root.addOrReplaceChild("tongue_seg_0", CubeListBuilder.create().texOffs(0, 640).addBox(-2.175F, -0.4807F, -2.15F, 4.35F, 0.9614F, 4.3F), PartPose.offsetAndRotation(0F, 17.75F, -22.4F, 0.2078F, 0F, 0F));
        root.addOrReplaceChild("tongue_seg_1", CubeListBuilder.create().texOffs(0, 640).addBox(-1.875F, -0.5602F, -1.6F, 3.75F, 1.1204F, 3.2F), PartPose.offsetAndRotation(0F, 18.58F, -25.7F, 0.7912F, 0F, 0F));
        root.addOrReplaceChild("tongue_seg_2", CubeListBuilder.create().texOffs(0, 640).addBox(-1.525F, -0.5972F, -1.175F, 3.05F, 1.1944F, 2.35F), PartPose.offsetAndRotation(0F, 20.05F, -27.875F, 1.2301F, 0F, 0F));
        root.addOrReplaceChild("tongue_tip", CubeListBuilder.create().texOffs(0, 704).addBox(-1.1F, -0.5335F, -0.625F, 2.2F, 1.067F, 1.25F), PartPose.offsetAndRotation(0F, 21.25F, -29F, 1.43F, 0F, 0F));
        root.addOrReplaceChild("claw_socket_r_f1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -1.625F, -1.7F, 1.2F, 3.25F, 3.4F), PartPose.offsetAndRotation(13.95F, 15.375F, -14.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_socket_r_f2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -1.625F, -1.7F, 1.2F, 3.25F, 3.4F), PartPose.offsetAndRotation(13.95F, 15.375F, -4.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_socket_r_b1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -1.625F, -1.7F, 1.2F, 3.25F, 3.4F), PartPose.offsetAndRotation(13.95F, 15.375F, 6.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_socket_r_b2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -1.625F, -1.7F, 1.2F, 3.25F, 3.4F), PartPose.offsetAndRotation(13.95F, 15.375F, 18.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_socket_l_f1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -1.625F, -1.7F, 1.2F, 3.25F, 3.4F), PartPose.offsetAndRotation(-13.95F, 15.375F, -14.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_socket_l_f2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -1.625F, -1.7F, 1.2F, 3.25F, 3.4F), PartPose.offsetAndRotation(-13.95F, 15.375F, -4.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_socket_l_b1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -1.625F, -1.7F, 1.2F, 3.25F, 3.4F), PartPose.offsetAndRotation(-13.95F, 15.375F, 6.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_socket_l_b2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -1.625F, -1.7F, 1.2F, 3.25F, 3.4F), PartPose.offsetAndRotation(-13.95F, 15.375F, 18.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_collar_r_f1", CubeListBuilder.create().texOffs(0, 896).addBox(-0.55F, -1.2F, -1.35F, 1.1F, 2.4F, 2.7F), PartPose.offsetAndRotation(14.45F, 15.15F, -14.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_collar_r_f2", CubeListBuilder.create().texOffs(0, 896).addBox(-0.55F, -1.2F, -1.35F, 1.1F, 2.4F, 2.7F), PartPose.offsetAndRotation(14.45F, 15.15F, -4.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_collar_r_b1", CubeListBuilder.create().texOffs(0, 896).addBox(-0.55F, -1.2F, -1.35F, 1.1F, 2.4F, 2.7F), PartPose.offsetAndRotation(14.45F, 15.15F, 6.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_collar_r_b2", CubeListBuilder.create().texOffs(0, 896).addBox(-0.55F, -1.2F, -1.35F, 1.1F, 2.4F, 2.7F), PartPose.offsetAndRotation(14.45F, 15.15F, 18.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_collar_l_f1", CubeListBuilder.create().texOffs(0, 896).addBox(-0.55F, -1.2F, -1.35F, 1.1F, 2.4F, 2.7F), PartPose.offsetAndRotation(-14.45F, 15.15F, -14.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_collar_l_f2", CubeListBuilder.create().texOffs(0, 896).addBox(-0.55F, -1.2F, -1.35F, 1.1F, 2.4F, 2.7F), PartPose.offsetAndRotation(-14.45F, 15.15F, -4.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_collar_l_b1", CubeListBuilder.create().texOffs(0, 896).addBox(-0.55F, -1.2F, -1.35F, 1.1F, 2.4F, 2.7F), PartPose.offsetAndRotation(-14.45F, 15.15F, 6.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("claw_collar_l_b2", CubeListBuilder.create().texOffs(0, 896).addBox(-0.55F, -1.2F, -1.35F, 1.1F, 2.4F, 2.7F), PartPose.offsetAndRotation(-14.45F, 15.15F, 18.8F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
