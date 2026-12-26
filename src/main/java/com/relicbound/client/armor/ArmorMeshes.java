package com.relicbound.client.armor;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.Map;
import java.util.function.Supplier;

/**
 * The 3D shapes of the armor sets. Each set has an outer model for helmet, chestplate and boots, and a tighter inner model
 * for leggings. Both start from the player's body shape and add plates to it. Textures are 64x64.
 */
final class ArmorMeshes {
    private static final CubeDeformation OUTER = new CubeDeformation(1.0F);
    private static final CubeDeformation INNER = new CubeDeformation(0.5F);

    /** Shapes by armor set name. */
    static final Map<String, Supplier<LayerDefinition>> OUTER_LAYERS = Map.of(
        "runesteel", ArmorMeshes::runesteelOuter,
        "emberforged", ArmorMeshes::emberforgedOuter,
        "tidewarden", ArmorMeshes::tidewardenOuter,
        "stormcaller", ArmorMeshes::stormcallerOuter,
        "voidwalker", ArmorMeshes::voidwalkerOuter,
        "gloamweaver", ArmorMeshes::gloamweaverOuter,
        "skybreaker", ArmorMeshes::skybreakerOuter,
        "umbral_sovereign", ArmorMeshes::umbralSovereignOuter
    );
    static final Map<String, Supplier<LayerDefinition>> INNER_LAYERS = Map.of(
        "runesteel", ArmorMeshes::runesteelInner,
        "emberforged", ArmorMeshes::emberforgedInner,
        "tidewarden", ArmorMeshes::tidewardenInner,
        "stormcaller", ArmorMeshes::stormcallerInner,
        "voidwalker", ArmorMeshes::voidwalkerInner,
        "gloamweaver", ArmorMeshes::gloamweaverInner,
        "skybreaker", ArmorMeshes::skybreakerInner,
        "umbral_sovereign", ArmorMeshes::umbralSovereignInner
    );

    private ArmorMeshes() {
    }

