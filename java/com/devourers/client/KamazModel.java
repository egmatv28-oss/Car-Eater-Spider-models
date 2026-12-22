package com.devourers.client;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Kamaz dump-truck devourer: orange cab and dump bed, a toothy mouth in the
 * engine grille, headlight eyes and a sand load in the bed. The whole dump bed
 * (with the sand and the tailgate) tilts around its rear hinge when unloading.
 */
public class KamazModel extends DevourerModel {
    public static final int TEX_WIDTH = 256;
    public static final int TEX_HEIGHT = 1024;

    // Texture patches (each 128x128 solid colour area in kamaz_devourer.png).
    private static final int U_ORANGE = 0, V_ORANGE = 0;
    private static final int U_ORANGE_DARK = 128, V_ORANGE_DARK = 0;
    private static final int U_BLACK = 0, V_BLACK = 128;
    private static final int U_DARK_GRAY = 128, V_DARK_GRAY = 128;
    private static final int U_GRAY = 0, V_GRAY = 256;
    private static final int U_LIGHT_GRAY = 128, V_LIGHT_GRAY = 256;
    private static final int U_GLASS = 0, V_GLASS = 384;
    private static final int U_SAND = 128, V_SAND = 384;
    private static final int U_SAND_DARK = 0, V_SAND_DARK = 512;
    private static final int U_TIRE = 128, V_TIRE = 512;
    private static final int U_HUB = 0, V_HUB = 640;
    private static final int U_WHITE = 128, V_WHITE = 640;
    private static final int U_RED = 0, V_RED = 768;
    private static final int U_YELLOW = 128, V_YELLOW = 768;
    private static final int U_TEETH = 0, V_TEETH = 896;
    private static final int U_MOUTH = 128, V_MOUTH = 896;

    private static final float HINGE_Y = 14.0F;
    private static final float HINGE_Z = 30.0F;
    /** The truck is lifted off the ground so it visibly stands on its legs. */
    private static final float BODY_LIFT = 4.0F;
    private static final float TAILGATE_HINGE_Y = 2.0F;
    private static final float TAILGATE_HINGE_Z = 34.2F;
    private static final float BED_TILT_RADIANS = 0.95F;
    private static final float TAILGATE_OPEN_RADIANS = 1.05F;

    private final ModelPart[] bedParts;
    private final ModelPart tailgate;
    private final ModelPart[] sandParts;

    private final Quaternionf qBed = new Quaternionf();
    private final Quaternionf qBase = new Quaternionf();
    private final Quaternionf qOpen = new Quaternionf();
    private final Quaternionf qTotal = new Quaternionf();
    private final Matrix3f matrix = new Matrix3f();
    private final Vector3f euler = new Vector3f();

