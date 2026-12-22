package com.devourers.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ForkliftModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;
    /** How far the forklift forks travel when fully raised, in model pixels. */
    public static final float FORK_LIFT_PIXELS = 9.0F;

    private final ModelPart forkCarriage;
    private final ModelPart forkLeft;
    private final ModelPart forkRight;

    public ForkliftModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_p_6_upper"), root.getChild("leg_r_p_6_upper").getChild("leg_r_p_6_lower"), true, 0, 8F, 14.517F, 6F, 16F, -6F, 17.792F, 23.5F, -6F);
        addLeg(root.getChild("leg_l_p_6_upper"), root.getChild("leg_l_p_6_upper").getChild("leg_l_p_6_lower"), false, 1, 8F, 14.517F, -6F, 16F, -6F, -17.792F, 23.5F, -6F);
        addLeg(root.getChild("leg_r_p_1_upper"), root.getChild("leg_r_p_1_upper").getChild("leg_r_p_1_lower"), true, 2, 8F, 14.517F, 6F, 16F, -1F, 17.792F, 23.5F, -1F);
        addLeg(root.getChild("leg_l_p_1_upper"), root.getChild("leg_l_p_1_upper").getChild("leg_l_p_1_lower"), false, 3, 8F, 14.517F, -6F, 16F, -1F, -17.792F, 23.5F, -1F);
        addLeg(root.getChild("leg_r_p_4_upper"), root.getChild("leg_r_p_4_upper").getChild("leg_r_p_4_lower"), true, 4, 8F, 14.517F, 6F, 16F, 4F, 17.792F, 23.5F, 4F);
        addLeg(root.getChild("leg_l_p_4_upper"), root.getChild("leg_l_p_4_upper").getChild("leg_l_p_4_lower"), false, 5, 8F, 14.517F, -6F, 16F, 4F, -17.792F, 23.5F, 4F);
        addLeg(root.getChild("leg_r_p_9_upper"), root.getChild("leg_r_p_9_upper").getChild("leg_r_p_9_lower"), true, 6, 8F, 14.517F, 6F, 16F, 9F, 17.792F, 23.5F, 9F);
        addLeg(root.getChild("leg_l_p_9_upper"), root.getChild("leg_l_p_9_upper").getChild("leg_l_p_9_lower"), false, 7, 8F, 14.517F, -6F, 16F, 9F, -17.792F, 23.5F, 9F);
        this.forkCarriage = root.getChild("fork_carriage");
        this.forkLeft = root.getChild("fork_l");
        this.forkRight = root.getChild("fork_r");
        finishSetup();
    }

    @Override
    public void setupAnim(DevourerRenderState state) {
        super.setupAnim(state);
        // Forklift forks: lift/lower the whole carriage, vibrating while discharging.
        float lift = Math.clamp(state.forkliftLift, 0.0F, 1.0F);
        float offset = lift * FORK_LIFT_PIXELS;
        this.forkCarriage.y -= offset;
        this.forkLeft.y -= offset;
        this.forkRight.y -= offset;
        if (state.forkliftShocking) {
            float shake = Mth.sin(state.ageInTicks * 2.6F) * 0.45F;
            this.forkLeft.x += shake;
            this.forkRight.x -= shake;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("leg_r_p_6_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(6F, 16F, -6F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_p_6_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 14.517F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_p_6_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-6F, 16F, -6F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_p_6_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-14.517F, -1.2F, -1.2F, 14.517F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_p_1_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(6F, 16F, -1F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_p_1_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 14.517F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_p_1_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-6F, 16F, -1F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_p_1_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-14.517F, -1.2F, -1.2F, 14.517F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_p_4_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(6F, 16F, 4F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_p_4_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 14.517F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_p_4_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-6F, 16F, 4F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_p_4_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-14.517F, -1.2F, -1.2F, 14.517F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_p_9_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(6F, 16F, 9F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_p_9_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 14.517F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_p_9_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -1.2F, -1.2F, 8F, 2.4F, 2.4F), PartPose.offsetAndRotation(-6F, 16F, 9F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_p_9_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-14.517F, -1.2F, -1.2F, 14.517F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -3F, -10F, 12F, 6F, 20F), PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -7F, -6F, 11F, 14F, 12F), PartPose.offsetAndRotation(0F, 1F, -2F, 0F, 0F, 0F));
        root.addOrReplaceChild("visor", CubeListBuilder.create().texOffs(0, 64).addBox(-6.4F, -1F, -7F, 12.8F, 2F, 14F), PartPose.offsetAndRotation(0F, -6.8F, -2.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("windshield", CubeListBuilder.create().texOffs(0, 320).addBox(-5F, -5.5F, -0.3F, 10F, 11F, 0.6F), PartPose.offsetAndRotation(0F, 1.5F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_l", CubeListBuilder.create().texOffs(0, 128).addBox(-1.95F, -3.5F, -0.275F, 3.9F, 7F, 0.55F), PartPose.offsetAndRotation(-2.55F, 1F, -8.625F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_r", CubeListBuilder.create().texOffs(0, 128).addBox(-1.95F, -3.5F, -0.275F, 3.9F, 7F, 0.55F), PartPose.offsetAndRotation(2.55F, 1F, -8.625F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_l", CubeListBuilder.create().texOffs(0, 192).addBox(-0.85F, -1.55F, -0.15F, 1.7F, 3.1F, 0.3F), PartPose.offsetAndRotation(-2.35F, 2.15F, -9F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_r", CubeListBuilder.create().texOffs(0, 192).addBox(-0.85F, -1.55F, -0.15F, 1.7F, 3.1F, 0.3F), PartPose.offsetAndRotation(2.35F, 2.15F, -9F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_lid_l", CubeListBuilder.create().texOffs(0, 0).addBox(-2.3F, -1F, -0.475F, 4.6F, 2F, 0.95F), PartPose.offsetAndRotation(-2.5F, -1.9F, -8.725F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_lid_r", CubeListBuilder.create().texOffs(0, 0).addBox(-2.3F, -1F, -0.475F, 4.6F, 2F, 0.95F), PartPose.offsetAndRotation(2.5F, -1.9F, -8.725F, 0F, 0F, 0F));
        root.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(0, 192).addBox(-3F, -0.9F, -0.25F, 6F, 1.8F, 0.5F), PartPose.offsetAndRotation(0F, 10.9F, -10.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_0", CubeListBuilder.create().texOffs(0, 128).addBox(-0.65F, -0.55F, -0.225F, 1.3F, 1.1F, 0.45F), PartPose.offsetAndRotation(-1.85F, 11.05F, -10.375F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_1", CubeListBuilder.create().texOffs(0, 128).addBox(-0.65F, -0.55F, -0.225F, 1.3F, 1.1F, 0.45F), PartPose.offsetAndRotation(0.25F, 11.05F, -10.375F, 0F, 0F, 0F));
        root.addOrReplaceChild("tooth_2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.65F, -0.55F, -0.225F, 1.3F, 1.1F, 0.45F), PartPose.offsetAndRotation(2.35F, 11.05F, -10.375F, 0F, 0F, 0F));
        root.addOrReplaceChild("fork_carriage", CubeListBuilder.create().texOffs(0, 384).addBox(-4.2F, -1.6F, -0.4F, 8.4F, 3.2F, 0.8F), PartPose.offsetAndRotation(0F, 13.8F, -9.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("fork_l", CubeListBuilder.create().texOffs(0, 704).addBox(-0.7F, -0.6F, -5.25F, 1.4F, 1.2F, 10.5F), PartPose.offsetAndRotation(-2.7F, 14.2F, -14.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("fork_r", CubeListBuilder.create().texOffs(0, 704).addBox(-0.7F, -0.6F, -5.25F, 1.4F, 1.2F, 10.5F), PartPose.offsetAndRotation(2.7F, 14.2F, -14.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("patch_l", CubeListBuilder.create().texOffs(0, 640).addBox(-0.15F, -2F, -7F, 0.3F, 4F, 14F), PartPose.offsetAndRotation(-6F, 11F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("patch_r", CubeListBuilder.create().texOffs(0, 640).addBox(-0.15F, -2F, -7F, 0.3F, 4F, 14F), PartPose.offsetAndRotation(6F, 11F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_r_front", CubeListBuilder.create().texOffs(0, 192).addBox(-1.35F, -2.5F, -2.5F, 2.7F, 5F, 5F), PartPose.offsetAndRotation(7.15F, 15.5F, -4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_r_rear", CubeListBuilder.create().texOffs(0, 192).addBox(-1.35F, -2.5F, -2.5F, 2.7F, 5F, 5F), PartPose.offsetAndRotation(7.15F, 15.5F, 5.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_r_front", CubeListBuilder.create().texOffs(0, 384).addBox(-0.15F, -1.3F, -1.5F, 0.3F, 2.6F, 3F), PartPose.offsetAndRotation(8.65F, 15.5F, -4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_r_rear", CubeListBuilder.create().texOffs(0, 384).addBox(-0.15F, -1.3F, -1.5F, 0.3F, 2.6F, 3F), PartPose.offsetAndRotation(8.65F, 15.5F, 5.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_l_front", CubeListBuilder.create().texOffs(0, 192).addBox(-1.35F, -2.5F, -2.5F, 2.7F, 5F, 5F), PartPose.offsetAndRotation(-7.15F, 15.5F, -4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_l_rear", CubeListBuilder.create().texOffs(0, 192).addBox(-1.35F, -2.5F, -2.5F, 2.7F, 5F, 5F), PartPose.offsetAndRotation(-7.15F, 15.5F, 5.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_l_front", CubeListBuilder.create().texOffs(0, 384).addBox(-0.15F, -1.3F, -1.5F, 0.3F, 2.6F, 3F), PartPose.offsetAndRotation(-8.65F, 15.5F, -4.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_l_rear", CubeListBuilder.create().texOffs(0, 384).addBox(-0.15F, -1.3F, -1.5F, 0.3F, 2.6F, 3F), PartPose.offsetAndRotation(-8.65F, 15.5F, 5.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_l", CubeListBuilder.create().texOffs(0, 320).addBox(-0.15F, -3.5F, -4.25F, 0.3F, 7F, 8.5F), PartPose.offsetAndRotation(-5.6F, 1.5F, -2.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("window_r", CubeListBuilder.create().texOffs(0, 320).addBox(-0.15F, -3.5F, -4.25F, 0.3F, 7F, 8.5F), PartPose.offsetAndRotation(5.6F, 1.5F, -2.25F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
