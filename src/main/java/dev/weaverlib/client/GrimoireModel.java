package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

// Made with Blockbench 5.2.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


public final class GrimoireModel extends EntityModel<Entity> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("weaverlib", "grimoire"), "main");
	private final ModelPart Spine;
	private final ModelPart Lock;
	private final ModelPart Chain6;
	private final ModelPart Chain7;
	private final ModelPart Chain8;
	private final ModelPart Chain9;
	private final ModelPart Chain10;
	private final ModelPart Chain1;
	private final ModelPart Chain2;
	private final ModelPart Chain3;
	private final ModelPart Chain4;
	private final ModelPart Chain5;
	private final ModelPart RightHalf;
	private final ModelPart pages4;
	private final ModelPart pages5;
	private final ModelPart pages6;
	private final ModelPart Eye;
	private final ModelPart Ball;
	private final ModelPart TopLid;
	private final ModelPart BottomLid;
	private final ModelPart LeftHalf;
	private final ModelPart pages3;
	private final ModelPart pages2;
	private final ModelPart pages;

	public GrimoireModel(ModelPart root) {
		this.Spine = root.getChild("Spine");
		this.Lock = this.Spine.getChild("Lock");
		this.Chain6 = this.Spine.getChild("Chain6");
		this.Chain7 = this.Chain6.getChild("Chain7");
		this.Chain8 = this.Chain7.getChild("Chain8");
		this.Chain9 = this.Chain8.getChild("Chain9");
		this.Chain10 = this.Chain9.getChild("Chain10");
		this.Chain1 = this.Spine.getChild("Chain1");
		this.Chain2 = this.Chain1.getChild("Chain2");
		this.Chain3 = this.Chain2.getChild("Chain3");
		this.Chain4 = this.Chain3.getChild("Chain4");
		this.Chain5 = this.Chain4.getChild("Chain5");
		this.RightHalf = this.Spine.getChild("RightHalf");
		this.pages4 = this.RightHalf.getChild("pages4");
		this.pages5 = this.RightHalf.getChild("pages5");
		this.pages6 = this.RightHalf.getChild("pages6");
		this.Eye = this.RightHalf.getChild("Eye");
		this.Ball = this.Eye.getChild("Ball");
		this.TopLid = this.Eye.getChild("TopLid");
		this.BottomLid = this.Eye.getChild("BottomLid");
		this.LeftHalf = this.Spine.getChild("LeftHalf");
		this.pages3 = this.LeftHalf.getChild("pages3");
		this.pages2 = this.LeftHalf.getChild("pages2");
		this.pages = this.LeftHalf.getChild("pages");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition Spine = partdefinition.addOrReplaceChild("Spine", CubeListBuilder.create().texOffs(90, 0).addBox(-1.0F, -2.0F, -8.0F, 2.0F, 2.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition Lock = Spine.addOrReplaceChild("Lock", CubeListBuilder.create().texOffs(30, 61).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(50, 67).addBox(0.75F, -1.5F, 1.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(50, 71).addBox(-2.0F, -1.5F, 1.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, -17.0F, -4.0F, 0.0F, 0.0F, -1.5708F));

		PartDefinition cube_r1 = Lock.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(30, 73).addBox(0.0F, -2.0F, -1.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.75F, 0.5F, 3.25F, 0.0F, -1.5708F, 0.0F));

		PartDefinition Chain6 = Spine.addOrReplaceChild("Chain6", CubeListBuilder.create().texOffs(90, 32).addBox(-4.5F, -1.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(90, 34).addBox(-4.5F, -1.0F, 0.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.75F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r2 = Chain6.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(42, 95).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 0.0F, -0.25F, 0.0F, -1.5708F, 0.0F));

		PartDefinition cube_r3 = Chain6.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(36, 95).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.75F, 0.0F, -0.25F, 0.0F, -1.5708F, 0.0F));

		PartDefinition cube_r4 = Chain6.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(90, 30).addBox(-1.0F, -1.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.25F, 0.0F, 0.25F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r5 = Chain6.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(30, 95).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.25F, 0.0F, -1.25F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r6 = Chain6.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(24, 95).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, 0.0F, -1.5F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r7 = Chain6.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(18, 95).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));

		PartDefinition Chain7 = Chain6.addOrReplaceChild("Chain7", CubeListBuilder.create().texOffs(90, 38).addBox(-4.5F, -2.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(90, 40).addBox(-4.5F, 0.75F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.75F, 0.75F, 0.0F, 0.0F, 0.0F, 1.309F));

		PartDefinition cube_r8 = Chain7.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(72, 95).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, -0.25F, 0.0F, 0.0F, 0.0F, 1.5708F));

		PartDefinition cube_r9 = Chain7.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(66, 95).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.75F, -0.25F, 0.0F, 0.0F, 0.0F, 1.5708F));

		PartDefinition cube_r10 = Chain7.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(90, 36).addBox(-1.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.25F, 0.25F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r11 = Chain7.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(60, 95).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.25F, -1.25F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r12 = Chain7.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(54, 95).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, -1.5F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r13 = Chain7.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(48, 95).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition Chain8 = Chain7.addOrReplaceChild("Chain8", CubeListBuilder.create().texOffs(90, 44).addBox(-4.5F, -1.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(90, 46).addBox(-4.5F, -1.0F, 0.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.75F, 0.25F, 0.0F, 0.0F, 0.0F, 0.0873F));

		PartDefinition cube_r14 = Chain8.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(96, 62).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 0.0F, -0.25F, 0.0F, -1.5708F, 0.0F));

		PartDefinition cube_r15 = Chain8.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(96, 60).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.75F, 0.0F, -0.25F, 0.0F, -1.5708F, 0.0F));

		PartDefinition cube_r16 = Chain8.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(90, 42).addBox(-1.0F, -1.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.25F, 0.0F, 0.25F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r17 = Chain8.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(90, 95).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.25F, 0.0F, -1.25F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r18 = Chain8.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(84, 95).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, 0.0F, -1.5F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r19 = Chain8.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(78, 95).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));

		PartDefinition Chain9 = Chain8.addOrReplaceChild("Chain9", CubeListBuilder.create().texOffs(90, 50).addBox(-4.5F, -2.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(90, 52).addBox(-4.5F, 0.75F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.5F, -0.25F, 0.0F));

		PartDefinition cube_r20 = Chain9.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(96, 72).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, -0.25F, 0.0F, 0.0F, 0.0F, 1.5708F));

		PartDefinition cube_r21 = Chain9.addOrReplaceChild("cube_r21", CubeListBuilder.create().texOffs(96, 70).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.75F, -0.25F, 0.0F, 0.0F, 0.0F, 1.5708F));

		PartDefinition cube_r22 = Chain9.addOrReplaceChild("cube_r22", CubeListBuilder.create().texOffs(90, 48).addBox(-1.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.25F, 0.25F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r23 = Chain9.addOrReplaceChild("cube_r23", CubeListBuilder.create().texOffs(96, 68).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.25F, -1.25F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r24 = Chain9.addOrReplaceChild("cube_r24", CubeListBuilder.create().texOffs(96, 66).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, -1.5F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r25 = Chain9.addOrReplaceChild("cube_r25", CubeListBuilder.create().texOffs(96, 64).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition Chain10 = Chain9.addOrReplaceChild("Chain10", CubeListBuilder.create().texOffs(90, 56).addBox(-4.5F, -1.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(90, 58).addBox(-4.5F, -1.0F, 0.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 0.25F, 0.0F, 0.0F, 0.0F, 1.1781F));

		PartDefinition cube_r26 = Chain10.addOrReplaceChild("cube_r26", CubeListBuilder.create().texOffs(6, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 0.0F, -0.25F, 0.0F, -1.5708F, 0.0F));

		PartDefinition cube_r27 = Chain10.addOrReplaceChild("cube_r27", CubeListBuilder.create().texOffs(0, 97).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.75F, 0.0F, -0.25F, 0.0F, -1.5708F, 0.0F));

		PartDefinition cube_r28 = Chain10.addOrReplaceChild("cube_r28", CubeListBuilder.create().texOffs(90, 54).addBox(-1.0F, -1.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.25F, 0.0F, 0.25F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r29 = Chain10.addOrReplaceChild("cube_r29", CubeListBuilder.create().texOffs(96, 95).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.25F, 0.0F, -1.25F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r30 = Chain10.addOrReplaceChild("cube_r30", CubeListBuilder.create().texOffs(96, 76).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, 0.0F, -1.5F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r31 = Chain10.addOrReplaceChild("cube_r31", CubeListBuilder.create().texOffs(96, 74).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.3927F, 0.0F));

		PartDefinition Chain1 = Spine.addOrReplaceChild("Chain1", CubeListBuilder.create().texOffs(38, 73).addBox(1.5F, -1.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(38, 75).addBox(1.5F, -1.0F, 0.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.75F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r32 = Chain1.addOrReplaceChild("cube_r32", CubeListBuilder.create().texOffs(90, 62).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 0.0F, -0.25F, 0.0F, 1.5708F, 0.0F));

		PartDefinition cube_r33 = Chain1.addOrReplaceChild("cube_r33", CubeListBuilder.create().texOffs(90, 60).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.75F, 0.0F, -0.25F, 0.0F, 1.5708F, 0.0F));

		PartDefinition cube_r34 = Chain1.addOrReplaceChild("cube_r34", CubeListBuilder.create().texOffs(46, 75).addBox(-2.0F, -1.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.25F, 0.0F, 0.25F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r35 = Chain1.addOrReplaceChild("cube_r35", CubeListBuilder.create().texOffs(24, 87).addBox(0.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.25F, 0.0F, -1.25F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r36 = Chain1.addOrReplaceChild("cube_r36", CubeListBuilder.create().texOffs(24, 89).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, 0.0F, -1.5F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r37 = Chain1.addOrReplaceChild("cube_r37", CubeListBuilder.create().texOffs(54, 75).addBox(0.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.3927F, 0.0F));

		PartDefinition Chain2 = Chain1.addOrReplaceChild("Chain2", CubeListBuilder.create().texOffs(8, 87).addBox(1.5F, -2.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(16, 87).addBox(1.5F, 0.75F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.75F, 0.75F, 0.0F, 0.0F, 0.0F, -1.309F));

		PartDefinition cube_r38 = Chain2.addOrReplaceChild("cube_r38", CubeListBuilder.create().texOffs(90, 72).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -0.25F, 0.0F, 0.0F, 0.0F, -1.5708F));

		PartDefinition cube_r39 = Chain2.addOrReplaceChild("cube_r39", CubeListBuilder.create().texOffs(90, 70).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.75F, -0.25F, 0.0F, 0.0F, 0.0F, -1.5708F));

		PartDefinition cube_r40 = Chain2.addOrReplaceChild("cube_r40", CubeListBuilder.create().texOffs(0, 87).addBox(-2.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.25F, 0.25F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r41 = Chain2.addOrReplaceChild("cube_r41", CubeListBuilder.create().texOffs(90, 68).addBox(0.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.25F, -1.25F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r42 = Chain2.addOrReplaceChild("cube_r42", CubeListBuilder.create().texOffs(90, 66).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, -1.5F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r43 = Chain2.addOrReplaceChild("cube_r43", CubeListBuilder.create().texOffs(90, 64).addBox(0.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition Chain3 = Chain2.addOrReplaceChild("Chain3", CubeListBuilder.create().texOffs(8, 89).addBox(1.5F, -1.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(16, 89).addBox(1.5F, -1.0F, 0.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.75F, 0.25F, 0.0F, 0.0F, 0.0F, -0.0873F));

		PartDefinition cube_r44 = Chain3.addOrReplaceChild("cube_r44", CubeListBuilder.create().texOffs(12, 91).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 0.0F, -0.25F, 0.0F, 1.5708F, 0.0F));

		PartDefinition cube_r45 = Chain3.addOrReplaceChild("cube_r45", CubeListBuilder.create().texOffs(6, 91).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.75F, 0.0F, -0.25F, 0.0F, 1.5708F, 0.0F));

		PartDefinition cube_r46 = Chain3.addOrReplaceChild("cube_r46", CubeListBuilder.create().texOffs(0, 89).addBox(-2.0F, -1.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.25F, 0.0F, 0.25F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r47 = Chain3.addOrReplaceChild("cube_r47", CubeListBuilder.create().texOffs(0, 91).addBox(0.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.25F, 0.0F, -1.25F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r48 = Chain3.addOrReplaceChild("cube_r48", CubeListBuilder.create().texOffs(90, 76).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, 0.0F, -1.5F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r49 = Chain3.addOrReplaceChild("cube_r49", CubeListBuilder.create().texOffs(90, 74).addBox(0.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.3927F, 0.0F));

		PartDefinition Chain4 = Chain3.addOrReplaceChild("Chain4", CubeListBuilder.create().texOffs(90, 20).addBox(1.5F, -2.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(90, 22).addBox(1.5F, 0.75F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(5.5F, -0.25F, 0.0F));

		PartDefinition cube_r50 = Chain4.addOrReplaceChild("cube_r50", CubeListBuilder.create().texOffs(12, 93).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -0.25F, 0.0F, 0.0F, 0.0F, -1.5708F));

		PartDefinition cube_r51 = Chain4.addOrReplaceChild("cube_r51", CubeListBuilder.create().texOffs(6, 93).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.75F, -0.25F, 0.0F, 0.0F, 0.0F, -1.5708F));

		PartDefinition cube_r52 = Chain4.addOrReplaceChild("cube_r52", CubeListBuilder.create().texOffs(90, 18).addBox(-2.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.25F, 0.25F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r53 = Chain4.addOrReplaceChild("cube_r53", CubeListBuilder.create().texOffs(0, 93).addBox(0.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.25F, -1.25F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition cube_r54 = Chain4.addOrReplaceChild("cube_r54", CubeListBuilder.create().texOffs(24, 91).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, -1.5F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition cube_r55 = Chain4.addOrReplaceChild("cube_r55", CubeListBuilder.create().texOffs(18, 91).addBox(0.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition Chain5 = Chain4.addOrReplaceChild("Chain5", CubeListBuilder.create().texOffs(90, 26).addBox(1.5F, -1.0F, -2.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(90, 28).addBox(1.5F, -1.0F, 0.75F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, 0.25F, 0.0F, 0.0F, 0.0F, -1.1781F));

		PartDefinition cube_r56 = Chain5.addOrReplaceChild("cube_r56", CubeListBuilder.create().texOffs(12, 95).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 0.0F, -0.25F, 0.0F, 1.5708F, 0.0F));

		PartDefinition cube_r57 = Chain5.addOrReplaceChild("cube_r57", CubeListBuilder.create().texOffs(6, 95).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.75F, 0.0F, -0.25F, 0.0F, 1.5708F, 0.0F));

		PartDefinition cube_r58 = Chain5.addOrReplaceChild("cube_r58", CubeListBuilder.create().texOffs(90, 24).addBox(-2.0F, -1.0F, 0.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.25F, 0.0F, 0.25F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r59 = Chain5.addOrReplaceChild("cube_r59", CubeListBuilder.create().texOffs(0, 95).addBox(0.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.25F, 0.0F, -1.25F, 0.0F, 0.3927F, 0.0F));

		PartDefinition cube_r60 = Chain5.addOrReplaceChild("cube_r60", CubeListBuilder.create().texOffs(24, 93).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, 0.0F, -1.5F, 0.0F, -0.3927F, 0.0F));

		PartDefinition cube_r61 = Chain5.addOrReplaceChild("cube_r61", CubeListBuilder.create().texOffs(18, 93).addBox(0.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.3927F, 0.0F));

		PartDefinition RightHalf = Spine.addOrReplaceChild("RightHalf", CubeListBuilder.create().texOffs(68, 78).addBox(-0.2F, 0.15F, -8.0F, 3.0F, 1.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(1.2F, -2.15F, 0.0F));

		PartDefinition cube_r62 = RightHalf.addOrReplaceChild("cube_r62", CubeListBuilder.create().texOffs(0, 17).addBox(-12.0F, -2.0F, -8.0F, 14.0F, 1.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.8F, -1.85F, 0.0F, 0.0F, 0.0F, 1.5708F));

		PartDefinition pages4 = RightHalf.addOrReplaceChild("pages4", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.45F, 0.4F, 0.0F, 0.0F, 0.0F, 2.0508F));

		PartDefinition cube_r63 = pages4.addOrReplaceChild("cube_r63", CubeListBuilder.create().texOffs(30, 34).addBox(0.0F, -12.0F, -7.0F, 1.0F, 13.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -0.25F, 0.0F, 0.0F, 0.0F, -2.0944F));

		PartDefinition pages5 = RightHalf.addOrReplaceChild("pages5", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.2F, 0.9F, 0.0F, 0.0F, 0.0F, 1.0036F));

		PartDefinition cube_r64 = pages5.addOrReplaceChild("cube_r64", CubeListBuilder.create().texOffs(60, 52).addBox(0.0F, -12.0F, -7.0F, 1.0F, 12.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -0.25F, 0.0F, 0.0F, 0.0F, -1.0036F));

		PartDefinition pages6 = RightHalf.addOrReplaceChild("pages6", CubeListBuilder.create().texOffs(0, 61).addBox(-1.0F, -12.25F, -7.0F, 1.0F, 12.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(1.8F, 0.4F, 0.0F));

		PartDefinition Eye = RightHalf.addOrReplaceChild("Eye", CubeListBuilder.create(), PartPose.offset(3.0F, -6.0F, 0.0F));

		PartDefinition Ball = Eye.addOrReplaceChild("Ball", CubeListBuilder.create().texOffs(46, 61).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition TopLid = Eye.addOrReplaceChild("TopLid", CubeListBuilder.create().texOffs(30, 67).addBox(-1.75F, -2.5F, 1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.5F));

		PartDefinition BottomLid = Eye.addOrReplaceChild("BottomLid", CubeListBuilder.create().texOffs(40, 67).addBox(-1.75F, -2.5F, 1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -3.25F));

		PartDefinition LeftHalf = Spine.addOrReplaceChild("LeftHalf", CubeListBuilder.create().texOffs(30, 78).addBox(-2.8F, 0.15F, -8.0F, 3.0F, 1.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.2F, -2.15F, 0.0F));

		PartDefinition cube_r65 = LeftHalf.addOrReplaceChild("cube_r65", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -8.0F, 14.0F, 1.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.8F, -1.85F, 0.0F, 0.0F, 0.0F, -1.5708F));

		PartDefinition pages3 = LeftHalf.addOrReplaceChild("pages3", CubeListBuilder.create().texOffs(0, 34).addBox(-0.5F, -12.25F, -7.0F, 1.0F, 13.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.7F, 0.4F, 0.0F));

		PartDefinition pages2 = LeftHalf.addOrReplaceChild("pages2", CubeListBuilder.create().texOffs(60, 26).addBox(-0.5F, -12.25F, -7.0F, 1.0F, 12.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.3F, 0.4F, 0.0F));

		PartDefinition pages = LeftHalf.addOrReplaceChild("pages", CubeListBuilder.create().texOffs(60, 0).addBox(0.0F, -12.25F, -7.0F, 1.0F, 12.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.8F, 0.4F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        animate(ageInTicks, false, false);
    }

    public void animate(float ageInTicks, boolean chained) {
        animate(ageInTicks, chained, false);
    }

    public void animate(float ageInTicks, boolean chained, boolean held) {
        float idle = (float)Math.sin(ageInTicks * .075F);
        float opening = chained ? .015F * idle : held ? 1.05F + .035F * idle : .32F + .035F * idle;
        LeftHalf.zRot = -opening;
        RightHalf.zRot = opening;
        Lock.visible = chained;
        Chain1.visible = chained;
        Chain6.visible = chained;
        float rattle = chained ? .035F * (float)Math.sin(ageInTicks * .11F) : 0;
        Chain1.xRot = rattle;
        Chain1.zRot = rattle * .4F;
        Chain6.xRot = -rattle;
        Chain6.zRot = -rattle * .4F;
        Ball.yRot = .12F * (float)Math.sin(ageInTicks * .045F);
        Ball.xRot = .08F * (float)Math.sin(ageInTicks * .061F);
        int blinkTick = Math.floorMod((int)ageInTicks, 97);
        float blink = blinkTick < 4 ? (float)Math.sin((blinkTick + 1) * Math.PI / 5.0) : 0;
        TopLid.zRot = -blink * .8F;
        BottomLid.zRot = blink * .8F;
    }

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int packedColor) {
		Spine.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
	}
}