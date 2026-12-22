package com.devourers.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class PoopModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    public PoopModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_upper__10"), root.getChild("leg_r_upper__10").getChild("leg_r_lower__10"), true, 0, 8.000F, 13.494F, 18.000F, 17.000F, -10.000F, 29.007F, 23.680F, -10.000F);
        addLeg(root.getChild("leg_l_upper__10"), root.getChild("leg_l_upper__10").getChild("leg_l_lower__10"), false, 0, 8.000F, 13.494F, -18.000F, 17.000F, -10.000F, -29.007F, 23.680F, -10.000F);
        addLeg(root.getChild("leg_r_upper__3"), root.getChild("leg_r_upper__3").getChild("leg_r_lower__3"), true, 1, 8.000F, 13.494F, 18.000F, 17.000F, -3.000F, 29.007F, 23.680F, -3.000F);
        addLeg(root.getChild("leg_l_upper__3"), root.getChild("leg_l_upper__3").getChild("leg_l_lower__3"), false, 1, 8.000F, 13.494F, -18.000F, 17.000F, -3.000F, -29.007F, 23.680F, -3.000F);
        addLeg(root.getChild("leg_r_upper_4"), root.getChild("leg_r_upper_4").getChild("leg_r_lower_4"), true, 2, 8.000F, 13.494F, 18.000F, 17.000F, 4.000F, 29.007F, 23.680F, 4.000F);
        addLeg(root.getChild("leg_l_upper_4"), root.getChild("leg_l_upper_4").getChild("leg_l_lower_4"), false, 2, 8.000F, 13.494F, -18.000F, 17.000F, 4.000F, -29.007F, 23.680F, 4.000F);
        addLeg(root.getChild("leg_r_upper_11"), root.getChild("leg_r_upper_11").getChild("leg_r_lower_11"), true, 3, 8.000F, 13.494F, 18.000F, 17.000F, 11.000F, 29.007F, 23.680F, 11.000F);
        addLeg(root.getChild("leg_l_upper_11"), root.getChild("leg_l_upper_11").getChild("leg_l_lower_11"), false, 3, 8.000F, 13.494F, -18.000F, 17.000F, 11.000F, -29.007F, 23.680F, 11.000F);
        finishSetup();
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("tier1", CubeListBuilder.create().texOffs(0, 0).addBox(-14F, -4F, -14F, 28F, 8F, 28F), PartPose.offsetAndRotation(0F, 17F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tier2", CubeListBuilder.create().texOffs(0, 0).addBox(-11F, -3F, -11F, 22F, 6F, 22F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tier3", CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, -2.5F, -8.5F, 17F, 5F, 17F), PartPose.offsetAndRotation(0F, 4.5F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tip1", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -2F, -4.5F, 9F, 4F, 9F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("tip2", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -1.25F, -2F, 4F, 2.5F, 4F), PartPose.offsetAndRotation(1.5F, -3.25F, 0.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_l", CubeListBuilder.create().texOffs(0, 256).addBox(-2.85F, -2.7F, -0.325F, 5.7F, 5.4F, 0.65F), PartPose.offsetAndRotation(-6.45F, 9.1F, -11.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_r", CubeListBuilder.create().texOffs(0, 256).addBox(-0.85F, -2.7F, -0.325F, 5.7F, 5.4F, 0.65F), PartPose.offsetAndRotation(4.45F, 9.1F, -11.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_l", CubeListBuilder.create().texOffs(0, 192).addBox(-0.9F, -1.3F, -0.15F, 1.8F, 2.6F, 0.3F), PartPose.offsetAndRotation(-6.3F, 9.5F, -11.65F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_r", CubeListBuilder.create().texOffs(0, 192).addBox(1.1F, -1.3F, -0.15F, 1.8F, 2.6F, 0.3F), PartPose.offsetAndRotation(4.3F, 9.5F, -11.65F, 0F, 0F, 0F));
        root.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(0, 192).addBox(-6.2F, 0F, 0.05F, 6.2F, 1.4F, 0.65F), PartPose.offsetAndRotation(-3.4F, 5.6F, -11.35F, 0F, 0F, 0.209F));
        root.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(0, 192).addBox(0F, 0F, 0.05F, 6.2F, 1.4F, 0.65F), PartPose.offsetAndRotation(3.4F, 5.6F, -11.35F, 0F, 0F, -0.209F));
        root.addOrReplaceChild("lip_top", CubeListBuilder.create().texOffs(0, 320).addBox(-10F, -0.8F, -0.275F, 20F, 1.6F, 0.55F), PartPose.offsetAndRotation(0F, 14F, -14.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("lip_bottom", CubeListBuilder.create().texOffs(0, 320).addBox(-10F, -0.8F, -0.275F, 20F, 1.6F, 0.55F), PartPose.offsetAndRotation(0F, 19.8F, -14.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("lip_l", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -2.1F, -0.275F, 1.8F, 4.2F, 0.55F), PartPose.offsetAndRotation(-9.1F, 16.9F, -14.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("lip_r", CubeListBuilder.create().texOffs(0, 320).addBox(-0.9F, -2.1F, -0.275F, 1.8F, 4.2F, 0.55F), PartPose.offsetAndRotation(9.1F, 16.9F, -14.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("maw", CubeListBuilder.create().texOffs(0, 384).addBox(-8.2F, -2.1F, -0.25F, 16.4F, 4.2F, 0.5F), PartPose.offsetAndRotation(0F, 16.9F, -14.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_0", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(-6.4F, 15.45F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_0", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(-6.4F, 18.35F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_1", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(-3.25F, 15.45F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_1", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(-3.25F, 18.35F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_2", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(-0.1F, 15.45F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_2", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(-0.1F, 18.35F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_3", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(3.05F, 15.45F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_3", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(3.05F, 18.35F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_top_4", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(6.2F, 15.45F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_bottom_4", CubeListBuilder.create().texOffs(0, 448).addBox(-1.1F, -0.65F, -0.3F, 2.2F, 1.3F, 0.6F), PartPose.offsetAndRotation(6.2F, 18.35F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(0, 448).addBox(-0.85F, -2F, -0.3F, 1.7F, 4F, 0.6F), PartPose.offsetAndRotation(-7.75F, 16.8F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(0, 448).addBox(-0.85F, -2F, -0.3F, 1.7F, 4F, 0.6F), PartPose.offsetAndRotation(7.75F, 16.8F, -14.3F, 0F, 0F, 0F));
        root.addOrReplaceChild("leg_r_coxa__10", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 4F, 1.8F, 2.4F), PartPose.offsetAndRotation(14F, 17F, -10F, 0F, 0F, 0F));
        PartDefinition p0 = root.addOrReplaceChild("leg_r_upper__10", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 8F, 1.8F, 2.4F), PartPose.offsetAndRotation(18F, 17F, -10F, 0F, 0F, -0.524F));
        p0.addOrReplaceChild("leg_r_lower__10", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 13.494F, 1.8F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.745F));
        root.addOrReplaceChild("leg_l_coxa__10", CubeListBuilder.create().texOffs(0, 64).addBox(-4F, -0.9F, -1.2F, 4F, 1.8F, 2.4F), PartPose.offsetAndRotation(-14F, 17F, -10F, 0F, 0F, 0F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_upper__10", CubeListBuilder.create().texOffs(0, 64).addBox(-8F, -0.9F, -1.2F, 8F, 1.8F, 2.4F), PartPose.offsetAndRotation(-18F, 17F, -10F, 0F, 0F, 0.524F));
        p1.addOrReplaceChild("leg_l_lower__10", CubeListBuilder.create().texOffs(0, 64).addBox(-13.494F, -0.9F, -1.2F, 13.494F, 1.8F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.745F));
        root.addOrReplaceChild("leg_r_coxa__3", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 4F, 1.8F, 2.4F), PartPose.offsetAndRotation(14F, 17F, -3F, 0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_upper__3", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 8F, 1.8F, 2.4F), PartPose.offsetAndRotation(18F, 17F, -3F, 0F, 0F, -0.524F));
        p2.addOrReplaceChild("leg_r_lower__3", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 13.494F, 1.8F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.745F));
        root.addOrReplaceChild("leg_l_coxa__3", CubeListBuilder.create().texOffs(0, 64).addBox(-4F, -0.9F, -1.2F, 4F, 1.8F, 2.4F), PartPose.offsetAndRotation(-14F, 17F, -3F, 0F, 0F, 0F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_upper__3", CubeListBuilder.create().texOffs(0, 64).addBox(-8F, -0.9F, -1.2F, 8F, 1.8F, 2.4F), PartPose.offsetAndRotation(-18F, 17F, -3F, 0F, 0F, 0.524F));
        p3.addOrReplaceChild("leg_l_lower__3", CubeListBuilder.create().texOffs(0, 64).addBox(-13.494F, -0.9F, -1.2F, 13.494F, 1.8F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.745F));
        root.addOrReplaceChild("leg_r_coxa_4", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 4F, 1.8F, 2.4F), PartPose.offsetAndRotation(14F, 17F, 4F, 0F, 0F, 0F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_upper_4", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 8F, 1.8F, 2.4F), PartPose.offsetAndRotation(18F, 17F, 4F, 0F, 0F, -0.524F));
        p4.addOrReplaceChild("leg_r_lower_4", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 13.494F, 1.8F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.745F));
        root.addOrReplaceChild("leg_l_coxa_4", CubeListBuilder.create().texOffs(0, 64).addBox(-4F, -0.9F, -1.2F, 4F, 1.8F, 2.4F), PartPose.offsetAndRotation(-14F, 17F, 4F, 0F, 0F, 0F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_upper_4", CubeListBuilder.create().texOffs(0, 64).addBox(-8F, -0.9F, -1.2F, 8F, 1.8F, 2.4F), PartPose.offsetAndRotation(-18F, 17F, 4F, 0F, 0F, 0.524F));
        p5.addOrReplaceChild("leg_l_lower_4", CubeListBuilder.create().texOffs(0, 64).addBox(-13.494F, -0.9F, -1.2F, 13.494F, 1.8F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.745F));
        root.addOrReplaceChild("leg_r_coxa_11", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 4F, 1.8F, 2.4F), PartPose.offsetAndRotation(14F, 17F, 11F, 0F, 0F, 0F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_upper_11", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 8F, 1.8F, 2.4F), PartPose.offsetAndRotation(18F, 17F, 11F, 0F, 0F, -0.524F));
        p6.addOrReplaceChild("leg_r_lower_11", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.9F, -1.2F, 13.494F, 1.8F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.745F));
        root.addOrReplaceChild("leg_l_coxa_11", CubeListBuilder.create().texOffs(0, 64).addBox(-4F, -0.9F, -1.2F, 4F, 1.8F, 2.4F), PartPose.offsetAndRotation(-14F, 17F, 11F, 0F, 0F, 0F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_upper_11", CubeListBuilder.create().texOffs(0, 64).addBox(-8F, -0.9F, -1.2F, 8F, 1.8F, 2.4F), PartPose.offsetAndRotation(-18F, 17F, 11F, 0F, 0F, 0.524F));
        p7.addOrReplaceChild("leg_l_lower_11", CubeListBuilder.create().texOffs(0, 64).addBox(-13.494F, -0.9F, -1.2F, 13.494F, 1.8F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.745F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
