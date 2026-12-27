package com.relicbound.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.List;

/** The shapes of everything races add to a player. Race files show them by name, under {@code looks}. */
public final class RaceMeshes {
    private static final List<String> SKIN = List.of("elf_ears");
    private static final List<String> NATURAL = List.of(
        "small_horns", "curved_horns", "ram_horns", "dragon_horns", "tusks", "great_tusks", "beard", "braided_beard", "crown", "halo", "feather_wings", "great_feather_wings", "bone_spikes");
    private static final List<String> TINTED = List.of(
        "long_ears", "bat_wings", "great_bat_wings", "dragon_tail", "devil_tail", "scales", "crystal_crown", "orbs", "droplets", "slime_mantle", "rune_marks");
    private static final List<String> BEAST = List.of(
        "ears_pointed", "ears_round", "tail_bushy", "tail_long", "tail_stub", "ruff", "half_hands", "half_feet", "were_head", "were_body", "were_arms", "were_legs");

    private RaceMeshes() {
    }

    static List<String> names(RaceModel.Pass pass) {
        return switch (pass) {
            case SKIN -> SKIN;
            case NATURAL -> NATURAL;
            case TINTED -> TINTED;
            case BEAST -> BEAST;
        };
    }

    /** The joints of a player without the body itself. */
    private static MeshDefinition skeleton() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));
        return mesh;
    }

    /** Uses the player's own skin. The ears take their color from the lower half of the face. */
    public static LayerDefinition skin() {
        MeshDefinition mesh = skeleton();
        PartDefinition ears = mesh.getRoot().getChild("head").addOrReplaceChild("elf_ears", CubeListBuilder.create(), PartPose.ZERO);
        ears.addOrReplaceChild("right", CubeListBuilder.create().texOffs(8, 8).addBox(0.0F, -2.0F, 0.0F, 0.0F, 3.0F, 4.0F),
            PartPose.offsetAndRotation(-3.9F, -3.6F, -1.0F, 0.35F, -0.7F, 0.0F));
        ears.addOrReplaceChild("left", CubeListBuilder.create().texOffs(8, 8).addBox(0.0F, -2.0F, 0.0F, 0.0F, 3.0F, 4.0F),
            PartPose.offsetAndRotation(3.9F, -3.6F, -1.0F, 0.35F, 0.7F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition natural() {
        MeshDefinition mesh = skeleton();
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition smallHorns = head.addOrReplaceChild("small_horns", CubeListBuilder.create(), PartPose.ZERO);
        smallHorns.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(70, 70).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.3F)),
            PartPose.offsetAndRotation(-2.4F, -7.6F, -2.4F, -0.35F, 0.0F, -0.2F));
        smallHorns.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(78, 70).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.3F)),
            PartPose.offsetAndRotation(2.4F, -7.6F, -2.4F, -0.35F, 0.0F, 0.2F));
        PartDefinition curvedHorns = head.addOrReplaceChild("curved_horns", CubeListBuilder.create(), PartPose.ZERO);
        curvedHorns.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-1.0F, -3.6F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(86, 70).addBox(-0.8F, -5.9F, -2.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.2F, -0.1F, -0.2F))
                .texOffs(66, 76).addBox(0.1F, -7.9F, -2.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F, -0.3F, 0.0F)),
            PartPose.offsetAndRotation(-3.6F, -7.0F, -2.0F, -0.3F, 0.0F, -0.75F));
        curvedHorns.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(8, 64).addBox(-1.0F, -3.6F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(94, 70).addBox(-1.2F, -5.9F, -2.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.2F, -0.1F, -0.2F))
                .texOffs(70, 76).addBox(-1.1F, -7.9F, -2.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F, -0.3F, 0.0F)),
            PartPose.offsetAndRotation(3.6F, -7.0F, -2.0F, -0.3F, 0.0F, 0.75F));
        PartDefinition ramHorns = head.addOrReplaceChild("ram_horns", CubeListBuilder.create(), PartPose.ZERO);
        ramHorns.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(16, 64).addBox(-2.0F, -1.5F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(26, 64).addBox(-3.0F, -1.0F, 1.0F, 2.0F, 3.0F, 3.0F)
                .texOffs(36, 64).addBox(-3.4F, 1.2F, 0.4F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F, -0.2F, -0.2F))
                .texOffs(102, 70).addBox(-3.6F, 2.5F, -1.9F, 2.0F, 2.0F, 3.0F, new CubeDeformation(-0.2F, -0.1F, -0.3F)),
            PartPose.offset(-4.0F, -6.4F, -1.0F));
        ramHorns.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(46, 64).addBox(0.0F, -1.5F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(56, 64).addBox(1.0F, -1.0F, 1.0F, 2.0F, 3.0F, 3.0F)
                .texOffs(66, 64).addBox(1.4F, 1.2F, 0.4F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F, -0.2F, -0.2F))
                .texOffs(112, 70).addBox(1.6F, 2.5F, -1.9F, 2.0F, 2.0F, 3.0F, new CubeDeformation(-0.2F, -0.1F, -0.3F)),
            PartPose.offset(4.0F, -6.4F, -1.0F));
        PartDefinition dragonHorns = head.addOrReplaceChild("dragon_horns", CubeListBuilder.create(), PartPose.ZERO);
        dragonHorns.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(76, 64).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(88, 64).addBox(-1.0F, -1.0F, 3.75F, 2.0F, 2.0F, 4.0F, new CubeDeformation(-0.25F, -0.25F, -0.25F))
                .texOffs(74, 76).addBox(-0.45F, -0.45F, 6.75F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.05F, -0.05F, -0.25F)),
            PartPose.offsetAndRotation(-3.0F, -7.4F, 1.0F, 0.75F, -0.25F, 0.0F));
        dragonHorns.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(100, 64).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F)
                .texOffs(112, 64).addBox(-1.0F, -1.0F, 3.75F, 2.0F, 2.0F, 4.0F, new CubeDeformation(-0.25F, -0.25F, -0.25F))
                .texOffs(82, 76).addBox(-0.55F, -0.45F, 6.75F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.05F, -0.05F, -0.25F)),
            PartPose.offsetAndRotation(3.0F, -7.4F, 1.0F, 0.75F, 0.25F, 0.0F));
        PartDefinition tusks = head.addOrReplaceChild("tusks", CubeListBuilder.create(), PartPose.ZERO);
        tusks.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(90, 76).addBox(-0.5F, -2.2F, -0.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F, -0.4F, 0.0F)),
            PartPose.offsetAndRotation(-1.8F, -1.4F, -4.1F, -0.15F, 0.0F, -0.1F));
        tusks.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(94, 76).addBox(-0.5F, -2.2F, -0.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F, -0.4F, 0.0F)),
            PartPose.offsetAndRotation(1.8F, -1.4F, -4.1F, -0.15F, 0.0F, 0.1F));
        PartDefinition greatTusks = head.addOrReplaceChild("great_tusks", CubeListBuilder.create(), PartPose.ZERO);
        greatTusks.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-1.0F, -2.3F, -1.2F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.4F, -0.2F, -0.4F)),
            PartPose.offsetAndRotation(-2.2F, -1.2F, -4.2F, -0.2F, 0.0F, -0.18F));
        greatTusks.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(8, 76).addBox(-1.0F, -2.3F, -1.2F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.4F, -0.2F, -0.4F)),
            PartPose.offsetAndRotation(2.2F, -1.2F, -4.2F, -0.2F, 0.0F, 0.18F));
        PartDefinition beard = head.addOrReplaceChild("beard", CubeListBuilder.create(), PartPose.ZERO);
        beard.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(0, 70).addBox(-3.5F, 0.0F, -1.3F, 7.0F, 4.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, -0.3F))
                .texOffs(16, 76).addBox(-2.5F, 4.0F, -1.2F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(8, 81).addBox(-1.0F, 6.8F, -0.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, -0.2F, 0.0F)),
            PartPose.offsetAndRotation(0.0F, -2.0F, -4.0F, 0.05F, 0.0F, 0.0F));
        PartDefinition braidedBeard = head.addOrReplaceChild("braided_beard", CubeListBuilder.create(), PartPose.ZERO);
        braidedBeard.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(18, 70).addBox(-4.0F, 0.0F, -1.2F, 8.0F, 4.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, -0.2F))
                .texOffs(30, 56).addBox(-3.0F, 4.0F, -1.2F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, -0.3F))
                .texOffs(38, 56).addBox(1.0F, 4.0F, -1.2F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, -0.3F))
                .texOffs(102, 46).addBox(-1.0F, 4.0F, -1.3F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, -0.3F))
                .texOffs(14, 81).addBox(-3.5F, 6.6F, -1.2F, 3.0F, 1.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.1F))
                .texOffs(24, 81).addBox(0.5F, 6.6F, -1.2F, 3.0F, 1.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.1F))
                .texOffs(34, 81).addBox(-1.5F, 8.0F, -1.3F, 3.0F, 1.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.1F)),
            PartPose.offsetAndRotation(0.0F, -2.0F, -4.0F, 0.05F, 0.0F, 0.0F));
        PartDefinition crown = head.addOrReplaceChild("crown", CubeListBuilder.create(), PartPose.ZERO);
        crown.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(18, 21).addBox(-5.0F, -1.2F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(-0.4F, -0.2F, -0.4F))
                .texOffs(98, 76).addBox(-4.9F, -3.0F, -4.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.3F))
                .texOffs(106, 76).addBox(2.9F, -3.0F, -4.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.3F))
                .texOffs(30, 76).addBox(-1.0F, -3.9F, -5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.3F))
                .texOffs(114, 76).addBox(-4.9F, -3.0F, 2.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.3F))
                .texOffs(0, 81).addBox(2.9F, -3.0F, 2.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.3F)),
            PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, -0.06F, 0.0F, 0.0F));
        PartDefinition halo = head.addOrReplaceChild("halo", CubeListBuilder.create(), PartPose.ZERO);
        halo.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(44, 81).addBox(-4.0F, -0.5F, -4.4F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(64, 81).addBox(-4.0F, -0.5F, 2.4F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(46, 56).addBox(-4.4F, -0.5F, -3.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(-0.4F, 0.0F, -0.2F))
                .texOffs(62, 56).addBox(2.4F, -0.5F, -3.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(-0.4F, 0.0F, -0.2F)),
            PartPose.offsetAndRotation(0.0F, -11.5F, 0.0F, 0.12F, 0.0F, 0.0F));
        PartDefinition featherWings = body.addOrReplaceChild("feather_wings", CubeListBuilder.create(), PartPose.ZERO);
        featherWings.addOrReplaceChild("right", CubeListBuilder.create()
                .texOffs(82, 34).addBox(-2.0F, -0.495F, -0.55F, 2.0F, 9.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(78, 56).addBox(-2.475F, -1.495F, -1.05F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(58, 21).addBox(-4.0F, -1.095F, -0.43F, 2.0F, 11.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(110, 46).addBox(-4.475F, -2.095F, -1.05F, 3.0F, 6.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(120, 0).addBox(-6.0F, -1.695F, -0.55F, 2.0F, 12.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(10, 46).addBox(-6.475F, -2.695F, -1.05F, 3.0F, 7.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(0, 21).addBox(-8.0F, -2.745F, -0.43F, 2.0F, 12.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(20, 46).addBox(-8.475F, -3.745F, -1.05F, 3.0F, 7.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(30, 34).addBox(-10.0F, -1.845F, -0.55F, 2.0F, 10.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(0, 56).addBox(-10.475F, -2.845F, -1.05F, 3.0F, 6.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(30, 46).addBox(-12.0F, -0.945F, -0.43F, 2.0F, 8.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(88, 56).addBox(-12.475F, -1.945F, -1.05F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F)),
            PartPose.offsetAndRotation(-1.2F, 2.0F, 2.2F, 0.0F, 0.55F, 0.12F));
        featherWings.addOrReplaceChild("left", CubeListBuilder.create()
                .texOffs(88, 34).addBox(0.0F, -0.495F, -0.55F, 2.0F, 9.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(98, 56).addBox(-0.525F, -1.495F, -1.05F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(64, 21).addBox(2.0F, -1.095F, -0.43F, 2.0F, 11.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(10, 56).addBox(1.475F, -2.095F, -1.05F, 3.0F, 6.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(6, 21).addBox(4.0F, -1.695F, -0.55F, 2.0F, 12.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(36, 46).addBox(3.475F, -2.695F, -1.05F, 3.0F, 7.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(12, 21).addBox(6.0F, -2.745F, -0.43F, 2.0F, 12.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(46, 46).addBox(5.475F, -3.745F, -1.05F, 3.0F, 7.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(36, 34).addBox(8.0F, -1.845F, -0.55F, 2.0F, 10.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(20, 56).addBox(7.475F, -2.845F, -1.05F, 3.0F, 6.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(56, 46).addBox(10.0F, -0.945F, -0.43F, 2.0F, 8.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(108, 56).addBox(9.475F, -1.945F, -1.05F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F)),
            PartPose.offsetAndRotation(1.2F, 2.0F, 2.2F, 0.0F, -0.55F, -0.12F));
        PartDefinition greatFeatherWings = body.addOrReplaceChild("great_feather_wings", CubeListBuilder.create(), PartPose.ZERO);
        greatFeatherWings.addOrReplaceChild("right", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, -0.495F, -0.55F, 2.0F, 14.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(62, 46).addBox(-2.475F, -1.495F, -1.05F, 3.0F, 7.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(72, 0).addBox(-4.0F, -1.095F, -0.43F, 2.0F, 16.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(94, 34).addBox(-4.475F, -2.095F, -1.05F, 3.0F, 8.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(48, 0).addBox(-6.0F, -1.695F, -0.55F, 2.0F, 18.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(42, 34).addBox(-6.475F, -2.695F, -1.05F, 3.0F, 9.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(24, 0).addBox(-8.0F, -2.295F, -0.43F, 2.0F, 19.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(70, 21).addBox(-8.475F, -3.295F, -1.05F, 3.0F, 10.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(0, 0).addBox(-10.0F, -2.895F, -0.55F, 2.0F, 20.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(80, 21).addBox(-10.475F, -3.895F, -1.05F, 3.0F, 10.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(6, 0).addBox(-12.0F, -4.245F, -0.43F, 2.0F, 20.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(90, 21).addBox(-12.475F, -5.245F, -1.05F, 3.0F, 10.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(30, 0).addBox(-14.0F, -3.345F, -0.55F, 2.0F, 19.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(100, 21).addBox(-14.475F, -4.345F, -1.05F, 3.0F, 10.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(60, 0).addBox(-16.0F, -2.445F, -0.43F, 2.0F, 17.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(52, 34).addBox(-16.475F, -3.445F, -1.05F, 3.0F, 9.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(84, 0).addBox(-18.0F, -1.545F, -0.55F, 2.0F, 15.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(104, 34).addBox(-18.475F, -2.545F, -1.05F, 3.0F, 8.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(108, 0).addBox(-20.0F, -0.645F, -0.43F, 2.0F, 13.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(72, 46).addBox(-20.475F, -1.645F, -1.05F, 3.0F, 7.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F)),
            PartPose.offsetAndRotation(-1.2F, 1.5F, 2.2F, 0.0F, 0.5F, 0.12F));
        greatFeatherWings.addOrReplaceChild("left", CubeListBuilder.create()
                .texOffs(102, 0).addBox(0.0F, -0.495F, -0.55F, 2.0F, 14.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(82, 46).addBox(-0.525F, -1.495F, -1.05F, 3.0F, 7.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(78, 0).addBox(2.0F, -1.095F, -0.43F, 2.0F, 16.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(114, 34).addBox(1.475F, -2.095F, -1.05F, 3.0F, 8.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(54, 0).addBox(4.0F, -1.695F, -0.55F, 2.0F, 18.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(62, 34).addBox(3.475F, -2.695F, -1.05F, 3.0F, 9.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(36, 0).addBox(6.0F, -2.295F, -0.43F, 2.0F, 19.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(110, 21).addBox(5.475F, -3.295F, -1.05F, 3.0F, 10.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(12, 0).addBox(8.0F, -2.895F, -0.55F, 2.0F, 20.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(0, 34).addBox(7.475F, -3.895F, -1.05F, 3.0F, 10.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(18, 0).addBox(10.0F, -4.245F, -0.43F, 2.0F, 20.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(10, 34).addBox(9.475F, -5.245F, -1.05F, 3.0F, 10.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(42, 0).addBox(12.0F, -3.345F, -0.55F, 2.0F, 19.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(20, 34).addBox(11.475F, -4.345F, -1.05F, 3.0F, 10.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(66, 0).addBox(14.0F, -2.445F, -0.43F, 2.0F, 17.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(72, 34).addBox(13.475F, -3.445F, -1.05F, 3.0F, 9.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(90, 0).addBox(16.0F, -1.545F, -0.55F, 2.0F, 15.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(0, 46).addBox(15.475F, -2.545F, -1.05F, 3.0F, 8.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F))
                .texOffs(114, 0).addBox(18.0F, -0.645F, -0.43F, 2.0F, 13.0F, 1.0F, new CubeDeformation(-0.05F, -0.495F, -0.25F))
                .texOffs(92, 46).addBox(17.475F, -1.645F, -1.05F, 3.0F, 7.0F, 2.0F, new CubeDeformation(-0.475F, -0.495F, -0.45F)),
            PartPose.offsetAndRotation(1.2F, 1.5F, 2.2F, 0.0F, -0.5F, -0.12F));
        PartDefinition boneSpikes = body.addOrReplaceChild("bone_spikes", CubeListBuilder.create(), PartPose.ZERO);
        boneSpikes.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(38, 70).addBox(-3.7F, -1.2F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(-0.3F, -0.2F, -0.4F))
                .texOffs(38, 76).addBox(-3.4F, -3.6F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.4F, 0.0F, -0.4F))
                .texOffs(46, 76).addBox(-1.4F, -3.2F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F, -0.4F, -0.4F)),
            PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.35F));
        boneSpikes.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(54, 70).addBox(-0.3F, -1.2F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(-0.3F, -0.2F, -0.4F))
                .texOffs(52, 76).addBox(1.4F, -3.6F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.4F, 0.0F, -0.4F))
                .texOffs(60, 76).addBox(0.4F, -3.2F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F, -0.4F, -0.4F)),
            PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.35F));
        boneSpikes.addOrReplaceChild("ribs", CubeListBuilder.create()
                .texOffs(84, 81).addBox(-3.0F, -0.05F, -0.6F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, -0.05F, -0.2F))
                .texOffs(98, 81).addBox(-3.0F, 1.95F, -0.6F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, -0.05F, -0.2F))
                .texOffs(112, 81).addBox(-2.5F, 3.95F, -0.6F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F, -0.05F, -0.2F))
                .texOffs(118, 56).addBox(-0.5F, -0.4F, -0.65F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.15F)),
            PartPose.offset(0.0F, 2.0F, -2.2F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition tinted() {
        MeshDefinition mesh = skeleton();
        PartDefinition head = mesh.getRoot().getChild("head");
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition longEars = head.addOrReplaceChild("long_ears", CubeListBuilder.create(), PartPose.ZERO);
        longEars.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(20, 29).addBox(-0.5F, -2.0F, -0.25F, 1.0F, 4.0F, 4.0F, new CubeDeformation(-0.1F, -0.4F, -0.25F))
                .texOffs(0, 38).addBox(-0.5F, -1.5F, 3.25F, 1.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F, -0.4F, -0.25F))
                .texOffs(110, 38).addBox(-0.5F, -1.0F, 5.9F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.15F, -0.4F, -0.1F)),
            PartPose.offsetAndRotation(-4.0F, -4.6F, -0.6F, 0.0F, -1.05F, -0.12F));
        longEars.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(30, 29).addBox(-0.5F, -2.0F, -0.25F, 1.0F, 4.0F, 4.0F, new CubeDeformation(-0.1F, -0.4F, -0.25F))
                .texOffs(8, 38).addBox(-0.5F, -1.5F, 3.25F, 1.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F, -0.4F, -0.25F))
                .texOffs(116, 38).addBox(-0.5F, -1.0F, 5.9F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.15F, -0.4F, -0.1F)),
            PartPose.offsetAndRotation(4.0F, -4.6F, -0.6F, 0.0F, 1.05F, 0.12F));
        PartDefinition batWings = body.addOrReplaceChild("bat_wings", CubeListBuilder.create(), PartPose.ZERO);
        batWings.addOrReplaceChild("right", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, -0.495F, -0.5F, 2.0F, 11.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(80, 44).addBox(-2.475F, -1.3F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(94, 18).addBox(-4.0F, -1.045F, -0.5F, 2.0F, 8.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(88, 44).addBox(-4.475F, -1.85F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(108, 0).addBox(-6.0F, -1.595F, -0.5F, 2.0F, 10.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(96, 44).addBox(-6.475F, -2.4F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(114, 0).addBox(-4.9F, -1.1F, -0.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(40, 29).addBox(-8.0F, -2.145F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(104, 44).addBox(-8.475F, -2.95F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(100, 18).addBox(-10.0F, -1.96F, -0.5F, 2.0F, 8.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(112, 44).addBox(-10.475F, -2.765F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(106, 18).addBox(-8.9F, -1.465F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(16, 38).addBox(-12.0F, -1.46F, -0.5F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(120, 44).addBox(-12.475F, -2.265F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(122, 38).addBox(-13.05F, -2.565F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.45F, 0.0F, 0.0F)),
            PartPose.offsetAndRotation(-1.2F, 2.2F, 2.2F, 0.0F, 0.6F, 0.12F));
        batWings.addOrReplaceChild("left", CubeListBuilder.create()
                .texOffs(102, 0).addBox(0.0F, -0.495F, -0.5F, 2.0F, 11.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(0, 48).addBox(-0.525F, -1.3F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(110, 18).addBox(2.0F, -1.045F, -0.5F, 2.0F, 8.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(8, 48).addBox(1.475F, -1.85F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(118, 0).addBox(4.0F, -1.595F, -0.5F, 2.0F, 10.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(16, 48).addBox(3.475F, -2.4F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(124, 0).addBox(3.9F, -1.1F, -0.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(46, 29).addBox(6.0F, -2.145F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(24, 48).addBox(5.475F, -2.95F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(116, 18).addBox(8.0F, -1.96F, -0.5F, 2.0F, 8.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(32, 48).addBox(7.475F, -2.765F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(122, 18).addBox(7.9F, -1.465F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(22, 38).addBox(10.0F, -1.46F, -0.5F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(40, 48).addBox(9.475F, -2.265F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(0, 44).addBox(11.05F, -2.565F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.45F, 0.0F, 0.0F)),
            PartPose.offsetAndRotation(1.2F, 2.2F, 2.2F, 0.0F, -0.6F, -0.12F));
        PartDefinition greatBatWings = body.addOrReplaceChild("great_bat_wings", CubeListBuilder.create(), PartPose.ZERO);
        greatBatWings.addOrReplaceChild("right", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -0.495F, -0.5F, 2.0F, 17.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(48, 48).addBox(-2.475F, -1.3F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(72, 0).addBox(-4.0F, -1.045F, -0.5F, 2.0F, 12.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(56, 48).addBox(-4.475F, -1.85F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(12, 0).addBox(-6.0F, -1.595F, -0.5F, 2.0F, 16.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(64, 48).addBox(-6.475F, -2.4F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(18, 0).addBox(-4.9F, -1.1F, -0.5F, 1.0F, 16.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(78, 0).addBox(-8.0F, -2.145F, -0.5F, 2.0F, 12.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(72, 48).addBox(-8.475F, -2.95F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(32, 0).addBox(-10.0F, -2.695F, -0.5F, 2.0F, 15.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(80, 48).addBox(-10.475F, -3.5F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(38, 0).addBox(-8.9F, -2.2F, -0.5F, 1.0F, 15.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(0, 18).addBox(-12.0F, -3.245F, -0.5F, 2.0F, 10.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(88, 48).addBox(-12.475F, -4.05F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(52, 0).addBox(-14.0F, -3.27F, -0.5F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(96, 48).addBox(-14.475F, -4.075F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(58, 0).addBox(-12.9F, -2.775F, -0.5F, 1.0F, 13.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(32, 18).addBox(-16.0F, -2.77F, -0.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(104, 48).addBox(-16.475F, -3.575F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(6, 18).addBox(-18.0F, -2.27F, -0.5F, 2.0F, 10.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(112, 48).addBox(-18.475F, -3.075F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(12, 18).addBox(-16.9F, -1.775F, -0.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(52, 29).addBox(-20.0F, -1.77F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(120, 48).addBox(-20.475F, -2.575F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(6, 44).addBox(-21.05F, -2.875F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.45F, 0.0F, 0.0F)),
            PartPose.offsetAndRotation(-1.2F, 1.6F, 2.2F, 0.0F, 0.5F, 0.12F));
        greatBatWings.addOrReplaceChild("left", CubeListBuilder.create()
                .texOffs(6, 0).addBox(0.0F, -0.495F, -0.5F, 2.0F, 17.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(0, 51).addBox(-0.525F, -1.3F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(84, 0).addBox(2.0F, -1.045F, -0.5F, 2.0F, 12.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(8, 51).addBox(1.475F, -1.85F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(22, 0).addBox(4.0F, -1.595F, -0.5F, 2.0F, 16.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(16, 51).addBox(3.475F, -2.4F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(28, 0).addBox(3.9F, -1.1F, -0.5F, 1.0F, 16.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(90, 0).addBox(6.0F, -2.145F, -0.5F, 2.0F, 12.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(24, 51).addBox(5.475F, -2.95F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(42, 0).addBox(8.0F, -2.695F, -0.5F, 2.0F, 15.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(32, 51).addBox(7.475F, -3.5F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(48, 0).addBox(7.9F, -2.2F, -0.5F, 1.0F, 15.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(16, 18).addBox(10.0F, -3.245F, -0.5F, 2.0F, 10.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(40, 51).addBox(9.475F, -4.05F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(62, 0).addBox(12.0F, -3.27F, -0.5F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(48, 51).addBox(11.475F, -4.075F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(68, 0).addBox(11.9F, -2.775F, -0.5F, 1.0F, 13.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(38, 18).addBox(14.0F, -2.77F, -0.5F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(56, 51).addBox(13.475F, -3.575F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(22, 18).addBox(16.0F, -2.27F, -0.5F, 2.0F, 10.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(64, 51).addBox(15.475F, -3.075F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(28, 18).addBox(15.9F, -1.775F, -0.5F, 1.0F, 10.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.1F))
                .texOffs(58, 29).addBox(18.0F, -1.77F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F, -0.495F, -0.3F))
                .texOffs(72, 51).addBox(17.475F, -2.575F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.475F, -0.3F, 0.0F))
                .texOffs(12, 44).addBox(19.05F, -2.875F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.45F, 0.0F, 0.0F)),
            PartPose.offsetAndRotation(1.2F, 1.6F, 2.2F, 0.0F, -0.5F, -0.12F));
        PartDefinition dragonTail = body.addOrReplaceChild("dragon_tail", CubeListBuilder.create(), PartPose.ZERO);
        dragonTail.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(44, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(0, 29).addBox(-1.5F, 5.5F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(88, 29).addBox(-1.0F, 11.0F, -1.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(46, 38).addBox(-0.5F, 1.0F, 1.3F, 1.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F, 0.0F, -0.3F))
                .texOffs(52, 38).addBox(-0.5F, 6.0F, 0.8F, 1.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F, 0.0F, -0.4F)),
            PartPose.offsetAndRotation(0.0F, 10.0F, 1.0F, 0.85F, 0.0F, 0.0F));
        PartDefinition devilTail = body.addOrReplaceChild("devil_tail", CubeListBuilder.create(), PartPose.ZERO);
        devilTail.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(12, 29).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(-0.4F, 0.0F, -0.4F))
                .texOffs(96, 29).addBox(-0.5F, 6.5F, -0.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(80, 51).addBox(-2.0F, 12.0F, -0.5F, 4.0F, 2.0F, 1.0F, new CubeDeformation(-0.2F, 0.0F, 0.0F))
                .texOffs(90, 51).addBox(-1.0F, 13.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, -0.2F, 0.0F)),
            PartPose.offsetAndRotation(0.0F, 10.5F, 1.8F, 0.6F, 0.0F, 0.0F));
        PartDefinition scales = head.addOrReplaceChild("scales", CubeListBuilder.create(), PartPose.ZERO);
        scales.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(18, 44).addBox(-1.0F, -1.7F, -3.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.4F, -0.1F, 0.0F))
                .texOffs(58, 38).addBox(-1.0F, -2.5F, -0.6F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.4F, -0.3F, 0.0F))
                .texOffs(26, 44).addBox(-1.0F, -1.6F, 1.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.4F, 0.0F, 0.0F)),
            PartPose.offset(0.0F, -8.0F, 0.0F));
        scales.addOrReplaceChild("b_r", CubeListBuilder.create()
                .texOffs(100, 29).addBox(-0.5F, -1.5F, -0.3F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.0F, 0.0F, -0.3F)),
            PartPose.offsetAndRotation(-4.0F, -3.0F, 0.0F, 0.0F, -0.5F, 0.0F));
        scales.addOrReplaceChild("b_l", CubeListBuilder.create()
                .texOffs(110, 29).addBox(-0.5F, -1.5F, -0.3F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.0F, 0.0F, -0.3F)),
            PartPose.offsetAndRotation(4.0F, -3.0F, 0.0F, 0.0F, 0.5F, 0.0F));
        PartDefinition crystalCrown = head.addOrReplaceChild("crystal_crown", CubeListBuilder.create(), PartPose.ZERO);
        crystalCrown.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(120, 29).addBox(-1.0F, -4.3F, -4.8F, 2.0F, 5.0F, 2.0F, new CubeDeformation(-0.2F, -0.3F, -0.4F))
                .texOffs(66, 38).addBox(-3.8F, -2.8F, -4.4F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.4F, 0.0F, -0.4F))
                .texOffs(74, 38).addBox(1.8F, -2.8F, -4.4F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.4F, 0.0F, -0.4F))
                .texOffs(82, 38).addBox(-5.0F, -2.4F, -1.4F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.4F, -0.2F, -0.4F))
                .texOffs(90, 38).addBox(3.0F, -2.4F, -1.4F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.4F, -0.2F, -0.4F)),
            PartPose.offset(0.0F, -8.4F, 0.0F));
        PartDefinition orbs = body.addOrReplaceChild("orbs", CubeListBuilder.create(), PartPose.ZERO);
        orbs.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(34, 44).addBox(-10.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(42, 44).addBox(8.0F, 1.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(50, 44).addBox(-1.0F, 2.0F, 8.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(58, 44).addBox(-1.0F, -1.0F, -10.0F, 2.0F, 2.0F, 2.0F),
            PartPose.offset(0.0F, 2.0F, 0.0F));
        PartDefinition droplets = head.addOrReplaceChild("droplets", CubeListBuilder.create(), PartPose.ZERO);
        droplets.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(64, 29).addBox(-3.0F, -1.6F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F, -0.2F, 0.0F))
                .texOffs(98, 38).addBox(-1.5F, -3.1F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F, -0.1F, 0.0F))
                .texOffs(66, 44).addBox(-1.0F, -4.7F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.4F, -0.1F, -0.4F)),
            PartPose.offset(0.0F, -8.0F, 0.0F));
        PartDefinition slimeMantle = body.addOrReplaceChild("slime_mantle", CubeListBuilder.create(), PartPose.ZERO);
        slimeMantle.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(60, 18).addBox(-5.5F, -1.3F, -3.0F, 11.0F, 4.0F, 6.0F, new CubeDeformation(-0.3F, -0.3F, -0.2F))
                .texOffs(74, 44).addBox(-4.8F, 2.2F, -2.6F, 2.0F, 3.0F, 1.0F)
                .texOffs(28, 38).addBox(1.4F, 1.9F, -2.6F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F, -0.3F, 0.0F))
                .texOffs(36, 38).addBox(-3.3F, 2.2F, 1.8F, 4.0F, 5.0F, 1.0F, new CubeDeformation(-0.3F, 0.0F, -0.1F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition runeMarks = body.addOrReplaceChild("rune_marks", CubeListBuilder.create(), PartPose.ZERO);
        runeMarks.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(96, 51).addBox(-1.0F, 2.0F, -2.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.3F))
                .texOffs(102, 51).addBox(-3.0F, 4.2F, -2.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.4F, -0.4F, -0.3F))
                .texOffs(108, 51).addBox(1.0F, 4.2F, -2.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.4F, -0.4F, -0.3F))
                .texOffs(114, 51).addBox(-0.5F, 6.7F, -2.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, -0.1F, -0.3F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition beast() {
        MeshDefinition mesh = skeleton();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.getChild("head");
        PartDefinition body = root.getChild("body");
        PartDefinition rightArm = root.getChild("right_arm");
        PartDefinition leftArm = root.getChild("left_arm");
        PartDefinition rightLeg = root.getChild("right_leg");
        PartDefinition leftLeg = root.getChild("left_leg");
        PartDefinition earsPointed = head.addOrReplaceChild("ears_pointed", CubeListBuilder.create(), PartPose.ZERO);
        earsPointed.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(18, 46).addBox(-2.0F, -3.5F, -0.9F, 4.0F, 4.0F, 2.0F, new CubeDeformation(-0.4F, -0.1F, -0.3F))
                .texOffs(0, 53).addBox(-1.0F, -5.1F, -0.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.4F))
                .texOffs(8, 53).addBox(-1.0F, -2.9F, -1.1F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F, -0.2F, -0.25F)),
            PartPose.offsetAndRotation(-2.8F, -7.4F, -0.4F, 0.0F, 0.15F, -0.16F));
        earsPointed.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(30, 46).addBox(-2.0F, -3.5F, -0.9F, 4.0F, 4.0F, 2.0F, new CubeDeformation(-0.4F, -0.1F, -0.3F))
                .texOffs(14, 53).addBox(-1.0F, -5.1F, -0.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.4F))
                .texOffs(22, 53).addBox(-1.0F, -2.9F, -1.1F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F, -0.2F, -0.25F)),
            PartPose.offsetAndRotation(2.8F, -7.4F, -0.4F, 0.0F, -0.15F, 0.16F));
        PartDefinition earsRound = head.addOrReplaceChild("ears_round", CubeListBuilder.create(), PartPose.ZERO);
        earsRound.addOrReplaceChild("a_r", CubeListBuilder.create()
                .texOffs(90, 46).addBox(-2.0F, -2.4F, -0.95F, 4.0F, 3.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.25F))
                .texOffs(16, 57).addBox(-1.0F, -1.7F, -1.2F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.25F)),
            PartPose.offsetAndRotation(-3.3F, -7.4F, -0.2F, 0.0F, 0.15F, -0.2F));
        earsRound.addOrReplaceChild("a_l", CubeListBuilder.create()
                .texOffs(102, 46).addBox(-2.0F, -2.4F, -0.95F, 4.0F, 3.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.25F))
                .texOffs(22, 57).addBox(-1.0F, -1.7F, -1.2F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F, 0.0F, -0.25F)),
            PartPose.offsetAndRotation(3.3F, -7.4F, -0.2F, 0.0F, -0.15F, 0.2F));
        PartDefinition tailBushy = body.addOrReplaceChild("tail_bushy", CubeListBuilder.create(), PartPose.ZERO);
        tailBushy.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(42, 46).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(40, 20).addBox(-2.0F, 3.25F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(-0.2F, -0.25F, -0.2F))
                .texOffs(50, 46).addBox(-1.5F, 9.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.3F, -0.1F, -0.3F)),
            PartPose.offsetAndRotation(0.0F, 10.5F, 1.6F, 0.75F, 0.0F, 0.0F));
        PartDefinition tailLong = body.addOrReplaceChild("tail_long", CubeListBuilder.create(), PartPose.ZERO);
        tailLong.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(84, 35).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(-0.2F, 0.0F, -0.2F))
                .texOffs(92, 35).addBox(-1.0F, 7.6F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(-0.3F, 0.0F, -0.3F))
                .texOffs(114, 46).addBox(-1.0F, 12.7F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(-0.1F, -0.3F, -0.1F)),
            PartPose.offsetAndRotation(0.0F, 10.5F, 1.6F, 0.6F, 0.0F, 0.0F));
        PartDefinition tailStub = body.addOrReplaceChild("tail_stub", CubeListBuilder.create(), PartPose.ZERO);
        tailStub.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(62, 46).addBox(-1.5F, -0.8F, -1.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F, -0.2F, -0.2F)),
            PartPose.offsetAndRotation(0.0F, 10.0F, 1.8F, 0.5F, 0.0F, 0.0F));
        PartDefinition ruff = body.addOrReplaceChild("ruff", CubeListBuilder.create(), PartPose.ZERO);
        ruff.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(56, 20).addBox(-5.0F, -1.2F, -3.5F, 10.0F, 4.0F, 7.0F, new CubeDeformation(0.0F, -0.2F, -0.3F))
                .texOffs(28, 53).addBox(-3.5F, 2.4F, -3.4F, 7.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, 0.0F, -0.4F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition halfHandsRightArm = rightArm.addOrReplaceChild("half_hands", CubeListBuilder.create(), PartPose.ZERO);
        halfHandsRightArm.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(90, 20).addBox(-3.5F, 5.4F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F, -0.2F, -0.4F))
                .texOffs(46, 53).addBox(-3.75F, 9.6F, -3.3F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, 0.0F, -0.3F))
                .texOffs(54, 53).addBox(-2.05F, 9.6F, -3.3F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, 0.0F, -0.3F))
                .texOffs(62, 53).addBox(-0.35F, 9.6F, -3.3F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, 0.0F, -0.3F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition halfHandsLeftArm = leftArm.addOrReplaceChild("half_hands", CubeListBuilder.create(), PartPose.ZERO);
        halfHandsLeftArm.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-1.5F, 5.4F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F, -0.2F, -0.4F))
                .texOffs(70, 53).addBox(-1.75F, 9.6F, -3.3F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, 0.0F, -0.3F))
                .texOffs(78, 53).addBox(-0.05F, 9.6F, -3.3F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, 0.0F, -0.3F))
                .texOffs(86, 53).addBox(1.65F, 9.6F, -3.3F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, 0.0F, -0.3F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition halfFeetRightLeg = rightLeg.addOrReplaceChild("half_feet", CubeListBuilder.create(), PartPose.ZERO);
        halfFeetRightLeg.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(22, 35).addBox(-2.5F, 8.35F, -4.0F, 5.0F, 4.0F, 7.0F, new CubeDeformation(0.0F, -0.25F, -0.4F))
                .texOffs(94, 53).addBox(-2.65F, 10.5F, -4.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, -0.4F, -0.3F))
                .texOffs(102, 53).addBox(-1.0F, 10.5F, -4.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, -0.4F, -0.3F))
                .texOffs(110, 53).addBox(0.65F, 10.5F, -4.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, -0.4F, -0.3F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition halfFeetLeftLeg = leftLeg.addOrReplaceChild("half_feet", CubeListBuilder.create(), PartPose.ZERO);
        halfFeetLeftLeg.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(46, 35).addBox(-2.5F, 8.35F, -4.0F, 5.0F, 4.0F, 7.0F, new CubeDeformation(0.0F, -0.25F, -0.4F))
                .texOffs(118, 53).addBox(-2.65F, 10.5F, -4.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, -0.4F, -0.3F))
                .texOffs(0, 57).addBox(-1.0F, 10.5F, -4.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, -0.4F, -0.3F))
                .texOffs(8, 57).addBox(0.65F, 10.5F, -4.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.45F, -0.4F, -0.3F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition wereHead = head.addOrReplaceChild("were_head", CubeListBuilder.create(), PartPose.ZERO);
        wereHead.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -9.1F, -5.0F, 10.0F, 10.0F, 10.0F, new CubeDeformation(-0.3F, -0.4F, -0.3F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        wereHead.addOrReplaceChild("snout", CubeListBuilder.create()
                .texOffs(100, 35).addBox(-2.5F, -1.8F, -3.6F, 5.0F, 3.0F, 4.0F, new CubeDeformation(-0.3F, -0.2F, 0.0F))
                .texOffs(74, 46).addBox(-2.0F, 0.6F, -3.4F, 4.0F, 2.0F, 4.0F, new CubeDeformation(-0.2F, -0.4F, -0.2F))
                .texOffs(28, 57).addBox(-1.0F, -2.35F, -4.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, -0.35F, 0.0F))
                .texOffs(34, 57).addBox(-1.8F, 0.6F, -3.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F, -0.3F, -0.2F))
                .texOffs(38, 57).addBox(0.8F, 0.6F, -3.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F, -0.3F, -0.2F)),
            PartPose.offsetAndRotation(0.0F, -2.4F, -4.4F, 0.08F, 0.0F, 0.0F));
        PartDefinition wereBody = body.addOrReplaceChild("were_body", CubeListBuilder.create(), PartPose.ZERO);
        wereBody.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-4.5F, -0.6F, -3.0F, 9.0F, 13.0F, 6.0F, new CubeDeformation(0.0F, -0.1F, -0.4F))
                .texOffs(70, 35).addBox(-3.0F, 0.6F, -3.2F, 6.0F, 10.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.25F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        wereBody.addOrReplaceChild("back", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-3.5F, -1.6F, -0.6F, 7.0F, 5.0F, 2.0F, new CubeDeformation(-0.1F, 0.0F, -0.2F)),
            PartPose.offsetAndRotation(0.0F, 1.0F, 2.4F, 0.12F, 0.0F, 0.0F));
        PartDefinition wereArmsRightArm = rightArm.addOrReplaceChild("were_arms", CubeListBuilder.create(), PartPose.ZERO);
        wereArmsRightArm.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-4.05F, -2.6F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(-0.45F, 0.0F, -0.4F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition wereArmsLeftArm = leftArm.addOrReplaceChild("were_arms", CubeListBuilder.create(), PartPose.ZERO);
        wereArmsLeftArm.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-1.95F, -2.6F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(-0.45F, 0.0F, -0.4F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition wereLegsRightLeg = rightLeg.addOrReplaceChild("were_legs", CubeListBuilder.create(), PartPose.ZERO);
        wereLegsRightLeg.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-2.5F, -0.4F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(-0.1F, -0.2F, 0.0F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition wereLegsLeftLeg = leftLeg.addOrReplaceChild("were_legs", CubeListBuilder.create(), PartPose.ZERO);
        wereLegsLeftLeg.addOrReplaceChild("a", CubeListBuilder.create()
                .texOffs(20, 20).addBox(-2.5F, -0.4F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(-0.1F, -0.2F, 0.0F)),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