    private static LayerDefinition runesteelOuter() {
        MeshDefinition mesh = body(OUTER);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightArm = mesh.getRoot().getChild("right_arm");
        PartDefinition leftArm = mesh.getRoot().getChild("left_arm");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        head.addOrReplaceChild("head_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-1.0F, -11.0F, -5.0F, 2.0F, 3.0F, 10.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_1", CubeListBuilder.create().texOffs(36, 45)
            .addBox(-5.0F, -6.2F, -6.0F, 10.0F, 1.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(0, 45)
            .addBox(-3.0F, 1.0F, 2.7F, 6.0F, 8.0F, 1.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(24, 32)
            .addBox(-4.7F, -4.0F, -3.5F, 6.0F, 4.0F, 7.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(24, 32).mirror()
            .addBox(-1.3F, -4.0F, -3.5F, 6.0F, 4.0F, 7.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(50, 32)
            .addBox(-5.2F, 0.0F, -3.0F, 1.0F, 3.0F, 6.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(50, 32).mirror()
            .addBox(4.2F, 0.0F, -3.0F, 1.0F, 3.0F, 6.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(14, 45)
            .addBox(-2.5F, 10.0F, -4.0F, 5.0F, 2.0F, 2.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(14, 45).mirror()
            .addBox(-2.5F, 10.0F, -4.0F, 5.0F, 2.0F, 2.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(28, 45)
            .addBox(-1.5F, 6.5F, -3.6F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(28, 45).mirror()
            .addBox(-1.5F, 6.5F, -3.6F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition runesteelInner() {
        MeshDefinition mesh = body(INNER);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(18, 32)
            .addBox(-2.0F, 9.5F, -3.3F, 4.0F, 3.0F, 1.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(10, 32)
            .addBox(-1.5F, 3.0F, -3.4F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(10, 32).mirror()
            .addBox(-1.5F, 3.0F, -3.4F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-3.4F, -0.5F, -2.0F, 1.0F, 5.0F, 4.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(2.4F, -0.5F, -2.0F, 1.0F, 5.0F, 4.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition emberforgedOuter() {
        MeshDefinition mesh = body(OUTER);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightArm = mesh.getRoot().getChild("right_arm");
        PartDefinition leftArm = mesh.getRoot().getChild("left_arm");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        head.addOrReplaceChild("head_0", CubeListBuilder.create().texOffs(42, 32)
            .addBox(-4.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F), pose(-4.6F, -6.0F, -1.0F, 0.0F, 0.0F, 20.0F));
        head.addOrReplaceChild("head_0_mirrored", CubeListBuilder.create().texOffs(42, 32).mirror()
            .addBox(0.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F), pose(4.6F, -6.0F, -1.0F, 0.0F, 0.0F, -20.0F));
        head.addOrReplaceChild("head_1", CubeListBuilder.create().texOffs(34, 32)
            .addBox(-1.0F, -5.5F, -1.0F, 2.0F, 5.0F, 2.0F), pose(-8.2F, -7.2F, -1.0F, 0.0F, 0.0F, -12.0F));
        head.addOrReplaceChild("head_1_mirrored", CubeListBuilder.create().texOffs(34, 32).mirror()
            .addBox(-1.0F, -5.5F, -1.0F, 2.0F, 5.0F, 2.0F), pose(8.2F, -7.2F, -1.0F, 0.0F, 0.0F, 12.0F));
        head.addOrReplaceChild("head_2", CubeListBuilder.create().texOffs(26, 44)
            .addBox(-3.0F, -1.5F, -6.0F, 6.0F, 2.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(26, 32)
            .addBox(-3.5F, 1.5F, 2.7F, 2.0F, 8.0F, 2.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_0_mirrored", CubeListBuilder.create().texOffs(26, 32).mirror()
            .addBox(1.5F, 1.5F, 2.7F, 2.0F, 8.0F, 2.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-4.9F, -4.5F, -3.5F, 6.0F, 5.0F, 7.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(-1.1F, -4.5F, -3.5F, 6.0F, 5.0F, 7.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(56, 32)
            .addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), pose(-3.0F, -4.0F, -1.7F, 0.0F, 0.0F, -28.0F));
        leftArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(56, 32).mirror()
            .addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), pose(3.0F, -4.0F, -1.7F, 0.0F, 0.0F, 28.0F));
        rightArm.addOrReplaceChild("arm_2", CubeListBuilder.create().texOffs(0, 44)
            .addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), pose(-3.0F, -4.0F, 1.7F, 0.0F, 0.0F, -28.0F));
        leftArm.addOrReplaceChild("arm_2", CubeListBuilder.create().texOffs(0, 44).mirror()
            .addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), pose(3.0F, -4.0F, 1.7F, 0.0F, 0.0F, 28.0F));
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(18, 44)
            .addBox(-1.0F, 9.5F, -4.8F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(18, 44).mirror()
            .addBox(-1.0F, 9.5F, -4.8F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(8, 44)
            .addBox(-2.0F, 6.0F, -3.5F, 4.0F, 5.0F, 1.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(8, 44).mirror()
            .addBox(-2.0F, 6.0F, -3.5F, 4.0F, 5.0F, 1.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition emberforgedInner() {
        MeshDefinition mesh = body(INNER);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(20, 32)
            .addBox(-3.0F, 9.5F, -3.3F, 6.0F, 2.0F, 1.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(12, 32)
            .addBox(-1.0F, 3.0F, -4.2F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(12, 32).mirror()
            .addBox(-1.0F, 3.0F, -4.2F, 2.0F, 3.0F, 2.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-3.6F, -0.5F, -2.5F, 1.0F, 6.0F, 5.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(2.6F, -0.5F, -2.5F, 1.0F, 6.0F, 5.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition tidewardenOuter() {
        MeshDefinition mesh = body(OUTER);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightArm = mesh.getRoot().getChild("right_arm");
        PartDefinition leftArm = mesh.getRoot().getChild("left_arm");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        head.addOrReplaceChild("head_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-0.5F, -13.0F, -4.0F, 1.0F, 5.0F, 9.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_1", CubeListBuilder.create().texOffs(20, 32)
            .addBox(-0.5F, -3.0F, 0.0F, 1.0F, 6.0F, 5.0F), pose(-5.0F, -4.0F, 0.0F, 0.0F, -35.0F, 0.0F));
        head.addOrReplaceChild("head_1_mirrored", CubeListBuilder.create().texOffs(20, 32).mirror()
            .addBox(-0.5F, -3.0F, 0.0F, 1.0F, 6.0F, 5.0F), pose(5.0F, -4.0F, 0.0F, 0.0F, 35.0F, 0.0F));
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(32, 32)
            .addBox(-4.0F, 0.5F, 2.7F, 8.0F, 9.0F, 2.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(52, 32)
            .addBox(-0.5F, 1.0F, 4.5F, 1.0F, 8.0F, 3.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(20, 46)
            .addBox(-4.5F, -4.0F, -3.0F, 5.0F, 3.0F, 6.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(20, 46).mirror()
            .addBox(-0.5F, -4.0F, -3.0F, 5.0F, 3.0F, 6.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(0, 46)
            .addBox(-5.2F, -1.5F, -3.5F, 3.0F, 3.0F, 7.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(0, 46).mirror()
            .addBox(2.2F, -1.5F, -3.5F, 3.0F, 3.0F, 7.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(42, 46)
            .addBox(-0.5F, 6.0F, 2.6F, 1.0F, 5.0F, 3.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(42, 46).mirror()
            .addBox(-0.5F, 6.0F, 2.6F, 1.0F, 5.0F, 3.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(0, 56)
            .addBox(-2.5F, 10.8F, -5.0F, 5.0F, 1.0F, 3.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(0, 56).mirror()
            .addBox(-2.5F, 10.8F, -5.0F, 5.0F, 1.0F, 3.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition tidewardenInner() {
        MeshDefinition mesh = body(INNER);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(10, 32)
            .addBox(-1.5F, 9.5F, -3.4F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-3.4F, -0.5F, -2.0F, 1.0F, 4.0F, 4.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(2.4F, -0.5F, -2.0F, 1.0F, 4.0F, 4.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition stormcallerOuter() {
        MeshDefinition mesh = body(OUTER);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightArm = mesh.getRoot().getChild("right_arm");
        PartDefinition leftArm = mesh.getRoot().getChild("left_arm");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        head.addOrReplaceChild("head_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-1.0F, -7.0F, -1.0F, 1.0F, 9.0F, 4.0F), pose(-5.0F, -5.0F, 1.0F, -25.0F, 0.0F, -10.0F));
        head.addOrReplaceChild("head_0_mirrored", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(0.0F, -7.0F, -1.0F, 1.0F, 9.0F, 4.0F), pose(5.0F, -5.0F, 1.0F, -25.0F, 0.0F, 10.0F));
        head.addOrReplaceChild("head_1", CubeListBuilder.create().texOffs(54, 32)
            .addBox(-1.0F, -9.6F, -6.0F, 2.0F, 6.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(0, 45)
            .addBox(-3.0F, 1.0F, 2.7F, 6.0F, 6.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(10, 32)
            .addBox(-0.5F, -9.0F, 0.0F, 1.0F, 12.0F, 1.0F), pose(-2.3F, 1.0F, 3.5F, 0.0F, 0.0F, -12.0F));
        body.addOrReplaceChild("body_1_mirrored", CubeListBuilder.create().texOffs(10, 32).mirror()
            .addBox(-0.5F, -9.0F, 0.0F, 1.0F, 12.0F, 1.0F), pose(2.3F, 1.0F, 3.5F, 0.0F, 0.0F, 12.0F));
        body.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(14, 45)
            .addBox(-1.0F, -11.0F, -0.5F, 2.0F, 2.0F, 2.0F), pose(-2.3F, 1.0F, 3.5F, 0.0F, 0.0F, -12.0F));
        body.addOrReplaceChild("body_2_mirrored", CubeListBuilder.create().texOffs(14, 45).mirror()
            .addBox(-1.0F, -11.0F, -0.5F, 2.0F, 2.0F, 2.0F), pose(2.3F, 1.0F, 3.5F, 0.0F, 0.0F, 12.0F));
        rightArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(14, 32)
            .addBox(-4.9F, -4.0F, -3.0F, 6.0F, 3.0F, 6.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(14, 32).mirror()
            .addBox(-1.1F, -4.0F, -3.0F, 6.0F, 3.0F, 6.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(38, 32)
            .addBox(-1.0F, -6.0F, -1.5F, 1.0F, 6.0F, 3.0F), pose(-4.3F, -3.5F, 0.0F, 0.0F, 0.0F, -35.0F));
        leftArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(38, 32).mirror()
            .addBox(0.0F, -6.0F, -1.5F, 1.0F, 6.0F, 3.0F), pose(4.3F, -3.5F, 0.0F, 0.0F, 0.0F, 35.0F));
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(46, 32)
            .addBox(-1.0F, -4.0F, 0.0F, 1.0F, 5.0F, 3.0F), pose(-2.7F, 9.0F, 1.0F, -20.0F, 0.0F, 0.0F));
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(46, 32).mirror()
            .addBox(0.0F, -4.0F, 0.0F, 1.0F, 5.0F, 3.0F), pose(2.7F, 9.0F, 1.0F, -20.0F, 0.0F, 0.0F));
        return layer(mesh);
    }

    private static LayerDefinition stormcallerInner() {
        MeshDefinition mesh = body(INNER);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(10, 32)
            .addBox(-2.0F, 9.5F, -3.3F, 4.0F, 2.0F, 1.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-3.4F, -0.5F, -2.0F, 1.0F, 5.0F, 4.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(2.4F, -0.5F, -2.0F, 1.0F, 5.0F, 4.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition voidwalkerOuter() {
        MeshDefinition mesh = body(OUTER);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightArm = mesh.getRoot().getChild("right_arm");
        PartDefinition leftArm = mesh.getRoot().getChild("left_arm");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        head.addOrReplaceChild("head_0", CubeListBuilder.create().texOffs(8, 43)
            .addBox(-1.0F, -14.0F, -5.4F, 2.0F, 5.0F, 1.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_1", CubeListBuilder.create().texOffs(14, 43)
            .addBox(-4.6F, -12.4F, -5.4F, 2.0F, 4.0F, 1.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_1_mirrored", CubeListBuilder.create().texOffs(14, 43).mirror()
            .addBox(2.6F, -12.4F, -5.4F, 2.0F, 4.0F, 1.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_2", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-5.0F, -8.0F, 4.3F, 10.0F, 9.0F, 2.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(20, 43)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F), pose(0.0F, 5.0F, 4.0F, 0.0F, 0.0F, 45.0F));
        body.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(46, 32)
            .addBox(-3.5F, 1.0F, 2.6F, 7.0F, 8.0F, 1.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(24, 32)
            .addBox(-4.7F, -4.0F, -3.0F, 5.0F, 4.0F, 6.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(24, 32).mirror()
            .addBox(-0.3F, -4.0F, -3.0F, 5.0F, 4.0F, 6.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(0, 43)
            .addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), pose(-3.6F, -4.0F, 0.0F, 0.0F, 0.0F, -22.0F));
        leftArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(0, 43).mirror()
            .addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F), pose(3.6F, -4.0F, 0.0F, 0.0F, 0.0F, 22.0F));
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(30, 43)
            .addBox(-1.5F, 10.6F, -5.0F, 3.0F, 1.0F, 3.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(30, 43).mirror()
            .addBox(-1.5F, 10.6F, -5.0F, 3.0F, 1.0F, 3.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition voidwalkerInner() {
        MeshDefinition mesh = body(INNER);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(12, 32)
            .addBox(-1.5F, 9.5F, -3.4F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-3.6F, -0.5F, -2.5F, 1.0F, 9.0F, 5.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(2.6F, -0.5F, -2.5F, 1.0F, 9.0F, 5.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition gloamweaverOuter() {
        MeshDefinition mesh = body(OUTER);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightArm = mesh.getRoot().getChild("right_arm");
        PartDefinition leftArm = mesh.getRoot().getChild("left_arm");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        head.addOrReplaceChild("head_0", CubeListBuilder.create().texOffs(32, 32)
            .addBox(-1.0F, -7.0F, -1.0F, 1.0F, 7.0F, 2.0F), pose(-4.6F, -6.0F, 1.0F, -12.0F, 0.0F, -34.0F));
        head.addOrReplaceChild("head_0_mirrored", CubeListBuilder.create().texOffs(32, 32).mirror()
            .addBox(0.0F, -7.0F, -1.0F, 1.0F, 7.0F, 2.0F), pose(4.6F, -6.0F, 1.0F, -12.0F, 0.0F, 34.0F));
        head.addOrReplaceChild("head_1", CubeListBuilder.create().texOffs(32, 43)
            .addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), pose(-8.2F, -11.0F, 2.2F, 0.0F, 0.0F, 18.0F));
        head.addOrReplaceChild("head_1_mirrored", CubeListBuilder.create().texOffs(32, 43).mirror()
            .addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), pose(8.2F, -11.0F, 2.2F, 0.0F, 0.0F, -18.0F));
        head.addOrReplaceChild("head_2", CubeListBuilder.create().texOffs(0, 43)
            .addBox(-3.0F, -9.6F, -3.0F, 6.0F, 1.0F, 6.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_3", CubeListBuilder.create().texOffs(36, 43)
            .addBox(-1.0F, -11.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(16, 32)
            .addBox(-3.5F, 0.6F, 2.7F, 7.0F, 10.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(48, 43)
            .addBox(-1.5F, 2.2F, -3.6F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(38, 32)
            .addBox(-5.0F, -4.4F, -3.5F, 6.0F, 2.0F, 7.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(38, 32).mirror()
            .addBox(-1.0F, -4.4F, -3.5F, 6.0F, 2.0F, 7.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-5.6F, -2.4F, -3.0F, 2.0F, 5.0F, 6.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(3.6F, -2.4F, -3.0F, 2.0F, 5.0F, 6.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_2", CubeListBuilder.create().texOffs(44, 43)
            .addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), pose(-3.4F, -4.2F, 0.0F, 0.0F, 0.0F, -14.0F));
        leftArm.addOrReplaceChild("arm_2", CubeListBuilder.create().texOffs(44, 43).mirror()
            .addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), pose(3.4F, -4.2F, 0.0F, 0.0F, 0.0F, 14.0F));
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 50)
            .addBox(-2.5F, 10.0F, -4.6F, 5.0F, 2.0F, 2.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 50).mirror()
            .addBox(-2.5F, 10.0F, -4.6F, 5.0F, 2.0F, 2.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(24, 43)
            .addBox(-3.6F, 6.4F, -1.5F, 1.0F, 4.0F, 3.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(24, 43).mirror()
            .addBox(2.6F, 6.4F, -1.5F, 1.0F, 4.0F, 3.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition gloamweaverInner() {
        MeshDefinition mesh = body(INNER);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(12, 32)
            .addBox(-2.0F, 9.4F, -3.4F, 4.0F, 3.0F, 1.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-3.5F, -0.5F, -2.5F, 1.0F, 7.0F, 5.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(2.5F, -0.5F, -2.5F, 1.0F, 7.0F, 5.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition skybreakerOuter() {
        MeshDefinition mesh = body(OUTER);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightArm = mesh.getRoot().getChild("right_arm");
        PartDefinition leftArm = mesh.getRoot().getChild("left_arm");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        head.addOrReplaceChild("head_0", CubeListBuilder.create().texOffs(32, 32)
            .addBox(-0.5F, -4.0F, 0.0F, 1.0F, 5.0F, 8.0F), pose(-5.0F, -5.0F, -1.0F, 18.0F, -14.0F, -8.0F));
        head.addOrReplaceChild("head_0_mirrored", CubeListBuilder.create().texOffs(32, 32).mirror()
            .addBox(-0.5F, -4.0F, 0.0F, 1.0F, 5.0F, 8.0F), pose(5.0F, -5.0F, -1.0F, 18.0F, 14.0F, 8.0F));
        head.addOrReplaceChild("head_1", CubeListBuilder.create().texOffs(54, 48)
            .addBox(-1.0F, -10.4F, -6.0F, 2.0F, 5.0F, 2.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(32, 0)
            .addBox(-3.0F, 0.8F, 2.7F, 6.0F, 7.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(0, 32)
            .addBox(0.0F, -1.0F, 0.0F, 1.0F, 9.0F, 7.0F), pose(1.6F, 1.5F, 3.6F, 24.0F, 34.0F, 0.0F));
        body.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(16, 32)
            .addBox(-1.0F, -1.0F, 0.0F, 1.0F, 9.0F, 7.0F), pose(-1.6F, 1.5F, 3.6F, 24.0F, -34.0F, 0.0F));
        body.addOrReplaceChild("body_3", CubeListBuilder.create().texOffs(16, 58)
            .addBox(-1.5F, 3.0F, -3.5F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(0, 48)
            .addBox(-5.2F, -4.6F, -3.5F, 6.0F, 3.0F, 7.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(0, 48).mirror()
            .addBox(-0.8F, -4.6F, -3.5F, 6.0F, 3.0F, 7.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(26, 48)
            .addBox(-0.5F, -1.0F, 0.0F, 1.0F, 3.0F, 7.0F), pose(-5.2F, -4.0F, 1.0F, 28.0F, -22.0F, 0.0F));
        leftArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(26, 48).mirror()
            .addBox(-0.5F, -1.0F, 0.0F, 1.0F, 3.0F, 7.0F), pose(5.2F, -4.0F, 1.0F, 28.0F, 22.0F, 0.0F));
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(42, 48)
            .addBox(-0.5F, -3.0F, 0.0F, 1.0F, 4.0F, 5.0F), pose(-2.8F, 9.0F, 1.0F, 20.0F, -20.0F, 0.0F));
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(42, 48).mirror()
            .addBox(-0.5F, -3.0F, 0.0F, 1.0F, 4.0F, 5.0F), pose(2.8F, 9.0F, 1.0F, 20.0F, 20.0F, 0.0F));
        rightLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(0, 58)
            .addBox(-2.5F, 10.8F, -5.0F, 5.0F, 1.0F, 3.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(0, 58).mirror()
            .addBox(-2.5F, 10.8F, -5.0F, 5.0F, 1.0F, 3.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition skybreakerInner() {
        MeshDefinition mesh = body(INNER);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(10, 32)
            .addBox(-2.0F, 9.5F, -3.3F, 4.0F, 2.0F, 1.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-3.4F, -0.5F, -2.0F, 1.0F, 5.0F, 4.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(2.4F, -0.5F, -2.0F, 1.0F, 5.0F, 4.0F), PartPose.ZERO);
        return layer(mesh);
    }

    private static LayerDefinition umbralSovereignOuter() {
        MeshDefinition mesh = body(OUTER);
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightArm = mesh.getRoot().getChild("right_arm");
        PartDefinition leftArm = mesh.getRoot().getChild("left_arm");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        head.addOrReplaceChild("head_0", CubeListBuilder.create().texOffs(54, 45)
            .addBox(-1.0F, -15.0F, -6.0F, 2.0F, 7.0F, 1.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_1", CubeListBuilder.create().texOffs(14, 57)
            .addBox(-5.0F, -13.4F, -6.0F, 2.0F, 5.0F, 1.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_2", CubeListBuilder.create().texOffs(20, 57)
            .addBox(3.0F, -13.4F, -6.0F, 2.0F, 5.0F, 1.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_3", CubeListBuilder.create().texOffs(26, 57)
            .addBox(-6.0F, -12.6F, -2.0F, 1.0F, 4.0F, 2.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_4", CubeListBuilder.create().texOffs(32, 57)
            .addBox(5.0F, -12.6F, -2.0F, 1.0F, 4.0F, 2.0F), PartPose.ZERO);
        head.addOrReplaceChild("head_5", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-5.4F, -9.2F, -5.6F, 11.0F, 2.0F, 11.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(28, 45)
            .addBox(-4.0F, 0.4F, 2.7F, 8.0F, 11.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(38, 57)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F), pose(0.0F, 4.6F, -3.2F, 0.0F, 0.0F, 45.0F));
        body.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(32, 0)
            .addBox(-4.4F, -0.6F, -3.2F, 9.0F, 2.0F, 7.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(0, 45)
            .addBox(-5.4F, -5.0F, -3.5F, 7.0F, 5.0F, 7.0F), PartPose.ZERO);
        leftArm.addOrReplaceChild("arm_0", CubeListBuilder.create().texOffs(0, 45).mirror()
            .addBox(-1.6F, -5.0F, -3.5F, 7.0F, 5.0F, 7.0F), PartPose.ZERO);
        rightArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(46, 45)
            .addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F), pose(-4.2F, -4.4F, 0.0F, 0.0F, 0.0F, -30.0F));
        leftArm.addOrReplaceChild("arm_1", CubeListBuilder.create().texOffs(46, 45).mirror()
            .addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F), pose(4.2F, -4.4F, 0.0F, 0.0F, 0.0F, 30.0F));
        rightArm.addOrReplaceChild("arm_2", CubeListBuilder.create().texOffs(0, 57)
            .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), pose(-2.2F, -4.6F, -2.0F, -14.0F, 0.0F, -14.0F));
        leftArm.addOrReplaceChild("arm_2", CubeListBuilder.create().texOffs(0, 57).mirror()
            .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), pose(2.2F, -4.6F, -2.0F, -14.0F, 0.0F, 14.0F));
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(48, 57)
            .addBox(-2.5F, 9.6F, -4.8F, 5.0F, 2.0F, 2.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(48, 57).mirror()
            .addBox(-2.5F, 9.6F, -4.8F, 5.0F, 2.0F, 2.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(8, 57)
            .addBox(-0.5F, -4.0F, 0.0F, 1.0F, 5.0F, 2.0F), pose(-2.9F, 9.6F, 0.0F, -16.0F, 0.0F, -12.0F));
        leftLeg.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(8, 57).mirror()
            .addBox(-0.5F, -4.0F, 0.0F, 1.0F, 5.0F, 2.0F), pose(2.9F, 9.6F, 0.0F, -16.0F, 0.0F, 12.0F));
        return layer(mesh);
    }

    private static LayerDefinition umbralSovereignInner() {
        MeshDefinition mesh = body(INNER);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition rightLeg = mesh.getRoot().getChild("right_leg");
        PartDefinition leftLeg = mesh.getRoot().getChild("left_leg");
        body.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(12, 32)
            .addBox(-2.5F, 9.4F, -3.5F, 5.0F, 3.0F, 1.0F), PartPose.ZERO);
        rightLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32)
            .addBox(-3.7F, -0.5F, -2.5F, 1.0F, 10.0F, 5.0F), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(0, 32).mirror()
            .addBox(2.7F, -0.5F, -2.5F, 1.0F, 10.0F, 5.0F), PartPose.ZERO);
        return layer(mesh);
    }


    private static MeshDefinition body(CubeDeformation size) {
        MeshDefinition mesh = HumanoidModel.createMesh(size, 0.0F);
        // The second head layer of players is not part of the armor.
        mesh.getRoot().getChild("head").addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return mesh;
    }

    private static LayerDefinition layer(MeshDefinition mesh) {
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static PartPose pose(float x, float y, float z, float xDegrees, float yDegrees, float zDegrees) {
        return PartPose.offsetAndRotation(x, y, z,
            (float) Math.toRadians(xDegrees), (float) Math.toRadians(yDegrees), (float) Math.toRadians(zDegrees));
    }
}
