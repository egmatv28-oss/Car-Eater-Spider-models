package com.devourers.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class BurgerModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    public BurgerModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_upper__11"), root.getChild("leg_r_upper__11").getChild("leg_r_lower__11"), true, 0, 8.000F, 16.686F, 18.000F, 14.000F, -11.000F, 30.099F, 23.680F, -11.000F);
        addLeg(root.getChild("leg_l_upper__11"), root.getChild("leg_l_upper__11").getChild("leg_l_lower__11"), false, 0, 8.000F, 16.686F, -18.000F, 14.000F, -11.000F, -30.099F, 23.680F, -11.000F);
        addLeg(root.getChild("leg_r_upper__3"), root.getChild("leg_r_upper__3").getChild("leg_r_lower__3"), true, 1, 8.000F, 16.686F, 18.000F, 14.000F, -3.000F, 30.099F, 23.680F, -3.000F);
        addLeg(root.getChild("leg_l_upper__3"), root.getChild("leg_l_upper__3").getChild("leg_l_lower__3"), false, 1, 8.000F, 16.686F, -18.000F, 14.000F, -3.000F, -30.099F, 23.680F, -3.000F);
        addLeg(root.getChild("leg_r_upper_5"), root.getChild("leg_r_upper_5").getChild("leg_r_lower_5"), true, 2, 8.000F, 16.686F, 18.000F, 14.000F, 5.000F, 30.099F, 23.680F, 5.000F);
        addLeg(root.getChild("leg_l_upper_5"), root.getChild("leg_l_upper_5").getChild("leg_l_lower_5"), false, 2, 8.000F, 16.686F, -18.000F, 14.000F, 5.000F, -30.099F, 23.680F, 5.000F);
        addLeg(root.getChild("leg_r_upper_12"), root.getChild("leg_r_upper_12").getChild("leg_r_lower_12"), true, 3, 8.000F, 16.686F, 18.000F, 14.000F, 12.000F, 30.099F, 23.680F, 12.000F);
        addLeg(root.getChild("leg_l_upper_12"), root.getChild("leg_l_upper_12").getChild("leg_l_lower_12"), false, 3, 8.000F, 16.686F, -18.000F, 14.000F, 12.000F, -30.099F, 23.680F, 12.000F);
        finishSetup();
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("bun_bottom", CubeListBuilder.create().texOffs(0, 0).addBox(-16F, -4.5F, -16F, 32F, 9F, 32F), PartPose.offsetAndRotation(0F, 13.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("lettuce", CubeListBuilder.create().texOffs(0, 256).addBox(-15F, -0.8F, -15F, 30F, 1.6F, 30F), PartPose.offsetAndRotation(0F, 8.4F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("patty", CubeListBuilder.create().texOffs(0, 192).addBox(-13F, -1.9F, -13F, 26F, 3.8F, 26F), PartPose.offsetAndRotation(0F, 5.9F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("cheese", CubeListBuilder.create().texOffs(0, 320).addBox(-14.5F, -0.7F, -14.5F, 29F, 1.4F, 29F), PartPose.offsetAndRotation(0F, 3.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tomato", CubeListBuilder.create().texOffs(0, 384).addBox(-12.5F, -0.8F, -12.5F, 25F, 1.6F, 25F), PartPose.offsetAndRotation(0F, 2.2F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("bun_top", CubeListBuilder.create().texOffs(0, 0).addBox(-16F, -3.55F, -16F, 32F, 7.1F, 32F), PartPose.offsetAndRotation(0F, -1.95F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("bun_dome", CubeListBuilder.create().texOffs(0, 0).addBox(-12.5F, -1.25F, -12.5F, 25F, 2.5F, 25F), PartPose.offsetAndRotation(0F, -6.55F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("seed__6__4", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -0.2F, -0.6F, 1.2F, 0.4F, 1.2F), PartPose.offsetAndRotation(-5.4F, -8F, -3.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("seed__2_2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -0.2F, -0.6F, 1.2F, 0.4F, 1.2F), PartPose.offsetAndRotation(-1.4F, -8F, 2.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("seed_2__5", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -0.2F, -0.6F, 1.2F, 0.4F, 1.2F), PartPose.offsetAndRotation(2.6F, -8F, -4.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("seed_5_1", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -0.2F, -0.6F, 1.2F, 0.4F, 1.2F), PartPose.offsetAndRotation(5.6F, -8F, 1.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("seed__4_5", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -0.2F, -0.6F, 1.2F, 0.4F, 1.2F), PartPose.offsetAndRotation(-3.4F, -8F, 5.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("seed_0_6", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -0.2F, -0.6F, 1.2F, 0.4F, 1.2F), PartPose.offsetAndRotation(0.6F, -8F, 6.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("seed_6__2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -0.2F, -0.6F, 1.2F, 0.4F, 1.2F), PartPose.offsetAndRotation(6.6F, -8F, -1.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("seed__1__6", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6F, -0.2F, -0.6F, 1.2F, 0.4F, 1.2F), PartPose.offsetAndRotation(-0.4F, -8F, -5.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_0", CubeListBuilder.create().texOffs(0, 512).addBox(-0.02F, -2.2F, -5.925F, 2.6F, 3.4F, 0.55F), PartPose.offsetAndRotation(-9.75F, 2.8F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_1", CubeListBuilder.create().texOffs(0, 512).addBox(0.51F, -2.2F, -5.925F, 2.6F, 3.4F, 0.55F), PartPose.offsetAndRotation(-6.05F, 2.8F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_2", CubeListBuilder.create().texOffs(0, 512).addBox(1.04F, -2.2F, -5.925F, 2.6F, 3.4F, 0.55F), PartPose.offsetAndRotation(-2.35F, 2.8F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_3", CubeListBuilder.create().texOffs(0, 512).addBox(1.59F, -2.2F, -5.925F, 2.6F, 3.4F, 0.55F), PartPose.offsetAndRotation(1.35F, 2.8F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_4", CubeListBuilder.create().texOffs(0, 512).addBox(2.12F, -2.2F, -5.925F, 2.6F, 3.4F, 0.55F), PartPose.offsetAndRotation(5.05F, 2.8F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_0", CubeListBuilder.create().texOffs(0, 512).addBox(-0.82F, -2.1F, -5.925F, 2.6F, 3.6F, 0.55F), PartPose.offsetAndRotation(-8.95F, 7.7F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_1", CubeListBuilder.create().texOffs(0, 512).addBox(-0.29F, -2.1F, -5.925F, 2.6F, 3.6F, 0.55F), PartPose.offsetAndRotation(-5.25F, 7.7F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_2", CubeListBuilder.create().texOffs(0, 512).addBox(0.24F, -2.1F, -5.925F, 2.6F, 3.6F, 0.55F), PartPose.offsetAndRotation(-1.55F, 7.7F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_3", CubeListBuilder.create().texOffs(0, 512).addBox(0.79F, -2.1F, -5.925F, 2.6F, 3.6F, 0.55F), PartPose.offsetAndRotation(2.15F, 7.7F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_4", CubeListBuilder.create().texOffs(0, 512).addBox(1.32F, -2.1F, -5.925F, 2.6F, 3.6F, 0.55F), PartPose.offsetAndRotation(5.85F, 7.7F, -10.425F, 0F, 0F, 0F));
        root.addOrReplaceChild("leg_r_coxa__11", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 4F, 1.8F, 2.2F), PartPose.offsetAndRotation(14F, 14F, -11F, 0F, 0F, 0F));
        PartDefinition p0 = root.addOrReplaceChild("leg_r_upper__11", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 8F, 1.8F, 2.2F), PartPose.offsetAndRotation(18F, 14F, -11F, 0F, 0F, -0.524F));
        p0.addOrReplaceChild("leg_r_lower__11", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 16.686F, 1.8F, 2.2F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.745F));
        root.addOrReplaceChild("leg_l_coxa__11", CubeListBuilder.create().texOffs(0, 640).addBox(-4F, -0.9F, -1.1F, 4F, 1.8F, 2.2F), PartPose.offsetAndRotation(-14F, 14F, -11F, 0F, 0F, 0F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_upper__11", CubeListBuilder.create().texOffs(0, 640).addBox(-8F, -0.9F, -1.1F, 8F, 1.8F, 2.2F), PartPose.offsetAndRotation(-18F, 14F, -11F, 0F, 0F, 0.524F));
        p1.addOrReplaceChild("leg_l_lower__11", CubeListBuilder.create().texOffs(0, 640).addBox(-16.686F, -0.9F, -1.1F, 16.686F, 1.8F, 2.2F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.745F));
        root.addOrReplaceChild("leg_r_coxa__3", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 4F, 1.8F, 2.2F), PartPose.offsetAndRotation(14F, 14F, -3F, 0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_upper__3", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 8F, 1.8F, 2.2F), PartPose.offsetAndRotation(18F, 14F, -3F, 0F, 0F, -0.524F));
        p2.addOrReplaceChild("leg_r_lower__3", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 16.686F, 1.8F, 2.2F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.745F));
        root.addOrReplaceChild("leg_l_coxa__3", CubeListBuilder.create().texOffs(0, 640).addBox(-4F, -0.9F, -1.1F, 4F, 1.8F, 2.2F), PartPose.offsetAndRotation(-14F, 14F, -3F, 0F, 0F, 0F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_upper__3", CubeListBuilder.create().texOffs(0, 640).addBox(-8F, -0.9F, -1.1F, 8F, 1.8F, 2.2F), PartPose.offsetAndRotation(-18F, 14F, -3F, 0F, 0F, 0.524F));
        p3.addOrReplaceChild("leg_l_lower__3", CubeListBuilder.create().texOffs(0, 640).addBox(-16.686F, -0.9F, -1.1F, 16.686F, 1.8F, 2.2F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.745F));
        root.addOrReplaceChild("leg_r_coxa_5", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 4F, 1.8F, 2.2F), PartPose.offsetAndRotation(14F, 14F, 5F, 0F, 0F, 0F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_upper_5", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 8F, 1.8F, 2.2F), PartPose.offsetAndRotation(18F, 14F, 5F, 0F, 0F, -0.524F));
        p4.addOrReplaceChild("leg_r_lower_5", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 16.686F, 1.8F, 2.2F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.745F));
        root.addOrReplaceChild("leg_l_coxa_5", CubeListBuilder.create().texOffs(0, 640).addBox(-4F, -0.9F, -1.1F, 4F, 1.8F, 2.2F), PartPose.offsetAndRotation(-14F, 14F, 5F, 0F, 0F, 0F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_upper_5", CubeListBuilder.create().texOffs(0, 640).addBox(-8F, -0.9F, -1.1F, 8F, 1.8F, 2.2F), PartPose.offsetAndRotation(-18F, 14F, 5F, 0F, 0F, 0.524F));
        p5.addOrReplaceChild("leg_l_lower_5", CubeListBuilder.create().texOffs(0, 640).addBox(-16.686F, -0.9F, -1.1F, 16.686F, 1.8F, 2.2F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.745F));
        root.addOrReplaceChild("leg_r_coxa_12", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 4F, 1.8F, 2.2F), PartPose.offsetAndRotation(14F, 14F, 12F, 0F, 0F, 0F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_upper_12", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 8F, 1.8F, 2.2F), PartPose.offsetAndRotation(18F, 14F, 12F, 0F, 0F, -0.524F));
        p6.addOrReplaceChild("leg_r_lower_12", CubeListBuilder.create().texOffs(0, 640).addBox(0F, -0.9F, -1.1F, 16.686F, 1.8F, 2.2F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.745F));
        root.addOrReplaceChild("leg_l_coxa_12", CubeListBuilder.create().texOffs(0, 640).addBox(-4F, -0.9F, -1.1F, 4F, 1.8F, 2.2F), PartPose.offsetAndRotation(-14F, 14F, 12F, 0F, 0F, 0F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_upper_12", CubeListBuilder.create().texOffs(0, 640).addBox(-8F, -0.9F, -1.1F, 8F, 1.8F, 2.2F), PartPose.offsetAndRotation(-18F, 14F, 12F, 0F, 0F, 0.524F));
        p7.addOrReplaceChild("leg_l_lower_12", CubeListBuilder.create().texOffs(0, 640).addBox(-16.686F, -0.9F, -1.1F, 16.686F, 1.8F, 2.2F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.745F));
        root.addOrReplaceChild("fang_l_upper", CubeListBuilder.create().texOffs(0, 512).addBox(-1.6F, -1.7F, -0.325F, 3.2F, 3.4F, 0.65F), PartPose.offsetAndRotation(-13F, 2.3F, -16.125F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_l_tip", CubeListBuilder.create().texOffs(0, 512).addBox(-0.6F, -1.2F, -0.325F, 1.2F, 2.4F, 0.65F), PartPose.offsetAndRotation(-13F, 5.2F, -16.125F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_r_upper", CubeListBuilder.create().texOffs(0, 512).addBox(-1.6F, -1.7F, -0.325F, 3.2F, 3.4F, 0.65F), PartPose.offsetAndRotation(13F, 2.3F, -16.125F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_r_tip", CubeListBuilder.create().texOffs(0, 512).addBox(-0.6F, -1.2F, -0.325F, 1.2F, 2.4F, 0.65F), PartPose.offsetAndRotation(13F, 5.2F, -16.125F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