    public KamazModel(ModelPart root) {
        super(root);
        addLeg(root.getChild("leg_r_f1_upper"), root.getChild("leg_r_f1_upper").getChild("leg_r_f1_lower"), true, 0, 11F, 26F, 16.0F, 19.0F, -28F, 35F, 24F, -28F);
        addLeg(root.getChild("leg_l_f1_upper"), root.getChild("leg_l_f1_upper").getChild("leg_l_f1_lower"), false, 1, 11F, 26F, -16.0F, 19.0F, -28F, -35F, 24F, -28F);
        addLeg(root.getChild("leg_r_f2_upper"), root.getChild("leg_r_f2_upper").getChild("leg_r_f2_lower"), true, 2, 11F, 26F, 16.0F, 19.0F, -15F, 35F, 24F, -15F);
        addLeg(root.getChild("leg_l_f2_upper"), root.getChild("leg_l_f2_upper").getChild("leg_l_f2_lower"), false, 3, 11F, 26F, -16.0F, 19.0F, -15F, -35F, 24F, -15F);
        addLeg(root.getChild("leg_r_b1_upper"), root.getChild("leg_r_b1_upper").getChild("leg_r_b1_lower"), true, 4, 11F, 26F, 16.0F, 19.0F, 8F, 35F, 24F, 8F);
        addLeg(root.getChild("leg_l_b1_upper"), root.getChild("leg_l_b1_upper").getChild("leg_l_b1_lower"), false, 5, 11F, 26F, -16.0F, 19.0F, 8F, -35F, 24F, 8F);
        addLeg(root.getChild("leg_r_b2_upper"), root.getChild("leg_r_b2_upper").getChild("leg_r_b2_lower"), true, 6, 11F, 26F, 16.0F, 19.0F, 20F, 35F, 24F, 20F);
        addLeg(root.getChild("leg_l_b2_upper"), root.getChild("leg_l_b2_upper").getChild("leg_l_b2_lower"), false, 7, 11F, 26F, -16.0F, 19.0F, 20F, -35F, 24F, 20F);
        this.tailgate = root.getChild("tailgate");
        this.bedParts = new ModelPart[] {
                root.getChild("bed_floor_f"), root.getChild("bed_floor_r"), root.getChild("bed_left"), root.getChild("bed_right"),
                root.getChild("bed_front"), root.getChild("bed_rib_l_0"), root.getChild("bed_rib_l_1"), root.getChild("bed_rib_l_2"),
                root.getChild("bed_rib_r_0"), root.getChild("bed_rib_r_1"), root.getChild("bed_rib_r_2"),
                root.getChild("sand_main"), root.getChild("sand_heap"), root.getChild("sand_heap2")
        };
        this.sandParts = new ModelPart[] {
                root.getChild("sand_main"), root.getChild("sand_heap"), root.getChild("sand_heap2")
        };
        finishSetup();
    }

    @Override
    protected float bodyYOffset() {
        return BODY_LIFT;
    }

