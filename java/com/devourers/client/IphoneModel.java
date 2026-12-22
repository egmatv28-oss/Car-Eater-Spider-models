package com.devourers.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class IphoneModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    public IphoneModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_p_3_upper"), root.getChild("leg_r_p_3_upper").getChild("leg_r_p_3_lower"), true, 0, 8F, 8.2855F, 11F, 19F, -3F, 21.4249F, 23.68F, -3F);
        addLeg(root.getChild("leg_l_p_3_upper"), root.getChild("leg_l_p_3_upper").getChild("leg_l_p_3_lower"), false, 1, 8F, 8.2855F, -11F, 19F, -3F, -21.4249F, 23.68F, -3F);
        addLeg(root.getChild("leg_r_p_1_upper"), root.getChild("leg_r_p_1_upper").getChild("leg_r_p_1_lower"), true, 2, 8F, 8.2855F, 11F, 19F, -1F, 21.4249F, 23.68F, -1F);
        addLeg(root.getChild("leg_l_p_1_upper"), root.getChild("leg_l_p_1_upper").getChild("leg_l_p_1_lower"), false, 3, 8F, 8.2855F, -11F, 19F, -1F, -21.4249F, 23.68F, -1F);
        addLeg(root.getChild("leg_r_p_1_upper"), root.getChild("leg_r_p_1_upper").getChild("leg_r_p_1_lower"), true, 4, 8F, 8.2855F, 11F, 19F, 1F, 21.4249F, 23.68F, 1F);
        addLeg(root.getChild("leg_l_p_1_upper"), root.getChild("leg_l_p_1_upper").getChild("leg_l_p_1_lower"), false, 5, 8F, 8.2855F, -11F, 19F, 1F, -21.4249F, 23.68F, 1F);
        addLeg(root.getChild("leg_r_p_3_upper"), root.getChild("leg_r_p_3_upper").getChild("leg_r_p_3_lower"), true, 6, 8F, 8.2855F, 11F, 19F, 3F, 21.4249F, 23.68F, 3F);
        addLeg(root.getChild("leg_l_p_3_upper"), root.getChild("leg_l_p_3_upper").getChild("leg_l_p_3_lower"), false, 7, 8F, 8.2855F, -11F, 19F, 3F, -21.4249F, 23.68F, 3F);
        finishSetup();
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("leg_r_p_3_coxa", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 4F, 1.6F, 1.6F), PartPose.offsetAndRotation(7F, 19F, -3F, 0F, 0F, 0F));
        PartDefinition p0 = root.addOrReplaceChild("leg_r_p_3_upper", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 8F, 1.6F, 1.6F), PartPose.offsetAndRotation(11F, 19F, -3F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_p_3_lower", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 8.2855F, 1.6F, 1.6F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_3_coxa", CubeListBuilder.create().texOffs(0, 128).addBox(-4F, -0.8F, -0.8F, 4F, 1.6F, 1.6F), PartPose.offsetAndRotation(-7F, 19F, -3F, 0F, 0F, 0F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_p_3_upper", CubeListBuilder.create().texOffs(0, 128).addBox(-8F, -0.8F, -0.8F, 8F, 1.6F, 1.6F), PartPose.offsetAndRotation(-11F, 19F, -3F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_p_3_lower", CubeListBuilder.create().texOffs(0, 128).addBox(-8.2855F, -0.8F, -0.8F, 8.2855F, 1.6F, 1.6F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("leg_r_p_1_coxa", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 4F, 1.6F, 1.6F), PartPose.offsetAndRotation(7F, 19F, -1F, 0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_p_1_upper", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 8F, 1.6F, 1.6F), PartPose.offsetAndRotation(11F, 19F, -1F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_p_1_lower", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 8.2855F, 1.6F, 1.6F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_1_coxa", CubeListBuilder.create().texOffs(0, 128).addBox(-4F, -0.8F, -0.8F, 4F, 1.6F, 1.6F), PartPose.offsetAndRotation(-7F, 19F, -1F, 0F, 0F, 0F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_p_1_upper", CubeListBuilder.create().texOffs(0, 128).addBox(-8F, -0.8F, -0.8F, 8F, 1.6F, 1.6F), PartPose.offsetAndRotation(-11F, 19F, -1F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_p_1_lower", CubeListBuilder.create().texOffs(0, 128).addBox(-8.2855F, -0.8F, -0.8F, 8.2855F, 1.6F, 1.6F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("leg_r_p_1_coxa", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 4F, 1.6F, 1.6F), PartPose.offsetAndRotation(7F, 19F, 1F, 0F, 0F, 0F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_p_1_upper", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 8F, 1.6F, 1.6F), PartPose.offsetAndRotation(11F, 19F, 1F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_p_1_lower", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 8.2855F, 1.6F, 1.6F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_1_coxa", CubeListBuilder.create().texOffs(0, 128).addBox(-4F, -0.8F, -0.8F, 4F, 1.6F, 1.6F), PartPose.offsetAndRotation(-7F, 19F, 1F, 0F, 0F, 0F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_p_1_upper", CubeListBuilder.create().texOffs(0, 128).addBox(-8F, -0.8F, -0.8F, 8F, 1.6F, 1.6F), PartPose.offsetAndRotation(-11F, 19F, 1F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_p_1_lower", CubeListBuilder.create().texOffs(0, 128).addBox(-8.2855F, -0.8F, -0.8F, 8.2855F, 1.6F, 1.6F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("leg_r_p_3_coxa", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 4F, 1.6F, 1.6F), PartPose.offsetAndRotation(7F, 19F, 3F, 0F, 0F, 0F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_p_3_upper", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 8F, 1.6F, 1.6F), PartPose.offsetAndRotation(11F, 19F, 3F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_p_3_lower", CubeListBuilder.create().texOffs(0, 128).addBox(0F, -0.8F, -0.8F, 8.2855F, 1.6F, 1.6F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_3_coxa", CubeListBuilder.create().texOffs(0, 128).addBox(-4F, -0.8F, -0.8F, 4F, 1.6F, 1.6F), PartPose.offsetAndRotation(-7F, 19F, 3F, 0F, 0F, 0F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_p_3_upper", CubeListBuilder.create().texOffs(0, 128).addBox(-8F, -0.8F, -0.8F, 8F, 1.6F, 1.6F), PartPose.offsetAndRotation(-11F, 19F, 3F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_p_3_lower", CubeListBuilder.create().texOffs(0, 128).addBox(-8.2855F, -0.8F, -0.8F, 8.2855F, 1.6F, 1.6F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8F, -16F, -1F, 16F, 32F, 2F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("screen", CubeListBuilder.create().texOffs(0, 320).addBox(-7.2F, -13F, -0.15F, 14.4F, 26F, 0.3F), PartPose.offsetAndRotation(0F, 3.5F, -1.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("home_button", CubeListBuilder.create().texOffs(0, 256).addBox(-1.5F, -1F, -0.175F, 3F, 2F, 0.35F), PartPose.offsetAndRotation(0F, 17.8F, -1.175F, 0F, 0F, 0F));
        root.addOrReplaceChild("camera_bump", CubeListBuilder.create().texOffs(0, 0).addBox(-1.9F, -2.5F, -0.35F, 3.8F, 5F, 0.7F), PartPose.offsetAndRotation(-5.3F, -9F, 1.35F, 0F, 0F, 0F));
        root.addOrReplaceChild("camera_lens", CubeListBuilder.create().texOffs(0, 384).addBox(-1.1F, -1.1F, -0.175F, 2.2F, 2.2F, 0.35F), PartPose.offsetAndRotation(-5.3F, -9.3F, 1.875F, 0F, 0F, 0F));
        root.addOrReplaceChild("camera_flash", CubeListBuilder.create().texOffs(0, 448).addBox(-0.3F, -0.3F, -0.15F, 0.6F, 0.6F, 0.3F), PartPose.offsetAndRotation(-3.6F, -10.1F, 1.85F, 0F, 0F, 0F));
        root.addOrReplaceChild("apple_body", CubeListBuilder.create().texOffs(0, 256).addBox(-1.6F, -2F, -0.175F, 3.2F, 4F, 0.35F), PartPose.offsetAndRotation(0F, 3F, 1.125F, 0F, 0F, 0F));
        root.addOrReplaceChild("apple_leaf", CubeListBuilder.create().texOffs(0, 256).addBox(-0.7F, -0.5F, -0.175F, 1.4F, 1F, 0.35F), PartPose.offsetAndRotation(0.2F, 0.3F, 1.125F, 0F, 0F, 0F));
        root.addOrReplaceChild("apple_bite", CubeListBuilder.create().texOffs(0, 0).addBox(-0.8F, -0.6F, -0.315F, 1.6F, 1.2F, 0.27F), PartPose.offsetAndRotation(1.5F, 2.5F, 1.365F, 0F, 0F, 0F));
        root.addOrReplaceChild("apple_bite2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.55F, -0.65F, -0.315F, 1.1F, 1.3F, 0.27F), PartPose.offsetAndRotation(1.95F, 3.45F, 1.365F, 0F, 0F, 0F));
        root.addOrReplaceChild("hip", CubeListBuilder.create().texOffs(0, 128).addBox(-7F, -1.85F, -3.6F, 14F, 3.7F, 7.2F), PartPose.offsetAndRotation(0F, 19.65F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
