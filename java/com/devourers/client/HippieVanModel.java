package com.devourers.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class HippieVanModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    public HippieVanModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_p_12_upper"), root.getChild("leg_r_p_12_upper").getChild("leg_r_p_12_lower"), true, 0, 8F, 8.55F, 9F, 9F, -12F, 15.9943F, 23.9994F, -12F);
        addLeg(root.getChild("leg_l_p_12_upper"), root.getChild("leg_l_p_12_upper").getChild("leg_l_p_12_lower"), false, 1, 8F, 8.55F, -9F, 9F, -12F, -15.9943F, 23.9994F, -12F);
        addLeg(root.getChild("leg_r_p_7_upper"), root.getChild("leg_r_p_7_upper").getChild("leg_r_p_7_lower"), true, 2, 8F, 8.55F, 9F, 9F, -7F, 15.9943F, 23.9994F, -7F);
        addLeg(root.getChild("leg_l_p_7_upper"), root.getChild("leg_l_p_7_upper").getChild("leg_l_p_7_lower"), false, 3, 8F, 8.55F, -9F, 9F, -7F, -15.9943F, 23.9994F, -7F);
        addLeg(root.getChild("leg_r_p_2_upper"), root.getChild("leg_r_p_2_upper").getChild("leg_r_p_2_lower"), true, 4, 8F, 8.55F, 9F, 9F, -2F, 15.9943F, 23.9994F, -2F);
        addLeg(root.getChild("leg_l_p_2_upper"), root.getChild("leg_l_p_2_upper").getChild("leg_l_p_2_lower"), false, 5, 8F, 8.55F, -9F, 9F, -2F, -15.9943F, 23.9994F, -2F);
        addLeg(root.getChild("leg_r_p_3_upper"), root.getChild("leg_r_p_3_upper").getChild("leg_r_p_3_lower"), true, 6, 8F, 8.55F, 9F, 9F, 3F, 15.9943F, 23.9994F, 3F);
        addLeg(root.getChild("leg_l_p_3_upper"), root.getChild("leg_l_p_3_upper").getChild("leg_l_p_3_lower"), false, 7, 8F, 8.55F, -9F, 9F, 3F, -15.9943F, 23.9994F, 3F);
        addLeg(root.getChild("leg_r_p_8_upper"), root.getChild("leg_r_p_8_upper").getChild("leg_r_p_8_lower"), true, 8, 8F, 8.55F, 9F, 9F, 8F, 15.9943F, 23.9994F, 8F);
        addLeg(root.getChild("leg_l_p_8_upper"), root.getChild("leg_l_p_8_upper").getChild("leg_l_p_8_lower"), false, 9, 8F, 8.55F, -9F, 9F, 8F, -15.9943F, 23.9994F, 8F);
        addLeg(root.getChild("leg_r_p_13_upper"), root.getChild("leg_r_p_13_upper").getChild("leg_r_p_13_lower"), true, 10, 8F, 8.55F, 9F, 9F, 13F, 15.9943F, 23.9994F, 13F);
        addLeg(root.getChild("leg_l_p_13_upper"), root.getChild("leg_l_p_13_upper").getChild("leg_l_p_13_lower"), false, 11, 8F, 8.55F, -9F, 9F, 13F, -15.9943F, 23.9994F, 13F);
        finishSetup();
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("leg_r_p_12_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(9F, 9F, -12F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_p_12_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_p_12_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(-9F, 9F, -12F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_p_12_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-8.55F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_p_7_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(9F, 9F, -7F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_p_7_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_p_7_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(-9F, 9F, -7F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_p_7_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-8.55F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_p_2_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(9F, 9F, -2F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_p_2_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_p_2_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(-9F, 9F, -2F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_p_2_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-8.55F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_p_3_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(9F, 9F, 3F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_p_3_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_p_3_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(-9F, 9F, 3F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_p_3_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-8.55F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p8 = root.addOrReplaceChild("leg_r_p_8_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(9F, 9F, 8F, 0F, 0F, -0.5236F));
        p8.addOrReplaceChild("leg_r_p_8_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p9 = root.addOrReplaceChild("leg_l_p_8_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(-9F, 9F, 8F, 0F, 0F, 0.5236F));
        p9.addOrReplaceChild("leg_l_p_8_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-8.55F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p10 = root.addOrReplaceChild("leg_r_p_13_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(9F, 9F, 13F, 0F, 0F, -0.5236F));
        p10.addOrReplaceChild("leg_r_p_13_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p11 = root.addOrReplaceChild("leg_l_p_13_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.9F, -0.9F, 8F, 1.8F, 1.8F), PartPose.offsetAndRotation(-9F, 9F, 13F, 0F, 0F, 0.5236F));
        p11.addOrReplaceChild("leg_l_p_13_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-8.55F, -0.9F, -0.9F, 8.55F, 1.8F, 1.8F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("body_low", CubeListBuilder.create().texOffs(0, 0).addBox(-9F, -3.5F, -16F, 18F, 7F, 32F), PartPose.offsetAndRotation(0F, 9.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("body_up", CubeListBuilder.create().texOffs(0, 0).addBox(-8.6F, -4F, -15.5F, 17.2F, 8F, 31F), PartPose.offsetAndRotation(0F, 2F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof", CubeListBuilder.create().texOffs(0, 0).addBox(-8.2F, -1.1F, -15F, 16.4F, 2.2F, 30F), PartPose.offsetAndRotation(0F, -3.1F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_top", CubeListBuilder.create().texOffs(0, 0).addBox(-7.2F, -0.45F, -14F, 14.4F, 0.9F, 28F), PartPose.offsetAndRotation(0F, -4.55F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("bumper", CubeListBuilder.create().texOffs(0, 64).addBox(-9.3F, -1.2F, -0.3F, 18.6F, 2.4F, 0.6F), PartPose.offsetAndRotation(0F, 13F, -16.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("windshield", CubeListBuilder.create().texOffs(0, 320).addBox(-8.2F, -3.6F, -0.375F, 16.4F, 7.2F, 0.75F), PartPose.offsetAndRotation(0F, 2F, -15.675F, 0F, 0F, 0F));
        root.addOrReplaceChild("windshield_bar", CubeListBuilder.create().texOffs(0, 0).addBox(-0.35F, -3.6F, -0.45F, 0.7F, 7.2F, 0.9F), PartPose.offsetAndRotation(0F, 2F, -15.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_l", CubeListBuilder.create().texOffs(0, 256).addBox(-3.25F, -2.6F, -0.275F, 6.5F, 5.2F, 0.55F), PartPose.offsetAndRotation(-4.25F, 2.2F, -16.125F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_r", CubeListBuilder.create().texOffs(0, 256).addBox(-3.25F, -2.6F, -0.275F, 6.5F, 5.2F, 0.55F), PartPose.offsetAndRotation(4.25F, 2.2F, -16.125F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_l", CubeListBuilder.create().texOffs(0, 704).addBox(-1.4F, -1.5F, -0.12F, 2.8F, 3F, 0.24F), PartPose.offsetAndRotation(-5F, 2.5F, -16.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_r", CubeListBuilder.create().texOffs(0, 704).addBox(-1.4F, -1.5F, -0.12F, 2.8F, 3F, 0.24F), PartPose.offsetAndRotation(5F, 2.5F, -16.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_lid_l", CubeListBuilder.create().texOffs(0, 0).addBox(-3.45F, -0.75F, -0.35F, 6.9F, 1.5F, 0.7F), PartPose.offsetAndRotation(-4.25F, -0.35F, -16.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_lid_r", CubeListBuilder.create().texOffs(0, 0).addBox(-3.45F, -0.75F, -0.35F, 6.9F, 1.5F, 0.7F), PartPose.offsetAndRotation(4.25F, -0.35F, -16.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_l", CubeListBuilder.create().texOffs(0, 384).addBox(-1.3F, -1.4F, -0.275F, 2.6F, 2.8F, 0.55F), PartPose.offsetAndRotation(-6.6F, 8.8F, -16.175F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_r", CubeListBuilder.create().texOffs(0, 384).addBox(-1.3F, -1.4F, -0.275F, 2.6F, 2.8F, 0.55F), PartPose.offsetAndRotation(6.6F, 8.8F, -16.175F, 0F, 0F, 0F));
        root.addOrReplaceChild("badge_outer", CubeListBuilder.create().texOffs(0, 384).addBox(-2.3F, -1.6F, -0.25F, 4.6F, 3.2F, 0.5F), PartPose.offsetAndRotation(0F, 8.2F, -16.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("badge_inner", CubeListBuilder.create().texOffs(0, 0).addBox(-1.3F, -0.8F, -0.125F, 2.6F, 1.6F, 0.3F), PartPose.offsetAndRotation(0F, 8.2F, -16.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(0, 192).addBox(-3.8F, -0.7F, -0.225F, 7.6F, 1.4F, 0.45F), PartPose.offsetAndRotation(0F, 11.4F, -16.175F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_0", CubeListBuilder.create().texOffs(0, 256).addBox(-0.65F, -0.45F, -0.175F, 1.3F, 0.9F, 0.35F), PartPose.offsetAndRotation(-2.55F, 11.55F, -16.375F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_1", CubeListBuilder.create().texOffs(0, 256).addBox(-0.65F, -0.45F, -0.175F, 1.3F, 0.9F, 0.35F), PartPose.offsetAndRotation(-0.85F, 11.55F, -16.375F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_2", CubeListBuilder.create().texOffs(0, 256).addBox(-0.65F, -0.45F, -0.175F, 1.3F, 0.9F, 0.35F), PartPose.offsetAndRotation(0.85F, 11.55F, -16.375F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_3", CubeListBuilder.create().texOffs(0, 256).addBox(-0.65F, -0.45F, -0.175F, 1.3F, 0.9F, 0.35F), PartPose.offsetAndRotation(2.55F, 11.55F, -16.375F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_pos_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.175F, -2.5F, -2F, 0.35F, 5F, 4F), PartPose.offsetAndRotation(8.675F, 2F, -10.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_pos_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.175F, -2.5F, -2F, 0.35F, 5F, 4F), PartPose.offsetAndRotation(8.675F, 2F, -4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_pos_2", CubeListBuilder.create().texOffs(0, 320).addBox(-0.175F, -2.5F, -2F, 0.35F, 5F, 4F), PartPose.offsetAndRotation(8.675F, 2F, 1.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_pos_3", CubeListBuilder.create().texOffs(0, 320).addBox(-0.175F, -2.5F, -2F, 0.35F, 5F, 4F), PartPose.offsetAndRotation(8.675F, 2F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("rainbow_pos_r", CubeListBuilder.create().texOffs(0, 512).addBox(0.25F, 7.2F, -5.5F, 0.3F, 1.4F, 12F), PartPose.offsetAndRotation(8.7F, 8.8F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("rainbow_pos_y", CubeListBuilder.create().texOffs(0, 576).addBox(0.25F, 7F, -5.5F, 0.3F, 1.4F, 12F), PartPose.offsetAndRotation(8.7F, 7.4F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("rainbow_pos_p", CubeListBuilder.create().texOffs(0, 640).addBox(0.25F, 6.8F, -5.5F, 0.3F, 1.4F, 12F), PartPose.offsetAndRotation(8.7F, 6F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_neg_0", CubeListBuilder.create().texOffs(0, 320).addBox(-0.175F, -2.5F, -2F, 0.35F, 5F, 4F), PartPose.offsetAndRotation(-8.675F, 2F, -10.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_neg_1", CubeListBuilder.create().texOffs(0, 320).addBox(-0.175F, -2.5F, -2F, 0.35F, 5F, 4F), PartPose.offsetAndRotation(-8.675F, 2F, -4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_neg_2", CubeListBuilder.create().texOffs(0, 320).addBox(-0.175F, -2.5F, -2F, 0.35F, 5F, 4F), PartPose.offsetAndRotation(-8.675F, 2F, 1.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_neg_3", CubeListBuilder.create().texOffs(0, 320).addBox(-0.175F, -2.5F, -2F, 0.35F, 5F, 4F), PartPose.offsetAndRotation(-8.675F, 2F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("rainbow_neg_r", CubeListBuilder.create().texOffs(0, 512).addBox(-0.6F, 7.2F, -5.5F, 0.3F, 1.4F, 12F), PartPose.offsetAndRotation(-8.65F, 8.8F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("rainbow_neg_y", CubeListBuilder.create().texOffs(0, 576).addBox(-0.6F, 7F, -5.5F, 0.3F, 1.4F, 12F), PartPose.offsetAndRotation(-8.65F, 7.4F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("rainbow_neg_p", CubeListBuilder.create().texOffs(0, 640).addBox(-0.6F, 6.8F, -5.5F, 0.3F, 1.4F, 12F), PartPose.offsetAndRotation(-8.65F, 6F, 7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_flower_1", CubeListBuilder.create().texOffs(0, 576).addBox(-1F, -0.125F, -1F, 2F, 0.25F, 2F), PartPose.offsetAndRotation(-3F, -5.025F, -5F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_flower_2", CubeListBuilder.create().texOffs(0, 448).addBox(-1F, -0.125F, -1F, 2F, 0.25F, 2F), PartPose.offsetAndRotation(2F, -5.025F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_flower_3", CubeListBuilder.create().texOffs(0, 576).addBox(-1F, -0.125F, -1F, 2F, 0.25F, 2F), PartPose.offsetAndRotation(0F, -5.025F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_r_front", CubeListBuilder.create().texOffs(0, 192).addBox(-1F, -3F, -2.5F, 2F, 6F, 5F), PartPose.offsetAndRotation(10F, 15F, -8.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_r_rear", CubeListBuilder.create().texOffs(0, 192).addBox(-1F, -3F, -2.5F, 2F, 6F, 5F), PartPose.offsetAndRotation(10F, 15F, 8.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_r_front", CubeListBuilder.create().texOffs(0, 0).addBox(-0.15F, -1.5F, -1.5F, 0.3F, 3F, 3F), PartPose.offsetAndRotation(11.15F, 15F, -8.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_r_rear", CubeListBuilder.create().texOffs(0, 0).addBox(-0.15F, -1.5F, -1.5F, 0.3F, 3F, 3F), PartPose.offsetAndRotation(11.15F, 15F, 8.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_l_front", CubeListBuilder.create().texOffs(0, 192).addBox(-1F, -3F, -2.5F, 2F, 6F, 5F), PartPose.offsetAndRotation(-10F, 15F, -8.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_l_rear", CubeListBuilder.create().texOffs(0, 192).addBox(-1F, -3F, -2.5F, 2F, 6F, 5F), PartPose.offsetAndRotation(-10F, 15F, 8.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_l_front", CubeListBuilder.create().texOffs(0, 0).addBox(-0.15F, -1.5F, -1.5F, 0.3F, 3F, 3F), PartPose.offsetAndRotation(-11.15F, 15F, -8.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_l_rear", CubeListBuilder.create().texOffs(0, 0).addBox(-0.15F, -1.5F, -1.5F, 0.3F, 3F, 3F), PartPose.offsetAndRotation(-11.15F, 15F, 8.5F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
