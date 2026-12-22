package com.devourers.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class TowTruckModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;
    private final ModelPart boomArmPart;
    private final ModelPart cablePart;
    private final ModelPart hookPart;
    private final ModelPart hookTipPart;

    public TowTruckModel(ModelPart root) {
        super(root);
        this.boomArmPart = root.getChild("boom_arm");
        this.cablePart = root.getChild("cable");
        this.hookPart = root.getChild("hook");
        this.hookTipPart = root.getChild("hook_tip");
        addLeg(root.getChild("leg_r_p_13_upper"), root.getChild("leg_r_p_13_upper").getChild("leg_r_p_13_lower"), true, 0, 8F, 27.1882F, 14F, 8F, -13F, 26.6552F, 23.59F, -13F);
        addLeg(root.getChild("leg_l_p_13_upper"), root.getChild("leg_l_p_13_upper").getChild("leg_l_p_13_lower"), false, 1, 8F, 27.1882F, -14F, 8F, -13F, -26.6552F, 23.59F, -13F);
        addLeg(root.getChild("leg_r_p_5_upper"), root.getChild("leg_r_p_5_upper").getChild("leg_r_p_5_lower"), true, 2, 8F, 27.1882F, 14F, 8F, -5F, 26.6552F, 23.59F, -5F);
        addLeg(root.getChild("leg_l_p_5_upper"), root.getChild("leg_l_p_5_upper").getChild("leg_l_p_5_lower"), false, 3, 8F, 27.1882F, -14F, 8F, -5F, -26.6552F, 23.59F, -5F);
        addLeg(root.getChild("leg_r_p_3_upper"), root.getChild("leg_r_p_3_upper").getChild("leg_r_p_3_lower"), true, 4, 8F, 27.1882F, 14F, 8F, 3F, 26.6552F, 23.59F, 3F);
        addLeg(root.getChild("leg_l_p_3_upper"), root.getChild("leg_l_p_3_upper").getChild("leg_l_p_3_lower"), false, 5, 8F, 27.1882F, -14F, 8F, 3F, -26.6552F, 23.59F, 3F);
        addLeg(root.getChild("leg_r_p_11_upper"), root.getChild("leg_r_p_11_upper").getChild("leg_r_p_11_lower"), true, 6, 8F, 27.1882F, 14F, 8F, 11F, 26.6552F, 23.59F, 11F);
        addLeg(root.getChild("leg_l_p_11_upper"), root.getChild("leg_l_p_11_upper").getChild("leg_l_p_11_lower"), false, 7, 8F, 27.1882F, -14F, 8F, 11F, -26.6552F, 23.59F, 11F);
        finishSetup();
    }

    @Override
    public void setupAnim(DevourerRenderState state) {
        super.setupAnim(state);
        this.boomArmPart.xRot = state.towBoomPitch;
        this.boomArmPart.yRot = 0.0F;
        // While the boom hook is flying, the separate renderer draws the cable and
        // hook at their live positions, so hide the static hanging crane parts.
        boolean staticCrane = !state.towHookActive;
        this.cablePart.visible = staticCrane;
        this.hookPart.visible = staticCrane;
        this.hookTipPart.visible = staticCrane;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("leg_r_p_13_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 5F, 2.4F, 2.4F), PartPose.offsetAndRotation(9F, 8F, -13F, 0F, 0F, 0F));
        PartDefinition p0 = root.addOrReplaceChild("leg_r_p_13_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(14F, 8F, -13F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_p_13_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 27.1882F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_13_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(-5F, -1.2F, -1.2F, 5F, 2.4F, 2.4F), PartPose.offsetAndRotation(-9F, 8F, -13F, 0F, 0F, 0F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_p_13_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-14F, 8F, -13F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_p_13_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-27.1882F, -1.2F, -1.2F, 27.1882F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("leg_r_p_5_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 5F, 2.4F, 2.4F), PartPose.offsetAndRotation(9F, 8F, -5F, 0F, 0F, 0F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_p_5_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(14F, 8F, -5F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_p_5_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 27.1882F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_5_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(-5F, -1.2F, -1.2F, 5F, 2.4F, 2.4F), PartPose.offsetAndRotation(-9F, 8F, -5F, 0F, 0F, 0F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_p_5_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-14F, 8F, -5F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_p_5_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-27.1882F, -1.2F, -1.2F, 27.1882F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("leg_r_p_3_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 5F, 2.4F, 2.4F), PartPose.offsetAndRotation(9F, 8F, 3F, 0F, 0F, 0F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_p_3_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(14F, 8F, 3F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_p_3_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 27.1882F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_3_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(-5F, -1.2F, -1.2F, 5F, 2.4F, 2.4F), PartPose.offsetAndRotation(-9F, 8F, 3F, 0F, 0F, 0F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_p_3_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-14F, 8F, 3F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_p_3_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-27.1882F, -1.2F, -1.2F, 27.1882F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("leg_r_p_11_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 5F, 2.4F, 2.4F), PartPose.offsetAndRotation(9F, 8F, 11F, 0F, 0F, 0F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_p_11_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(14F, 8F, 11F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_p_11_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 27.1882F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        root.addOrReplaceChild("leg_l_p_11_coxa", CubeListBuilder.create().texOffs(0, 192).addBox(-5F, -1.2F, -1.2F, 5F, 2.4F, 2.4F), PartPose.offsetAndRotation(-9F, 8F, 11F, 0F, 0F, 0F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_p_11_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-14F, 8F, 11F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_p_11_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-27.1882F, -1.2F, -1.2F, 27.1882F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("chassis", CubeListBuilder.create().texOffs(0, 64).addBox(-10F, -1F, -18F, 20F, 2F, 36F), PartPose.offsetAndRotation(0F, 13F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab", CubeListBuilder.create().texOffs(0, 0).addBox(-9F, -7F, -7F, 18F, 14F, 14F), PartPose.offsetAndRotation(0F, 5F, -3F, 0F, 0F, 0F));
        root.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(0, 0).addBox(-9F, -4.4F, -4.5F, 18F, 7.4F, 9F), PartPose.offsetAndRotation(0F, 9F, -14.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("bed", CubeListBuilder.create().texOffs(0, 64).addBox(-9F, -3F, -7F, 18F, 6F, 14F), PartPose.offsetAndRotation(0F, 9F, 11F, 0F, 0F, 0F));
        root.addOrReplaceChild("bed_rail_l", CubeListBuilder.create().texOffs(0, 0).addBox(-0.3F, -1.2F, -7F, 0.6F, 2.4F, 14F), PartPose.offsetAndRotation(-8.7F, 5.2F, 11F, 0F, 0F, 0F));
        root.addOrReplaceChild("bed_rail_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.3F, -1.2F, -7F, 0.6F, 2.4F, 14F), PartPose.offsetAndRotation(8.7F, 5.2F, 11F, 0F, 0F, 0F));
        root.addOrReplaceChild("bumper", CubeListBuilder.create().texOffs(0, 384).addBox(-10F, -1.5F, -0.5F, 20F, 3F, 1F), PartPose.offsetAndRotation(0F, 12F, -19.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_l", CubeListBuilder.create().texOffs(0, 576).addBox(-2.85F, -2.8F, -0.3F, 3F, 2.8F, 0.4F), PartPose.offsetAndRotation(-6.1F, 9F, -19.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("headlight_r", CubeListBuilder.create().texOffs(0, 576).addBox(-0.15F, -2.8F, -0.3F, 3F, 2.8F, 0.4F), PartPose.offsetAndRotation(6.1F, 9F, -19.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_l", CubeListBuilder.create().texOffs(0, 256).addBox(-1.1F, -1.5F, -0.25F, 2.2F, 3F, 0.5F), PartPose.offsetAndRotation(-1.3F, 9.9F, -19.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_r", CubeListBuilder.create().texOffs(0, 256).addBox(-1.1F, -1.5F, -0.25F, 2.2F, 3F, 0.5F), PartPose.offsetAndRotation(1.3F, 9.9F, -19.15F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_l_base", CubeListBuilder.create().texOffs(0, 256).addBox(-1.3F, -0.5F, -0.725F, 2.4F, 1.8F, 0.65F), PartPose.offsetAndRotation(-3.7F, 9.5F, -19.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_l_tip", CubeListBuilder.create().texOffs(0, 256).addBox(-0.7F, -5.4F, -0.725F, 1.2F, 2.2F, 0.65F), PartPose.offsetAndRotation(-3.7F, 12.2F, -19.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_r_base", CubeListBuilder.create().texOffs(0, 256).addBox(-1.1F, -0.5F, -0.725F, 2.4F, 1.8F, 0.65F), PartPose.offsetAndRotation(3.7F, 9.5F, -19.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_r_tip", CubeListBuilder.create().texOffs(0, 256).addBox(-0.5F, -5.4F, -0.725F, 1.2F, 2.2F, 0.65F), PartPose.offsetAndRotation(3.7F, 12.2F, -19.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("windshield", CubeListBuilder.create().texOffs(0, 320).addBox(-8F, -3.9F, -0.35F, 16F, 7.4F, 0.7F), PartPose.offsetAndRotation(0F, 2.5F, -10.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_l", CubeListBuilder.create().texOffs(0, 256).addBox(-2.4F, -3.4F, -0.3F, 4.8F, 5.2F, 0.6F), PartPose.offsetAndRotation(-4F, 2F, -10.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_r", CubeListBuilder.create().texOffs(0, 256).addBox(-2.4F, -3.4F, -0.3F, 4.8F, 5.2F, 0.6F), PartPose.offsetAndRotation(4F, 2F, -10.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_l", CubeListBuilder.create().texOffs(0, 64).addBox(-1.6F, -2.6F, -0.125F, 3.2F, 3.6F, 0.25F), PartPose.offsetAndRotation(-4F, 2F, -11.075F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_r", CubeListBuilder.create().texOffs(0, 64).addBox(-1.6F, -2.6F, -0.125F, 3.2F, 3.6F, 0.25F), PartPose.offsetAndRotation(4F, 2F, -11.075F, 0F, 0F, 0F));
        root.addOrReplaceChild("taillight_l", CubeListBuilder.create().texOffs(0, 512).addBox(-1F, -1F, -0.3F, 2F, 2F, 0.6F), PartPose.offsetAndRotation(-7F, 9F, 18.1F, 0F, 0F, 0F));
        root.addOrReplaceChild("taillight_r", CubeListBuilder.create().texOffs(0, 512).addBox(-1F, -1F, -0.3F, 2F, 2F, 0.6F), PartPose.offsetAndRotation(7F, 9F, 18.1F, 0F, 0F, 0F));
        root.addOrReplaceChild("boom_mount", CubeListBuilder.create().texOffs(0, 64).addBox(-3F, -2.5F, -2F, 6F, 5F, 4F), PartPose.offsetAndRotation(0F, 4.5F, 8F, 0F, 0F, 0F));
        root.addOrReplaceChild("boom_arm", CubeListBuilder.create().texOffs(0, 64).addBox(-2F, -1F, 0F, 4F, 2F, 16F), PartPose.offsetAndRotation(0F, 4F, 8F, 0.5236F, 0F, 0F));
        root.addOrReplaceChild("cable", CubeListBuilder.create().texOffs(0, 384).addBox(-0.5F, 1.75F, -0.45F, 1F, 8.5F, 0.9F), PartPose.offsetAndRotation(0F, -5.25F, 21.65F, 0F, 0F, 0F));
        root.addOrReplaceChild("hook", CubeListBuilder.create().texOffs(0, 384).addBox(-2F, 5.15F, -0.5F, 4F, 1.8F, 1F), PartPose.offsetAndRotation(0F, -0.35F, 21.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("hook_tip", CubeListBuilder.create().texOffs(0, 384).addBox(-0.6F, 5.45F, -0.4F, 1.2F, 1.3F, 0.8F), PartPose.offsetAndRotation(-1.4F, 1.15F, 21.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_r_front", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -4F, -4F, 4F, 8F, 8F), PartPose.offsetAndRotation(12F, 14F, -11F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_r_rear", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -4F, -4.5F, 4F, 8F, 9F), PartPose.offsetAndRotation(12F, 14F, 10.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_r_front", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -2F, -2F, 0.4F, 4F, 4F), PartPose.offsetAndRotation(14.2F, 14F, -11F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_r_rear", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -2F, -2F, 0.4F, 4F, 4F), PartPose.offsetAndRotation(14.2F, 14F, 10F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_l_front", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -4F, -4F, 4F, 8F, 8F), PartPose.offsetAndRotation(-12F, 14F, -11F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_l_rear", CubeListBuilder.create().texOffs(0, 192).addBox(-2F, -4F, -4.5F, 4F, 8F, 9F), PartPose.offsetAndRotation(-12F, 14F, 10.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_l_front", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -2F, -2F, 0.4F, 4F, 4F), PartPose.offsetAndRotation(-14.2F, 14F, -11F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_l_rear", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -2F, -2F, 0.4F, 4F, 4F), PartPose.offsetAndRotation(-14.2F, 14F, 10F, 0F, 0F, 0F));
        root.addOrReplaceChild("rust_hood", CubeListBuilder.create().texOffs(0, 448).addBox(-2F, -1.525F, -2F, 4F, 0.35F, 4F), PartPose.offsetAndRotation(-4F, 5.875F, -15F, 0F, 0F, 0F));
        root.addOrReplaceChild("rust_cab", CubeListBuilder.create().texOffs(0, 448).addBox(-0.15F, -1.75F, -1.75F, 0.3F, 3.5F, 3.5F), PartPose.offsetAndRotation(-9.1F, 1.25F, 1.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("rust_bed", CubeListBuilder.create().texOffs(0, 448).addBox(-0.15F, -0.75F, -2F, 0.3F, 1.5F, 4F), PartPose.offsetAndRotation(9.1F, 5.25F, 10F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