    @Override
    public void setupAnim(DevourerRenderState state) {
        super.setupAnim(state);
        boolean carrying = state.kamazSandVisible;
        for (ModelPart sand : this.sandParts) {
            sand.visible = carrying;
        }
        float lift = Math.clamp(state.kamazBedLift, 0.0F, 1.0F);
        if (lift <= 1.0E-4F) {
            return;
        }
        float angle = -lift * BED_TILT_RADIANS;
        this.qBed.rotationX(angle);
        for (ModelPart part : this.bedParts) {
            this.qBase.rotationZYX(part.zRot, part.yRot, part.xRot);
            this.qTotal.set(this.qBed).mul(this.qBase);
            this.matrix.rotation(this.qTotal).getEulerAnglesZYX(this.euler);
            part.setRotation(this.euler.x, this.euler.y, this.euler.z);
        }
        // Tailgate: swing its hinge around the bed hinge, open it around its own top hinge.
        float attack = Math.max(0.0F, Math.min(1.0F, state.attackProgress));
        float lunge = (float) Math.sin(attack * Math.PI) * 6.0F;
        float hingeX = state.bodyShiftX;
        float hingeY = HINGE_Y - BODY_LIFT + state.bodyShiftY;
        float hingeZ = HINGE_Z + state.bodyShiftZ - lunge;
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        float dx = this.tailgate.x - hingeX;
        float dy = this.tailgate.y - hingeY;
        float dz = this.tailgate.z - hingeZ;
        this.tailgate.x = hingeX + dx;
        this.tailgate.y = hingeY + dy * cos - dz * sin;
        this.tailgate.z = hingeZ + dy * sin + dz * cos;
        this.qBase.rotationZYX(this.tailgate.zRot, this.tailgate.yRot, this.tailgate.xRot);
        this.qOpen.rotationX(lift * TAILGATE_OPEN_RADIANS);
        this.qBase.mul(this.qOpen);
        this.qTotal.set(this.qBed).mul(this.qBase);
        this.matrix.rotation(this.qTotal).getEulerAnglesZYX(this.euler);
        this.tailgate.setRotation(this.euler.x, this.euler.y, this.euler.z);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Legs sprout from the centers of the eight wheels (one leg per wheel).
        makeLegPair(root, "leg_r_f1", "leg_l_f1", -28F);
        makeLegPair(root, "leg_r_f2", "leg_l_f2", -15F);
        makeLegPair(root, "leg_r_b1", "leg_l_b1", 8F);
        makeLegPair(root, "leg_r_b2", "leg_l_b2", 20F);

        // Chassis, tanks and exhaust (cab-over Kamaz: short frame nose, no long hood).
        add(root, "chassis_front", U_DARK_GRAY, V_DARK_GRAY, -10.5F, 17F, -33F, 21F, 3F, 21F);
        add(root, "chassis_mid", U_DARK_GRAY, V_DARK_GRAY, -10.5F, 17F, -12F, 21F, 3F, 22F);
        add(root, "chassis_rear", U_DARK_GRAY, V_DARK_GRAY, -10.5F, 17F, 10F, 21F, 3F, 22F);
        add(root, "fuel_tank_l", U_GRAY, V_GRAY, -14.0F, 17.5F, -8F, 2.8F, 3.6F, 9F);
        add(root, "fuel_tank_r", U_GRAY, V_GRAY, 11.2F, 17.5F, -8F, 2.8F, 3.6F, 9F);
        add(root, "exhaust", U_GRAY, V_GRAY, -12.4F, -2F, -14.2F, 1.3F, 16F, 1.3F);

        // Front bumper flush with the cab face (z = -35) with plain headlights.
        add(root, "bumper", U_ORANGE, V_ORANGE, -11F, 14.5F, -35.0F, 22F, 4.0F, 3.5F);
        add(root, "bumper_lip", U_BLACK, V_BLACK, -11F, 18.5F, -35.0F, 22F, 1.6F, 3.2F);
        add(root, "headlight_housing_l", U_LIGHT_GRAY, V_LIGHT_GRAY, -10.9F, 14.8F, -35.08F, 3.4F, 3.2F, 0.5F);
        add(root, "headlight_l", U_WHITE, V_WHITE, -10.7F, 15.0F, -35.14F, 3.0F, 2.8F, 0.2F);
        add(root, "pupil_l", U_RED, V_RED, -9.75F, 15.85F, -35.24F, 1.1F, 1.1F, 0.14F);
        add(root, "headlight_housing_r", U_LIGHT_GRAY, V_LIGHT_GRAY, 7.5F, 14.8F, -35.08F, 3.4F, 3.2F, 0.5F);
        add(root, "headlight_r", U_WHITE, V_WHITE, 7.7F, 15.0F, -35.14F, 3.0F, 2.8F, 0.2F);
        add(root, "pupil_r", U_RED, V_RED, 8.65F, 15.85F, -35.24F, 1.1F, 1.1F, 0.14F);
        add(root, "turn_signal_l", U_YELLOW, V_YELLOW, -10.6F, 18.8F, -35.1F, 1.6F, 0.8F, 0.3F);
        add(root, "turn_signal_r", U_YELLOW, V_YELLOW, 9.0F, 18.8F, -35.1F, 1.6F, 0.8F, 0.3F);
        add(root, "cab_base", U_DARK_GRAY, V_DARK_GRAY, -10.5F, 14F, -34F, 21F, 3F, 21F);
        add(root, "bed_subframe", U_DARK_GRAY, V_DARK_GRAY, -10F, 14F, -10F, 20F, 3F, 42F);

        // Cab-over Kamaz cab: flat tall front with a big windshield, the toothy
        // grille mouth under it and a roof visor.
        add(root, "cab", U_ORANGE, V_ORANGE, -11F, -8F, -35F, 22F, 22F, 22F);
        add(root, "windshield_frame", U_BLACK, V_BLACK, -10.8F, -1.0F, -35.15F, 21.6F, 9.6F, 0.65F);
        add(root, "windshield", U_GLASS, V_GLASS, -10.2F, -0.4F, -35.25F, 20.4F, 8.4F, 0.25F);
        add(root, "grille_surround", U_BLACK, V_BLACK, -7.3F, 11.0F, -35.15F, 14.6F, 4.6F, 0.75F);
        add(root, "mouth_inside", U_MOUTH, V_MOUTH, -6.7F, 11.4F, -35.25F, 13.4F, 3.8F, 0.3F);
        for (int i = 0; i < 5; i++) {
            float x = -5.2F + i * 2.2F;
            add(root, "tooth_top_" + i, U_TEETH, V_TEETH, x, 11.4F, -35.35F, 1.6F, 1.15F, 0.35F);
            add(root, "tooth_bottom_" + i, U_TEETH, V_TEETH, x, 14.05F, -35.35F, 1.6F, 1.15F, 0.35F);
        }
        add(root, "kamaz_badge", U_WHITE, V_WHITE, -2.6F, 10.45F, -35.25F, 5.2F, 0.5F, 0.4F);
        add(root, "cab_roof", U_ORANGE, V_ORANGE, -10.8F, -9.6F, -34.8F, 21.6F, 1.8F, 21.0F);
        add(root, "roof_visor", U_BLACK, V_BLACK, -11.3F, -7.2F, -35.7F, 22.6F, 1.2F, 1.9F);
        add(root, "window_l", U_GLASS, V_GLASS, -11.3F, 1.2F, -31F, 0.4F, 6.5F, 12F);
        add(root, "window_r", U_GLASS, V_GLASS, 10.9F, 1.2F, -31F, 0.4F, 6.5F, 12F);
        add(root, "door_handle_l", U_DARK_GRAY, V_DARK_GRAY, -11.45F, 7.4F, -28.5F, 0.25F, 0.8F, 2.2F);
        add(root, "door_handle_r", U_DARK_GRAY, V_DARK_GRAY, 11.2F, 7.4F, -28.5F, 0.25F, 0.8F, 2.2F);
        add(root, "mirror_arm_l", U_DARK_GRAY, V_DARK_GRAY, -14.8F, 1.2F, -32.4F, 3.8F, 0.9F, 0.9F);
        add(root, "mirror_arm_r", U_DARK_GRAY, V_DARK_GRAY, 11.0F, 1.2F, -32.4F, 3.8F, 0.9F, 0.9F);
        add(root, "mirror_l", U_BLACK, V_BLACK, -16.2F, -0.8F, -33.0F, 1.6F, 6.2F, 1.2F);
        add(root, "mirror_r", U_BLACK, V_BLACK, 14.6F, -0.8F, -33.0F, 1.6F, 6.2F, 1.2F);

        // Fenders pulled in with the wheels (wheels sit close to the cab and bed).
        add(root, "fender_front_l", U_ORANGE_DARK, V_ORANGE_DARK, -15.1F, 12.2F, -33F, 3.7F, 1.7F, 23F);
        add(root, "fender_front_r", U_ORANGE_DARK, V_ORANGE_DARK, 11.4F, 12.2F, -33F, 3.7F, 1.7F, 23F);
        add(root, "fender_rear_l", U_ORANGE_DARK, V_ORANGE_DARK, -15.1F, 12.2F, 2F, 1.05F, 1.7F, 24F);
        add(root, "fender_rear_r", U_ORANGE_DARK, V_ORANGE_DARK, 14.05F, 12.2F, 2F, 1.05F, 1.7F, 24F);

        float[] axles = {-28F, -15F, 8F, 20F};
        String[] axleNames = {"front", "front2", "rear1", "rear2"};
        for (int a = 0; a < axles.length; a++) {
            float z = axles[a] - 5F;
            add(root, "wheel_" + axleNames[a] + "_l", U_TIRE, V_TIRE, -14.9F, 14F, z, 3.4F, 10F, 10F);
            add(root, "wheel_" + axleNames[a] + "_r", U_TIRE, V_TIRE, 11.5F, 14F, z, 3.4F, 10F, 10F);
            add(root, "hub_" + axleNames[a] + "_l", U_HUB, V_HUB, -15.3F, 17F, z + 2.5F, 0.4F, 4F, 5F);
            add(root, "hub_" + axleNames[a] + "_r", U_HUB, V_HUB, 14.9F, 17F, z + 2.5F, 0.4F, 4F, 5F);
        }

        // Big orange dump bed right behind the cab (hinged at the rear).
        addBed(root, "bed_floor_f", U_ORANGE, V_ORANGE, -12.5F, 12F, -10F, 25F, 2F, 22F);
        addBed(root, "bed_floor_r", U_ORANGE, V_ORANGE, -12.5F, 12F, 12F, 25F, 2F, 22F);
        addBed(root, "bed_left", U_ORANGE, V_ORANGE, -14F, 2F, -10F, 1.5F, 12F, 44F);
        addBed(root, "bed_right", U_ORANGE, V_ORANGE, 12.5F, 2F, -10F, 1.5F, 12F, 44F);
        addBed(root, "bed_front", U_ORANGE, V_ORANGE, -13F, -6F, -12F, 26F, 20F, 2F);
        float[] ribZ = {2F, 14F, 26F};
        for (int i = 0; i < ribZ.length; i++) {
            addBed(root, "bed_rib_l_" + i, U_ORANGE_DARK, V_ORANGE_DARK, -14.3F, 4F, ribZ[i], 0.3F, 8F, 2F);
            addBed(root, "bed_rib_r_" + i, U_ORANGE_DARK, V_ORANGE_DARK, 14.0F, 4F, ribZ[i], 0.3F, 8F, 2F);
        }
        root.addOrReplaceChild("tailgate",
                CubeListBuilder.create().texOffs(U_ORANGE_DARK, V_ORANGE_DARK).addBox(-12.5F, 0F, 0F, 25F, 10F, 1.2F),
                PartPose.offset(0F, TAILGATE_HINGE_Y, TAILGATE_HINGE_Z));
        addBed(root, "sand_main", U_SAND, V_SAND, -11.5F, 5F, -8F, 23F, 7F, 40F);
        addBed(root, "sand_heap", U_SAND_DARK, V_SAND_DARK, -9F, 2.5F, -6F, 18F, 2.5F, 36F);
        addBed(root, "sand_heap2", U_SAND, V_SAND, -5F, 0.5F, -2F, 10F, 2F, 27F);

        return LayerDefinition.create(mesh, TEX_WIDTH, TEX_HEIGHT);
    }

