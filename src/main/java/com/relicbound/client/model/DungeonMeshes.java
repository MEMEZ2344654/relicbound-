package com.relicbound.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * The shapes of all dungeon mobs and bosses. Part names matter: the models look them up to move them.
 */
final class DungeonMeshes {
    private DungeonMeshes() {
    }

    static LayerDefinition cryptbound() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(36, 22).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 3.0F, 9.0F)
                .texOffs(72, 22).addBox(-1.0F, -12.0F, -4.0F, 2.0F, 3.0F, 9.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(40, 37).addBox(-4.5F, 9.0F, -2.5F, 9.0F, 3.0F, 5.0F),
            PartPose.ZERO);
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(0, 37).addBox(-2.5F, -3.5F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(68, 37).addBox(-2.0F, 6.0F, -2.0F, 4.0F, 3.0F, 4.0F),
            PartPose.offset(-5.5F, 2.0F, 0.0F));
        rightArm.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(84, 37).addBox(-0.5F, -2.0F, -1.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(76, 0).addBox(-0.5F, -1.0F, -15.0F, 1.0F, 2.0F, 14.0F),
            PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 1.35F, 0.0F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(20, 37).addBox(-2.5F, -3.5F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offset(5.5F, 2.0F, 0.0F));
        leftArm.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -7.0F, -4.0F, 1.0F, 13.0F, 9.0F),
            PartPose.offset(2.0F, 6.0F, -2.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(12, 22).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(94, 22).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 7.0F, 4.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(24, 22).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(110, 22).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 7.0F, 4.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition wailingShade() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
            PartPose.offset(0.0F, 2.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 10.0F, 5.0F),
            PartPose.offset(0.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.0F, -2.0F, -1.5F, 3.0F, 10.0F, 3.0F)
                .texOffs(0, 29).addBox(-1.5F, 8.0F, -1.0F, 2.0F, 3.0F, 2.0F),
            PartPose.offset(-5.0F, 4.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(12, 16).addBox(-1.0F, -2.0F, -1.5F, 3.0F, 10.0F, 3.0F)
                .texOffs(8, 29).addBox(-0.5F, 8.0F, -1.0F, 2.0F, 3.0F, 2.0F),
            PartPose.offset(5.0F, 4.0F, 0.0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(24, 16).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 5.0F, 4.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        tail.addOrReplaceChild("tail_tip", CubeListBuilder.create()
                .texOffs(44, 16).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 5.0F, 3.0F),
            PartPose.offset(0.0F, 5.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition slagling() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -8.0F, -5.0F, 10.0F, 9.0F, 10.0F)
                .texOffs(40, 0).addBox(-2.5F, -10.0F, -2.0F, 5.0F, 2.0F, 5.0F)
                .texOffs(48, 19).addBox(2.0F, -11.0F, 1.0F, 2.0F, 3.0F, 2.0F),
            PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("leg_a", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F),
            PartPose.offset(-3.0F, 21.0F, -3.0F));
        root.addOrReplaceChild("leg_b", CubeListBuilder.create()
                .texOffs(12, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F),
            PartPose.offset(3.0F, 21.0F, -3.0F));
        root.addOrReplaceChild("leg_c", CubeListBuilder.create()
                .texOffs(24, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F),
            PartPose.offset(-3.0F, 21.0F, 3.0F));
        root.addOrReplaceChild("leg_d", CubeListBuilder.create()
                .texOffs(36, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F),
            PartPose.offset(3.0F, 21.0F, 3.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition forgeSentinel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-3.5F, -7.0F, -4.0F, 7.0F, 7.0F, 7.0F)
                .texOffs(0, 65).addBox(-4.0F, -8.0F, -4.5F, 8.0F, 2.0F, 8.0F),
            PartPose.offset(0.0F, -6.0F, -3.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-9.0F, 0.0F, -5.5F, 18.0F, 12.0F, 11.0F)
                .texOffs(28, 38).addBox(-6.0F, 12.0F, -4.0F, 12.0F, 6.0F, 8.0F)
                .texOffs(0, 23).addBox(-9.5F, -1.0F, -6.0F, 19.0F, 3.0F, 12.0F),
            PartPose.offset(0.0F, -7.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(68, 38).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(0, 52).addBox(-2.5F, 4.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(58, 0).addBox(-4.0F, 11.0F, -4.0F, 8.0F, 9.0F, 8.0F),
            PartPose.offset(-11.5F, -4.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(96, 38).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(20, 52).addBox(-2.5F, 4.0F, -2.5F, 5.0F, 8.0F, 5.0F)
                .texOffs(90, 0).addBox(-4.0F, 11.0F, -4.0F, 8.0F, 9.0F, 8.0F),
            PartPose.offset(11.5F, -4.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(62, 23).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 9.0F, 6.0F)
                .texOffs(40, 52).addBox(-3.5F, 9.0F, -4.5F, 7.0F, 5.0F, 8.0F),
            PartPose.offset(-4.0F, 10.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(84, 23).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 9.0F, 6.0F)
                .texOffs(70, 52).addBox(-3.5F, 9.0F, -4.5F, 7.0F, 5.0F, 8.0F),
            PartPose.offset(4.0F, 10.0F, 0.0F));
        body.addOrReplaceChild("chimney", CubeListBuilder.create()
                .texOffs(100, 52).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 9.0F, 4.0F)
                .texOffs(32, 65).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 1.0F, 3.0F),
            PartPose.offset(4.0F, -1.0F, 4.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition runeAcolyte() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(40, 35).addBox(-1.5F, -10.0F, -1.0F, 3.0F, 2.0F, 5.0F),
            PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 12.0F, 5.0F),
            PartPose.ZERO);
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.5F, 10.0F, 12.0F, 7.0F),
            PartPose.offset(0.0F, 11.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(32, 19).addBox(-2.5F, -2.0F, -2.0F, 4.0F, 7.0F, 4.0F)
                .texOffs(0, 35).addBox(-3.0F, 4.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(12, 45).addBox(-1.5F, 9.0F, -1.0F, 2.0F, 2.0F, 2.0F),
            PartPose.offset(-5.5F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(48, 19).addBox(-1.5F, -2.0F, -2.0F, 4.0F, 7.0F, 4.0F)
                .texOffs(20, 35).addBox(-2.0F, 4.0F, -2.5F, 5.0F, 5.0F, 5.0F)
                .texOffs(20, 45).addBox(-0.5F, 9.0F, -1.0F, 2.0F, 2.0F, 2.0F),
            PartPose.offset(5.5F, 2.0F, 0.0F));
        root.addOrReplaceChild("orbit", CubeListBuilder.create()
                .texOffs(56, 35).addBox(-10.0F, -1.0F, -1.0F, 2.0F, 4.0F, 1.0F)
                .texOffs(0, 45).addBox(8.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F)
                .texOffs(6, 45).addBox(-1.0F, -2.0F, 9.0F, 2.0F, 4.0F, 1.0F),
            PartPose.offset(0.0F, 2.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition livingTome() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("right_cover", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -5.0F, -0.5F, 8.0F, 11.0F, 1.0F)
                .texOffs(36, 0).addBox(-7.0F, -4.0F, -2.5F, 7.0F, 9.0F, 2.0F),
            PartPose.offset(0.0F, 18.0F, 1.0F));
        root.addOrReplaceChild("left_cover", CubeListBuilder.create()
                .texOffs(18, 0).addBox(0.0F, -5.0F, -0.5F, 8.0F, 11.0F, 1.0F)
                .texOffs(0, 12).addBox(0.0F, -4.0F, -2.5F, 7.0F, 9.0F, 2.0F),
            PartPose.offset(0.0F, 18.0F, 1.0F));
        root.addOrReplaceChild("teeth", CubeListBuilder.create()
                .texOffs(18, 12).addBox(-6.0F, 4.5F, -3.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(22, 12).addBox(-3.0F, 4.5F, -3.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(26, 12).addBox(2.0F, 4.5F, -3.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(30, 12).addBox(5.0F, 4.5F, -3.5F, 1.0F, 2.0F, 1.0F),
            PartPose.offset(0.0F, 18.0F, 1.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition gravelord() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F)
                .texOffs(180, 36).addBox(-5.5F, -12.0F, -5.5F, 11.0F, 4.0F, 11.0F)
                .texOffs(190, 56).addBox(-5.5F, -16.0F, -5.5F, 2.0F, 4.0F, 2.0F)
                .texOffs(198, 56).addBox(3.5F, -16.0F, -5.5F, 2.0F, 4.0F, 2.0F)
                .texOffs(182, 56).addBox(-1.0F, -17.0F, -5.5F, 2.0F, 5.0F, 2.0F)
                .texOffs(206, 56).addBox(-5.5F, -16.0F, 3.5F, 2.0F, 4.0F, 2.0F)
                .texOffs(214, 56).addBox(3.5F, -16.0F, 3.5F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, -14.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(192, 0).addBox(-8.0F, 0.0F, -4.5F, 16.0F, 13.0F, 9.0F)
                .texOffs(28, 56).addBox(-7.0F, 13.0F, -4.0F, 14.0F, 5.0F, 8.0F)
                .texOffs(72, 56).addBox(-8.5F, -1.0F, -5.0F, 17.0F, 3.0F, 10.0F)
                .texOffs(160, 56).addBox(-5.0F, 17.0F, -4.5F, 10.0F, 9.0F, 1.0F),
            PartPose.offset(0.0F, -14.0F, 0.0F));
        body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-8.0F, 0.0F, 0.0F, 16.0F, 32.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.12F, 0.0F, 0.0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 20.0F, 6.0F)
                .texOffs(100, 36).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 7.0F, 10.0F)
                .texOffs(224, 36).addBox(-3.5F, 9.0F, -3.5F, 7.0F, 7.0F, 7.0F),
            PartPose.offset(-11.0F, -11.0F, 0.0F));
        rightArm.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(126, 56).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 10.0F)
                .texOffs(150, 56).addBox(-1.5F, -5.0F, -6.0F, 3.0F, 10.0F, 2.0F)
                .texOffs(0, 0).addBox(-0.5F, -3.0F, -36.0F, 1.0F, 6.0F, 30.0F),
            PartPose.offsetAndRotation(0.0F, 17.0F, 0.0F, 1.3F, 0.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 20.0F, 6.0F)
                .texOffs(140, 36).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 7.0F, 10.0F)
                .texOffs(0, 56).addBox(-3.5F, 9.0F, -3.5F, 7.0F, 7.0F, 7.0F),
            PartPose.offset(11.0F, -11.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 20.0F, 6.0F)
                .texOffs(40, 36).addBox(-3.5F, 9.0F, -4.0F, 7.0F, 11.0F, 8.0F),
            PartPose.offset(-4.5F, 4.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(168, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 20.0F, 6.0F)
                .texOffs(70, 36).addBox(-3.5F, 9.0F, -4.0F, 7.0F, 11.0F, 8.0F),
            PartPose.offset(4.5F, 4.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition cinderforgeColossus() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(166, 63).addBox(-5.5F, -5.0F, -7.0F, 11.0F, 10.0F, 9.0F)
                .texOffs(92, 105).addBox(-6.5F, -6.0F, -8.0F, 13.0F, 3.0F, 11.0F)
                .texOffs(140, 105).addBox(-6.0F, 3.0F, -8.0F, 12.0F, 3.0F, 4.0F),
            PartPose.offset(0.0F, -12.0F, -9.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-15.0F, 0.0F, -9.0F, 30.0F, 20.0F, 18.0F)
                .texOffs(0, 86).addBox(-10.0F, 20.0F, -7.0F, 20.0F, 5.0F, 14.0F)
                .texOffs(0, 38).addBox(-16.0F, -2.0F, -10.0F, 32.0F, 5.0F, 20.0F)
                .texOffs(104, 38).addBox(-16.0F, 14.0F, -10.0F, 32.0F, 3.0F, 20.0F),
            PartPose.offset(0.0F, -16.0F, 0.0F));
        body.addOrReplaceChild("chimneys", CubeListBuilder.create()
                .texOffs(46, 63).addBox(-12.0F, -14.0F, -3.0F, 6.0F, 14.0F, 6.0F)
                .texOffs(68, 105).addBox(6.0F, -10.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(172, 105).addBox(-11.0F, -15.0F, -2.0F, 4.0F, 1.0F, 4.0F)
                .texOffs(188, 105).addBox(7.0F, -11.0F, -2.0F, 4.0F, 1.0F, 4.0F),
            PartPose.offset(0.0F, -2.0F, 6.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(208, 38).addBox(-6.0F, -5.0F, -6.0F, 11.0F, 11.0F, 12.0F)
                .texOffs(68, 86).addBox(-4.0F, 6.0F, -4.0F, 7.0F, 10.0F, 8.0F)
                .texOffs(96, 0).addBox(-7.0F, 15.0F, -7.0F, 12.0F, 14.0F, 14.0F)
                .texOffs(98, 86).addBox(-7.5F, 18.0F, -7.5F, 13.0F, 3.0F, 15.0F),
            PartPose.offset(-20.0F, -11.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 63).addBox(-5.0F, -5.0F, -6.0F, 11.0F, 11.0F, 12.0F)
                .texOffs(154, 86).addBox(-3.0F, 6.0F, -4.0F, 7.0F, 10.0F, 8.0F)
                .texOffs(148, 0).addBox(-5.0F, 15.0F, -7.0F, 12.0F, 14.0F, 14.0F)
                .texOffs(184, 86).addBox(-5.5F, 18.0F, -7.5F, 13.0F, 3.0F, 15.0F),
            PartPose.offset(20.0F, -11.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 105).addBox(-4.0F, -1.0F, -4.5F, 8.0F, 9.0F, 9.0F)
                .texOffs(70, 63).addBox(-5.5F, 8.0F, -7.0F, 11.0F, 7.0F, 13.0F),
            PartPose.offset(-8.0F, 9.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(34, 105).addBox(-4.0F, -1.0F, -4.5F, 8.0F, 9.0F, 9.0F)
                .texOffs(118, 63).addBox(-5.5F, 8.0F, -7.0F, 11.0F, 7.0F, 13.0F),
            PartPose.offset(8.0F, 9.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition hollowArchmage() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(56, 38).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F)
                .texOffs(0, 96).addBox(-5.5F, -11.0F, -5.5F, 11.0F, 3.0F, 11.0F)
                .texOffs(100, 96).addBox(-3.0F, -15.0F, -2.0F, 6.0F, 5.0F, 7.0F)
                .texOffs(18, 110).addBox(-1.5F, -18.0F, 1.0F, 3.0F, 4.0F, 4.0F),
            PartPose.offset(0.0F, -14.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-6.0F, 0.0F, -4.0F, 12.0F, 15.0F, 8.0F)
                .texOffs(44, 96).addBox(-9.0F, -2.0F, -5.0F, 18.0F, 4.0F, 10.0F),
            PartPose.offset(0.0F, -14.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(0, 59).addBox(-7.0F, 0.0F, -5.0F, 14.0F, 10.0F, 10.0F)
                .texOffs(0, 38).addBox(-8.0F, 10.0F, -6.0F, 16.0F, 9.0F, 12.0F)
                .texOffs(32, 79).addBox(-8.5F, 19.0F, -6.5F, 17.0F, 2.0F, 13.0F),
            PartPose.offset(0.0F, 14.0F, 0.0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(48, 59).addBox(-3.5F, -2.0F, -3.0F, 6.0F, 11.0F, 6.0F)
                .texOffs(72, 59).addBox(-4.5F, 8.0F, -4.0F, 8.0F, 9.0F, 8.0F)
                .texOffs(48, 110).addBox(-2.0F, 16.0F, -1.5F, 3.0F, 4.0F, 3.0F),
            PartPose.offset(-9.0F, -11.0F, 0.0F));
        rightArm.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -1.0F, -16.0F, 2.0F, 2.0F, 36.0F)
                .texOffs(32, 110).addBox(-2.0F, -2.0F, -20.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(0, 110).addBox(-1.5F, -1.5F, -26.0F, 3.0F, 3.0F, 6.0F),
            PartPose.offsetAndRotation(-0.5F, 18.0F, 0.0F, 1.5F, 0.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(104, 59).addBox(-2.5F, -2.0F, -3.0F, 6.0F, 11.0F, 6.0F)
                .texOffs(0, 79).addBox(-3.5F, 8.0F, -4.0F, 8.0F, 9.0F, 8.0F)
                .texOffs(60, 110).addBox(-1.0F, 16.0F, -1.5F, 3.0F, 4.0F, 3.0F),
            PartPose.offset(9.0F, -11.0F, 0.0F));
        root.addOrReplaceChild("orbit", CubeListBuilder.create()
                .texOffs(72, 110).addBox(-17.0F, -2.0F, -1.0F, 3.0F, 6.0F, 1.0F)
                .texOffs(80, 110).addBox(14.0F, 0.0F, -1.0F, 3.0F, 6.0F, 1.0F)
                .texOffs(88, 110).addBox(-1.5F, -3.0F, 14.0F, 3.0F, 6.0F, 1.0F)
                .texOffs(96, 110).addBox(-1.5F, 1.0F, -16.0F, 3.0F, 6.0F, 1.0F),
            PartPose.offset(0.0F, -10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition bloodthornTyrant() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(64, 25).addBox(-5.0F, -9.0F, -6.0F, 10.0F, 10.0F, 9.0F)
                .texOffs(10, 78).addBox(-7.0F, -13.0F, -3.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(18, 78).addBox(5.0F, -13.0F, -3.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(0, 88).addBox(-9.0F, -16.0F, -3.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(8, 88).addBox(7.0F, -16.0F, -3.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(26, 78).addBox(-1.0F, -12.0F, -2.0F, 2.0F, 4.0F, 5.0F),
            PartPose.offset(0.0F, -10.0F, -3.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.0F, 0.0F, -6.0F, 20.0F, 13.0F, 12.0F)
                .texOffs(0, 63).addBox(-7.0F, 13.0F, -4.5F, 14.0F, 6.0F, 9.0F)
                .texOffs(46, 63).addBox(-8.0F, 17.0F, -5.0F, 16.0F, 3.0F, 10.0F),
            PartPose.offset(0.0F, -12.0F, 0.0F));
        body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(110, 63).addBox(-6.0F, -6.0F, 0.0F, 2.0F, 7.0F, 3.0F)
                .texOffs(0, 78).addBox(4.0F, -6.0F, 0.0F, 2.0F, 7.0F, 3.0F)
                .texOffs(98, 63).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 8.0F, 4.0F)
                .texOffs(76, 78).addBox(-4.0F, 5.0F, 0.0F, 2.0F, 5.0F, 3.0F)
                .texOffs(86, 78).addBox(2.0F, 5.0F, 0.0F, 2.0F, 5.0F, 3.0F),
            PartPose.offset(0.0F, 2.0F, 6.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4.0F, -3.0F, -4.0F, 7.0F, 13.0F, 8.0F)
                .texOffs(40, 78).addBox(-5.0F, -7.0F, -1.5F, 2.0F, 6.0F, 3.0F)
                .texOffs(94, 0).addBox(-4.5F, 10.0F, -4.5F, 8.0F, 12.0F, 9.0F)
                .texOffs(96, 78).addBox(-4.0F, 22.0F, -4.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(50, 78).addBox(-1.5F, 22.0F, -4.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(104, 78).addBox(1.0F, 22.0F, -4.0F, 2.0F, 6.0F, 2.0F),
            PartPose.offset(-13.0F, -9.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-3.0F, -3.0F, -4.0F, 7.0F, 13.0F, 8.0F)
                .texOffs(58, 78).addBox(3.0F, -7.0F, -1.5F, 2.0F, 6.0F, 3.0F)
                .texOffs(30, 25).addBox(-3.5F, 10.0F, -4.5F, 8.0F, 12.0F, 9.0F)
                .texOffs(112, 78).addBox(-3.0F, 22.0F, -4.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(68, 78).addBox(-0.5F, 22.0F, -4.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(120, 78).addBox(2.0F, 22.0F, -4.0F, 2.0F, 6.0F, 2.0F),
            PartPose.offset(13.0F, -9.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(68, 46).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F)
                .texOffs(0, 46).addBox(-4.0F, 9.0F, -5.0F, 8.0F, 8.0F, 9.0F),
            PartPose.offset(-5.0F, 7.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(96, 46).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F)
                .texOffs(34, 46).addBox(-4.0F, 9.0F, -5.0F, 8.0F, 8.0F, 9.0F),
            PartPose.offset(5.0F, 7.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition abyssalWatcher() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("eye", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.0F, -10.0F, -10.0F, 20.0F, 20.0F, 20.0F),
            PartPose.offset(0.0F, 6.0F, 0.0F));
        root.addOrReplaceChild("upper_lid", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-11.0F, -11.0F, -11.0F, 22.0F, 8.0F, 22.0F)
                .texOffs(64, 97).addBox(-1.5F, -15.0F, -4.0F, 3.0F, 5.0F, 8.0F)
                .texOffs(36, 111).addBox(-7.0F, -14.0F, -3.0F, 2.0F, 4.0F, 5.0F)
                .texOffs(50, 111).addBox(5.0F, -14.0F, -3.0F, 2.0F, 4.0F, 5.0F),
            PartPose.offset(0.0F, 6.0F, 0.0F));
        root.addOrReplaceChild("lower_lid", CubeListBuilder.create()
                .texOffs(0, 70).addBox(-11.0F, 6.0F, -11.0F, 22.0F, 5.0F, 22.0F),
            PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition tentacle0 = root.addOrReplaceChild("tentacle_0", CubeListBuilder.create()
                .texOffs(88, 70).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
            PartPose.offset(-7.0F, 14.0F, -5.0F));
        PartDefinition tentacle1 = root.addOrReplaceChild("tentacle_1", CubeListBuilder.create()
                .texOffs(104, 70).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
            PartPose.offset(0.0F, 14.0F, -8.0F));
        PartDefinition tentacle2 = root.addOrReplaceChild("tentacle_2", CubeListBuilder.create()
                .texOffs(0, 97).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
            PartPose.offset(7.0F, 14.0F, -5.0F));
        PartDefinition tentacle3 = root.addOrReplaceChild("tentacle_3", CubeListBuilder.create()
                .texOffs(16, 97).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
            PartPose.offset(7.0F, 14.0F, 5.0F));
        PartDefinition tentacle4 = root.addOrReplaceChild("tentacle_4", CubeListBuilder.create()
                .texOffs(32, 97).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
            PartPose.offset(0.0F, 14.0F, 8.0F));
        PartDefinition tentacle5 = root.addOrReplaceChild("tentacle_5", CubeListBuilder.create()
                .texOffs(48, 97).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
            PartPose.offset(-7.0F, 14.0F, 5.0F));
        tentacle0.addOrReplaceChild("tip_0", CubeListBuilder.create()
                .texOffs(86, 97).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(64, 111).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        tentacle1.addOrReplaceChild("tip_1", CubeListBuilder.create()
                .texOffs(98, 97).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(72, 111).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        tentacle2.addOrReplaceChild("tip_2", CubeListBuilder.create()
                .texOffs(110, 97).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(80, 111).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        tentacle3.addOrReplaceChild("tip_3", CubeListBuilder.create()
                .texOffs(0, 111).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(88, 111).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        tentacle4.addOrReplaceChild("tip_4", CubeListBuilder.create()
                .texOffs(12, 111).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(96, 111).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        tentacle5.addOrReplaceChild("tip_5", CubeListBuilder.create()
                .texOffs(24, 111).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(104, 111).addBox(-1.0F, 9.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition mosshorn() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(82, 40).addBox(-4.0F, -5.0F, -9.0F, 8.0F, 9.0F, 10.0F)
                .texOffs(40, 83).addBox(-3.0F, 1.0F, -12.0F, 6.0F, 4.0F, 4.0F)
                .texOffs(92, 69).addBox(-4.5F, -6.0F, -7.0F, 9.0F, 2.0F, 8.0F)
                .texOffs(112, 92).addBox(-9.0F, -6.0F, -5.0F, 5.0F, 2.0F, 2.0F)
                .texOffs(0, 100).addBox(4.0F, -6.0F, -5.0F, 5.0F, 2.0F, 2.0F)
                .texOffs(0, 83).addBox(-10.0F, -12.0F, -5.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(8, 83).addBox(8.0F, -12.0F, -5.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(76, 92).addBox(-7.0F, -10.0F, -5.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(84, 92).addBox(5.0F, -10.0F, -5.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(14, 100).addBox(-10.0F, -13.0F, -5.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(22, 100).addBox(8.0F, -13.0F, -5.0F, 2.0F, 1.0F, 2.0F),
            PartPose.offset(0.0F, 4.0F, -13.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -13.0F, -13.0F, 16.0F, 14.0F, 26.0F)
                .texOffs(0, 40).addBox(-8.5F, -15.0F, -12.0F, 17.0F, 5.0F, 24.0F)
                .texOffs(48, 92).addBox(-1.0F, -20.0F, -6.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(16, 83).addBox(-3.0F, -22.0F, -8.0F, 6.0F, 3.0F, 6.0F)
                .texOffs(92, 92).addBox(3.0F, -18.0F, 3.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(56, 92).addBox(1.5F, -20.0F, 1.5F, 5.0F, 2.0F, 5.0F)
                .texOffs(30, 100).addBox(-6.0F, -17.0F, 5.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(100, 92).addBox(-7.0F, -19.0F, 4.0F, 3.0F, 2.0F, 3.0F),
            PartPose.offset(0.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(80, 69).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 9.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 3.0F, 13.0F, 0.35F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
                .texOffs(0, 69).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(60, 83).addBox(-3.0F, 8.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offset(-5.0F, 14.0F, -9.0F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
                .texOffs(20, 69).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(84, 83).addBox(-3.0F, 8.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offset(5.0F, 14.0F, -9.0F));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create()
                .texOffs(40, 69).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(0, 92).addBox(-3.0F, 8.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offset(-5.0F, 14.0F, 9.0F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create()
                .texOffs(60, 69).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(24, 92).addBox(-3.0F, 8.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offset(5.0F, 14.0F, 9.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition gloamstalker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 6.0F, 6.0F)
                .texOffs(24, 16).addBox(-2.0F, -1.0F, -10.0F, 4.0F, 3.0F, 4.0F)
                .texOffs(16, 28).addBox(-3.5F, -8.0F, -3.0F, 2.0F, 4.0F, 1.0F)
                .texOffs(22, 28).addBox(1.5F, -8.0F, -3.0F, 2.0F, 4.0F, 1.0F)
                .texOffs(40, 16).addBox(-1.0F, -5.0F, -4.0F, 2.0F, 2.0F, 5.0F),
            PartPose.offset(0.0F, 11.0F, -8.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(32, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 9.0F)
                .texOffs(28, 28).addBox(-1.0F, -6.0F, -7.0F, 2.0F, 2.0F, 3.0F)
                .texOffs(38, 28).addBox(-1.0F, -5.5F, -2.0F, 2.0F, 2.0F, 3.0F)
                .texOffs(48, 28).addBox(-1.0F, -4.5F, 3.0F, 2.0F, 2.0F, 3.0F),
            PartPose.offset(0.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F)
                .texOffs(54, 16).addBox(-1.5F, 10.0F, -1.5F, 3.0F, 3.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, 10.0F, 8.0F, 0.7F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(66, 16).addBox(-2.0F, 8.5F, -3.0F, 4.0F, 2.0F, 4.0F),
            PartPose.offset(-2.6F, 14.0F, -6.0F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(82, 16).addBox(-2.0F, 8.5F, -3.0F, 4.0F, 2.0F, 4.0F),
            PartPose.offset(2.6F, 14.0F, -6.0F));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(98, 16).addBox(-2.0F, 8.5F, -3.0F, 4.0F, 2.0F, 4.0F),
            PartPose.offset(-2.4F, 14.0F, 7.0F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create()
                .texOffs(12, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(0, 28).addBox(-2.0F, 8.5F, -3.0F, 4.0F, 2.0F, 4.0F),
            PartPose.offset(2.4F, 14.0F, 7.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition sporeling() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(0, 0).addBox(-6.0F, -8.0F, -6.0F, 12.0F, 4.0F, 12.0F)
                .texOffs(24, 16).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 2.0F, 8.0F)
                .texOffs(0, 36).addBox(-5.0F, -8.5F, -2.0F, 3.0F, 1.0F, 3.0F)
                .texOffs(12, 36).addBox(1.0F, -10.5F, 0.0F, 3.0F, 1.0F, 3.0F)
                .texOffs(24, 36).addBox(2.0F, -8.5F, -5.0F, 3.0F, 1.0F, 3.0F),
            PartPose.offset(0.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-2.5F, 0.0F, -2.0F, 5.0F, 6.0F, 4.0F),
            PartPose.offset(0.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(18, 26).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
            PartPose.offset(-3.0F, 15.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(26, 26).addBox(0.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
            PartPose.offset(3.0F, 15.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(34, 26).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 4.0F, 3.0F),
            PartPose.offset(-1.5F, 20.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(44, 26).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 4.0F, 3.0F),
            PartPose.offset(1.5F, 20.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition skyray() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -2.0F, -10.0F, 8.0F, 4.0F, 18.0F)
                .texOffs(52, 0).addBox(-3.5F, 1.5F, -9.0F, 7.0F, 1.0F, 16.0F)
                .texOffs(32, 38).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 1.0F, 12.0F),
            PartPose.offset(0.0F, 19.0F, 0.0F));
        PartDefinition rightWing = body.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-12.0F, -1.0F, -7.0F, 12.0F, 2.0F, 14.0F),
            PartPose.offset(-4.0F, 0.0F, -2.0F));
        rightWing.addOrReplaceChild("right_tip", CubeListBuilder.create()
                .texOffs(60, 38).addBox(-10.0F, -0.5F, -4.0F, 10.0F, 1.0F, 9.0F)
                .texOffs(38, 54).addBox(-11.0F, -0.5F, 2.0F, 3.0F, 1.0F, 5.0F),
            PartPose.offset(-12.0F, 0.0F, 0.0F));
        PartDefinition leftWing = body.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(52, 22).addBox(0.0F, -1.0F, -7.0F, 12.0F, 2.0F, 14.0F),
            PartPose.offset(4.0F, 0.0F, -2.0F));
        leftWing.addOrReplaceChild("left_tip", CubeListBuilder.create()
                .texOffs(0, 54).addBox(0.0F, -0.5F, -4.0F, 10.0F, 1.0F, 9.0F)
                .texOffs(54, 54).addBox(8.0F, -0.5F, 2.0F, 3.0F, 1.0F, 5.0F),
            PartPose.offset(12.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 14.0F)
                .texOffs(70, 54).addBox(-3.0F, -0.5F, 12.0F, 6.0F, 1.0F, 5.0F),
            PartPose.offset(0.0F, 0.0F, 8.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition galeSprite() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(14, 14).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-2.5F, 0.0F, -1.5F, 5.0F, 6.0F, 3.0F),
            PartPose.offset(0.0F, 8.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            PartPose.offset(-4.0F, 9.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            PartPose.offset(4.0F, 9.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 4.0F, 3.0F)
                .texOffs(22, 14).addBox(-1.0F, 4.0F, -0.5F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, 6.0F, 0.0F));
        root.addOrReplaceChild("orbit", CubeListBuilder.create()
                .texOffs(30, 14).addBox(-9.0F, -1.0F, -2.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(42, 14).addBox(7.0F, 1.0F, -2.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(0, 21).addBox(-2.0F, 0.0F, 7.0F, 4.0F, 2.0F, 2.0F),
            PartPose.offset(0.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition stormguard() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(70, 32).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(102, 32).addBox(-1.0F, -12.0F, -5.0F, 2.0F, 5.0F, 10.0F)
                .texOffs(66, 64).addBox(-4.5F, -3.0F, -4.5F, 2.0F, 4.0F, 5.0F)
                .texOffs(80, 64).addBox(2.5F, -3.0F, -4.5F, 2.0F, 4.0F, 5.0F),
            PartPose.offset(0.0F, -7.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-6.0F, 0.0F, -3.5F, 12.0F, 11.0F, 7.0F)
                .texOffs(0, 64).addBox(-4.0F, 11.0F, -2.5F, 8.0F, 5.0F, 5.0F)
                .texOffs(94, 64).addBox(-5.0F, 15.0F, -3.0F, 10.0F, 3.0F, 6.0F),
            PartPose.offset(0.0F, -7.0F, 0.0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 17.0F, 4.0F)
                .texOffs(0, 50).addBox(-4.0F, -4.0F, -4.0F, 7.0F, 6.0F, 8.0F)
                .texOffs(26, 64).addBox(-2.5F, 8.0F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offset(-8.0F, -5.0F, 0.0F));
        rightArm.addOrReplaceChild("spear", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -1.0F, -14.0F, 2.0F, 2.0F, 30.0F)
                .texOffs(0, 74).addBox(-1.5F, -1.5F, -18.0F, 3.0F, 3.0F, 4.0F)
                .texOffs(104, 50).addBox(-1.0F, -2.0F, -25.0F, 2.0F, 4.0F, 7.0F),
            PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 1.4F, 0.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 17.0F, 4.0F)
                .texOffs(30, 50).addBox(-3.0F, -4.0F, -4.0F, 7.0F, 6.0F, 8.0F)
                .texOffs(46, 64).addBox(-2.5F, 8.0F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offset(8.0F, -5.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(38, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 14.0F, 4.0F)
                .texOffs(60, 50).addBox(-2.5F, 6.0F, -3.0F, 5.0F, 8.0F, 6.0F),
            PartPose.offset(-3.0F, 10.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(54, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 14.0F, 4.0F)
                .texOffs(82, 50).addBox(-2.5F, 6.0F, -3.0F, 5.0F, 8.0F, 6.0F),
            PartPose.offset(3.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition umbralHusk() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 21).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(0, 38).addBox(-4.5F, -9.0F, -2.0F, 3.0F, 3.0F, 7.0F),
            PartPose.offset(0.0F, -6.0F, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 13.0F, 4.0F)
                .texOffs(0, 48).addBox(1.0F, -3.0F, -2.5F, 3.0F, 4.0F, 5.0F),
            PartPose.offset(0.0F, -6.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 18.0F, 3.0F)
                .texOffs(20, 38).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(16, 48).addBox(-1.5F, 18.0F, -1.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(20, 48).addBox(0.5F, 18.0F, -1.5F, 1.0F, 3.0F, 1.0F),
            PartPose.offset(-5.5F, -4.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 18.0F, 3.0F)
                .texOffs(36, 38).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(24, 48).addBox(-1.5F, 18.0F, -1.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(28, 48).addBox(0.5F, 18.0F, -1.5F, 1.0F, 3.0F, 1.0F),
            PartPose.offset(5.5F, -4.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 17.0F, 3.0F),
            PartPose.offset(-2.0F, 7.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 17.0F, 3.0F),
            PartPose.offset(2.0F, 7.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition voidMaw() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -6.0F, -7.0F, 14.0F, 7.0F, 13.0F)
                .texOffs(0, 32).addBox(-6.0F, -8.0F, -3.0F, 3.0F, 3.0F, 7.0F)
                .texOffs(20, 32).addBox(3.0F, -8.0F, -3.0F, 3.0F, 3.0F, 7.0F)
                .texOffs(0, 20).addBox(-5.5F, 0.5F, -6.0F, 11.0F, 1.0F, 11.0F)
                .texOffs(52, 42).addBox(-5.5F, 1.0F, -7.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(56, 42).addBox(-3.0F, 1.0F, -7.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(60, 42).addBox(-0.5F, 1.0F, -7.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(64, 42).addBox(2.0F, 1.0F, -7.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(68, 42).addBox(4.5F, 1.0F, -7.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(72, 42).addBox(-6.5F, 1.0F, -3.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(76, 42).addBox(5.5F, 1.0F, -3.0F, 1.0F, 2.0F, 1.0F),
            PartPose.offset(0.0F, 15.0F, 0.0F));
        body.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-6.5F, 0.0F, -12.0F, 13.0F, 4.0F, 12.0F)
                .texOffs(44, 20).addBox(-5.5F, -0.5F, -11.0F, 11.0F, 1.0F, 11.0F)
                .texOffs(80, 42).addBox(-5.5F, -2.0F, -10.5F, 1.0F, 2.0F, 1.0F)
                .texOffs(84, 42).addBox(-2.5F, -2.0F, -11.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(88, 42).addBox(0.5F, -2.0F, -11.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(92, 42).addBox(4.0F, -2.0F, -10.5F, 1.0F, 2.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 1.0F, 5.0F, 0.4F, 0.0F, 0.0F));
        PartDefinition rightWing = body.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(58, 32).addBox(-8.0F, 0.0F, -3.0F, 8.0F, 1.0F, 8.0F),
            PartPose.offset(-7.0F, -4.0F, 0.0F));
        rightWing.addOrReplaceChild("right_tip", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-7.0F, 0.0F, -2.0F, 7.0F, 1.0F, 6.0F),
            PartPose.offset(-8.0F, 0.0F, 0.0F));
        PartDefinition leftWing = body.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(90, 32).addBox(0.0F, 0.0F, -3.0F, 8.0F, 1.0F, 8.0F),
            PartPose.offset(7.0F, -4.0F, 0.0F));
        leftWing.addOrReplaceChild("left_tip", CubeListBuilder.create()
                .texOffs(26, 42).addBox(0.0F, 0.0F, -2.0F, 7.0F, 1.0F, 6.0F),
            PartPose.offset(8.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(88, 20).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 5.0F, 7.0F)
                .texOffs(40, 32).addBox(-1.0F, -1.0F, 7.0F, 2.0F, 3.0F, 7.0F),
            PartPose.offset(0.0F, -2.0F, 6.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition riftwalker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F)
                .texOffs(0, 21).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 3.0F, 10.0F),
            PartPose.offset(0.0F, -8.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 13.0F, 5.0F)
                .texOffs(78, 21).addBox(-6.0F, -1.0F, -3.5F, 12.0F, 3.0F, 7.0F),
            PartPose.offset(0.0F, -8.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.5F, 10.0F, 14.0F, 7.0F)
                .texOffs(40, 21).addBox(-5.5F, 12.0F, -4.0F, 11.0F, 4.0F, 8.0F),
            PartPose.offset(0.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-2.5F, -1.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(24, 34).addBox(-1.5F, 11.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(-5.5F, -6.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.5F, -1.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(32, 34).addBox(-0.5F, 11.0F, -1.0F, 2.0F, 4.0F, 2.0F),
            PartPose.offset(5.5F, -6.0F, 0.0F));
        root.addOrReplaceChild("orbit", CubeListBuilder.create()
                .texOffs(116, 21).addBox(-12.0F, -3.0F, -1.0F, 1.0F, 6.0F, 3.0F)
                .texOffs(0, 34).addBox(11.0F, 0.0F, -1.0F, 1.0F, 6.0F, 3.0F)
                .texOffs(8, 34).addBox(-1.0F, -2.0F, 11.0F, 3.0F, 6.0F, 1.0F)
                .texOffs(16, 34).addBox(-1.0F, 1.0F, -12.0F, 3.0F, 6.0F, 1.0F),
            PartPose.offset(0.0F, -2.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition rootfather() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(192, 38).addBox(-7.0F, -9.0F, -7.0F, 14.0F, 13.0F, 12.0F)
                .texOffs(0, 111).addBox(-8.0F, -11.0F, -8.0F, 16.0F, 4.0F, 14.0F)
                .texOffs(200, 111).addBox(-6.0F, 4.0F, -7.0F, 12.0F, 7.0F, 3.0F)
                .texOffs(98, 111).addBox(-10.0F, -20.0F, -2.0F, 3.0F, 12.0F, 3.0F)
                .texOffs(110, 111).addBox(7.0F, -20.0F, -2.0F, 3.0F, 12.0F, 3.0F)
                .texOffs(152, 111).addBox(-15.0F, -24.0F, -2.0F, 3.0F, 9.0F, 3.0F)
                .texOffs(164, 111).addBox(12.0F, -24.0F, -2.0F, 3.0F, 9.0F, 3.0F)
                .texOffs(120, 129).addBox(-13.0F, -17.0F, -2.0F, 5.0F, 3.0F, 3.0F)
                .texOffs(136, 129).addBox(8.0F, -17.0F, -2.0F, 5.0F, 3.0F, 3.0F)
                .texOffs(40, 129).addBox(-16.0F, -26.0F, -3.0F, 5.0F, 3.0F, 5.0F)
                .texOffs(60, 129).addBox(11.0F, -26.0F, -3.0F, 5.0F, 3.0F, 5.0F)
                .texOffs(80, 129).addBox(-11.0F, -22.0F, -3.0F, 5.0F, 3.0F, 5.0F)
                .texOffs(100, 129).addBox(6.0F, -22.0F, -3.0F, 5.0F, 3.0F, 5.0F),
            PartPose.offset(0.0F, -26.0F, -7.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-15.0F, -2.0F, -9.0F, 30.0F, 20.0F, 18.0F)
                .texOffs(96, 0).addBox(-10.0F, 18.0F, -7.0F, 20.0F, 12.0F, 14.0F)
                .texOffs(0, 38).addBox(-16.0F, -4.0F, -10.0F, 32.0F, 6.0F, 20.0F)
                .texOffs(122, 111).addBox(-13.0F, -10.0F, 2.0F, 8.0F, 6.0F, 7.0F)
                .texOffs(60, 111).addBox(4.0F, -12.0F, 1.0F, 10.0F, 8.0F, 9.0F)
                .texOffs(0, 129).addBox(-3.0F, -9.0F, 4.0F, 4.0F, 5.0F, 4.0F),
            PartPose.offset(0.0F, -26.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(104, 38).addBox(-6.0F, -5.0F, -6.0F, 10.0F, 14.0F, 12.0F)
                .texOffs(104, 89).addBox(-7.0F, -7.0F, -7.0F, 12.0F, 5.0F, 14.0F)
                .texOffs(172, 64).addBox(-5.0F, 9.0F, -4.0F, 8.0F, 14.0F, 8.0F)
                .texOffs(0, 64).addBox(-7.0F, 22.0F, -6.0F, 12.0F, 13.0F, 12.0F)
                .texOffs(230, 111).addBox(-6.0F, 35.0F, -5.0F, 3.0F, 7.0F, 3.0F)
                .texOffs(176, 111).addBox(-1.5F, 35.0F, -5.0F, 3.0F, 8.0F, 3.0F)
                .texOffs(16, 129).addBox(2.0F, 35.0F, -3.0F, 3.0F, 6.0F, 3.0F),
            PartPose.offset(-19.0F, -22.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(148, 38).addBox(-4.0F, -5.0F, -6.0F, 10.0F, 14.0F, 12.0F)
                .texOffs(156, 89).addBox(-5.0F, -7.0F, -7.0F, 12.0F, 5.0F, 14.0F)
                .texOffs(204, 64).addBox(-3.0F, 9.0F, -4.0F, 8.0F, 14.0F, 8.0F)
                .texOffs(48, 64).addBox(-5.0F, 22.0F, -6.0F, 12.0F, 13.0F, 12.0F)
                .texOffs(242, 111).addBox(-5.0F, 35.0F, -5.0F, 3.0F, 7.0F, 3.0F)
                .texOffs(188, 111).addBox(-1.5F, 35.0F, -5.0F, 3.0F, 8.0F, 3.0F)
                .texOffs(28, 129).addBox(3.0F, 35.0F, -3.0F, 3.0F, 6.0F, 3.0F),
            PartPose.offset(19.0F, -22.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(96, 64).addBox(-5.0F, 0.0F, -5.0F, 9.0F, 13.0F, 10.0F)
                .texOffs(0, 89).addBox(-7.0F, 12.0F, -8.0F, 12.0F, 8.0F, 14.0F),
            PartPose.offset(-7.0F, 4.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(134, 64).addBox(-4.0F, 0.0F, -5.0F, 9.0F, 13.0F, 10.0F)
                .texOffs(52, 89).addBox(-5.0F, 12.0F, -8.0F, 12.0F, 8.0F, 14.0F),
            PartPose.offset(7.0F, 4.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition tempestHerald() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(60, 46).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F)
                .texOffs(36, 69).addBox(-5.5F, -12.0F, -5.5F, 11.0F, 4.0F, 11.0F)
                .texOffs(0, 85).addBox(-1.5F, -19.0F, -6.0F, 3.0F, 8.0F, 3.0F)
                .texOffs(12, 85).addBox(-8.0F, -15.0F, -2.0F, 3.0F, 7.0F, 4.0F)
                .texOffs(26, 85).addBox(5.0F, -15.0F, -2.0F, 3.0F, 7.0F, 4.0F),
            PartPose.offset(0.0F, -18.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(152, 0).addBox(-7.0F, 0.0F, -4.5F, 14.0F, 14.0F, 9.0F)
                .texOffs(80, 69).addBox(-9.0F, -2.0F, -5.5F, 18.0F, 4.0F, 11.0F)
                .texOffs(158, 69).addBox(-6.0F, 14.0F, -4.0F, 12.0F, 6.0F, 8.0F),
            PartPose.offset(0.0F, -18.0F, 0.0F));
        body.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(62, 85).addBox(-14.0F, -8.0F, 0.0F, 14.0F, 4.0F, 2.0F)
                .texOffs(94, 85).addBox(-24.0F, -12.0F, 0.0F, 12.0F, 4.0F, 2.0F)
                .texOffs(40, 46).addBox(-13.0F, -4.0F, 0.5F, 4.0F, 20.0F, 1.0F)
                .texOffs(152, 46).addBox(-9.0F, -4.0F, 0.5F, 4.0F, 17.0F, 1.0F)
                .texOffs(138, 69).addBox(-5.0F, -4.0F, 0.5F, 4.0F, 14.0F, 1.0F)
                .texOffs(112, 0).addBox(-17.0F, -8.0F, 0.5F, 4.0F, 24.0F, 1.0F)
                .texOffs(92, 0).addBox(-21.0F, -8.0F, 0.5F, 4.0F, 26.0F, 1.0F)
                .texOffs(122, 0).addBox(-25.0F, -8.0F, 0.5F, 4.0F, 24.0F, 1.0F),
            PartPose.offsetAndRotation(-3.0F, 2.0F, 5.0F, 0.0F, 0.3F, 0.12F));
        body.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(122, 85).addBox(0.0F, -8.0F, 0.0F, 14.0F, 4.0F, 2.0F)
                .texOffs(154, 85).addBox(12.0F, -12.0F, 0.0F, 12.0F, 4.0F, 2.0F)
                .texOffs(50, 46).addBox(9.0F, -4.0F, 0.5F, 4.0F, 20.0F, 1.0F)
                .texOffs(162, 46).addBox(5.0F, -4.0F, 0.5F, 4.0F, 17.0F, 1.0F)
                .texOffs(148, 69).addBox(1.0F, -4.0F, 0.5F, 4.0F, 14.0F, 1.0F)
                .texOffs(132, 0).addBox(13.0F, -8.0F, 0.5F, 4.0F, 24.0F, 1.0F)
                .texOffs(102, 0).addBox(17.0F, -8.0F, 0.5F, 4.0F, 26.0F, 1.0F)
                .texOffs(142, 0).addBox(21.0F, -8.0F, 0.5F, 4.0F, 24.0F, 1.0F),
            PartPose.offsetAndRotation(3.0F, 2.0F, 5.0F, 0.0F, -0.3F, -0.12F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(198, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 18.0F, 5.0F)
                .texOffs(200, 46).addBox(-4.5F, -4.0F, -4.5F, 9.0F, 7.0F, 9.0F)
                .texOffs(198, 69).addBox(-3.0F, 9.0F, -3.0F, 6.0F, 6.0F, 6.0F),
            PartPose.offset(-10.0F, -15.0F, 0.0F));
        rightArm.addOrReplaceChild("spear", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -1.0F, -22.0F, 2.0F, 2.0F, 44.0F)
                .texOffs(40, 85).addBox(-2.5F, -1.5F, -28.0F, 5.0F, 3.0F, 6.0F)
                .texOffs(172, 46).addBox(-1.0F, -3.0F, -40.0F, 2.0F, 6.0F, 12.0F),
            PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 1.45F, 0.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(218, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 18.0F, 5.0F)
                .texOffs(0, 69).addBox(-4.5F, -4.0F, -4.5F, 9.0F, 7.0F, 9.0F)
                .texOffs(222, 69).addBox(-3.0F, 9.0F, -3.0F, 6.0F, 6.0F, 6.0F),
            PartPose.offset(10.0F, -15.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 18.0F, 5.0F)
                .texOffs(100, 46).addBox(-3.0F, 8.0F, -3.5F, 6.0F, 12.0F, 7.0F),
            PartPose.offset(-3.5F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(20, 46).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 18.0F, 5.0F)
                .texOffs(126, 46).addBox(-3.0F, 8.0F, -3.5F, 6.0F, 12.0F, 7.0F),
            PartPose.offset(3.5F, 2.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition theUnmade() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-5.5F, -11.0F, -5.5F, 11.0F, 11.0F, 11.0F)
                .texOffs(100, 57).addBox(-9.0F, -18.0F, -2.0F, 3.0F, 12.0F, 3.0F)
                .texOffs(112, 57).addBox(6.0F, -18.0F, -2.0F, 3.0F, 12.0F, 3.0F)
                .texOffs(182, 57).addBox(-4.5F, -20.0F, -3.0F, 3.0F, 9.0F, 3.0F)
                .texOffs(194, 57).addBox(1.5F, -20.0F, -3.0F, 3.0F, 9.0F, 3.0F)
                .texOffs(206, 57).addBox(-1.0F, -23.0F, -3.0F, 2.0F, 10.0F, 2.0F),
            PartPose.offset(0.0F, -24.0F, -2.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-11.0F, 0.0F, -6.0F, 22.0F, 11.0F, 12.0F)
                .texOffs(124, 57).addBox(-3.0F, 11.0F, -3.0F, 6.0F, 8.0F, 6.0F)
                .texOffs(0, 57).addBox(-8.0F, 18.0F, -5.0F, 16.0F, 7.0F, 10.0F)
                .texOffs(0, 37).addBox(-14.0F, -3.0F, -7.0F, 9.0F, 6.0F, 14.0F)
                .texOffs(46, 37).addBox(5.0F, -3.0F, -7.0F, 9.0F, 6.0F, 14.0F),
            PartPose.offset(0.0F, -24.0F, 0.0F));
        body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.0F, 0.0F, 0.0F, 9.0F, 36.0F, 1.0F)
                .texOffs(20, 0).addBox(1.0F, 0.0F, 0.0F, 9.0F, 31.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.1F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(92, 37).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 12.0F, 7.0F)
                .texOffs(48, 74).addBox(-2.0F, 9.0F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(152, 0).addBox(-4.0F, 14.0F, -4.0F, 8.0F, 14.0F, 8.0F)
                .texOffs(16, 74).addBox(-4.0F, 28.0F, -4.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(232, 57).addBox(-1.0F, 28.0F, -4.0F, 2.0F, 9.0F, 2.0F)
                .texOffs(24, 74).addBox(2.0F, 28.0F, -4.0F, 2.0F, 8.0F, 2.0F),
            PartPose.offset(-15.0F, -20.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(120, 37).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 12.0F, 7.0F)
                .texOffs(64, 74).addBox(-2.0F, 9.0F, -2.0F, 4.0F, 5.0F, 4.0F)
                .texOffs(184, 0).addBox(-4.0F, 14.0F, -4.0F, 8.0F, 14.0F, 8.0F)
                .texOffs(32, 74).addBox(-4.0F, 28.0F, -4.0F, 2.0F, 8.0F, 2.0F)
                .texOffs(240, 57).addBox(-1.0F, 28.0F, -4.0F, 2.0F, 9.0F, 2.0F)
                .texOffs(40, 74).addBox(2.0F, 28.0F, -4.0F, 2.0F, 8.0F, 2.0F),
            PartPose.offset(15.0F, -20.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(52, 57).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(104, 74).addBox(-1.5F, 10.0F, -1.5F, 3.0F, 3.0F, 3.0F)
                .texOffs(148, 37).addBox(-3.5F, 13.0F, -4.5F, 7.0F, 10.0F, 8.0F),
            PartPose.offset(-5.0F, 1.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(76, 57).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(116, 74).addBox(-1.5F, 10.0F, -1.5F, 3.0F, 3.0F, 3.0F)
                .texOffs(178, 37).addBox(-3.5F, 13.0F, -4.5F, 7.0F, 10.0F, 8.0F),
            PartPose.offset(5.0F, 1.0F, 0.0F));
        root.addOrReplaceChild("orbit", CubeListBuilder.create()
                .texOffs(148, 57).addBox(-26.0F, -4.0F, -2.0F, 3.0F, 9.0F, 5.0F)
                .texOffs(164, 57).addBox(23.0F, 0.0F, -3.0F, 3.0F, 8.0F, 6.0F)
                .texOffs(214, 57).addBox(-3.0F, -6.0F, 23.0F, 6.0F, 9.0F, 3.0F)
                .texOffs(0, 74).addBox(-2.0F, 3.0F, -26.0F, 5.0F, 8.0F, 3.0F)
                .texOffs(80, 74).addBox(-19.0F, 8.0F, 14.0F, 3.0F, 4.0F, 3.0F)
                .texOffs(92, 74).addBox(16.0F, -10.0F, -17.0F, 3.0F, 4.0F, 3.0F),
            PartPose.offset(0.0F, -14.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
