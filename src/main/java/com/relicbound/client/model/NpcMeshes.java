package com.relicbound.client.model;

import com.relicbound.npc.NpcProfession;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shapes of people, one for each profession. Part names matter: {@link HumanoidMobModel} looks them up to move them. */
public final class NpcMeshes {
    private NpcMeshes() {
    }

    public static LayerDefinition of(NpcProfession profession) {
        return switch (profession) {
            case STEWARD -> steward();
            case MERCHANT -> merchant();
            case FARMER -> farmer();
            case BLACKSMITH -> blacksmith();
            case HUNTER -> hunter();
            case GUARD -> guard();
            case SAGE -> sage();
            case WANDERER -> wanderer();
        };
    }

    private static LayerDefinition steward() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(52, 18).addBox(-4.5F, -8.5F, -0.5F, 9.0F, 6.0F, 5.0F)
                .texOffs(84, 40).addBox(-4.5F, -8.6F, -4.4F, 9.0F, 2.0F, 4.0F)
                .texOffs(16, 18).addBox(-4.6F, -9.0F, -4.6F, 9.0F, 3.0F, 9.0F)
                .texOffs(28, 30).addBox(-3.5F, -10.5F, -3.0F, 7.0F, 2.0F, 7.0F)
                .texOffs(96, 30).addBox(3.6F, -13.0F, -1.0F, 1.0F, 5.0F, 3.0F),
            PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(16, 40).addBox(-4.5F, -0.4F, -2.5F, 9.0F, 2.0F, 5.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(104, 30).addBox(-3.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(44, 40).addBox(-3.4F, 5.0F, -2.4F, 5.0F, 2.0F, 5.0F),
            PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(0, 40).addBox(-1.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(64, 40).addBox(-1.4F, 5.0F, -2.4F, 5.0F, 2.0F, 5.0F)
                .texOffs(80, 18).addBox(0.0F, 8.0F, -5.0F, 3.0F, 6.0F, 5.0F)
                .texOffs(96, 18).addBox(0.3F, 8.3F, -5.2F, 3.0F, 6.0F, 5.0F),
            PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(56, 30).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(76, 30).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0.0F, 0.0F, 9.0F, 17.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 0.5F, 2.2F, 0.12F, 0.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-4.4F, 0.0F, -2.4F, 9.0F, 5.0F, 5.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static LayerDefinition merchant() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(0, 16).addBox(-4.8F, -9.5F, -4.8F, 10.0F, 4.0F, 10.0F)
                .texOffs(0, 30).addBox(-3.8F, -11.0F, -3.8F, 8.0F, 2.0F, 8.0F)
                .texOffs(68, 40).addBox(-1.0F, -9.8F, -5.4F, 2.0F, 3.0F, 1.0F)
                .texOffs(16, 40).addBox(-4.5F, -6.0F, 1.0F, 9.0F, 4.0F, 4.0F),
            PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(56, 0).addBox(-4.5F, -0.3F, -2.4F, 3.0F, 11.0F, 5.0F)
                .texOffs(72, 0).addBox(1.5F, -0.3F, -2.4F, 3.0F, 11.0F, 5.0F)
                .texOffs(88, 0).addBox(-4.0F, 1.0F, 2.0F, 8.0F, 9.0F, 5.0F)
                .texOffs(42, 40).addBox(-4.5F, -1.0F, 3.0F, 9.0F, 3.0F, 4.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(100, 30).addBox(-3.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(56, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(0, 40).addBox(-1.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(72, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(60, 30).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(88, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(80, 30).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(32, 30).addBox(-4.4F, 0.0F, -2.4F, 9.0F, 4.0F, 5.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static LayerDefinition farmer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(40, 0).addBox(-8.0F, -7.2F, -8.0F, 16.0F, 1.0F, 16.0F)
                .texOffs(78, 20).addBox(-4.5F, -10.5F, -4.5F, 9.0F, 4.0F, 9.0F)
                .texOffs(64, 36).addBox(-4.6F, -8.0F, -4.6F, 10.0F, 1.0F, 10.0F)
                .texOffs(86, 48).addBox(-4.5F, -6.0F, 1.0F, 9.0F, 4.0F, 4.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 20).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(56, 20).addBox(-3.0F, 3.0F, -2.5F, 6.0F, 9.0F, 5.0F)
                .texOffs(104, 36).addBox(-3.5F, -0.3F, -2.4F, 2.0F, 4.0F, 5.0F)
                .texOffs(0, 48).addBox(1.9F, -0.3F, -2.4F, 2.0F, 4.0F, 5.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(54, 48).addBox(-3.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(0, 0).addBox(-1.5F, 9.0F, -9.0F, 1.0F, 1.0F, 19.0F)
                .texOffs(112, 48).addBox(-3.0F, 7.5F, -11.0F, 4.0F, 4.0F, 1.0F),
            PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 36).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(70, 48).addBox(-1.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 36).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(14, 48).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(48, 36).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(34, 48).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static LayerDefinition blacksmith() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(82, 0).addBox(-4.5F, -8.5F, -4.5F, 9.0F, 3.0F, 9.0F)
                .texOffs(64, 28).addBox(-4.5F, -6.0F, 1.0F, 9.0F, 4.0F, 4.0F)
                .texOffs(20, 36).addBox(-4.3F, -2.5F, -4.8F, 9.0F, 5.0F, 2.0F),
            PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(64, 16).addBox(-3.5F, 1.5F, -2.6F, 7.0F, 11.0F, 1.0F)
                .texOffs(42, 36).addBox(-4.4F, 8.0F, -2.4F, 9.0F, 2.0F, 5.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(0, 28).addBox(-3.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(56, 0).addBox(-1.6F, 8.0F, -8.0F, 2.0F, 2.0F, 11.0F)
                .texOffs(16, 28).addBox(-3.0F, 6.5F, -11.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(90, 28).addBox(-3.3F, 4.0F, -2.3F, 5.0F, 3.0F, 5.0F),
            PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(32, 28).addBox(-1.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(0, 36).addBox(-1.3F, 4.0F, -2.3F, 5.0F, 3.0F, 5.0F),
            PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(80, 16).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(48, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(100, 16).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(48, 28).addBox(-3.5F, 0.0F, -2.6F, 7.0F, 7.0F, 1.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static LayerDefinition hunter() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(0, 16).addBox(-4.6F, -8.8F, -4.6F, 10.0F, 3.0F, 10.0F)
                .texOffs(88, 0).addBox(-4.7F, -6.0F, -2.5F, 2.0F, 6.0F, 8.0F)
                .texOffs(108, 0).addBox(3.5F, -6.0F, -2.5F, 2.0F, 6.0F, 8.0F)
                .texOffs(104, 29).addBox(-4.6F, -6.0F, 3.6F, 10.0F, 7.0F, 2.0F),
            PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(0, 29).addBox(-4.6F, -0.4F, -2.6F, 10.0F, 4.0F, 6.0F)
                .texOffs(0, 39).addBox(-4.4F, 8.5F, -2.4F, 9.0F, 2.0F, 5.0F)
                .texOffs(76, 0).addBox(-3.5F, -3.0F, 2.4F, 3.0F, 11.0F, 3.0F)
                .texOffs(28, 39).addBox(-3.0F, -6.0F, 3.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(32, 39).addBox(-1.6F, -5.0F, 4.0F, 1.0F, 3.0F, 1.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(72, 29).addBox(-3.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(56, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(88, 29).addBox(-1.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(72, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(32, 29).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(88, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(52, 29).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-4.4F, 1.0F, 0.2F, 9.0F, 14.0F, 1.0F),
            PartPose.offsetAndRotation(0.0F, 0.5F, 2.2F, 0.12F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static LayerDefinition guard() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(0, 28).addBox(-4.6F, -8.8F, -4.6F, 10.0F, 4.0F, 10.0F)
                .texOffs(32, 42).addBox(-4.7F, -5.2F, -1.5F, 2.0F, 5.0F, 7.0F)
                .texOffs(50, 42).addBox(3.5F, -5.2F, -1.5F, 2.0F, 5.0F, 7.0F)
                .texOffs(28, 64).addBox(-4.6F, -5.2F, 3.6F, 10.0F, 5.0F, 2.0F)
                .texOffs(60, 64).addBox(-0.6F, -5.0F, -5.2F, 2.0F, 4.0F, 1.0F)
                .texOffs(68, 42).addBox(-1.0F, -11.5F, -3.0F, 2.0F, 3.0F, 8.0F),
            PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(40, 28).addBox(-3.0F, 1.0F, -2.6F, 6.0F, 11.0F, 1.0F)
                .texOffs(54, 28).addBox(-3.0F, 1.0F, 1.8F, 6.0F, 11.0F, 1.0F)
                .texOffs(0, 64).addBox(-4.4F, 8.5F, -2.5F, 9.0F, 2.0F, 5.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(68, 28).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(64, 54).addBox(-3.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(88, 42).addBox(-4.0F, -3.0F, -3.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(0, 0).addBox(-1.6F, 8.5F, -14.0F, 2.0F, 2.0F, 26.0F)
                .texOffs(84, 28).addBox(-1.5F, 6.0F, -20.0F, 1.0F, 5.0F, 7.0F)
                .texOffs(52, 64).addBox(-1.4F, 11.0F, -17.0F, 1.0F, 3.0F, 3.0F),
            PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(100, 28).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(80, 54).addBox(-1.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(0, 54).addBox(-1.5F, -3.0F, -3.0F, 6.0F, 4.0F, 6.0F),
            PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(24, 54).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(16, 42).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(44, 54).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(96, 54).addBox(-3.0F, 0.0F, -2.7F, 6.0F, 6.0F, 1.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static LayerDefinition sage() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(24, 23).addBox(-7.0F, -7.6F, -7.0F, 14.0F, 1.0F, 14.0F)
                .texOffs(86, 23).addBox(-4.4F, -11.5F, -4.4F, 9.0F, 4.0F, 9.0F)
                .texOffs(0, 51).addBox(-3.0F, -15.0F, -3.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(52, 61).addBox(-1.5F, -18.0F, -0.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(70, 39).addBox(-4.6F, -8.8F, -4.6F, 10.0F, 2.0F, 10.0F)
                .texOffs(0, 70).addBox(-3.5F, -1.8F, -4.8F, 7.0F, 3.0F, 2.0F)
                .texOffs(92, 61).addBox(-2.5F, 1.0F, -4.6F, 5.0F, 5.0F, 2.0F)
                .texOffs(64, 51).addBox(-4.5F, -6.0F, 1.0F, 9.0F, 5.0F, 4.0F),
            PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(64, 61).addBox(-4.4F, -0.3F, -2.4F, 9.0F, 2.0F, 5.0F)
                .texOffs(64, 39).addBox(-1.0F, 1.5F, -2.5F, 2.0F, 11.0F, 1.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 39).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(20, 61).addBox(-3.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(24, 51).addBox(-3.5F, 3.0F, -2.5F, 5.0F, 4.0F, 5.0F)
                .texOffs(0, 0).addBox(-1.6F, 8.5F, -9.0F, 2.0F, 2.0F, 21.0F)
                .texOffs(106, 61).addBox(-2.5F, 7.5F, -12.0F, 3.0F, 3.0F, 3.0F),
            PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 39).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(36, 61).addBox(-1.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(44, 51).addBox(-1.5F, 3.0F, -2.5F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 39).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(90, 51).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(48, 39).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(0, 61).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-4.6F, 0.0F, -2.8F, 10.0F, 12.0F, 6.0F)
                .texOffs(80, 23).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 12.0F, 1.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static LayerDefinition wanderer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(20, 20).addBox(-4.7F, -8.9F, -4.7F, 10.0F, 3.0F, 10.0F)
                .texOffs(90, 0).addBox(-4.8F, -6.0F, -3.0F, 2.0F, 7.0F, 8.0F)
                .texOffs(0, 20).addBox(3.6F, -6.0F, -3.0F, 2.0F, 7.0F, 8.0F)
                .texOffs(0, 47).addBox(-4.7F, -6.0F, 3.8F, 10.0F, 7.0F, 2.0F)
                .texOffs(10, 56).addBox(-4.6F, -1.0F, -4.7F, 10.0F, 3.0F, 2.0F),
            PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(24, 47).addBox(-4.6F, -0.4F, -2.6F, 10.0F, 3.0F, 6.0F)
                .texOffs(100, 47).addBox(-4.4F, 8.5F, -2.4F, 9.0F, 2.0F, 5.0F)
                .texOffs(0, 0).addBox(-5.0F, -3.0F, 2.4F, 10.0F, 13.0F, 7.0F)
                .texOffs(44, 35).addBox(-5.5F, -6.0F, 3.0F, 11.0F, 4.0F, 6.0F)
                .texOffs(56, 47).addBox(5.0F, 2.0F, 4.0F, 2.0F, 4.0F, 4.0F)
                .texOffs(0, 56).addBox(5.2F, 2.6F, 4.6F, 2.0F, 3.0F, 3.0F)
                .texOffs(60, 20).addBox(-6.2F, 0.0F, 4.0F, 2.0F, 8.0F, 4.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(72, 20).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(68, 47).addBox(-3.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(88, 20).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(84, 47).addBox(-1.0F, 6.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(104, 20).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(78, 35).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(98, 35).addBox(-2.25F, 8.0F, -2.25F, 5.0F, 4.0F, 5.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(16, 35).addBox(-4.5F, 0.0F, -2.5F, 9.0F, 7.0F, 5.0F),
            PartPose.offset(0.0F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