    private static void makeLegPair(PartDefinition root, String right, String left, float hipZ) {
        // Black legs; the hinge mount ("podlapka") is a fixed socket on the body that
        // protrudes from the wheel hub (hub outer face is at x = +/-15.3, socket tip 16.6).
        add(root, right + "_socket", U_BLACK, V_BLACK, 15.0F, 17.4F, hipZ - 1.6F, 1.6F, 3.2F, 3.2F);
        add(root, left + "_socket", U_BLACK, V_BLACK, -16.6F, 17.4F, hipZ - 1.6F, 1.6F, 3.2F, 3.2F);
        PartDefinition ur = root.addOrReplaceChild(right + "_upper",
                CubeListBuilder.create().texOffs(U_BLACK, V_BLACK).addBox(0F, -1.3F, -1.3F, 11F, 2.6F, 2.6F),
                PartPose.offsetAndRotation(16.0F, 19.0F, hipZ, 0F, 0F, -0.5236F));
        ur.addOrReplaceChild(right + "_lower",
                CubeListBuilder.create().texOffs(U_BLACK, V_BLACK).addBox(0F, -0.95F, -0.95F, 26F, 1.9F, 1.9F),
                PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, 1.7453F));
        PartDefinition ul = root.addOrReplaceChild(left + "_upper",
                CubeListBuilder.create().texOffs(U_BLACK, V_BLACK).addBox(-11F, -1.3F, -1.3F, 11F, 2.6F, 2.6F),
                PartPose.offsetAndRotation(-16.0F, 19.0F, hipZ, 0F, 0F, 0.5236F));
        ul.addOrReplaceChild(left + "_lower",
                CubeListBuilder.create().texOffs(U_BLACK, V_BLACK).addBox(-26F, -0.95F, -0.95F, 26F, 1.9F, 1.9F),
                PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, -1.7453F));
    }

    private static PartDefinition add(PartDefinition root, String name, int u, int v,
            float x, float y, float z, float w, float h, float d) {
        return root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d), PartPose.ZERO);
    }

    /** Bed part whose origin is the bed hinge, with box coordinates in model space. */
    private static PartDefinition addBed(PartDefinition root, String name, int u, int v,
            float x, float y, float z, float w, float h, float d) {
        return root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(u, v).addBox(x, y - HINGE_Y, z - HINGE_Z, w, h, d),
                PartPose.offset(0F, HINGE_Y, HINGE_Z));
    }
}
