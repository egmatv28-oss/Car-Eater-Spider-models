package com.devourers.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class RivalRacerModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    public RivalRacerModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_p_13_upper"), root.getChild("leg_r_p_13_upper").getChild("leg_r_p_13_lower"), true, 0, 8F, 20.3475F, 12F, 12F, -13F, 25.6703F, 23.37F, -13F);
        addLeg(root.getChild("leg_l_p_13_upper"), root.getChild("leg_l_p_13_upper").getChild("leg_l_p_13_lower"), false, 1, 8F, 20.3475F, -12F, 12F, -13F, -25.6703F, 23.37F, -13F);
        addLeg(root.getChild("leg_r_p_5_upper"), root.getChild("leg_r_p_5_upper").getChild("leg_r_p_5_lower"), true, 2, 8F, 20.3475F, 12F, 12F, -5F, 25.6703F, 23.37F, -5F);
        addLeg(root.getChild("leg_l_p_5_upper"), root.getChild("leg_l_p_5_upper").getChild("leg_l_p_5_lower"), false, 3, 8F, 20.3475F, -12F, 12F, -5F, -25.6703F, 23.37F, -5F);
        addLeg(root.getChild("leg_r_p_3_upper"), root.getChild("leg_r_p_3_upper").getChild("leg_r_p_3_lower"), true, 4, 8F, 20.3475F, 12F, 12F, 3F, 25.6703F, 23.37F, 3F);
        addLeg(root.getChild("leg_l_p_3_upper"), root.getChild("leg_l_p_3_upper").getChild("leg_l_p_3_lower"), false, 5, 8F, 20.3475F, -12F, 12F, 3F, -25.6703F, 23.37F, 3F);
        addLeg(root.getChild("leg_r_p_11_upper"), root.getChild("leg_r_p_11_upper").getChild("leg_r_p_11_lower"), true, 6, 8F, 20.3475F, 12F, 12F, 11F, 25.6703F, 23.37F, 11F);
        addLeg(root.getChild("leg_l_p_11_upper"), root.getChild("leg_l_p_11_upper").getChild("leg_l_p_11_lower"), false, 7, 8F, 20.3475F, -12F, 12F, 11F, -25.6703F, 23.37F, 11F);
        finishSetup();
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("leg_r_p_13_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 2F, 3F, 3F), PartPose.offsetAndRotation(10F, 12F, -13F, 0F, 0F, 0F));
        PartDefinition p0 = root.addOrReplaceChild("leg_r_p_13_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 8F, 3F, 3F), PartPose.offsetAndRotation(12F, 12F, -13F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_p_13_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 20.3475F, 3F, 3F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_13_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -1.5F, -1.5F, 2F, 3F, 3F), PartPose.offsetAndRotation(-10F, 12F, -13F, 0F, 0F, 0F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_p_13_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.5F, -1.5F, 8F, 3F, 3F), PartPose.offsetAndRotation(-12F, 12F, -13F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_p_13_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-20.3475F, -1.5F, -1.5F, 20.3475F, 3F, 3F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("leg_r_p_5_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 2F, 3F, 3F), PartPose.offsetAndRotation(10F, 12F, -5F, 0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_p_5_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 8F, 3F, 3F), PartPose.offsetAndRotation(12F, 12F, -5F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_p_5_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 20.3475F, 3F, 3F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_5_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -1.5F, -1.5F, 2F, 3F, 3F), PartPose.offsetAndRotation(-10F, 12F, -5F, 0F, 0F, 0F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_p_5_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.5F, -1.5F, 8F, 3F, 3F), PartPose.offsetAndRotation(-12F, 12F, -5F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_p_5_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-20.3475F, -1.5F, -1.5F, 20.3475F, 3F, 3F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("leg_r_p_3_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 2F, 3F, 3F), PartPose.offsetAndRotation(10F, 12F, 3F, 0F, 0F, 0F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_p_3_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 8F, 3F, 3F), PartPose.offsetAndRotation(12F, 12F, 3F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_p_3_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 20.3475F, 3F, 3F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_3_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -1.5F, -1.5F, 2F, 3F, 3F), PartPose.offsetAndRotation(-10F, 12F, 3F, 0F, 0F, 0F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_p_3_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.5F, -1.5F, 8F, 3F, 3F), PartPose.offsetAndRotation(-12F, 12F, 3F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_p_3_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-20.3475F, -1.5F, -1.5F, 20.3475F, 3F, 3F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("leg_r_p_11_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 2F, 3F, 3F), PartPose.offsetAndRotation(10F, 12F, 11F, 0F, 0F, 0F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_p_11_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 8F, 3F, 3F), PartPose.offsetAndRotation(12F, 12F, 11F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_p_11_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.5F, -1.5F, 20.3475F, 3F, 3F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_11_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -1.5F, -1.5F, 2F, 3F, 3F), PartPose.offsetAndRotation(-10F, 12F, 11F, 0F, 0F, 0F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_p_11_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.5F, -1.5F, 8F, 3F, 3F), PartPose.offsetAndRotation(-12F, 12F, 11F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_p_11_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-20.3475F, -1.5F, -1.5F, 20.3475F, 3F, 3F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-10F, -4.5F, -18F, 20F, 9F, 36F), PartPose.offsetAndRotation(0F, 7.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("cabin", CubeListBuilder.create().texOffs(0, 0).addBox(-8F, -3F, -8F, 16F, 6F, 16F), PartPose.offsetAndRotation(0F, 0F, 2F, 0F, 0F, 0F));
        root.addOrReplaceChild("windshield", CubeListBuilder.create().texOffs(0, 320).addBox(-7.5F, -2.65F, -0.35F, 15F, 5.3F, 1.2F), PartPose.offsetAndRotation(0F, 0.15F, -6.65F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_l", CubeListBuilder.create().texOffs(0, 256).addBox(-2F, -1.8F, -0.4F, 4F, 3.6F, 0.8F), PartPose.offsetAndRotation(-4.2F, -0.4F, -7F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_r", CubeListBuilder.create().texOffs(0, 256).addBox(-2F, -1.8F, -0.4F, 4F, 3.6F, 0.8F), PartPose.offsetAndRotation(4.2F, -0.4F, -7F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_l", CubeListBuilder.create().texOffs(0, 192).addBox(-1.2F, -1.2F, -0.15F, 2.4F, 2.4F, 0.3F), PartPose.offsetAndRotation(-4.2F, -0.4F, -7.55F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_r", CubeListBuilder.create().texOffs(0, 192).addBox(-1.2F, -1.2F, -0.15F, 2.4F, 2.4F, 0.3F), PartPose.offsetAndRotation(4.2F, -0.4F, -7.55F, 0F, 0F, 0F));
        root.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(0, 64).addBox(-5F, -0.4F, -0.6F, 5F, 0.8F, 1.1F), PartPose.offsetAndRotation(-1.8F, -2.5F, -7F, 0F, 0F, 0.2094F));
        root.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.4F, -0.6F, 5F, 0.8F, 1.1F), PartPose.offsetAndRotation(1.8F, -2.5F, -7F, 0F, 0F, -0.2094F));
        root.addOrReplaceChild("tooth_bottom_0", CubeListBuilder.create().texOffs(0, 256).addBox(-1.1F, -1.1F, -0.275F, 2.2F, 2.2F, 0.55F), PartPose.offsetAndRotation(-6F, 9.5F, -18.175F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_1", CubeListBuilder.create().texOffs(0, 256).addBox(-1.1F, -1.1F, -0.275F, 2.2F, 2.2F, 0.55F), PartPose.offsetAndRotation(-3F, 9.5F, -18.175F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_2", CubeListBuilder.create().texOffs(0, 256).addBox(-1.1F, -1.1F, -0.275F, 2.2F, 2.2F, 0.55F), PartPose.offsetAndRotation(0F, 9.5F, -18.175F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_3", CubeListBuilder.create().texOffs(0, 256).addBox(-1.1F, -1.1F, -0.275F, 2.2F, 2.2F, 0.55F), PartPose.offsetAndRotation(3F, 9.5F, -18.175F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_4", CubeListBuilder.create().texOffs(0, 256).addBox(-1.1F, -1.1F, -0.275F, 2.2F, 2.2F, 0.55F), PartPose.offsetAndRotation(6F, 9.5F, -18.175F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_l_upper", CubeListBuilder.create().texOffs(0, 256).addBox(-1.9F, 1.1F, -0.325F, 1.8F, 2.4F, 0.55F), PartPose.offsetAndRotation(-7.1F, 4.9F, -18.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_l_tip", CubeListBuilder.create().texOffs(0, 256).addBox(-1.5F, 1.7F, -0.325F, 1F, 2.2F, 0.55F), PartPose.offsetAndRotation(-7.1F, 6.7F, -18.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_r_upper", CubeListBuilder.create().texOffs(0, 256).addBox(0.1F, 1.1F, -0.325F, 1.8F, 2.4F, 0.55F), PartPose.offsetAndRotation(7.1F, 4.9F, -18.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_r_tip", CubeListBuilder.create().texOffs(0, 256).addBox(0.5F, 1.7F, -0.325F, 1F, 2.2F, 0.55F), PartPose.offsetAndRotation(7.1F, 6.7F, -18.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("horn_base", CubeListBuilder.create().texOffs(0, 64).addBox(-3F, -0.3F, -2.45F, 6F, 1.6F, 5F), PartPose.offsetAndRotation(0F, 1.7F, -15.55F, 0F, 0F, 0F));
        root.addOrReplaceChild("horn_mid", CubeListBuilder.create().texOffs(0, 64).addBox(-2.2F, 0.6F, -3.4F, 4.4F, 1.4F, 5F), PartPose.offsetAndRotation(0F, -0.6F, -15.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("horn_tip", CubeListBuilder.create().texOffs(0, 64).addBox(-1.2F, 1.2F, -4.1F, 2.4F, 1.2F, 4F), PartPose.offsetAndRotation(0F, -2.4F, -16.1F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing_support_l", CubeListBuilder.create().texOffs(0, 64).addBox(-1F, -1F, -0.75F, 2F, 2F, 1.5F), PartPose.offsetAndRotation(-5F, 2F, 15.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing_support_r", CubeListBuilder.create().texOffs(0, 64).addBox(-1F, -1F, -0.75F, 2F, 2F, 1.5F), PartPose.offsetAndRotation(5F, 2F, 15.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("wing", CubeListBuilder.create().texOffs(0, 192).addBox(-9F, -0.75F, -1.75F, 18F, 1.5F, 3.5F), PartPose.offsetAndRotation(0F, 0.25F, 15.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("spike_r_13", CubeListBuilder.create().texOffs(0, 192).addBox(-0.9F, -1F, -1F, 1.8F, 2F, 2F), PartPose.offsetAndRotation(10.9F, 7F, -13F, 0F, 0F, 0F));
        root.addOrReplaceChild("spike_l_13", CubeListBuilder.create().texOffs(0, 192).addBox(-0.9F, -1F, -1F, 1.8F, 2F, 2F), PartPose.offsetAndRotation(-10.9F, 7F, -13F, 0F, 0F, 0F));
        root.addOrReplaceChild("spike_r_5", CubeListBuilder.create().texOffs(0, 192).addBox(-0.9F, -1F, -1F, 1.8F, 2F, 2F), PartPose.offsetAndRotation(10.9F, 7F, -5F, 0F, 0F, 0F));
        root.addOrReplaceChild("spike_l_5", CubeListBuilder.create().texOffs(0, 192).addBox(-0.9F, -1F, -1F, 1.8F, 2F, 2F), PartPose.offsetAndRotation(-10.9F, 7F, -5F, 0F, 0F, 0F));
        root.addOrReplaceChild("spike_r_3", CubeListBuilder.create().texOffs(0, 192).addBox(-0.9F, -1F, -1F, 1.8F, 2F, 2F), PartPose.offsetAndRotation(10.9F, 7F, 3F, 0F, 0F, 0F));
        root.addOrReplaceChild("spike_l_3", CubeListBuilder.create().texOffs(0, 192).addBox(-0.9F, -1F, -1F, 1.8F, 2F, 2F), PartPose.offsetAndRotation(-10.9F, 7F, 3F, 0F, 0F, 0F));
        root.addOrReplaceChild("spike_r_11", CubeListBuilder.create().texOffs(0, 192).addBox(-0.9F, -1F, -1F, 1.8F, 2F, 2F), PartPose.offsetAndRotation(10.9F, 7F, 11F, 0F, 0F, 0F));
        root.addOrReplaceChild("spike_l_11", CubeListBuilder.create().texOffs(0, 192).addBox(-0.9F, -1F, -1F, 1.8F, 2F, 2F), PartPose.offsetAndRotation(-10.9F, 7F, 11F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_r_front", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -4F, -4F, 4F, 8F, 8F), PartPose.offsetAndRotation(12F, 14F, -11F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_r_rear", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -4F, -4.5F, 4F, 8F, 9F), PartPose.offsetAndRotation(12F, 14F, 10.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_r_front", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -2F, -2F, 0.4F, 4F, 4F), PartPose.offsetAndRotation(14.2F, 14F, -11F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_r_rear", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -2F, -2F, 0.4F, 4F, 4F), PartPose.offsetAndRotation(14.2F, 14F, 10F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_l_front", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -4F, -4F, 4F, 8F, 8F), PartPose.offsetAndRotation(-12F, 14F, -11F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_l_rear", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -4F, -4.5F, 4F, 8F, 9F), PartPose.offsetAndRotation(-12F, 14F, 10.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_l_front", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -2F, -2F, 0.4F, 4F, 4F), PartPose.offsetAndRotation(-14.2F, 14F, -11F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_l_rear", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -2F, -2F, 0.4F, 4F, 4F), PartPose.offsetAndRotation(-14.2F, 14F, 10F, 0F, 0F, 0F));
        root.addOrReplaceChild("mustache", CubeListBuilder.create().texOffs(0, 192).addBox(-7F, -8.4F, 0.95F, 14F, 4.8F, 1.05F), PartPose.offsetAndRotation(0F, 12F, -19.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("grille_rib_0", CubeListBuilder.create().texOffs(0, 192).addBox(-0.7F, -2.2F, -0.225F, 1.4F, 4.4F, 0.45F), PartPose.offsetAndRotation(-5.9F, 6F, -19.025F, 0F, 0F, 0F));
        root.addOrReplaceChild("grille_rib_1", CubeListBuilder.create().texOffs(0, 192).addBox(-0.7F, -2.2F, -0.225F, 1.4F, 4.4F, 0.45F), PartPose.offsetAndRotation(-4F, 6F, -19.025F, 0F, 0F, 0F));
        root.addOrReplaceChild("grille_rib_2", CubeListBuilder.create().texOffs(0, 192).addBox(-0.7F, -2.2F, -0.225F, 1.4F, 4.4F, 0.45F), PartPose.offsetAndRotation(-2.1F, 6F, -19.025F, 0F, 0F, 0F));
        root.addOrReplaceChild("grille_rib_3", CubeListBuilder.create().texOffs(0, 192).addBox(-0.7F, -2.2F, -0.225F, 1.4F, 4.4F, 0.45F), PartPose.offsetAndRotation(-0.2F, 6F, -19.025F, 0F, 0F, 0F));
        root.addOrReplaceChild("grille_rib_4", CubeListBuilder.create().texOffs(0, 192).addBox(-0.7F, -2.2F, -0.225F, 1.4F, 4.4F, 0.45F), PartPose.offsetAndRotation(1.7F, 6F, -19.025F, 0F, 0F, 0F));
        root.addOrReplaceChild("grille_rib_5", CubeListBuilder.create().texOffs(0, 192).addBox(-0.7F, -2.2F, -0.225F, 1.4F, 4.4F, 0.45F), PartPose.offsetAndRotation(3.6F, 6F, -19.025F, 0F, 0F, 0F));
        root.addOrReplaceChild("grille_rib_6", CubeListBuilder.create().texOffs(0, 192).addBox(-0.7F, -2.2F, -0.225F, 1.4F, 4.4F, 0.45F), PartPose.offsetAndRotation(5.5F, 6F, -19.025F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
