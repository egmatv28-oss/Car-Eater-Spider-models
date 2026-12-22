package com.devourers.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class ColaCanModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    private final java.util.List<ModelPart> upperJaw = new java.util.ArrayList<>();
    private final java.util.List<ModelPart> lowerJaw = new java.util.ArrayList<>();

    public ColaCanModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_f1_upper"), root.getChild("leg_r_f1_upper").getChild("leg_r_f1_lower"), true, 0, 8F, 20.8F, 7.2F, 8F, -5.2F, 21.2422F, 23.5456F, -10.5F);
        addLeg(root.getChild("leg_l_f1_upper"), root.getChild("leg_l_f1_upper").getChild("leg_l_f1_lower"), false, 1, 8F, 20.8F, -7.2F, 8F, -5.2F, -21.2422F, 23.5456F, -10.5F);
        addLeg(root.getChild("leg_r_f2_upper"), root.getChild("leg_r_f2_upper").getChild("leg_r_f2_lower"), true, 2, 8F, 20.8F, 7.2F, 8F, -1.8F, 21.2422F, 23.5456F, -4.2F);
        addLeg(root.getChild("leg_l_f2_upper"), root.getChild("leg_l_f2_upper").getChild("leg_l_f2_lower"), false, 3, 8F, 20.8F, -7.2F, 8F, -1.8F, -21.2422F, 23.5456F, -4.2F);
        addLeg(root.getChild("leg_r_b1_upper"), root.getChild("leg_r_b1_upper").getChild("leg_r_b1_lower"), true, 4, 8F, 20.8F, 7.2F, 8F, 1.8F, 21.2422F, 23.5456F, 4.2F);
        addLeg(root.getChild("leg_l_b1_upper"), root.getChild("leg_l_b1_upper").getChild("leg_l_b1_lower"), false, 5, 8F, 20.8F, -7.2F, 8F, 1.8F, -21.2422F, 23.5456F, 4.2F);
        addLeg(root.getChild("leg_r_b2_upper"), root.getChild("leg_r_b2_upper").getChild("leg_r_b2_lower"), true, 6, 8F, 20.8F, 7.2F, 8F, 5.2F, 21.2422F, 23.5456F, 10.5F);
        addLeg(root.getChild("leg_l_b2_upper"), root.getChild("leg_l_b2_upper").getChild("leg_l_b2_lower"), false, 7, 8F, 20.8F, -7.2F, 8F, 5.2F, -21.2422F, 23.5456F, 10.5F);
        this.upperJaw.add(root.getChild("gum_top"));
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 3; j++) {
                this.upperJaw.add(root.getChild("fang_top_" + i + "_" + j));
            }
        }
        this.lowerJaw.add(root.getChild("gum_bottom"));
        this.lowerJaw.add(root.getChild("tongue_base"));
        this.lowerJaw.add(root.getChild("tongue_tip"));
        this.lowerJaw.add(root.getChild("tongue_groove"));
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 3; j++) {
                this.lowerJaw.add(root.getChild("fang_bottom_" + i + "_" + j));
            }
        }
        finishSetup();
    }

    /** The can does not slide its whole body forward when biting. */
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
        PartDefinition p0 = root.addOrReplaceChild("leg_r_f1_upper", CubeListBuilder.create().texOffs(0, 576).addBox(0F, -0.85F, -0.85F, 8F, 1.7F, 1.7F), PartPose.offsetAndRotation(7.2F, 8F, -5.2F, 0F, 0F, -0.5236F));
        p0.addOrReplaceChild("leg_r_f1_lower", CubeListBuilder.create().texOffs(0, 512).addBox(0F, -0.675F, -0.675F, 20.8F, 1.35F, 1.35F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p1 = root.addOrReplaceChild("leg_l_f1_upper", CubeListBuilder.create().texOffs(0, 576).addBox(-8F, -0.85F, -0.85F, 8F, 1.7F, 1.7F), PartPose.offsetAndRotation(-7.2F, 8F, -5.2F, 0F, 0F, 0.5236F));
        p1.addOrReplaceChild("leg_l_f1_lower", CubeListBuilder.create().texOffs(0, 512).addBox(-20.8F, -0.675F, -0.675F, 20.8F, 1.35F, 1.35F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p2 = root.addOrReplaceChild("leg_r_f2_upper", CubeListBuilder.create().texOffs(0, 576).addBox(0F, -0.85F, -0.85F, 8F, 1.7F, 1.7F), PartPose.offsetAndRotation(7.2F, 8F, -1.8F, 0F, 0F, -0.5236F));
        p2.addOrReplaceChild("leg_r_f2_lower", CubeListBuilder.create().texOffs(0, 512).addBox(0F, -0.675F, -0.675F, 20.8F, 1.35F, 1.35F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p3 = root.addOrReplaceChild("leg_l_f2_upper", CubeListBuilder.create().texOffs(0, 576).addBox(-8F, -0.85F, -0.85F, 8F, 1.7F, 1.7F), PartPose.offsetAndRotation(-7.2F, 8F, -1.8F, 0F, 0F, 0.5236F));
        p3.addOrReplaceChild("leg_l_f2_lower", CubeListBuilder.create().texOffs(0, 512).addBox(-20.8F, -0.675F, -0.675F, 20.8F, 1.35F, 1.35F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p4 = root.addOrReplaceChild("leg_r_b1_upper", CubeListBuilder.create().texOffs(0, 576).addBox(0F, -0.85F, -0.85F, 8F, 1.7F, 1.7F), PartPose.offsetAndRotation(7.2F, 8F, 1.8F, 0F, 0F, -0.5236F));
        p4.addOrReplaceChild("leg_r_b1_lower", CubeListBuilder.create().texOffs(0, 512).addBox(0F, -0.675F, -0.675F, 20.8F, 1.35F, 1.35F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p5 = root.addOrReplaceChild("leg_l_b1_upper", CubeListBuilder.create().texOffs(0, 576).addBox(-8F, -0.85F, -0.85F, 8F, 1.7F, 1.7F), PartPose.offsetAndRotation(-7.2F, 8F, 1.8F, 0F, 0F, 0.5236F));
        p5.addOrReplaceChild("leg_l_b1_lower", CubeListBuilder.create().texOffs(0, 512).addBox(-20.8F, -0.675F, -0.675F, 20.8F, 1.35F, 1.35F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        PartDefinition p6 = root.addOrReplaceChild("leg_r_b2_upper", CubeListBuilder.create().texOffs(0, 576).addBox(0F, -0.85F, -0.85F, 8F, 1.7F, 1.7F), PartPose.offsetAndRotation(7.2F, 8F, 5.2F, 0F, 0F, -0.5236F));
        p6.addOrReplaceChild("leg_r_b2_lower", CubeListBuilder.create().texOffs(0, 512).addBox(0F, -0.675F, -0.675F, 20.8F, 1.35F, 1.35F), PartPose.offsetAndRotation(8F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition p7 = root.addOrReplaceChild("leg_l_b2_upper", CubeListBuilder.create().texOffs(0, 576).addBox(-8F, -0.85F, -0.85F, 8F, 1.7F, 1.7F), PartPose.offsetAndRotation(-7.2F, 8F, 5.2F, 0F, 0F, 0.5236F));
        p7.addOrReplaceChild("leg_l_b2_lower", CubeListBuilder.create().texOffs(0, 512).addBox(-20.8F, -0.675F, -0.675F, 20.8F, 1.35F, 1.35F), PartPose.offsetAndRotation(-8F, 0F, 0F, 0F, 0F, -1.7453F));
        root.addOrReplaceChild("can_bottom_rim_front", CubeListBuilder.create().texOffs(0, 256).addBox(-6.5F, -0.85F, -0.5F, 13F, 1.7F, 1F), PartPose.offsetAndRotation(0F, 13.35F, -7.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_bottom_rim_back", CubeListBuilder.create().texOffs(0, 256).addBox(-6.5F, -0.85F, -0.5F, 13F, 1.7F, 1F), PartPose.offsetAndRotation(0F, 13.35F, 7.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_bottom_rim_right", CubeListBuilder.create().texOffs(0, 256).addBox(-0.5F, -0.85F, -5.6F, 1F, 1.7F, 11.2F), PartPose.offsetAndRotation(7.4F, 13.35F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_bottom_rim_left", CubeListBuilder.create().texOffs(0, 256).addBox(-0.5F, -0.85F, -5.6F, 1F, 1.7F, 11.2F), PartPose.offsetAndRotation(-7.4F, 13.35F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_bottom_rim_bevel_fr", CubeListBuilder.create().texOffs(0, 256).addBox(-1.4263F, -0.85F, -0.5F, 2.8526F, 1.7F, 1F), PartPose.offsetAndRotation(6.7729F, 13.35F, -6.49F, 0F, -1.024F, 0F));
        root.addOrReplaceChild("can_bottom_rim_bevel_br", CubeListBuilder.create().texOffs(0, 256).addBox(-1.4263F, -0.85F, -0.5F, 2.8526F, 1.7F, 1F), PartPose.offsetAndRotation(6.7729F, 13.35F, 6.49F, 0F, -2.1176F, 0F));
        root.addOrReplaceChild("can_bottom_rim_bevel_bl", CubeListBuilder.create().texOffs(0, 256).addBox(-1.4263F, -0.85F, -0.5F, 2.8526F, 1.7F, 1F), PartPose.offsetAndRotation(-6.7729F, 13.35F, 6.49F, 0F, 2.1176F, 0F));
        root.addOrReplaceChild("can_bottom_rim_bevel_fl", CubeListBuilder.create().texOffs(0, 256).addBox(-1.4263F, -0.85F, -0.5F, 2.8526F, 1.7F, 1F), PartPose.offsetAndRotation(-6.7729F, 13.35F, -6.49F, 0F, 1.024F, 0F));
        root.addOrReplaceChild("can_body_front", CubeListBuilder.create().texOffs(0, 0).addBox(-6.1F, -12.5F, -0.5F, 12.2F, 25F, 1F), PartPose.offsetAndRotation(0F, 0F, -7F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_body_back", CubeListBuilder.create().texOffs(0, 0).addBox(-6.1F, -12.5F, -0.5F, 12.2F, 25F, 1F), PartPose.offsetAndRotation(0F, 0F, 7F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_body_right", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -12.5F, -5.2F, 1F, 25F, 10.4F), PartPose.offsetAndRotation(7F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_body_left", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -12.5F, -5.2F, 1F, 25F, 10.4F), PartPose.offsetAndRotation(-7F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_body_bevel_fr", CubeListBuilder.create().texOffs(0, 0).addBox(-1.4263F, -12.5F, -0.5F, 2.8526F, 25F, 1F), PartPose.offsetAndRotation(6.3729F, 0F, -6.09F, 0F, -1.024F, 0F));
        root.addOrReplaceChild("can_body_bevel_br", CubeListBuilder.create().texOffs(0, 0).addBox(-1.4263F, -12.5F, -0.5F, 2.8526F, 25F, 1F), PartPose.offsetAndRotation(6.3729F, 0F, 6.09F, 0F, -2.1176F, 0F));
        root.addOrReplaceChild("can_body_bevel_bl", CubeListBuilder.create().texOffs(0, 0).addBox(-1.4263F, -12.5F, -0.5F, 2.8526F, 25F, 1F), PartPose.offsetAndRotation(-6.3729F, 0F, 6.09F, 0F, 2.1176F, 0F));
        root.addOrReplaceChild("can_body_bevel_fl", CubeListBuilder.create().texOffs(0, 0).addBox(-1.4263F, -12.5F, -0.5F, 2.8526F, 25F, 1F), PartPose.offsetAndRotation(-6.3729F, 0F, -6.09F, 0F, 1.024F, 0F));
        root.addOrReplaceChild("can_top_rim_front", CubeListBuilder.create().texOffs(0, 256).addBox(-6.5F, -0.9F, -0.5F, 13F, 1.8F, 1F), PartPose.offsetAndRotation(0F, -13.4F, -7.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_top_rim_back", CubeListBuilder.create().texOffs(0, 256).addBox(-6.5F, -0.9F, -0.5F, 13F, 1.8F, 1F), PartPose.offsetAndRotation(0F, -13.4F, 7.4F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_top_rim_right", CubeListBuilder.create().texOffs(0, 256).addBox(-0.5F, -0.9F, -5.6F, 1F, 1.8F, 11.2F), PartPose.offsetAndRotation(7.4F, -13.4F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_top_rim_left", CubeListBuilder.create().texOffs(0, 256).addBox(-0.5F, -0.9F, -5.6F, 1F, 1.8F, 11.2F), PartPose.offsetAndRotation(-7.4F, -13.4F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_top_rim_bevel_fr", CubeListBuilder.create().texOffs(0, 256).addBox(-1.4263F, -0.9F, -0.5F, 2.8526F, 1.8F, 1F), PartPose.offsetAndRotation(6.7729F, -13.4F, -6.49F, 0F, -1.024F, 0F));
        root.addOrReplaceChild("can_top_rim_bevel_br", CubeListBuilder.create().texOffs(0, 256).addBox(-1.4263F, -0.9F, -0.5F, 2.8526F, 1.8F, 1F), PartPose.offsetAndRotation(6.7729F, -13.4F, 6.49F, 0F, -2.1176F, 0F));
        root.addOrReplaceChild("can_top_rim_bevel_bl", CubeListBuilder.create().texOffs(0, 256).addBox(-1.4263F, -0.9F, -0.5F, 2.8526F, 1.8F, 1F), PartPose.offsetAndRotation(-6.7729F, -13.4F, 6.49F, 0F, 2.1176F, 0F));
        root.addOrReplaceChild("can_top_rim_bevel_fl", CubeListBuilder.create().texOffs(0, 256).addBox(-1.4263F, -0.9F, -0.5F, 2.8526F, 1.8F, 1F), PartPose.offsetAndRotation(-6.7729F, -13.4F, -6.49F, 0F, 1.024F, 0F));
        root.addOrReplaceChild("can_lid", CubeListBuilder.create().texOffs(0, 256).addBox(-7F, -0.2F, -7F, 14F, 0.4F, 14F), PartPose.offsetAndRotation(0F, -14.4F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_lid_inner", CubeListBuilder.create().texOffs(0, 384).addBox(-5.45F, -0.085F, -5.45F, 10.9F, 0.17F, 10.9F), PartPose.offsetAndRotation(0F, -14.635F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_tab_plate", CubeListBuilder.create().texOffs(0, 704).addBox(-1.5F, -0.165F, -3.2F, 3F, 0.33F, 6.4F), PartPose.offsetAndRotation(0F, -14.865F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_tab_slot", CubeListBuilder.create().texOffs(0, 320).addBox(-0.65F, -0.05F, -0.7F, 1.3F, 0.1F, 1.4F), PartPose.offsetAndRotation(0F, -15.05F, -1.45F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_tab_lift", CubeListBuilder.create().texOffs(0, 704).addBox(-1.05F, -0.08F, -0.8F, 2.1F, 0.16F, 1.6F), PartPose.offsetAndRotation(0F, -15.08F, 2.05F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_bottom_plate", CubeListBuilder.create().texOffs(0, 384).addBox(-7F, -0.65F, -7F, 14F, 1.3F, 14F), PartPose.offsetAndRotation(0F, 13.15F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_bottom_dish", CubeListBuilder.create().texOffs(0, 256).addBox(-4.85F, -0.08F, -4.85F, 9.7F, 0.16F, 9.7F), PartPose.offsetAndRotation(0F, 13.84F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_bottom_dimple", CubeListBuilder.create().texOffs(0, 384).addBox(-2.35F, -0.07F, -2.35F, 4.7F, 0.14F, 4.7F), PartPose.offsetAndRotation(0F, 13.95F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_bottom_rib_x", CubeListBuilder.create().texOffs(0, 256).addBox(-3.9F, -0.055F, -1.15F, 7.8F, 0.11F, 2.3F), PartPose.offsetAndRotation(0F, 14.025F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("can_bottom_rib_z", CubeListBuilder.create().texOffs(0, 256).addBox(-1.15F, -0.055F, -3.9F, 2.3F, 0.11F, 7.8F), PartPose.offsetAndRotation(0F, 14.025F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_front_c_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6986F, -0.34F, -0.18F, 1.3972F, 0.68F, 0.36F), PartPose.offsetAndRotation(-2.0663F, -10.4645F, -7.56F, 0F, 0F, -2.3907F));
        root.addOrReplaceChild("logo_front_c_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7637F, -0.34F, -0.18F, 1.5275F, 0.68F, 0.36F), PartPose.offsetAndRotation(-3.0638F, -10.832F, -7.56F, 0F, 0F, -3.1416F));
        root.addOrReplaceChild("logo_front_c_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.8122F, -0.34F, -0.18F, 1.6243F, 0.68F, 0.36F), PartPose.offsetAndRotation(-4.1242F, -10.3665F, -7.56F, 0F, 0F, 2.3467F));
        root.addOrReplaceChild("logo_front_c_3", CubeListBuilder.create().texOffs(0, 64).addBox(-1.03F, -0.34F, -0.18F, 2.06F, 0.68F, 0.36F), PartPose.offsetAndRotation(-4.728F, -9.0435F, -7.56F, 0F, 0F, 1.7406F));
        root.addOrReplaceChild("logo_front_c_4", CubeListBuilder.create().texOffs(0, 64).addBox(-1.0819F, -0.34F, -0.18F, 2.1639F, 0.68F, 0.36F), PartPose.offsetAndRotation(-4.707F, -7.2795F, -7.56F, 0F, 0F, 1.3875F));
        root.addOrReplaceChild("logo_front_c_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.8693F, -0.34F, -0.18F, 1.7386F, 0.68F, 0.36F), PartPose.offsetAndRotation(-4.0507F, -5.8585F, -7.56F, 0F, 0F, 0.8116F));
        root.addOrReplaceChild("logo_front_c_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7907F, -0.34F, -0.18F, 1.5814F, 0.68F, 0.36F), PartPose.offsetAndRotation(-2.9325F, -5.3146F, -7.56F, 0F, 0F, 0.0466F));
        root.addOrReplaceChild("logo_front_c_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6627F, -0.34F, -0.18F, 1.3255F, 0.68F, 0.36F), PartPose.offsetAndRotation(-1.8982F, -5.5841F, -7.56F, 0F, 0F, -0.6367F));
        root.addOrReplaceChild("logo_front_o_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7103F, -0.31F, -0.18F, 1.4206F, 0.62F, 0.36F), PartPose.offsetAndRotation(0.5497F, -8.3159F, -7.56F, 0F, 0F, -1.7503F));
        root.addOrReplaceChild("logo_front_o_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5821F, -0.31F, -0.18F, 1.1642F, 0.62F, 0.36F), PartPose.offsetAndRotation(0.1942F, -9.192F, -7.56F, 0F, 0F, -2.2262F));
        root.addOrReplaceChild("logo_front_o_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.478F, -0.31F, -0.18F, 0.956F, 0.62F, 0.36F), PartPose.offsetAndRotation(-0.381F, -9.5266F, -7.56F, 0F, 0F, -3.1416F));
        root.addOrReplaceChild("logo_front_o_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5821F, -0.31F, -0.18F, 1.1642F, 0.62F, 0.36F), PartPose.offsetAndRotation(-0.9562F, -9.192F, -7.56F, 0F, 0F, 2.2262F));
        root.addOrReplaceChild("logo_front_o_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7103F, -0.31F, -0.18F, 1.4206F, 0.62F, 0.36F), PartPose.offsetAndRotation(-1.3117F, -8.3159F, -7.56F, 0F, 0F, 1.7503F));
        root.addOrReplaceChild("logo_front_o_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7103F, -0.31F, -0.18F, 1.4206F, 0.62F, 0.36F), PartPose.offsetAndRotation(-1.3117F, -7.2329F, -7.56F, 0F, 0F, 1.3913F));
        root.addOrReplaceChild("logo_front_o_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5821F, -0.31F, -0.18F, 1.1642F, 0.62F, 0.36F), PartPose.offsetAndRotation(-0.9562F, -6.3568F, -7.56F, 0F, 0F, 0.9154F));
        root.addOrReplaceChild("logo_front_o_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.478F, -0.31F, -0.18F, 0.956F, 0.62F, 0.36F), PartPose.offsetAndRotation(-0.381F, -6.0222F, -7.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_front_o_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5821F, -0.31F, -0.18F, 1.1642F, 0.62F, 0.36F), PartPose.offsetAndRotation(0.1942F, -6.3568F, -7.56F, 0F, 0F, -0.9154F));
        root.addOrReplaceChild("logo_front_o_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7103F, -0.31F, -0.18F, 1.4206F, 0.62F, 0.36F), PartPose.offsetAndRotation(0.5497F, -7.2329F, -7.56F, 0F, 0F, -1.3913F));
        root.addOrReplaceChild("logo_front_l_0", CubeListBuilder.create().texOffs(0, 64).addBox(-1.7023F, -0.32F, -0.18F, 3.4046F, 0.64F, 0.36F), PartPose.offsetAndRotation(1.0103F, -6.7993F, -7.56F, 0F, 0F, -1.4651F));
        root.addOrReplaceChild("logo_front_l_1", CubeListBuilder.create().texOffs(0, 64).addBox(-1.2002F, -0.32F, -0.18F, 2.4004F, 0.64F, 0.36F), PartPose.offsetAndRotation(1.3253F, -9.362F, -7.56F, 0F, 0F, -1.4239F));
        root.addOrReplaceChild("logo_front_l_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6701F, -0.32F, -0.18F, 1.3402F, 0.64F, 0.36F), PartPose.offsetAndRotation(1.6193F, -10.881F, -7.56F, 0F, 0F, -1.2892F));
        root.addOrReplaceChild("logo_front_a_loop_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7018F, -0.31F, -0.18F, 1.4036F, 0.62F, 0.36F), PartPose.offsetAndRotation(4.3297F, -8.2484F, -7.56F, 0F, 0F, -1.7532F));
        root.addOrReplaceChild("logo_front_a_loop_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5779F, -0.31F, -0.18F, 1.1558F, 0.62F, 0.36F), PartPose.offsetAndRotation(3.9742F, -9.1106F, -7.56F, 0F, 0F, -2.234F));
        root.addOrReplaceChild("logo_front_a_loop_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.478F, -0.31F, -0.18F, 0.956F, 0.62F, 0.36F), PartPose.offsetAndRotation(3.399F, -9.4399F, -7.56F, 0F, 0F, -3.1416F));
        root.addOrReplaceChild("logo_front_a_loop_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5779F, -0.31F, -0.18F, 1.1558F, 0.62F, 0.36F), PartPose.offsetAndRotation(2.8238F, -9.1106F, -7.56F, 0F, 0F, 2.234F));
        root.addOrReplaceChild("logo_front_a_loop_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7018F, -0.31F, -0.18F, 1.4036F, 0.62F, 0.36F), PartPose.offsetAndRotation(2.4683F, -8.2484F, -7.56F, 0F, 0F, 1.7532F));
        root.addOrReplaceChild("logo_front_a_loop_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7018F, -0.31F, -0.18F, 1.4036F, 0.62F, 0.36F), PartPose.offsetAndRotation(2.4683F, -7.1828F, -7.56F, 0F, 0F, 1.3884F));
        root.addOrReplaceChild("logo_front_a_loop_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5779F, -0.31F, -0.18F, 1.1558F, 0.62F, 0.36F), PartPose.offsetAndRotation(2.8238F, -6.3206F, -7.56F, 0F, 0F, 0.9076F));
        root.addOrReplaceChild("logo_front_a_loop_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.478F, -0.31F, -0.18F, 0.956F, 0.62F, 0.36F), PartPose.offsetAndRotation(3.399F, -5.9913F, -7.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_front_a_loop_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.5779F, -0.31F, -0.18F, 1.1558F, 0.62F, 0.36F), PartPose.offsetAndRotation(3.9742F, -6.3206F, -7.56F, 0F, 0F, -0.9076F));
        root.addOrReplaceChild("logo_front_a_loop_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7018F, -0.31F, -0.18F, 1.4036F, 0.62F, 0.36F), PartPose.offsetAndRotation(4.3297F, -7.1828F, -7.56F, 0F, 0F, -1.3884F));
        root.addOrReplaceChild("logo_front_a_stem_0", CubeListBuilder.create().texOffs(0, 64).addBox(-1.6569F, -0.32F, -0.18F, 3.3137F, 0.64F, 0.36F), PartPose.offsetAndRotation(4.47F, -7.7695F, -7.56F, 0F, 0F, 1.5146F));
        root.addOrReplaceChild("logo_front_a_stem_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6313F, -0.32F, -0.18F, 1.2625F, 0.64F, 0.36F), PartPose.offsetAndRotation(4.6275F, -5.8095F, -7.56F, 0F, 0F, 1.4142F));
        root.addOrReplaceChild("logo_front_a_stem_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.3544F, -0.32F, -0.18F, 0.7088F, 0.64F, 0.36F), PartPose.offsetAndRotation(4.8742F, -5.2558F, -7.56F, 0F, 0F, 0.4709F));
        root.addOrReplaceChild("logo_back_c_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7301F, -0.3672F, -0.18F, 1.4602F, 0.7344F, 0.36F), PartPose.offsetAndRotation(1.9527F, -3.767F, 7.56F, 0F, 0F, -0.79F));
        root.addOrReplaceChild("logo_back_c_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7753F, -0.3672F, -0.18F, 1.5505F, 0.7344F, 0.36F), PartPose.offsetAndRotation(2.9693F, -4.172F, 7.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_back_c_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.8527F, -0.3672F, -0.18F, 1.7054F, 0.7344F, 0.36F), PartPose.offsetAndRotation(4.0499F, -3.659F, 7.56F, 0F, 0F, 0.834F));
        root.addOrReplaceChild("logo_back_c_3", CubeListBuilder.create().texOffs(0, 64).addBox(-1.1168F, -0.3672F, -0.18F, 2.2336F, 0.7344F, 0.36F), PartPose.offsetAndRotation(4.6652F, -2.201F, 7.56F, 0F, 0F, 1.4136F));
        root.addOrReplaceChild("logo_back_c_4", CubeListBuilder.create().texOffs(0, 64).addBox(-1.1736F, -0.3672F, -0.18F, 2.3471F, 0.7344F, 0.36F), PartPose.offsetAndRotation(4.6438F, -0.257F, 7.56F, 0F, 0F, 1.7405F));
        root.addOrReplaceChild("logo_back_c_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.9143F, -0.3672F, -0.18F, 1.8287F, 0.7344F, 0.36F), PartPose.offsetAndRotation(3.975F, 1.309F, 7.56F, 0F, 0F, 2.291F));
        root.addOrReplaceChild("logo_back_c_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.8028F, -0.3672F, -0.18F, 1.6056F, 0.7344F, 0.36F), PartPose.offsetAndRotation(2.8355F, 1.9084F, 7.56F, 0F, 0F, 3.0912F));
        root.addOrReplaceChild("logo_back_c_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6874F, -0.3672F, -0.18F, 1.3749F, 0.7344F, 0.36F), PartPose.offsetAndRotation(1.7815F, 1.6114F, 7.56F, 0F, 0F, -2.4671F));
        root.addOrReplaceChild("logo_back_o_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7651F, -0.3348F, -0.18F, 1.5301F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-0.7131F, -1.3991F, 7.56F, 0F, 0F, -1.4045F));
        root.addOrReplaceChild("logo_back_o_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6125F, -0.3348F, -0.18F, 1.2249F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-0.3508F, -2.3646F, 7.56F, 0F, 0F, -0.9528F));
        root.addOrReplaceChild("logo_back_o_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.484F, -0.3348F, -0.18F, 0.9681F, 0.6696F, 0.36F), PartPose.offsetAndRotation(0.2354F, -2.7334F, 7.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_back_o_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6125F, -0.3348F, -0.18F, 1.2249F, 0.6696F, 0.36F), PartPose.offsetAndRotation(0.8216F, -2.3646F, 7.56F, 0F, 0F, 0.9528F));
        root.addOrReplaceChild("logo_back_o_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7651F, -0.3348F, -0.18F, 1.5301F, 0.6696F, 0.36F), PartPose.offsetAndRotation(1.1839F, -1.3991F, 7.56F, 0F, 0F, 1.4045F));
        root.addOrReplaceChild("logo_back_o_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7651F, -0.3348F, -0.18F, 1.5301F, 0.6696F, 0.36F), PartPose.offsetAndRotation(1.1839F, -0.2057F, 7.56F, 0F, 0F, 1.7371F));
        root.addOrReplaceChild("logo_back_o_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6125F, -0.3348F, -0.18F, 1.2249F, 0.6696F, 0.36F), PartPose.offsetAndRotation(0.8216F, 0.7598F, 7.56F, 0F, 0F, 2.1888F));
        root.addOrReplaceChild("logo_back_o_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.484F, -0.3348F, -0.18F, 0.9681F, 0.6696F, 0.36F), PartPose.offsetAndRotation(0.2354F, 1.1286F, 7.56F, 0F, 0F, -3.1416F));
        root.addOrReplaceChild("logo_back_o_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6125F, -0.3348F, -0.18F, 1.2249F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-0.3508F, 0.7598F, 7.56F, 0F, 0F, -2.1888F));
        root.addOrReplaceChild("logo_back_o_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7651F, -0.3348F, -0.18F, 1.5301F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-0.7131F, -0.2057F, 7.56F, 0F, 0F, -1.7371F));
        root.addOrReplaceChild("logo_back_l_0", CubeListBuilder.create().texOffs(0, 64).addBox(-1.8583F, -0.3456F, -0.18F, 3.7166F, 0.6912F, 0.36F), PartPose.offsetAndRotation(-1.1824F, 0.2722F, 7.56F, 0F, 0F, -1.6686F));
        root.addOrReplaceChild("logo_back_l_1", CubeListBuilder.create().texOffs(0, 64).addBox(-1.3046F, -0.3456F, -0.18F, 2.6091F, 0.6912F, 0.36F), PartPose.offsetAndRotation(-1.5033F, -2.552F, 7.56F, 0F, 0F, -1.7068F));
        root.addOrReplaceChild("logo_back_l_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.719F, -0.3456F, -0.18F, 1.438F, 0.6912F, 0.36F), PartPose.offsetAndRotation(-1.803F, -4.226F, 7.56F, 0F, 0F, -1.8322F));
        root.addOrReplaceChild("logo_back_a_loop_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7557F, -0.3348F, -0.18F, 1.5113F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-4.5651F, -1.3248F, 7.56F, 0F, 0F, -1.4019F));
        root.addOrReplaceChild("logo_back_a_loop_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6077F, -0.3348F, -0.18F, 1.2154F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-4.2028F, -2.2749F, 7.56F, 0F, 0F, -0.9452F));
        root.addOrReplaceChild("logo_back_a_loop_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.484F, -0.3348F, -0.18F, 0.9681F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-3.6166F, -2.6378F, 7.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_back_a_loop_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6077F, -0.3348F, -0.18F, 1.2154F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-3.0304F, -2.2749F, 7.56F, 0F, 0F, 0.9452F));
        root.addOrReplaceChild("logo_back_a_loop_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7557F, -0.3348F, -0.18F, 1.5113F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-2.6681F, -1.3248F, 7.56F, 0F, 0F, 1.4019F));
        root.addOrReplaceChild("logo_back_a_loop_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7557F, -0.3348F, -0.18F, 1.5113F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-2.6681F, -0.1504F, 7.56F, 0F, 0F, 1.7397F));
        root.addOrReplaceChild("logo_back_a_loop_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6077F, -0.3348F, -0.18F, 1.2154F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-3.0304F, 0.7997F, 7.56F, 0F, 0F, 2.1964F));
        root.addOrReplaceChild("logo_back_a_loop_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.484F, -0.3348F, -0.18F, 0.9681F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-3.6166F, 1.1626F, 7.56F, 0F, 0F, -3.1416F));
        root.addOrReplaceChild("logo_back_a_loop_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6077F, -0.3348F, -0.18F, 1.2154F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-4.2028F, 0.7997F, 7.56F, 0F, 0F, -2.1964F));
        root.addOrReplaceChild("logo_back_a_loop_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.7557F, -0.3348F, -0.18F, 1.5113F, 0.6696F, 0.36F), PartPose.offsetAndRotation(-4.5651F, -0.1504F, 7.56F, 0F, 0F, -1.7397F));
        root.addOrReplaceChild("logo_back_a_stem_0", CubeListBuilder.create().texOffs(0, 64).addBox(-1.8092F, -0.3456F, -0.18F, 3.6184F, 0.6912F, 0.36F), PartPose.offsetAndRotation(-4.708F, -0.797F, 7.56F, 0F, 0F, 1.6227F));
        root.addOrReplaceChild("logo_back_a_stem_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.6784F, -0.3456F, -0.18F, 1.3569F, 0.6912F, 0.36F), PartPose.offsetAndRotation(-4.8685F, 1.363F, 7.56F, 0F, 0F, 1.7158F));
        root.addOrReplaceChild("logo_back_a_stem_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.3615F, -0.3456F, -0.18F, 0.7231F, 0.6912F, 0.36F), PartPose.offsetAndRotation(-5.12F, 1.9732F, 7.56F, 0F, 0F, 2.6383F));
        root.addOrReplaceChild("logo_side_r_c_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.8592F, -0.2924F, 0.2F, 1.7185F, 0.5848F), PartPose.offsetAndRotation(7.6F, -5.339F, -3.488F, 0.3964F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_c_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.149F, -0.2924F, 0.2F, 2.298F, 0.5848F), PartPose.offsetAndRotation(7.6F, -6.973F, -3.758F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_c_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.9827F, -0.2924F, 0.2F, 1.9653F, 0.5848F), PartPose.offsetAndRotation(7.6F, -8.7102F, -3.416F, -0.4287F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_c_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.8345F, -0.2924F, 0.2F, 1.6689F, 0.5848F), PartPose.offsetAndRotation(7.6F, -9.6992F, -2.444F, -1.2057F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_c_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.8806F, -0.2924F, 0.2F, 1.7612F, 0.5848F), PartPose.offsetAndRotation(7.6F, -9.6648F, -1.148F, -1.9626F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_c_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.0446F, -0.2924F, 0.2F, 2.0893F, 0.5848F), PartPose.offsetAndRotation(7.6F, -8.5898F, -0.104F, -2.7001F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_c_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.1922F, -0.2924F, 0.2F, 2.3845F, 0.5848F), PartPose.offsetAndRotation(7.6F, -6.758F, 0.2956F, -3.1207F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_c_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.8577F, -0.2924F, 0.2F, 1.7153F, 0.5848F), PartPose.offsetAndRotation(7.6F, -5.0638F, 0.0976F, 2.8214F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5891F, -0.2666F, 0.2F, 1.1783F, 0.5332F), PartPose.offsetAndRotation(7.6F, -1.0538F, -1.9094F, 1.1863F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6479F, -0.2666F, 0.2F, 1.2958F, 0.5332F), PartPose.offsetAndRotation(7.6F, -1.6361F, -2.5531F, 0.5282F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6809F, -0.2666F, 0.2F, 1.3618F, 0.5332F), PartPose.offsetAndRotation(7.6F, -2.5784F, -2.799F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6479F, -0.2666F, 0.2F, 1.2958F, 0.5332F), PartPose.offsetAndRotation(7.6F, -3.5207F, -2.5531F, -0.5282F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5891F, -0.2666F, 0.2F, 1.1783F, 0.5332F), PartPose.offsetAndRotation(7.6F, -4.103F, -1.9094F, -1.1863F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5891F, -0.2666F, 0.2F, 1.1783F, 0.5332F), PartPose.offsetAndRotation(7.6F, -4.103F, -1.1138F, -1.9553F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6479F, -0.2666F, 0.2F, 1.2958F, 0.5332F), PartPose.offsetAndRotation(7.6F, -3.5207F, -0.4701F, -2.6134F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6809F, -0.2666F, 0.2F, 1.3618F, 0.5332F), PartPose.offsetAndRotation(7.6F, -2.5784F, -0.2243F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6479F, -0.2666F, 0.2F, 1.2958F, 0.5332F), PartPose.offsetAndRotation(7.6F, -1.6361F, -0.4701F, 2.6134F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_o_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5891F, -0.2666F, 0.2F, 1.1783F, 0.5332F), PartPose.offsetAndRotation(7.6F, -1.0538F, -1.1138F, 1.9553F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_l_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.3179F, -0.2752F, 0.2F, 2.6358F, 0.5504F), PartPose.offsetAndRotation(7.6F, -0.2994F, -0.7952F, 1.8031F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_l_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.9561F, -0.2752F, 0.2F, 1.9122F, 0.5504F), PartPose.offsetAndRotation(7.6F, 0.2166F, -2.678F, 1.8894F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_l_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5884F, -0.2752F, 0.2F, 1.1768F, 0.5504F), PartPose.offsetAndRotation(7.6F, 0.6982F, -3.794F, 2.1436F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5833F, -0.2666F, 0.2F, 1.1665F, 0.5332F), PartPose.offsetAndRotation(7.6F, 5.1382F, -1.8599F, 1.1807F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6459F, -0.2666F, 0.2F, 1.2918F, 0.5332F), PartPose.offsetAndRotation(7.6F, 4.5559F, -2.4933F, 0.5212F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6809F, -0.2666F, 0.2F, 1.3618F, 0.5332F), PartPose.offsetAndRotation(7.6F, 3.6136F, -2.7352F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6459F, -0.2666F, 0.2F, 1.2918F, 0.5332F), PartPose.offsetAndRotation(7.6F, 2.6713F, -2.4933F, -0.5212F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5833F, -0.2666F, 0.2F, 1.1665F, 0.5332F), PartPose.offsetAndRotation(7.6F, 2.089F, -1.8599F, -1.1807F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5833F, -0.2666F, 0.2F, 1.1665F, 0.5332F), PartPose.offsetAndRotation(7.6F, 2.089F, -1.0769F, -1.9609F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6459F, -0.2666F, 0.2F, 1.2918F, 0.5332F), PartPose.offsetAndRotation(7.6F, 2.6713F, -0.4435F, -2.6204F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6809F, -0.2666F, 0.2F, 1.3618F, 0.5332F), PartPose.offsetAndRotation(7.6F, 3.6136F, -0.2016F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6459F, -0.2666F, 0.2F, 1.2918F, 0.5332F), PartPose.offsetAndRotation(7.6F, 4.5559F, -0.4435F, 2.6204F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_loop_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5833F, -0.2666F, 0.2F, 1.1665F, 0.5332F), PartPose.offsetAndRotation(7.6F, 5.1382F, -1.0769F, 1.9609F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_stem_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2666F, -0.2752F, 0.2F, 2.5332F, 0.5504F), PartPose.offsetAndRotation(7.6F, 5.368F, -1.508F, -1.6955F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_stem_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5226F, -0.2752F, 0.2F, 1.0451F, 0.5504F), PartPose.offsetAndRotation(7.6F, 5.626F, -0.068F, -1.9093F, 0F, 0F));
        root.addOrReplaceChild("logo_side_r_a_stem_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.4511F, -0.2752F, 0.2F, 0.9022F, 0.5504F), PartPose.offsetAndRotation(7.6F, 6.0302F, 0.3388F, -2.9171F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_c_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.8592F, -0.2924F, 0.2F, 1.7185F, 0.5848F), PartPose.offsetAndRotation(-7.6F, -5.339F, -0.212F, -0.3964F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_c_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.149F, -0.2924F, 0.2F, 2.298F, 0.5848F), PartPose.offsetAndRotation(-7.6F, -6.973F, 0.058F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_c_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.9827F, -0.2924F, 0.2F, 1.9653F, 0.5848F), PartPose.offsetAndRotation(-7.6F, -8.7102F, -0.284F, 0.4287F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_c_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.8345F, -0.2924F, 0.2F, 1.6689F, 0.5848F), PartPose.offsetAndRotation(-7.6F, -9.6992F, -1.256F, 1.2057F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_c_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.8806F, -0.2924F, 0.2F, 1.7612F, 0.5848F), PartPose.offsetAndRotation(-7.6F, -9.6648F, -2.552F, 1.9626F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_c_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.0446F, -0.2924F, 0.2F, 2.0893F, 0.5848F), PartPose.offsetAndRotation(-7.6F, -8.5898F, -3.596F, 2.7001F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_c_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.1922F, -0.2924F, 0.2F, 2.3845F, 0.5848F), PartPose.offsetAndRotation(-7.6F, -6.758F, -3.9956F, 3.1207F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_c_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.8577F, -0.2924F, 0.2F, 1.7153F, 0.5848F), PartPose.offsetAndRotation(-7.6F, -5.0638F, -3.7976F, -2.8214F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5891F, -0.2666F, 0.2F, 1.1783F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -1.0538F, -1.7906F, -1.1863F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6479F, -0.2666F, 0.2F, 1.2958F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -1.6361F, -1.1469F, -0.5282F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6809F, -0.2666F, 0.2F, 1.3618F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -2.5784F, -0.9011F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6479F, -0.2666F, 0.2F, 1.2958F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -3.5207F, -1.1469F, 0.5282F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5891F, -0.2666F, 0.2F, 1.1783F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -4.103F, -1.7906F, 1.1863F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5891F, -0.2666F, 0.2F, 1.1783F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -4.103F, -2.5862F, 1.9553F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6479F, -0.2666F, 0.2F, 1.2958F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -3.5207F, -3.2299F, 2.6134F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6809F, -0.2666F, 0.2F, 1.3618F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -2.5784F, -3.4758F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6479F, -0.2666F, 0.2F, 1.2958F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -1.6361F, -3.2299F, -2.6134F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_o_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5891F, -0.2666F, 0.2F, 1.1783F, 0.5332F), PartPose.offsetAndRotation(-7.6F, -1.0538F, -2.5862F, -1.9553F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_l_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.3179F, -0.2752F, 0.2F, 2.6358F, 0.5504F), PartPose.offsetAndRotation(-7.6F, -0.2994F, -2.9048F, -1.8031F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_l_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.9561F, -0.2752F, 0.2F, 1.9122F, 0.5504F), PartPose.offsetAndRotation(-7.6F, 0.2166F, -1.022F, -1.8894F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_l_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5884F, -0.2752F, 0.2F, 1.1768F, 0.5504F), PartPose.offsetAndRotation(-7.6F, 0.6982F, 0.094F, -2.1436F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5833F, -0.2666F, 0.2F, 1.1665F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 5.1382F, -1.8401F, -1.1807F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6459F, -0.2666F, 0.2F, 1.2918F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 4.5559F, -1.2067F, -0.5212F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6809F, -0.2666F, 0.2F, 1.3618F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 3.6136F, -0.9648F, 0F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6459F, -0.2666F, 0.2F, 1.2918F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 2.6713F, -1.2067F, 0.5212F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5833F, -0.2666F, 0.2F, 1.1665F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 2.089F, -1.8401F, 1.1807F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5833F, -0.2666F, 0.2F, 1.1665F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 2.089F, -2.6231F, 1.9609F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6459F, -0.2666F, 0.2F, 1.2918F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 2.6713F, -3.2565F, 2.6204F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6809F, -0.2666F, 0.2F, 1.3618F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 3.6136F, -3.4984F, -3.1416F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.6459F, -0.2666F, 0.2F, 1.2918F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 4.5559F, -3.2565F, -2.6204F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_loop_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5833F, -0.2666F, 0.2F, 1.1665F, 0.5332F), PartPose.offsetAndRotation(-7.6F, 5.1382F, -2.6231F, -1.9609F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_stem_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2666F, -0.2752F, 0.2F, 2.5332F, 0.5504F), PartPose.offsetAndRotation(-7.6F, 5.368F, -2.192F, 1.6955F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_stem_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.5226F, -0.2752F, 0.2F, 1.0451F, 0.5504F), PartPose.offsetAndRotation(-7.6F, 5.626F, -3.632F, 1.9093F, 0F, 0F));
        root.addOrReplaceChild("logo_side_l_a_stem_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -0.4511F, -0.2752F, 0.2F, 0.9022F, 0.5504F), PartPose.offsetAndRotation(-7.6F, 6.0302F, -4.0388F, 2.9171F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2579F, -0.5063F, 0.2F, 2.5158F, 1.0125F), PartPose.offsetAndRotation(7.6F, -11.125F, 4.375F, 3.0648F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2579F, -0.5687F, 0.2F, 2.5158F, 1.1375F), PartPose.offsetAndRotation(7.6F, -9.175F, 4.225F, 3.0648F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2838F, -0.6375F, 0.2F, 2.5676F, 1.275F), PartPose.offsetAndRotation(7.6F, -7.2F, 4.0625F, 3.0543F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2838F, -0.7125F, 0.2F, 2.5676F, 1.425F), PartPose.offsetAndRotation(7.6F, -5.2F, 3.8875F, 3.0543F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2838F, -0.7937F, 0.2F, 2.5676F, 1.5875F), PartPose.offsetAndRotation(7.6F, -3.2F, 3.7125F, 3.0543F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2838F, -0.8813F, 0.2F, 2.5676F, 1.7625F), PartPose.offsetAndRotation(7.6F, -1.2F, 3.5375F, 3.0543F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2863F, -0.9688F, 0.2F, 2.5726F, 1.9375F), PartPose.offsetAndRotation(7.6F, 0.8F, 3.3375F, 3.0296F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2863F, -1.0562F, 0.2F, 2.5726F, 2.1125F), PartPose.offsetAndRotation(7.6F, 2.8F, 3.1125F, 3.0296F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2912F, -1.15F, 0.2F, 2.5824F, 2.3F), PartPose.offsetAndRotation(7.6F, 4.8F, 2.85F, 2.9927F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2912F, -1.25F, 0.2F, 2.5824F, 2.5F), PartPose.offsetAndRotation(7.6F, 6.8F, 2.55F, 2.9927F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_10", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.3466F, -1.35F, 0.2F, 2.6932F, 2.7F), PartPose.offsetAndRotation(7.6F, 8.85F, 2.2125F, 2.9649F, 0F, 0F));
        root.addOrReplaceChild("ribbon_r_11", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.3466F, -1.45F, 0.2F, 2.6932F, 2.9F), PartPose.offsetAndRotation(7.6F, 10.95F, 1.8375F, 2.9649F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_0", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2579F, -0.5063F, 0.2F, 2.5158F, 1.0125F), PartPose.offsetAndRotation(-7.6F, -11.125F, 4.375F, 3.0648F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_1", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2579F, -0.5687F, 0.2F, 2.5158F, 1.1375F), PartPose.offsetAndRotation(-7.6F, -9.175F, 4.225F, 3.0648F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_2", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2838F, -0.6375F, 0.2F, 2.5676F, 1.275F), PartPose.offsetAndRotation(-7.6F, -7.2F, 4.0625F, 3.0543F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_3", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2838F, -0.7125F, 0.2F, 2.5676F, 1.425F), PartPose.offsetAndRotation(-7.6F, -5.2F, 3.8875F, 3.0543F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_4", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2838F, -0.7937F, 0.2F, 2.5676F, 1.5875F), PartPose.offsetAndRotation(-7.6F, -3.2F, 3.7125F, 3.0543F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_5", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2838F, -0.8813F, 0.2F, 2.5676F, 1.7625F), PartPose.offsetAndRotation(-7.6F, -1.2F, 3.5375F, 3.0543F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_6", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2863F, -0.9688F, 0.2F, 2.5726F, 1.9375F), PartPose.offsetAndRotation(-7.6F, 0.8F, 3.3375F, 3.0296F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_7", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2863F, -1.0562F, 0.2F, 2.5726F, 2.1125F), PartPose.offsetAndRotation(-7.6F, 2.8F, 3.1125F, 3.0296F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_8", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2912F, -1.15F, 0.2F, 2.5824F, 2.3F), PartPose.offsetAndRotation(-7.6F, 4.8F, 2.85F, 2.9927F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_9", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.2912F, -1.25F, 0.2F, 2.5824F, 2.5F), PartPose.offsetAndRotation(-7.6F, 6.8F, 2.55F, 2.9927F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_10", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.3466F, -1.35F, 0.2F, 2.6932F, 2.7F), PartPose.offsetAndRotation(-7.6F, 8.85F, 2.2125F, 2.9649F, 0F, 0F));
        root.addOrReplaceChild("ribbon_l_11", CubeListBuilder.create().texOffs(0, 64).addBox(-0.1F, -1.3466F, -1.45F, 0.2F, 2.6932F, 2.9F), PartPose.offsetAndRotation(-7.6F, 10.95F, 1.8375F, 2.9649F, 0F, 0F));
        root.addOrReplaceChild("lip_outline_0", CubeListBuilder.create().texOffs(0, 832).addBox(-0.9117F, -1.06F, -0.68F, 1.8234F, 2.12F, 1.36F), PartPose.offsetAndRotation(4.68F, 1.3F, -8F, 0F, 0F, -1.5708F));
        root.addOrReplaceChild("lip_outline_1", CubeListBuilder.create().texOffs(0, 832).addBox(-0.671F, -1.06F, -0.68F, 1.342F, 2.12F, 1.36F), PartPose.offsetAndRotation(4.5004F, -0.0124F, -8F, 0F, 0F, -1.9181F));
        root.addOrReplaceChild("lip_outline_2", CubeListBuilder.create().texOffs(0, 832).addBox(-0.6482F, -1.06F, -0.68F, 1.2964F, 2.12F, 1.36F), PartPose.offsetAndRotation(3.9669F, -0.867F, -8F, 0F, 0F, -2.339F));
        root.addOrReplaceChild("lip_outline_3", CubeListBuilder.create().texOffs(0, 832).addBox(-0.7175F, -1.06F, -0.68F, 1.4349F, 2.12F, 1.36F), PartPose.offsetAndRotation(3.092F, -1.4802F, -8F, 0F, 0F, -2.6984F));
        root.addOrReplaceChild("lip_outline_4", CubeListBuilder.create().texOffs(0, 832).addBox(-0.8643F, -1.06F, -0.68F, 1.7286F, 2.12F, 1.36F), PartPose.offsetAndRotation(1.8725F, -1.8541F, -8F, 0F, 0F, -2.9656F));
        root.addOrReplaceChild("lip_outline_5", CubeListBuilder.create().texOffs(0, 832).addBox(-1.2411F, -1.06F, -0.68F, 2.4822F, 2.12F, 1.36F), PartPose.offsetAndRotation(0F, -1.98F, -8F, 0F, 0F, -3.1416F));
        root.addOrReplaceChild("lip_outline_6", CubeListBuilder.create().texOffs(0, 832).addBox(-0.8643F, -1.06F, -0.68F, 1.7286F, 2.12F, 1.36F), PartPose.offsetAndRotation(-1.8725F, -1.8541F, -8F, 0F, 0F, 2.9656F));
        root.addOrReplaceChild("lip_outline_7", CubeListBuilder.create().texOffs(0, 832).addBox(-0.7174F, -1.06F, -0.68F, 1.4349F, 2.12F, 1.36F), PartPose.offsetAndRotation(-3.092F, -1.4802F, -8F, 0F, 0F, 2.6984F));
        root.addOrReplaceChild("lip_outline_8", CubeListBuilder.create().texOffs(0, 832).addBox(-0.6482F, -1.06F, -0.68F, 1.2964F, 2.12F, 1.36F), PartPose.offsetAndRotation(-3.9669F, -0.867F, -8F, 0F, 0F, 2.339F));
        root.addOrReplaceChild("lip_outline_9", CubeListBuilder.create().texOffs(0, 832).addBox(-0.671F, -1.06F, -0.68F, 1.342F, 2.12F, 1.36F), PartPose.offsetAndRotation(-4.5004F, -0.0124F, -8F, 0F, 0F, 1.9181F));
        root.addOrReplaceChild("lip_outline_10", CubeListBuilder.create().texOffs(0, 832).addBox(-0.9117F, -1.06F, -0.68F, 1.8234F, 2.12F, 1.36F), PartPose.offsetAndRotation(-4.68F, 1.3F, -8F, 0F, 0F, 1.5708F));
        root.addOrReplaceChild("lip_outline_11", CubeListBuilder.create().texOffs(0, 832).addBox(-0.671F, -1.06F, -0.68F, 1.342F, 2.12F, 1.36F), PartPose.offsetAndRotation(-4.5004F, 2.6124F, -8F, 0F, 0F, 1.2235F));
        root.addOrReplaceChild("lip_outline_12", CubeListBuilder.create().texOffs(0, 832).addBox(-0.6482F, -1.06F, -0.68F, 1.2964F, 2.12F, 1.36F), PartPose.offsetAndRotation(-3.9669F, 3.467F, -8F, 0F, 0F, 0.8025F));
        root.addOrReplaceChild("lip_outline_13", CubeListBuilder.create().texOffs(0, 832).addBox(-0.7174F, -1.06F, -0.68F, 1.4349F, 2.12F, 1.36F), PartPose.offsetAndRotation(-3.092F, 4.0802F, -8F, 0F, 0F, 0.4432F));
        root.addOrReplaceChild("lip_outline_14", CubeListBuilder.create().texOffs(0, 832).addBox(-0.8643F, -1.06F, -0.68F, 1.7286F, 2.12F, 1.36F), PartPose.offsetAndRotation(-1.8725F, 4.4541F, -8F, 0F, 0F, 0.176F));
        root.addOrReplaceChild("lip_outline_15", CubeListBuilder.create().texOffs(0, 832).addBox(-1.2411F, -1.06F, -0.68F, 2.4822F, 2.12F, 1.36F), PartPose.offsetAndRotation(0F, 4.58F, -8F, 0F, 0F, 0F));
        root.addOrReplaceChild("lip_outline_16", CubeListBuilder.create().texOffs(0, 832).addBox(-0.8643F, -1.06F, -0.68F, 1.7286F, 2.12F, 1.36F), PartPose.offsetAndRotation(1.8725F, 4.4541F, -8F, 0F, 0F, -0.176F));
        root.addOrReplaceChild("lip_outline_17", CubeListBuilder.create().texOffs(0, 832).addBox(-0.7175F, -1.06F, -0.68F, 1.4349F, 2.12F, 1.36F), PartPose.offsetAndRotation(3.092F, 4.0802F, -8F, 0F, 0F, -0.4432F));
        root.addOrReplaceChild("lip_outline_18", CubeListBuilder.create().texOffs(0, 832).addBox(-0.6482F, -1.06F, -0.68F, 1.2964F, 2.12F, 1.36F), PartPose.offsetAndRotation(3.9669F, 3.467F, -8F, 0F, 0F, -0.8025F));
        root.addOrReplaceChild("lip_outline_19", CubeListBuilder.create().texOffs(0, 832).addBox(-0.671F, -1.06F, -0.68F, 1.342F, 2.12F, 1.36F), PartPose.offsetAndRotation(4.5004F, 2.6124F, -8F, 0F, 0F, -1.2235F));
        root.addOrReplaceChild("lip_0", CubeListBuilder.create().texOffs(0, 128).addBox(-0.8847F, -0.75F, -0.885F, 1.7693F, 1.5F, 1.77F), PartPose.offsetAndRotation(4.65F, 1.3F, -8.235F, 0F, 0F, -1.5708F));
        root.addOrReplaceChild("lip_1", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6463F, -0.75F, -0.885F, 1.2926F, 1.5F, 1.77F), PartPose.offsetAndRotation(4.4715F, -0.0004F, -8.235F, 0F, 0F, -1.919F));
        root.addOrReplaceChild("lip_2", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6242F, -0.75F, -0.885F, 1.2484F, 1.5F, 1.77F), PartPose.offsetAndRotation(3.9415F, -0.8472F, -8.235F, 0F, 0F, -2.3404F));
        root.addOrReplaceChild("lip_3", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6935F, -0.75F, -0.885F, 1.3869F, 1.5F, 1.77F), PartPose.offsetAndRotation(3.0722F, -1.4548F, -8.235F, 0F, 0F, -2.6995F));
        root.addOrReplaceChild("lip_4", CubeListBuilder.create().texOffs(0, 128).addBox(-0.8396F, -0.75F, -0.885F, 1.6792F, 1.5F, 1.77F), PartPose.offsetAndRotation(1.8605F, -1.8253F, -8.235F, 0F, 0F, -2.9661F));
        root.addOrReplaceChild("lip_5", CubeListBuilder.create().texOffs(0, 128).addBox(-1.214F, -0.75F, -0.885F, 2.4281F, 1.5F, 1.77F), PartPose.offsetAndRotation(0F, -1.95F, -8.235F, 0F, 0F, -3.1416F));
        root.addOrReplaceChild("lip_6", CubeListBuilder.create().texOffs(0, 128).addBox(-0.8396F, -0.75F, -0.885F, 1.6792F, 1.5F, 1.77F), PartPose.offsetAndRotation(-1.8605F, -1.8253F, -8.235F, 0F, 0F, 2.9661F));
        root.addOrReplaceChild("lip_7", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6935F, -0.75F, -0.885F, 1.3869F, 1.5F, 1.77F), PartPose.offsetAndRotation(-3.0722F, -1.4548F, -8.235F, 0F, 0F, 2.6995F));
        root.addOrReplaceChild("lip_8", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6242F, -0.75F, -0.885F, 1.2484F, 1.5F, 1.77F), PartPose.offsetAndRotation(-3.9415F, -0.8472F, -8.235F, 0F, 0F, 2.3404F));
        root.addOrReplaceChild("lip_9", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6463F, -0.75F, -0.885F, 1.2926F, 1.5F, 1.77F), PartPose.offsetAndRotation(-4.4715F, -0.0004F, -8.235F, 0F, 0F, 1.919F));
        root.addOrReplaceChild("lip_10", CubeListBuilder.create().texOffs(0, 128).addBox(-0.8846F, -0.75F, -0.885F, 1.7693F, 1.5F, 1.77F), PartPose.offsetAndRotation(-4.65F, 1.3F, -8.235F, 0F, 0F, 1.5708F));
        root.addOrReplaceChild("lip_11", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6463F, -0.75F, -0.885F, 1.2926F, 1.5F, 1.77F), PartPose.offsetAndRotation(-4.4715F, 2.6004F, -8.235F, 0F, 0F, 1.2226F));
        root.addOrReplaceChild("lip_12", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6242F, -0.75F, -0.885F, 1.2484F, 1.5F, 1.77F), PartPose.offsetAndRotation(-3.9415F, 3.4472F, -8.235F, 0F, 0F, 0.8012F));
        root.addOrReplaceChild("lip_13", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6935F, -0.75F, -0.885F, 1.3869F, 1.5F, 1.77F), PartPose.offsetAndRotation(-3.0722F, 4.0548F, -8.235F, 0F, 0F, 0.4421F));
        root.addOrReplaceChild("lip_14", CubeListBuilder.create().texOffs(0, 128).addBox(-0.8396F, -0.75F, -0.885F, 1.6792F, 1.5F, 1.77F), PartPose.offsetAndRotation(-1.8605F, 4.4252F, -8.235F, 0F, 0F, 0.1755F));
        root.addOrReplaceChild("lip_15", CubeListBuilder.create().texOffs(0, 128).addBox(-1.214F, -0.75F, -0.885F, 2.4281F, 1.5F, 1.77F), PartPose.offsetAndRotation(0F, 4.55F, -8.235F, 0F, 0F, 0F));
        root.addOrReplaceChild("lip_16", CubeListBuilder.create().texOffs(0, 128).addBox(-0.8396F, -0.75F, -0.885F, 1.6792F, 1.5F, 1.77F), PartPose.offsetAndRotation(1.8605F, 4.4252F, -8.235F, 0F, 0F, -0.1755F));
        root.addOrReplaceChild("lip_17", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6935F, -0.75F, -0.885F, 1.3869F, 1.5F, 1.77F), PartPose.offsetAndRotation(3.0722F, 4.0548F, -8.235F, 0F, 0F, -0.4421F));
        root.addOrReplaceChild("lip_18", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6242F, -0.75F, -0.885F, 1.2484F, 1.5F, 1.77F), PartPose.offsetAndRotation(3.9415F, 3.4472F, -8.235F, 0F, 0F, -0.8012F));
        root.addOrReplaceChild("lip_19", CubeListBuilder.create().texOffs(0, 128).addBox(-0.6463F, -0.75F, -0.885F, 1.2926F, 1.5F, 1.77F), PartPose.offsetAndRotation(4.4715F, 2.6004F, -8.235F, 0F, 0F, -1.2226F));
        root.addOrReplaceChild("maw_back_mid", CubeListBuilder.create().texOffs(0, 640).addBox(-3.46F, -2.16F, -0.515F, 6.92F, 4.32F, 1.03F), PartPose.offsetAndRotation(0F, 1.3F, -7.515F, 0F, 0F, 0F));
        root.addOrReplaceChild("maw_back_wide", CubeListBuilder.create().texOffs(0, 768).addBox(-3.84F, -1.45F, -0.525F, 7.68F, 2.9F, 1.05F), PartPose.offsetAndRotation(0F, 1.3F, -7.525F, 0F, 0F, 0F));
        root.addOrReplaceChild("maw_back_tall", CubeListBuilder.create().texOffs(0, 768).addBox(-2.86F, -2.52F, -0.52F, 5.72F, 5.04F, 1.04F), PartPose.offsetAndRotation(0F, 1.3F, -7.52F, 0F, 0F, 0F));
        root.addOrReplaceChild("gum_top", CubeListBuilder.create().texOffs(0, 832).addBox(-2.45F, -0.265F, -0.23F, 4.9F, 0.53F, 0.46F), PartPose.offsetAndRotation(0F, -1.015F, -8.13F, 0F, 0F, 0F));
        root.addOrReplaceChild("gum_bottom", CubeListBuilder.create().texOffs(0, 832).addBox(-2.2F, -0.29F, -0.23F, 4.4F, 0.58F, 0.46F), PartPose.offsetAndRotation(0F, 3.59F, -8.13F, 0F, 0F, 0F));
        root.addOrReplaceChild("tongue_base", CubeListBuilder.create().texOffs(0, 128).addBox(-1.95F, -0.69F, -0.39F, 3.9F, 1.38F, 0.78F), PartPose.offsetAndRotation(0F, 2.89F, -8.19F, 0F, 0F, 0F));
        root.addOrReplaceChild("tongue_tip", CubeListBuilder.create().texOffs(0, 128).addBox(-1.2F, -0.54F, -0.395F, 2.4F, 1.08F, 0.79F), PartPose.offsetAndRotation(0F, 1.96F, -8.245F, 0F, 0F, 0F));
        root.addOrReplaceChild("tongue_groove", CubeListBuilder.create().texOffs(0, 832).addBox(-0.24F, -0.835F, -0.065F, 0.48F, 1.67F, 0.13F), PartPose.offsetAndRotation(0F, 2.415F, -8.615F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_0_0", CubeListBuilder.create().texOffs(0, 448).addBox(-0.39F, -0.2196F, -0.415F, 0.78F, 0.4392F, 0.83F), PartPose.offsetAndRotation(-3F, -0.2204F, -8.445F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_0_1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.2613F, -0.183F, -0.41F, 0.5226F, 0.366F, 0.82F), PartPose.offsetAndRotation(-3F, 0.0822F, -8.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_0_2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1209F, -0.2196F, -0.39F, 0.2418F, 0.4392F, 0.78F), PartPose.offsetAndRotation(-3F, 0.3848F, -8.67F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_1_0", CubeListBuilder.create().texOffs(0, 448).addBox(-0.46F, -0.297F, -0.415F, 0.92F, 0.594F, 0.83F), PartPose.offsetAndRotation(-1.55F, -0.623F, -8.445F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_1_1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.3082F, -0.2475F, -0.41F, 0.6164F, 0.495F, 0.82F), PartPose.offsetAndRotation(-1.55F, -0.1785F, -8.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_1_2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1426F, -0.297F, -0.39F, 0.2852F, 0.594F, 0.78F), PartPose.offsetAndRotation(-1.55F, 0.266F, -8.67F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_2_0", CubeListBuilder.create().texOffs(0, 448).addBox(-0.51F, -0.378F, -0.415F, 1.02F, 0.756F, 0.83F), PartPose.offsetAndRotation(0F, -0.662F, -8.445F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_2_1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.3417F, -0.315F, -0.41F, 0.6834F, 0.63F, 0.82F), PartPose.offsetAndRotation(0F, -0.069F, -8.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_2_2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1581F, -0.378F, -0.39F, 0.3162F, 0.756F, 0.78F), PartPose.offsetAndRotation(0F, 0.524F, -8.67F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_3_0", CubeListBuilder.create().texOffs(0, 448).addBox(-0.46F, -0.3096F, -0.415F, 0.92F, 0.6192F, 0.83F), PartPose.offsetAndRotation(1.55F, -0.6104F, -8.445F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_3_1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.3082F, -0.258F, -0.41F, 0.6164F, 0.516F, 0.82F), PartPose.offsetAndRotation(1.55F, -0.1428F, -8.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_3_2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1426F, -0.3096F, -0.39F, 0.2852F, 0.6192F, 0.78F), PartPose.offsetAndRotation(1.55F, 0.3248F, -8.67F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_4_0", CubeListBuilder.create().texOffs(0, 448).addBox(-0.39F, -0.225F, -0.415F, 0.78F, 0.45F, 0.83F), PartPose.offsetAndRotation(3F, -0.215F, -8.445F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_4_1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.2613F, -0.1875F, -0.41F, 0.5226F, 0.375F, 0.82F), PartPose.offsetAndRotation(3F, 0.0975F, -8.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_top_4_2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1209F, -0.225F, -0.39F, 0.2418F, 0.45F, 0.78F), PartPose.offsetAndRotation(3F, 0.41F, -8.67F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_0_0", CubeListBuilder.create().texOffs(0, 448).addBox(-0.41F, -0.243F, -0.415F, 0.82F, 0.486F, 0.83F), PartPose.offsetAndRotation(-2.35F, 3.127F, -8.445F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_0_1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.2747F, -0.2025F, -0.41F, 0.5494F, 0.405F, 0.82F), PartPose.offsetAndRotation(-2.35F, 2.7815F, -8.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_0_2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1271F, -0.243F, -0.39F, 0.2542F, 0.486F, 0.78F), PartPose.offsetAndRotation(-2.35F, 2.436F, -8.67F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_1_0", CubeListBuilder.create().texOffs(0, 448).addBox(-0.475F, -0.324F, -0.415F, 0.95F, 0.648F, 0.83F), PartPose.offsetAndRotation(-0.8F, 3.306F, -8.445F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_1_1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.3182F, -0.27F, -0.41F, 0.6365F, 0.54F, 0.82F), PartPose.offsetAndRotation(-0.8F, 2.812F, -8.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_1_2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1472F, -0.324F, -0.39F, 0.2945F, 0.648F, 0.78F), PartPose.offsetAndRotation(-0.8F, 2.318F, -8.67F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_2_0", CubeListBuilder.create().texOffs(0, 448).addBox(-0.475F, -0.306F, -0.415F, 0.95F, 0.612F, 0.83F), PartPose.offsetAndRotation(0.8F, 3.324F, -8.445F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_2_1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.3183F, -0.255F, -0.41F, 0.6365F, 0.51F, 0.82F), PartPose.offsetAndRotation(0.8F, 2.863F, -8.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_2_2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1472F, -0.306F, -0.39F, 0.2945F, 0.612F, 0.78F), PartPose.offsetAndRotation(0.8F, 2.402F, -8.67F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_3_0", CubeListBuilder.create().texOffs(0, 448).addBox(-0.41F, -0.261F, -0.415F, 0.82F, 0.522F, 0.83F), PartPose.offsetAndRotation(2.35F, 3.109F, -8.445F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_3_1", CubeListBuilder.create().texOffs(0, 448).addBox(-0.2747F, -0.2175F, -0.41F, 0.5494F, 0.435F, 0.82F), PartPose.offsetAndRotation(2.35F, 2.7305F, -8.56F, 0F, 0F, 0F));
        root.addOrReplaceChild("fang_bottom_3_2", CubeListBuilder.create().texOffs(0, 448).addBox(-0.1271F, -0.261F, -0.39F, 0.2542F, 0.522F, 0.78F), PartPose.offsetAndRotation(2.35F, 2.352F, -8.67F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }
}
