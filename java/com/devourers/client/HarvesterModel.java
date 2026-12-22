package com.devourers.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class HarvesterModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    private final ModelPart[] reelParts;
    private final ModelPart[] feedAugerParts;

    public HarvesterModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_p_7_upper"), root.getChild("leg_r_p_7_upper").getChild("leg_r_p_7_lower"), true, 0, 8F, 16.5698F, 10F, 10F, -7F, 23.3946F, 23.5F, -7F);
        addLeg(root.getChild("leg_l_p_7_upper"), root.getChild("leg_l_p_7_upper").getChild("leg_l_p_7_lower"), false, 1, 8F, 16.5698F, -10F, 10F, -7F, -23.3946F, 23.5F, -7F);
        addLeg(root.getChild("leg_r_p_2_upper"), root.getChild("leg_r_p_2_upper").getChild("leg_r_p_2_lower"), true, 2, 8F, 16.5698F, 10F, 10F, -2F, 23.3946F, 23.5F, -2F);
        addLeg(root.getChild("leg_l_p_2_upper"), root.getChild("leg_l_p_2_upper").getChild("leg_l_p_2_lower"), false, 3, 8F, 16.5698F, -10F, 10F, -2F, -23.3946F, 23.5F, -2F);
        addLeg(root.getChild("leg_r_p_3_upper"), root.getChild("leg_r_p_3_upper").getChild("leg_r_p_3_lower"), true, 4, 8F, 16.5698F, 10F, 10F, 3F, 23.3946F, 23.5F, 3F);
        addLeg(root.getChild("leg_l_p_3_upper"), root.getChild("leg_l_p_3_upper").getChild("leg_l_p_3_lower"), false, 5, 8F, 16.5698F, -10F, 10F, 3F, -23.3946F, 23.5F, 3F);
        addLeg(root.getChild("leg_r_p_8_upper"), root.getChild("leg_r_p_8_upper").getChild("leg_r_p_8_lower"), true, 6, 8F, 16.5698F, 10F, 10F, 8F, 23.3946F, 23.5F, 8F);
        addLeg(root.getChild("leg_l_p_8_upper"), root.getChild("leg_l_p_8_upper").getChild("leg_l_p_8_lower"), false, 7, 8F, 16.5698F, -10F, 10F, 8F, -23.3946F, 23.5F, 8F);
        this.reelParts = new ModelPart[] {
                root.getChild("reel_spin_bat_0"), root.getChild("reel_spin_tine_0_0"), root.getChild("reel_spin_tine_0_1"), root.getChild("reel_spin_tine_0_2"),
                root.getChild("reel_spin_tine_0_3"), root.getChild("reel_spin_bat_1"), root.getChild("reel_spin_tine_1_0"), root.getChild("reel_spin_tine_1_1"),
                root.getChild("reel_spin_tine_1_2"), root.getChild("reel_spin_tine_1_3"), root.getChild("reel_spin_bat_2"), root.getChild("reel_spin_tine_2_0"),
                root.getChild("reel_spin_tine_2_1"), root.getChild("reel_spin_tine_2_2"), root.getChild("reel_spin_tine_2_3"), root.getChild("reel_spin_bat_3"),
                root.getChild("reel_spin_tine_3_0"), root.getChild("reel_spin_tine_3_1"), root.getChild("reel_spin_tine_3_2"), root.getChild("reel_spin_tine_3_3"),
                root.getChild("reel_spin_bat_4"), root.getChild("reel_spin_tine_4_0"), root.getChild("reel_spin_tine_4_1"), root.getChild("reel_spin_tine_4_2"),
                root.getChild("reel_spin_tine_4_3"), root.getChild("reel_spin_bat_5"), root.getChild("reel_spin_tine_5_0"), root.getChild("reel_spin_tine_5_1"),
                root.getChild("reel_spin_tine_5_2"), root.getChild("reel_spin_tine_5_3"), root.getChild("reel_spin_end_l_0"), root.getChild("reel_spin_end_l_1"),
                root.getChild("reel_spin_end_l_2"), root.getChild("reel_spin_end_r_0"), root.getChild("reel_spin_end_r_1"), root.getChild("reel_spin_end_r_2")
        };
        this.feedAugerParts = new ModelPart[] {
                root.getChild("feed_auger_spin_0"), root.getChild("feed_auger_spin_1"), root.getChild("feed_auger_spin_2"), root.getChild("feed_auger_spin_3")
        };
        finishSetup();
    }

    @Override
    public void setupAnim(DevourerRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        float attack = Math.max(0.0F, Math.min(1.0F, state.attackProgress));
        float bite = (float) Math.sin(attack * Math.PI);

        // The combine reel and the feed auger turn all the time and spin up
        // while the Harvester lunges at a target.
        float reelSpin = age * 0.26F + bite * 1.1F;
        for (ModelPart part : this.reelParts) {
            part.xRot += reelSpin;
        }
        float augerSpin = age * 0.14F + bite * 0.7F;
        for (ModelPart part : this.feedAugerParts) {
            part.xRot += augerSpin;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("leg_r_p_7_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.6F, -1.2F, 8F, 1.2F, 2.4F), PartPose.offsetAndRotation(10F, 10F, -7F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_p_7_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 16.5698F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_p_7_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.6F, -1.2F, 8F, 1.2F, 2.4F), PartPose.offsetAndRotation(-10F, 10F, -7F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_p_7_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-16.5698F, -1.2F, -1.2F, 16.5698F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_p_2_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.6F, -1.2F, 8F, 1.2F, 2.4F), PartPose.offsetAndRotation(10F, 10F, -2F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_p_2_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 16.5698F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_p_2_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.6F, -1.2F, 8F, 1.2F, 2.4F), PartPose.offsetAndRotation(-10F, 10F, -2F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_p_2_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-16.5698F, -1.2F, -1.2F, 16.5698F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_p_3_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.6F, -1.2F, 8F, 1.2F, 2.4F), PartPose.offsetAndRotation(10F, 10F, 3F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_p_3_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 16.5698F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_p_3_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.6F, -1.2F, 8F, 1.2F, 2.4F), PartPose.offsetAndRotation(-10F, 10F, 3F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_p_3_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-16.5698F, -1.2F, -1.2F, 16.5698F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_p_8_upper", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -0.6F, -1.2F, 8F, 1.2F, 2.4F), PartPose.offsetAndRotation(10F, 10F, 8F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_p_8_lower", CubeListBuilder.create().texOffs(0, 192).addBox(0F, -1.2F, -1.2F, 16.5698F, 2.4F, 2.4F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_p_8_upper", CubeListBuilder.create().texOffs(0, 192).addBox(-8F, -0.6F, -1.2F, 8F, 1.2F, 2.4F), PartPose.offsetAndRotation(-10F, 10F, 8F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_p_8_lower", CubeListBuilder.create().texOffs(0, 192).addBox(-16.5698F, -1.2F, -1.2F, 16.5698F, 2.4F, 2.4F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-10F, -4F, -10F, 20F, 8F, 20F), PartPose.offsetAndRotation(0F, 14F, 4F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -7F, -5F, 12F, 14F, 10F), PartPose.offsetAndRotation(0F, 3F, -3F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof", CubeListBuilder.create().texOffs(0, 64).addBox(-6.5F, -0.65F, -5.5F, 13F, 1.3F, 11F), PartPose.offsetAndRotation(0F, -4.55F, -3F, 0F, 0F, 0F));
        root.addOrReplaceChild("feeder", CubeListBuilder.create().texOffs(0, 0).addBox(-10F, -3.5F, -2.5F, 20F, 7F, 5F), PartPose.offsetAndRotation(0F, 15.5F, -7.5F, 0F, 0F, 0F));
        root.addOrReplaceChild("windshield", CubeListBuilder.create().texOffs(0, 320).addBox(-5F, -3.25F, -0.3F, 10F, 6.5F, 0.6F), PartPose.offsetAndRotation(0F, 0.25F, -8.1F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_l", CubeListBuilder.create().texOffs(0, 256).addBox(-1.85F, -2.25F, -0.25F, 3.7F, 4.5F, 0.5F), PartPose.offsetAndRotation(-2.55F, 0.25F, -8.45F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_white_r", CubeListBuilder.create().texOffs(0, 256).addBox(-1.85F, -2.25F, -0.25F, 3.7F, 4.5F, 0.5F), PartPose.offsetAndRotation(2.55F, 0.25F, -8.45F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_l", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -0.85F, -0.15F, 1.2F, 1.7F, 0.3F), PartPose.offsetAndRotation(-2.4F, 0.65F, -8.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("eye_pupil_r", CubeListBuilder.create().texOffs(0, 448).addBox(-0.6F, -0.85F, -0.15F, 1.2F, 1.7F, 0.3F), PartPose.offsetAndRotation(2.4F, 0.65F, -8.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(0, 64).addBox(-4.6F, -0.5F, -0.3F, 4.6F, 1F, 0.6F), PartPose.offsetAndRotation(-0.2F, -2.3F, -8.45F, 0F, 0F, 0.2443F));
        root.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(0, 64).addBox(0F, -0.5F, -0.3F, 4.6F, 1F, 0.6F), PartPose.offsetAndRotation(0.2F, -2.3F, -8.45F, 0F, 0F, -0.2443F));
        root.addOrReplaceChild("mirror_stalk_l", CubeListBuilder.create().texOffs(0, 128).addBox(-1.3F, -0.35F, -0.4F, 2.6F, 0.7F, 0.8F), PartPose.offsetAndRotation(-7.1F, -0.35F, -6F, 0F, 0F, 0F));
        root.addOrReplaceChild("mirror_l", CubeListBuilder.create().texOffs(0, 384).addBox(-0.45F, -1.1F, -0.7F, 0.9F, 2.2F, 1.4F), PartPose.offsetAndRotation(-8.75F, -0.3F, -5.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("mirror_stalk_r", CubeListBuilder.create().texOffs(0, 128).addBox(-1.3F, -0.35F, -0.4F, 2.6F, 0.7F, 0.8F), PartPose.offsetAndRotation(7.1F, -0.35F, -6F, 0F, 0F, 0F));
        root.addOrReplaceChild("mirror_r", CubeListBuilder.create().texOffs(0, 384).addBox(-0.45F, -1.1F, -0.7F, 0.9F, 2.2F, 1.4F), PartPose.offsetAndRotation(8.75F, -0.3F, -5.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_big_l", CubeListBuilder.create().texOffs(0, 192).addBox(-2.1F, -7F, -5F, 4.2F, 14F, 10F), PartPose.offsetAndRotation(-11.9F, 17F, 3F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_big_r", CubeListBuilder.create().texOffs(0, 192).addBox(-2.1F, -7F, -5F, 4.2F, 14F, 10F), PartPose.offsetAndRotation(11.9F, 17F, 3F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_small_l", CubeListBuilder.create().texOffs(0, 192).addBox(-1.1F, -3.5F, -2F, 2.2F, 7F, 4F), PartPose.offsetAndRotation(-9.9F, 20.5F, 11F, 0F, 0F, 0F));
        root.addOrReplaceChild("wheel_small_r", CubeListBuilder.create().texOffs(0, 192).addBox(-1.1F, -3.5F, -2F, 2.2F, 7F, 4F), PartPose.offsetAndRotation(9.9F, 20.5F, 11F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_big_l", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -3F, -2F, 0.4F, 6F, 4F), PartPose.offsetAndRotation(-14.2F, 17F, 3F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_big_r", CubeListBuilder.create().texOffs(0, 384).addBox(-0.2F, -3F, -2F, 0.4F, 6F, 4F), PartPose.offsetAndRotation(14.2F, 17F, 3F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_small_l", CubeListBuilder.create().texOffs(0, 384).addBox(-0.15F, -1.5F, -1F, 0.3F, 3F, 2F), PartPose.offsetAndRotation(-11.15F, 21F, 11F, 0F, 0F, 0F));
        root.addOrReplaceChild("hub_small_r", CubeListBuilder.create().texOffs(0, 384).addBox(-0.15F, -1.5F, -1F, 0.3F, 3F, 2F), PartPose.offsetAndRotation(11.15F, 21F, 11F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_mouth", CubeListBuilder.create().texOffs(0, 320).addBox(-5.4F, -2.2F, -0.225F, 10.8F, 4.4F, 0.45F), PartPose.offsetAndRotation(0F, 6.8F, -8.125F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_tooth_top_0", CubeListBuilder.create().texOffs(0, 256).addBox(-0.9F, -0.7F, -0.25F, 1.8F, 1.4F, 0.5F), PartPose.offsetAndRotation(-3.9F, 5.5F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_tooth_top_1", CubeListBuilder.create().texOffs(0, 256).addBox(-0.9F, -0.7F, -0.25F, 1.8F, 1.4F, 0.5F), PartPose.offsetAndRotation(-1.5F, 5.5F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_tooth_top_2", CubeListBuilder.create().texOffs(0, 256).addBox(-0.9F, -0.7F, -0.25F, 1.8F, 1.4F, 0.5F), PartPose.offsetAndRotation(0.9F, 5.5F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_tooth_top_3", CubeListBuilder.create().texOffs(0, 256).addBox(-0.9F, -0.7F, -0.25F, 1.8F, 1.4F, 0.5F), PartPose.offsetAndRotation(3.3F, 5.5F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_tooth_top_4", CubeListBuilder.create().texOffs(0, 256).addBox(-0.9F, -0.7F, -0.25F, 1.8F, 1.4F, 0.5F), PartPose.offsetAndRotation(5.7F, 5.5F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_tooth_bottom_0", CubeListBuilder.create().texOffs(0, 256).addBox(-0.9F, -0.7F, -0.25F, 1.8F, 1.4F, 0.5F), PartPose.offsetAndRotation(-2.7F, 8.1F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_tooth_bottom_1", CubeListBuilder.create().texOffs(0, 256).addBox(-0.9F, -0.7F, -0.25F, 1.8F, 1.4F, 0.5F), PartPose.offsetAndRotation(-0.3F, 8.1F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_tooth_bottom_2", CubeListBuilder.create().texOffs(0, 256).addBox(-0.9F, -0.7F, -0.25F, 1.8F, 1.4F, 0.5F), PartPose.offsetAndRotation(2.1F, 8.1F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_tooth_bottom_3", CubeListBuilder.create().texOffs(0, 256).addBox(-0.9F, -0.7F, -0.25F, 1.8F, 1.4F, 0.5F), PartPose.offsetAndRotation(4.5F, 8.1F, -8.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_fang_l", CubeListBuilder.create().texOffs(0, 256).addBox(-0.55F, -0.9F, -0.275F, 1.1F, 1.8F, 0.55F), PartPose.offsetAndRotation(-5.05F, 7.3F, -8.275F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_fang_r", CubeListBuilder.create().texOffs(0, 256).addBox(-0.55F, -0.9F, -0.275F, 1.1F, 1.8F, 0.55F), PartPose.offsetAndRotation(5.05F, 7.3F, -8.275F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_window_l", CubeListBuilder.create().texOffs(0, 320).addBox(-0.09F, -3.1F, -2.6F, 0.18F, 6.2F, 5.2F), PartPose.offsetAndRotation(-6.09F, 2.5F, -4F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_window_r", CubeListBuilder.create().texOffs(0, 320).addBox(-0.09F, -3.1F, -2.6F, 0.18F, 6.2F, 5.2F), PartPose.offsetAndRotation(6.09F, 2.5F, -4F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_window_l_bar", CubeListBuilder.create().texOffs(0, 640).addBox(-0.06F, -0.3F, -2.75F, 0.12F, 0.6F, 5.5F), PartPose.offsetAndRotation(-6.18F, 2.45F, -4F, 0F, 0F, 0F));
        root.addOrReplaceChild("cab_window_r_bar", CubeListBuilder.create().texOffs(0, 640).addBox(-0.06F, -0.3F, -2.75F, 0.12F, 0.6F, 5.5F), PartPose.offsetAndRotation(6.18F, 2.45F, -4F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_beacon_base", CubeListBuilder.create().texOffs(0, 640).addBox(-0.8F, -0.225F, -0.8F, 1.6F, 0.45F, 1.6F), PartPose.offsetAndRotation(5F, -5.425F, -6.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("roof_beacon", CubeListBuilder.create().texOffs(0, 512).addBox(-0.45F, -0.45F, -0.45F, 0.9F, 0.9F, 0.9F), PartPose.offsetAndRotation(5F, -6.1F, -6.2F, 0F, 0F, 0F));
        root.addOrReplaceChild("tank", CubeListBuilder.create().texOffs(0, 0).addBox(-9.2F, -3.8F, -5.2F, 18.4F, 7.6F, 10.4F), PartPose.offsetAndRotation(0F, 6F, 8F, 0F, 0F, 0F));
        root.addOrReplaceChild("tank_rim_front", CubeListBuilder.create().texOffs(0, 64).addBox(-9.6F, -0.5F, -0.6F, 19.2F, 1F, 1.2F), PartPose.offsetAndRotation(0F, 1.7F, 3F, 0F, 0F, 0F));
        root.addOrReplaceChild("tank_rim_back", CubeListBuilder.create().texOffs(0, 64).addBox(-9.6F, -0.5F, -0.6F, 19.2F, 1F, 1.2F), PartPose.offsetAndRotation(0F, 1.7F, 13F, 0F, 0F, 0F));
        root.addOrReplaceChild("tank_rim_l", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -0.5F, -4.4F, 1F, 1F, 8.8F), PartPose.offsetAndRotation(-9.1F, 1.7F, 8F, 0F, 0F, 0F));
        root.addOrReplaceChild("tank_rim_r", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5F, -0.5F, -4.4F, 1F, 1F, 8.8F), PartPose.offsetAndRotation(9.1F, 1.7F, 8F, 0F, 0F, 0F));
        root.addOrReplaceChild("grain_base", CubeListBuilder.create().texOffs(0, 512).addBox(-8.5F, -0.325F, -4.3F, 17F, 0.65F, 8.6F), PartPose.offsetAndRotation(0F, 1.875F, 8F, 0F, 0F, 0F));
        root.addOrReplaceChild("grain_mid", CubeListBuilder.create().texOffs(0, 512).addBox(-6.2F, -0.25F, -3F, 12.4F, 0.5F, 6F), PartPose.offsetAndRotation(0F, 1.4F, 8F, 0F, 0F, 0F));
        root.addOrReplaceChild("grain_top", CubeListBuilder.create().texOffs(0, 512).addBox(-3.2F, -0.2F, -1.65F, 6.4F, 0.4F, 3.3F), PartPose.offsetAndRotation(0F, 1.05F, 8.05F, 0F, 0F, 0F));
        root.addOrReplaceChild("tank_panel_l", CubeListBuilder.create().texOffs(0, 64).addBox(-0.065F, -2.7F, -4F, 0.13F, 5.4F, 8F), PartPose.offsetAndRotation(-9.185F, 6.1F, 8F, 0F, 0F, 0F));
        root.addOrReplaceChild("tank_panel_r", CubeListBuilder.create().texOffs(0, 64).addBox(-0.065F, -2.7F, -4F, 0.13F, 5.4F, 8F), PartPose.offsetAndRotation(9.185F, 6.1F, 8F, 0F, 0F, 0F));
        root.addOrReplaceChild("exhaust_stack", CubeListBuilder.create().texOffs(0, 320).addBox(-0.6F, -4.75F, -0.6F, 1.2F, 9.5F, 1.2F), PartPose.offsetAndRotation(-8.25F, -1.95F, 4.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("exhaust_collar", CubeListBuilder.create().texOffs(0, 128).addBox(-0.85F, -0.45F, -0.85F, 1.7F, 0.9F, 1.7F), PartPose.offsetAndRotation(-8.25F, -1.45F, 4.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("exhaust_cap", CubeListBuilder.create().texOffs(0, 640).addBox(-0.9F, -0.375F, -0.9F, 1.8F, 0.75F, 1.8F), PartPose.offsetAndRotation(-8.25F, -7.075F, 4.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("exhaust_tip", CubeListBuilder.create().texOffs(0, 192).addBox(-0.6F, -0.225F, -0.6F, 1.2F, 0.45F, 1.2F), PartPose.offsetAndRotation(-8.25F, -7.675F, 4.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("auger_base", CubeListBuilder.create().texOffs(0, 640).addBox(-1.1F, -1.75F, -1.2F, 2.2F, 3.5F, 2.4F), PartPose.offsetAndRotation(9.4F, 4.05F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("auger_base_band", CubeListBuilder.create().texOffs(0, 128).addBox(-1.4F, -0.6F, -1.5F, 2.8F, 1.2F, 3F), PartPose.offsetAndRotation(9.4F, 2.3F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("auger_riser", CubeListBuilder.create().texOffs(0, 128).addBox(-0.85F, -11F, -0.85F, 1.7F, 11F, 1.7F), PartPose.offsetAndRotation(9.2F, 3.2F, 7F, 0F, 0F, 0.3491F));
        root.addOrReplaceChild("auger_ring", CubeListBuilder.create().texOffs(0, 640).addBox(-1F, -6.3F, -1F, 2F, 1F, 2F), PartPose.offsetAndRotation(9.2F, 3.2F, 7F, 0F, 0F, 0.3491F));
        root.addOrReplaceChild("auger_brace", CubeListBuilder.create().texOffs(0, 640).addBox(-1.2F, -0.425F, -0.65F, 2.4F, 0.85F, 1.3F), PartPose.offsetAndRotation(10.2F, 0.675F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("auger_elbow", CubeListBuilder.create().texOffs(0, 128).addBox(-1.625F, -0.8F, -0.85F, 3.25F, 1.6F, 1.7F), PartPose.offsetAndRotation(13.725F, -7.15F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("auger_elbow_cap", CubeListBuilder.create().texOffs(0, 640).addBox(-0.6F, -0.95F, -1.05F, 1.2F, 1.9F, 2.1F), PartPose.offsetAndRotation(15.25F, -7.15F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("auger_spout", CubeListBuilder.create().texOffs(0, 128).addBox(-0.65F, -2F, -0.75F, 1.3F, 4F, 1.5F), PartPose.offsetAndRotation(15F, -4.75F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("auger_spout_band", CubeListBuilder.create().texOffs(0, 512).addBox(-0.85F, -0.35F, -0.95F, 1.7F, 0.7F, 1.9F), PartPose.offsetAndRotation(15F, -3.7F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("auger_spout_mouth", CubeListBuilder.create().texOffs(0, 192).addBox(-0.5F, -0.4F, -0.65F, 1F, 0.8F, 1.3F), PartPose.offsetAndRotation(15F, -2.55F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("chopper", CubeListBuilder.create().texOffs(0, 640).addBox(-10.2F, -2.5F, -1.15F, 20.4F, 5F, 2.3F), PartPose.offsetAndRotation(0F, 15F, 14.55F, 0F, 0F, 0F));
        root.addOrReplaceChild("chopper_lip", CubeListBuilder.create().texOffs(0, 128).addBox(-8.8F, -0.8F, -0.8F, 17.6F, 1.6F, 1.6F), PartPose.offsetAndRotation(0F, 17.7F, 15.7F, 0F, 0F, 0F));
        root.addOrReplaceChild("chopper_stripe", CubeListBuilder.create().texOffs(0, 512).addBox(-9.4F, -0.45F, -0.075F, 18.8F, 0.9F, 0.15F), PartPose.offsetAndRotation(0F, 15.35F, 15.725F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_top", CubeListBuilder.create().texOffs(0, 0).addBox(-15F, -1F, -6.25F, 30F, 2F, 12.5F), PartPose.offsetAndRotation(0F, 10.8F, -15.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_top_trim", CubeListBuilder.create().texOffs(0, 128).addBox(-15.1F, -0.325F, -0.3F, 30.2F, 0.65F, 0.6F), PartPose.offsetAndRotation(0F, 11.825F, -22F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_bottom", CubeListBuilder.create().texOffs(0, 640).addBox(-15F, -0.9F, -6.25F, 30F, 1.8F, 12.5F), PartPose.offsetAndRotation(0F, 19.9F, -15.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_bottom_trim", CubeListBuilder.create().texOffs(0, 128).addBox(-15.1F, -0.5F, -0.3F, 30.2F, 1F, 0.6F), PartPose.offsetAndRotation(0F, 20.2F, -22F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_side_l", CubeListBuilder.create().texOffs(0, 0).addBox(-0.7F, -3.6F, -6.25F, 1.4F, 7.2F, 12.5F), PartPose.offsetAndRotation(-14.3F, 15.4F, -15.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_side_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.7F, -3.6F, -6.25F, 1.4F, 7.2F, 12.5F), PartPose.offsetAndRotation(14.3F, 15.4F, -15.75F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_side_panel_l", CubeListBuilder.create().texOffs(0, 64).addBox(-0.06F, -2.6F, -4.9F, 0.12F, 5.2F, 9.8F), PartPose.offsetAndRotation(-15.06F, 15.4F, -15.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_side_panel_r", CubeListBuilder.create().texOffs(0, 64).addBox(-0.06F, -2.6F, -4.9F, 0.12F, 5.2F, 9.8F), PartPose.offsetAndRotation(15.06F, 15.4F, -15.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_back", CubeListBuilder.create().texOffs(0, 320).addBox(-13.6F, -3.6F, -1.8F, 27.2F, 7.2F, 3.6F), PartPose.offsetAndRotation(0F, 15.4F, -12F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_floor", CubeListBuilder.create().texOffs(0, 320).addBox(-13.6F, -0.225F, -5.75F, 27.2F, 0.45F, 11.5F), PartPose.offsetAndRotation(0F, 18.975F, -16.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("header_ceiling", CubeListBuilder.create().texOffs(0, 320).addBox(-13.6F, -0.175F, -5.75F, 27.2F, 0.35F, 11.5F), PartPose.offsetAndRotation(0F, 11.825F, -16.25F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_bar", CubeListBuilder.create().texOffs(0, 640).addBox(-15.2F, -0.6F, -0.825F, 30.4F, 1.2F, 1.65F), PartPose.offsetAndRotation(0F, 20.85F, -22.625F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_0", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(-13.75F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_1", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(-11.25F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_2", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(-8.75F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_3", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(-6.25F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_4", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(-3.75F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_5", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(-1.25F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_6", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(1.25F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_7", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(3.75F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_8", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(6.25F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_9", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(8.75F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_10", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(11.25F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("cutter_tooth_11", CubeListBuilder.create().texOffs(0, 384).addBox(-0.55F, -0.3F, -0.875F, 1.1F, 0.6F, 1.75F), PartPose.offsetAndRotation(13.75F, 20.9F, -24.225F, 0F, 0F, 0F));
        root.addOrReplaceChild("divider_l_back", CubeListBuilder.create().texOffs(0, 0).addBox(-0.75F, -1.8F, -1.1F, 1.5F, 3.6F, 2.2F), PartPose.offsetAndRotation(-15.25F, 19.2F, -23F, 0F, 0F, 0F));
        root.addOrReplaceChild("divider_l_mid", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.2F, -0.7F, 1F, 2.4F, 1.4F), PartPose.offsetAndRotation(-15.3F, 19.2F, -24.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("divider_l_tip", CubeListBuilder.create().texOffs(0, 128).addBox(-0.25F, -0.7F, -0.6F, 0.5F, 1.4F, 1.2F), PartPose.offsetAndRotation(-15.3F, 19.2F, -26.1F, 0F, 0F, 0F));
        root.addOrReplaceChild("divider_r_back", CubeListBuilder.create().texOffs(0, 0).addBox(-0.75F, -1.8F, -1.1F, 1.5F, 3.6F, 2.2F), PartPose.offsetAndRotation(15.25F, 19.2F, -23F, 0F, 0F, 0F));
        root.addOrReplaceChild("divider_r_mid", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.2F, -0.7F, 1F, 2.4F, 1.4F), PartPose.offsetAndRotation(15.3F, 19.2F, -24.8F, 0F, 0F, 0F));
        root.addOrReplaceChild("divider_r_tip", CubeListBuilder.create().texOffs(0, 128).addBox(-0.25F, -0.7F, -0.6F, 0.5F, 1.4F, 1.2F), PartPose.offsetAndRotation(15.3F, 19.2F, -26.1F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_shaft", CubeListBuilder.create().texOffs(0, 320).addBox(-14.8F, -0.3F, -0.3F, 29.6F, 0.6F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_arm_l", CubeListBuilder.create().texOffs(0, 640).addBox(-0.425F, -0.9F, -0.775F, 0.85F, 1.8F, 1.55F), PartPose.offsetAndRotation(-14.575F, 11.5F, -20.975F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_arm_r", CubeListBuilder.create().texOffs(0, 640).addBox(-0.425F, -0.9F, -0.775F, 0.85F, 1.8F, 1.55F), PartPose.offsetAndRotation(14.575F, 11.5F, -20.975F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_bat_0", CubeListBuilder.create().texOffs(0, 384).addBox(-14.5F, -2.95F, -0.5F, 29F, 0.7F, 1F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_0_0", CubeListBuilder.create().texOffs(0, 128).addBox(-11.25F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_0_1", CubeListBuilder.create().texOffs(0, 128).addBox(-4.05F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_0_2", CubeListBuilder.create().texOffs(0, 128).addBox(3.15F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_0_3", CubeListBuilder.create().texOffs(0, 128).addBox(10.35F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_bat_1", CubeListBuilder.create().texOffs(0, 384).addBox(-14.5F, -2.95F, -0.5F, 29F, 0.7F, 1F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -1.0472F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_1_0", CubeListBuilder.create().texOffs(0, 128).addBox(-11.25F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -1.0472F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_1_1", CubeListBuilder.create().texOffs(0, 128).addBox(-4.05F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -1.0472F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_1_2", CubeListBuilder.create().texOffs(0, 128).addBox(3.15F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -1.0472F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_1_3", CubeListBuilder.create().texOffs(0, 128).addBox(10.35F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -1.0472F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_bat_2", CubeListBuilder.create().texOffs(0, 384).addBox(-14.5F, -2.95F, -0.5F, 29F, 0.7F, 1F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -2.0944F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_2_0", CubeListBuilder.create().texOffs(0, 128).addBox(-11.25F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -2.0944F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_2_1", CubeListBuilder.create().texOffs(0, 128).addBox(-4.05F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -2.0944F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_2_2", CubeListBuilder.create().texOffs(0, 128).addBox(3.15F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -2.0944F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_2_3", CubeListBuilder.create().texOffs(0, 128).addBox(10.35F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -2.0944F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_bat_3", CubeListBuilder.create().texOffs(0, 384).addBox(-14.5F, -2.95F, -0.5F, 29F, 0.7F, 1F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_3_0", CubeListBuilder.create().texOffs(0, 128).addBox(-11.25F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_3_1", CubeListBuilder.create().texOffs(0, 128).addBox(-4.05F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_3_2", CubeListBuilder.create().texOffs(0, 128).addBox(3.15F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_3_3", CubeListBuilder.create().texOffs(0, 128).addBox(10.35F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_bat_4", CubeListBuilder.create().texOffs(0, 384).addBox(-14.5F, -2.95F, -0.5F, 29F, 0.7F, 1F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -4.1888F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_4_0", CubeListBuilder.create().texOffs(0, 128).addBox(-11.25F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -4.1888F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_4_1", CubeListBuilder.create().texOffs(0, 128).addBox(-4.05F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -4.1888F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_4_2", CubeListBuilder.create().texOffs(0, 128).addBox(3.15F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -4.1888F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_4_3", CubeListBuilder.create().texOffs(0, 128).addBox(10.35F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -4.1888F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_bat_5", CubeListBuilder.create().texOffs(0, 384).addBox(-14.5F, -2.95F, -0.5F, 29F, 0.7F, 1F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -5.236F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_5_0", CubeListBuilder.create().texOffs(0, 128).addBox(-11.25F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -5.236F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_5_1", CubeListBuilder.create().texOffs(0, 128).addBox(-4.05F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -5.236F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_5_2", CubeListBuilder.create().texOffs(0, 128).addBox(3.15F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -5.236F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_tine_5_3", CubeListBuilder.create().texOffs(0, 128).addBox(10.35F, -3.8F, -0.3F, 0.9F, 0.95F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -5.236F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_end_l_0", CubeListBuilder.create().texOffs(0, 512).addBox(-14.92F, -3.3F, -0.3F, 0.28F, 6.6F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_end_l_1", CubeListBuilder.create().texOffs(0, 512).addBox(-14.92F, -3.3F, -0.3F, 0.28F, 6.6F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -1.0472F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_end_l_2", CubeListBuilder.create().texOffs(0, 512).addBox(-14.92F, -3.3F, -0.3F, 0.28F, 6.6F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -2.0944F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_end_r_0", CubeListBuilder.create().texOffs(0, 512).addBox(14.64F, -3.3F, -0.3F, 0.28F, 6.6F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, 0F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_end_r_1", CubeListBuilder.create().texOffs(0, 512).addBox(14.64F, -3.3F, -0.3F, 0.28F, 6.6F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -1.0472F, 0F, 0F));
        root.addOrReplaceChild("reel_spin_end_r_2", CubeListBuilder.create().texOffs(0, 512).addBox(14.64F, -3.3F, -0.3F, 0.28F, 6.6F, 0.6F), PartPose.offsetAndRotation(0F, 11.5F, -20.9F, -2.0944F, 0F, 0F));
        root.addOrReplaceChild("feed_auger_shaft", CubeListBuilder.create().texOffs(0, 320).addBox(-13.2F, -0.45F, -0.45F, 26.4F, 0.9F, 0.9F), PartPose.offsetAndRotation(0F, 16.1F, -15.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("feed_auger_spin_0", CubeListBuilder.create().texOffs(0, 128).addBox(-13.2F, -2.35F, -0.38F, 26.4F, 0.85F, 0.76F), PartPose.offsetAndRotation(0F, 16.1F, -15.6F, 0F, 0F, 0F));
        root.addOrReplaceChild("feed_auger_spin_1", CubeListBuilder.create().texOffs(0, 128).addBox(-13.2F, -2.35F, -0.38F, 26.4F, 0.85F, 0.76F), PartPose.offsetAndRotation(0F, 16.1F, -15.6F, -1.5708F, 0F, 0F));
        root.addOrReplaceChild("feed_auger_spin_2", CubeListBuilder.create().texOffs(0, 128).addBox(-13.2F, -2.35F, -0.38F, 26.4F, 0.85F, 0.76F), PartPose.offsetAndRotation(0F, 16.1F, -15.6F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("feed_auger_spin_3", CubeListBuilder.create().texOffs(0, 128).addBox(-13.2F, -2.35F, -0.38F, 26.4F, 0.85F, 0.76F), PartPose.offsetAndRotation(0F, 16.1F, -15.6F, -4.7124F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
