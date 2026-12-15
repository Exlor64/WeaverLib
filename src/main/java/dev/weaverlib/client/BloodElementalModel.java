package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.weaverlib.boss.BloodElemental;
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

public final class BloodElementalModel extends EntityModel<BloodElemental> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("weaverlib", "blood_elemental"), "main");
	private final ModelPart Layer1;
	private final ModelPart Layer2;
	private final ModelPart Layer3;
	private final ModelPart Layer4;
	private final ModelPart Layer5;
	private final ModelPart Layer6;
	private final ModelPart Layer7;
	private final ModelPart Layer8;
	private final ModelPart Tendril;
	private final ModelPart Layer10;
	private final ModelPart Layer11;
	private final ModelPart Layer12;
	private final ModelPart Layer13;
	private final ModelPart Layer14;
	private final ModelPart Layer15;
	private final ModelPart Layer16;
	private final ModelPart Layer9;
	private final ModelPart Layer17;
	private final ModelPart Layer18;
	private final ModelPart Layer19;
	private final ModelPart Layer20;
	private final ModelPart Layer21;
	private final ModelPart Layer22;
	private final ModelPart Tendril2;
	private final ModelPart Layer23;
	private final ModelPart Layer24;
	private final ModelPart Layer25;
	private final ModelPart Layer26;
	private final ModelPart Layer27;
	private final ModelPart Layer28;
	private final ModelPart Layer29;
	private final ModelPart Layer30;
	private final ModelPart Layer31;
	private final ModelPart Layer32;
	private final ModelPart Layer33;
	private final ModelPart Layer34;
	private final ModelPart Layer35;
	private final ModelPart Layer36;
	private final ModelPart Tendril3;
	private final ModelPart Layer37;
	private final ModelPart Layer38;
	private final ModelPart Layer39;
	private final ModelPart Layer40;
	private final ModelPart Layer41;
	private final ModelPart Layer42;
	private final ModelPart Layer43;
	private final ModelPart Layer44;
	private final ModelPart Layer45;
	private final ModelPart Layer46;
	private final ModelPart Layer47;
	private final ModelPart Layer48;
	private final ModelPart Layer49;
	private final ModelPart Layer50;
	private final ModelPart Tendril4;
	private final ModelPart Layer51;
	private final ModelPart Layer52;
	private final ModelPart Layer53;
	private final ModelPart Layer54;
	private final ModelPart Layer55;
	private final ModelPart Layer56;
	private final ModelPart Layer57;
	private final ModelPart Layer58;
	private final ModelPart Layer59;
	private final ModelPart Layer60;
	private final ModelPart Layer61;
	private final ModelPart Layer62;
	private final ModelPart Layer63;
	private final ModelPart Layer64;
	private final ModelPart Tendril7;
	private final ModelPart Layer93;
	private final ModelPart Layer94;
	private final ModelPart Layer95;
	private final ModelPart Layer96;
	private final ModelPart Layer97;
	private final ModelPart Layer98;
	private final ModelPart Layer99;
	private final ModelPart Layer100;
	private final ModelPart Layer101;
	private final ModelPart Layer102;
	private final ModelPart Layer103;
	private final ModelPart Layer104;
	private final ModelPart Layer105;
	private final ModelPart Layer106;
	private final ModelPart Tendril6;
	private final ModelPart Layer79;
	private final ModelPart Layer80;
	private final ModelPart Layer81;
	private final ModelPart Layer82;
	private final ModelPart Layer83;
	private final ModelPart Layer84;
	private final ModelPart Layer85;
	private final ModelPart Layer86;
	private final ModelPart Layer87;
	private final ModelPart Layer88;
	private final ModelPart Layer89;
	private final ModelPart Layer90;
	private final ModelPart Layer91;
	private final ModelPart Layer92;
	private final ModelPart Tendril5;
	private final ModelPart Layer65;
	private final ModelPart Layer66;
	private final ModelPart Layer67;
	private final ModelPart Layer68;
	private final ModelPart Layer69;
	private final ModelPart Layer70;
	private final ModelPart Layer71;
	private final ModelPart Layer72;
	private final ModelPart Layer73;
	private final ModelPart Layer74;
	private final ModelPart Layer75;
	private final ModelPart Layer76;
	private final ModelPart Layer77;
	private final ModelPart Layer78;
	private int visibleTendrils = 10;
	private float animationTime;

	public BloodElementalModel(ModelPart root) {
		this.Layer1 = root.getChild("Layer1");
		this.Layer2 = this.Layer1.getChild("Layer2");
		this.Layer3 = this.Layer2.getChild("Layer3");
		this.Layer4 = this.Layer3.getChild("Layer4");
		this.Layer5 = this.Layer4.getChild("Layer5");
		this.Layer6 = this.Layer5.getChild("Layer6");
		this.Layer7 = this.Layer6.getChild("Layer7");
		this.Layer8 = this.Layer7.getChild("Layer8");
		this.Tendril = this.Layer1.getChild("Tendril");
		this.Layer10 = this.Tendril.getChild("Layer10");
		this.Layer11 = this.Layer10.getChild("Layer11");
		this.Layer12 = this.Layer11.getChild("Layer12");
		this.Layer13 = this.Layer12.getChild("Layer13");
		this.Layer14 = this.Layer13.getChild("Layer14");
		this.Layer15 = this.Layer14.getChild("Layer15");
		this.Layer16 = this.Layer15.getChild("Layer16");
		this.Layer9 = this.Layer16.getChild("Layer9");
		this.Layer17 = this.Layer9.getChild("Layer17");
		this.Layer18 = this.Layer17.getChild("Layer18");
		this.Layer19 = this.Layer18.getChild("Layer19");
		this.Layer20 = this.Layer19.getChild("Layer20");
		this.Layer21 = this.Layer20.getChild("Layer21");
		this.Layer22 = this.Layer21.getChild("Layer22");
		this.Tendril2 = this.Layer1.getChild("Tendril2");
		this.Layer23 = this.Tendril2.getChild("Layer23");
		this.Layer24 = this.Layer23.getChild("Layer24");
		this.Layer25 = this.Layer24.getChild("Layer25");
		this.Layer26 = this.Layer25.getChild("Layer26");
		this.Layer27 = this.Layer26.getChild("Layer27");
		this.Layer28 = this.Layer27.getChild("Layer28");
		this.Layer29 = this.Layer28.getChild("Layer29");
		this.Layer30 = this.Layer29.getChild("Layer30");
		this.Layer31 = this.Layer30.getChild("Layer31");
		this.Layer32 = this.Layer31.getChild("Layer32");
		this.Layer33 = this.Layer32.getChild("Layer33");
		this.Layer34 = this.Layer33.getChild("Layer34");
		this.Layer35 = this.Layer34.getChild("Layer35");
		this.Layer36 = this.Layer35.getChild("Layer36");
		this.Tendril3 = this.Layer1.getChild("Tendril3");
		this.Layer37 = this.Tendril3.getChild("Layer37");
		this.Layer38 = this.Layer37.getChild("Layer38");
		this.Layer39 = this.Layer38.getChild("Layer39");
		this.Layer40 = this.Layer39.getChild("Layer40");
		this.Layer41 = this.Layer40.getChild("Layer41");
		this.Layer42 = this.Layer41.getChild("Layer42");
		this.Layer43 = this.Layer42.getChild("Layer43");
		this.Layer44 = this.Layer43.getChild("Layer44");
		this.Layer45 = this.Layer44.getChild("Layer45");
		this.Layer46 = this.Layer45.getChild("Layer46");
		this.Layer47 = this.Layer46.getChild("Layer47");
		this.Layer48 = this.Layer47.getChild("Layer48");
		this.Layer49 = this.Layer48.getChild("Layer49");
		this.Layer50 = this.Layer49.getChild("Layer50");
		this.Tendril4 = this.Layer1.getChild("Tendril4");
		this.Layer51 = this.Tendril4.getChild("Layer51");
		this.Layer52 = this.Layer51.getChild("Layer52");
		this.Layer53 = this.Layer52.getChild("Layer53");
		this.Layer54 = this.Layer53.getChild("Layer54");
		this.Layer55 = this.Layer54.getChild("Layer55");
		this.Layer56 = this.Layer55.getChild("Layer56");
		this.Layer57 = this.Layer56.getChild("Layer57");
		this.Layer58 = this.Layer57.getChild("Layer58");
		this.Layer59 = this.Layer58.getChild("Layer59");
		this.Layer60 = this.Layer59.getChild("Layer60");
		this.Layer61 = this.Layer60.getChild("Layer61");
		this.Layer62 = this.Layer61.getChild("Layer62");
		this.Layer63 = this.Layer62.getChild("Layer63");
		this.Layer64 = this.Layer63.getChild("Layer64");
		this.Tendril7 = this.Layer1.getChild("Tendril7");
		this.Layer93 = this.Tendril7.getChild("Layer93");
		this.Layer94 = this.Layer93.getChild("Layer94");
		this.Layer95 = this.Layer94.getChild("Layer95");
		this.Layer96 = this.Layer95.getChild("Layer96");
		this.Layer97 = this.Layer96.getChild("Layer97");
		this.Layer98 = this.Layer97.getChild("Layer98");
		this.Layer99 = this.Layer98.getChild("Layer99");
		this.Layer100 = this.Layer99.getChild("Layer100");
		this.Layer101 = this.Layer100.getChild("Layer101");
		this.Layer102 = this.Layer101.getChild("Layer102");
		this.Layer103 = this.Layer102.getChild("Layer103");
		this.Layer104 = this.Layer103.getChild("Layer104");
		this.Layer105 = this.Layer104.getChild("Layer105");
		this.Layer106 = this.Layer105.getChild("Layer106");
		this.Tendril6 = this.Layer1.getChild("Tendril6");
		this.Layer79 = this.Tendril6.getChild("Layer79");
		this.Layer80 = this.Layer79.getChild("Layer80");
		this.Layer81 = this.Layer80.getChild("Layer81");
		this.Layer82 = this.Layer81.getChild("Layer82");
		this.Layer83 = this.Layer82.getChild("Layer83");
		this.Layer84 = this.Layer83.getChild("Layer84");
		this.Layer85 = this.Layer84.getChild("Layer85");
		this.Layer86 = this.Layer85.getChild("Layer86");
		this.Layer87 = this.Layer86.getChild("Layer87");
		this.Layer88 = this.Layer87.getChild("Layer88");
		this.Layer89 = this.Layer88.getChild("Layer89");
		this.Layer90 = this.Layer89.getChild("Layer90");
		this.Layer91 = this.Layer90.getChild("Layer91");
		this.Layer92 = this.Layer91.getChild("Layer92");
		this.Tendril5 = this.Layer1.getChild("Tendril5");
		this.Layer65 = this.Tendril5.getChild("Layer65");
		this.Layer66 = this.Layer65.getChild("Layer66");
		this.Layer67 = this.Layer66.getChild("Layer67");
		this.Layer68 = this.Layer67.getChild("Layer68");
		this.Layer69 = this.Layer68.getChild("Layer69");
		this.Layer70 = this.Layer69.getChild("Layer70");
		this.Layer71 = this.Layer70.getChild("Layer71");
		this.Layer72 = this.Layer71.getChild("Layer72");
		this.Layer73 = this.Layer72.getChild("Layer73");
		this.Layer74 = this.Layer73.getChild("Layer74");
		this.Layer75 = this.Layer74.getChild("Layer75");
		this.Layer76 = this.Layer75.getChild("Layer76");
		this.Layer77 = this.Layer76.getChild("Layer77");
		this.Layer78 = this.Layer77.getChild("Layer78");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition Layer1 = partdefinition.addOrReplaceChild("Layer1", CubeListBuilder.create().texOffs(0, 0).addBox(-11.32F, -6.0F, -11.68F, 23.0F, 6.0F, 23.0F, new CubeDeformation(0.0F))
		.texOffs(92, 70).addBox(-14.4F, -6.0F, 14.6F, 29.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(92, 76).addBox(-14.4F, -6.0F, -14.6F, 29.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(92, 0).addBox(-14.6F, -6.0F, -14.6F, 0.0F, 6.0F, 29.0F, new CubeDeformation(0.0F))
		.texOffs(92, 35).addBox(14.6F, -6.0F, -14.6F, 0.0F, 6.0F, 29.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, 0.0F));

		PartDefinition Layer2 = Layer1.addOrReplaceChild("Layer2", CubeListBuilder.create().texOffs(0, 29).addBox(-11.32F, -6.0F, -11.68F, 23.0F, 6.0F, 23.0F, new CubeDeformation(0.0F))
		.texOffs(152, 86).addBox(-14.4F, -6.0F, 14.6F, 29.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 92).addBox(-14.4F, -6.0F, -14.6F, 29.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 111).addBox(-14.6F, -6.0F, -14.6F, 0.0F, 6.0F, 29.0F, new CubeDeformation(0.0F))
		.texOffs(0, 113).addBox(14.6F, -6.0F, -14.6F, 0.0F, 6.0F, 29.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.84F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer3 = Layer2.addOrReplaceChild("Layer3", CubeListBuilder.create().texOffs(0, 58).addBox(-11.32F, -6.0F, -11.68F, 23.0F, 6.0F, 23.0F, new CubeDeformation(0.0F))
		.texOffs(152, 98).addBox(-14.4F, -6.0F, 14.6F, 29.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 104).addBox(-14.4F, -6.0F, -14.6F, 29.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(138, 111).addBox(-14.6F, -6.0F, -14.6F, 0.0F, 6.0F, 29.0F, new CubeDeformation(0.0F))
		.texOffs(58, 146).addBox(14.6F, -6.0F, -14.6F, 0.0F, 6.0F, 29.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.84F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer4 = Layer3.addOrReplaceChild("Layer4", CubeListBuilder.create().texOffs(0, 87).addBox(-9.488F, -6.0F, -10.512F, 20.0F, 6.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(196, 134).addBox(-12.86F, -6.0F, 13.14F, 26.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 140).addBox(-12.86F, -6.0F, -13.14F, 26.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(116, 146).addBox(-13.14F, -6.0F, -13.14F, 0.0F, 6.0F, 26.0F, new CubeDeformation(0.0F))
		.texOffs(0, 148).addBox(13.14F, -6.0F, -13.14F, 0.0F, 6.0F, 26.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.84F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer5 = Layer4.addOrReplaceChild("Layer5", CubeListBuilder.create().texOffs(80, 87).addBox(-8.6443F, -6.0F, -9.3557F, 18.0F, 6.0F, 18.0F, new CubeDeformation(0.0F))
		.texOffs(156, 199).addBox(-11.3054F, -6.0F, 11.6946F, 23.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 202).addBox(-11.3054F, -6.0F, -11.6946F, 23.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(150, 57).addBox(-11.6946F, -6.0F, -11.6946F, 0.0F, 6.0F, 23.0F, new CubeDeformation(0.0F))
		.texOffs(168, 146).addBox(11.6946F, -6.0F, -11.6946F, 0.0F, 6.0F, 23.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.256F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition Layer6 = Layer5.addOrReplaceChild("Layer6", CubeListBuilder.create().texOffs(150, 0).addBox(-7.0477F, -4.0F, -7.9523F, 15.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(92, 82).addBox(-10.0596F, -4.0F, 9.9404F, 20.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 81).addBox(-10.0596F, -4.0F, -9.9404F, 20.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(168, 175).addBox(-9.9404F, -4.0F, -9.9404F, 0.0F, 4.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(116, 178).addBox(9.9404F, -4.0F, -9.9404F, 0.0F, 4.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.6778F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer7 = Layer6.addOrReplaceChild("Layer7", CubeListBuilder.create().texOffs(150, 19).addBox(-7.0477F, -4.0F, -7.9523F, 15.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(202, 199).addBox(-10.0596F, -4.0F, 9.9404F, 20.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(202, 203).addBox(-10.0596F, -4.0F, -9.9404F, 20.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 180).addBox(-9.9404F, -4.0F, -9.9404F, 0.0F, 4.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(40, 181).addBox(9.9404F, -4.0F, -9.9404F, 0.0F, 4.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.9762F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer8 = Layer7.addOrReplaceChild("Layer8", CubeListBuilder.create().texOffs(150, 38).addBox(-7.0477F, -4.0F, -7.9523F, 15.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(0, 204).addBox(-10.0596F, -4.0F, 9.9404F, 20.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(40, 205).addBox(-10.0596F, -4.0F, -9.9404F, 20.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 57).addBox(-9.9404F, -4.0F, -9.9404F, 0.0F, 4.0F, 20.0F, new CubeDeformation(0.0F))
		.texOffs(196, 110).addBox(9.9404F, -4.0F, -9.9404F, 0.0F, 4.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.9762F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Tendril = Layer1.addOrReplaceChild("Tendril", CubeListBuilder.create().texOffs(0, 0).addBox(-5.16F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(92, 70).addBox(-7.7F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(92, 76).addBox(-7.7F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(92, 0).addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(92, 35).addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-13.0F, -20.0F, 0.0F, 1.0199F, 0.3007F, -0.18F));

		PartDefinition Layer10 = Tendril.addOrReplaceChild("Layer10", CubeListBuilder.create().texOffs(0, 29).addBox(-5.16F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 86).addBox(-7.7F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 92).addBox(-7.7F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 111).addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(0, 113).addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer11 = Layer10.addOrReplaceChild("Layer11", CubeListBuilder.create().texOffs(0, 58).addBox(-5.16F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 98).addBox(-7.7F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 104).addBox(-7.7F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(138, 111).addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(58, 146).addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer12 = Layer11.addOrReplaceChild("Layer12", CubeListBuilder.create().texOffs(0, 87).addBox(-4.744F, -4.0F, -5.256F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 134).addBox(-6.43F, -4.0F, 6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 140).addBox(-6.43F, -4.0F, -6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(116, 146).addBox(-6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(0, 148).addBox(6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer13 = Layer12.addOrReplaceChild("Layer13", CubeListBuilder.create().texOffs(80, 87).addBox(-4.3222F, -4.0F, -4.6778F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(156, 199).addBox(-5.1527F, -4.0F, 5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 202).addBox(-5.1527F, -4.0F, -5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(150, 57).addBox(-5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(168, 146).addBox(5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition Layer14 = Layer13.addOrReplaceChild("Layer14", CubeListBuilder.create().texOffs(150, 0).addBox(-4.0238F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(92, 82).addBox(-5.0298F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 81).addBox(-5.0298F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(168, 175).addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(116, 178).addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer15 = Layer14.addOrReplaceChild("Layer15", CubeListBuilder.create().texOffs(150, 19).addBox(-4.0238F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(202, 199).addBox(-5.0298F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(202, 203).addBox(-5.0298F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 180).addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(40, 181).addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer16 = Layer15.addOrReplaceChild("Layer16", CubeListBuilder.create().texOffs(150, 38).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(0, 204).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(40, 205).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 57).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 110).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.6F, -15.8908F, 0.3935F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer9 = Layer16.addOrReplaceChild("Layer9", CubeListBuilder.create().texOffs(0, 29).addBox(-6.76F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 86).addBox(-9.3F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 92).addBox(-9.3F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 111).addBox(-8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(0, 113).addBox(5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.6F, 0.8804F, 0.3935F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer17 = Layer9.addOrReplaceChild("Layer17", CubeListBuilder.create().texOffs(0, 58).addBox(-6.76F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 98).addBox(-9.3F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 104).addBox(-9.3F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(138, 111).addBox(-8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(58, 146).addBox(5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer18 = Layer17.addOrReplaceChild("Layer18", CubeListBuilder.create().texOffs(0, 87).addBox(-6.344F, 9.9027F, -5.6495F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 134).addBox(-8.03F, 9.9027F, 6.1765F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 140).addBox(-8.03F, 9.9027F, -6.9635F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(116, 146).addBox(-8.17F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(0, 148).addBox(4.97F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer19 = Layer18.addOrReplaceChild("Layer19", CubeListBuilder.create().texOffs(80, 87).addBox(-5.9221F, 9.9027F, -5.0713F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(156, 199).addBox(-6.7527F, 9.9027F, 5.4538F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 202).addBox(-6.7527F, 9.9027F, -6.2408F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(150, 57).addBox(-7.4473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(168, 146).addBox(4.2473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition Layer20 = Layer19.addOrReplaceChild("Layer20", CubeListBuilder.create().texOffs(150, 0).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(92, 82).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 81).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(168, 175).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(116, 178).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer21 = Layer20.addOrReplaceChild("Layer21", CubeListBuilder.create().texOffs(150, 19).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(202, 199).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(202, 203).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 180).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(40, 181).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer22 = Layer21.addOrReplaceChild("Layer22", CubeListBuilder.create().texOffs(150, 38).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(0, 204).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(40, 205).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 57).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 110).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Tendril2 = Layer1.addOrReplaceChild("Tendril2", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5.84F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 70).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 76).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 0).mirror().addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 35).mirror().addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(13.0F, -20.0F, 0.0F, 1.0199F, -0.3007F, 0.18F));

		PartDefinition Layer23 = Tendril2.addOrReplaceChild("Layer23", CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-5.84F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 86).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 92).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 111).mirror().addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 113).mirror().addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer24 = Layer23.addOrReplaceChild("Layer24", CubeListBuilder.create().texOffs(0, 58).mirror().addBox(-5.84F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 98).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 104).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(138, 111).mirror().addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(58, 146).mirror().addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer25 = Layer24.addOrReplaceChild("Layer25", CubeListBuilder.create().texOffs(0, 87).mirror().addBox(-5.256F, -4.0F, -5.256F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 134).mirror().addBox(-6.57F, -4.0F, 6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 140).mirror().addBox(-6.57F, -4.0F, -6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 146).mirror().addBox(6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 148).mirror().addBox(-6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer26 = Layer25.addOrReplaceChild("Layer26", CubeListBuilder.create().texOffs(80, 87).mirror().addBox(-4.6778F, -4.0F, -4.6778F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(156, 199).mirror().addBox(-5.8473F, -4.0F, 5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 202).mirror().addBox(-5.8473F, -4.0F, -5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(150, 57).mirror().addBox(5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 146).mirror().addBox(-5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, 0.4363F, 0.0F));

		PartDefinition Layer27 = Layer26.addOrReplaceChild("Layer27", CubeListBuilder.create().texOffs(150, 0).mirror().addBox(-3.9762F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 82).mirror().addBox(-4.9702F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 81).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 175).mirror().addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 178).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer28 = Layer27.addOrReplaceChild("Layer28", CubeListBuilder.create().texOffs(150, 19).mirror().addBox(-3.9762F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 199).mirror().addBox(-4.9702F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 203).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 180).mirror().addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 181).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer29 = Layer28.addOrReplaceChild("Layer29", CubeListBuilder.create().texOffs(150, 38).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 204).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 205).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 57).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 110).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.6F, -15.8908F, 0.3935F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer30 = Layer29.addOrReplaceChild("Layer30", CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-4.24F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 86).mirror().addBox(-5.7F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 92).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 111).mirror().addBox(8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 113).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.6F, 0.8804F, 0.3935F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer31 = Layer30.addOrReplaceChild("Layer31", CubeListBuilder.create().texOffs(0, 58).mirror().addBox(-4.24F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 98).mirror().addBox(-5.7F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 104).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(138, 111).mirror().addBox(8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(58, 146).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer32 = Layer31.addOrReplaceChild("Layer32", CubeListBuilder.create().texOffs(0, 87).mirror().addBox(-3.656F, 9.9027F, -5.6495F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 134).mirror().addBox(-4.97F, 9.9027F, 6.1765F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 140).mirror().addBox(-4.97F, 9.9027F, -6.9635F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 146).mirror().addBox(8.17F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 148).mirror().addBox(-4.97F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer33 = Layer32.addOrReplaceChild("Layer33", CubeListBuilder.create().texOffs(80, 87).mirror().addBox(-3.0779F, 9.9027F, -5.0713F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(156, 199).mirror().addBox(-4.2473F, 9.9027F, 5.4538F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 202).mirror().addBox(-4.2473F, 9.9027F, -6.2408F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(150, 57).mirror().addBox(7.4473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 146).mirror().addBox(-4.2473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, 0.4363F, 0.0F));

		PartDefinition Layer34 = Layer33.addOrReplaceChild("Layer34", CubeListBuilder.create().texOffs(150, 0).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 82).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 81).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 175).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 178).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer35 = Layer34.addOrReplaceChild("Layer35", CubeListBuilder.create().texOffs(150, 19).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 199).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 203).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 180).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 181).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer36 = Layer35.addOrReplaceChild("Layer36", CubeListBuilder.create().texOffs(150, 38).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 204).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 205).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 57).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 110).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Tendril3 = Layer1.addOrReplaceChild("Tendril3", CubeListBuilder.create().texOffs(0, 0).addBox(-5.16F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(92, 70).addBox(-7.7F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(92, 76).addBox(-7.7F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(92, 0).addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(92, 35).addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.75F, -3.75F, 0.0F, -3.0349F, 0.2903F, 0.4136F));

		PartDefinition Layer37 = Tendril3.addOrReplaceChild("Layer37", CubeListBuilder.create().texOffs(0, 29).addBox(-5.16F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 86).addBox(-7.7F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 92).addBox(-7.7F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 111).addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(0, 113).addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer38 = Layer37.addOrReplaceChild("Layer38", CubeListBuilder.create().texOffs(0, 58).addBox(-5.16F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 98).addBox(-7.7F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 104).addBox(-7.7F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(138, 111).addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(58, 146).addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer39 = Layer38.addOrReplaceChild("Layer39", CubeListBuilder.create().texOffs(0, 87).addBox(-4.744F, -4.0F, -5.256F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 134).addBox(-6.43F, -4.0F, 6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 140).addBox(-6.43F, -4.0F, -6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(116, 146).addBox(-6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(0, 148).addBox(6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer40 = Layer39.addOrReplaceChild("Layer40", CubeListBuilder.create().texOffs(80, 87).addBox(-4.3222F, -4.0F, -4.6778F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(156, 199).addBox(-5.1527F, -4.0F, 5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 202).addBox(-5.1527F, -4.0F, -5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(150, 57).addBox(-5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(168, 146).addBox(5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition Layer41 = Layer40.addOrReplaceChild("Layer41", CubeListBuilder.create().texOffs(150, 0).addBox(-4.0238F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(92, 82).addBox(-5.0298F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 81).addBox(-5.0298F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(168, 175).addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(116, 178).addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer42 = Layer41.addOrReplaceChild("Layer42", CubeListBuilder.create().texOffs(150, 19).addBox(-4.0238F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(202, 199).addBox(-5.0298F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(202, 203).addBox(-5.0298F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 180).addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(40, 181).addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer43 = Layer42.addOrReplaceChild("Layer43", CubeListBuilder.create().texOffs(150, 38).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(0, 204).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(40, 205).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 57).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 110).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.6F, -15.8908F, 0.3935F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer44 = Layer43.addOrReplaceChild("Layer44", CubeListBuilder.create().texOffs(0, 29).addBox(-6.76F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 86).addBox(-9.3F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 92).addBox(-9.3F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 111).addBox(-8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(0, 113).addBox(5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.6F, 0.8804F, 0.3935F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer45 = Layer44.addOrReplaceChild("Layer45", CubeListBuilder.create().texOffs(0, 58).addBox(-6.76F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 98).addBox(-9.3F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 104).addBox(-9.3F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(138, 111).addBox(-8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(58, 146).addBox(5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer46 = Layer45.addOrReplaceChild("Layer46", CubeListBuilder.create().texOffs(0, 87).addBox(-6.344F, 9.9027F, -5.6495F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 134).addBox(-8.03F, 9.9027F, 6.1765F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 140).addBox(-8.03F, 9.9027F, -6.9635F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(116, 146).addBox(-8.17F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(0, 148).addBox(4.97F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer47 = Layer46.addOrReplaceChild("Layer47", CubeListBuilder.create().texOffs(80, 87).addBox(-5.9221F, 9.9027F, -5.0713F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(156, 199).addBox(-6.7527F, 9.9027F, 5.4538F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 202).addBox(-6.7527F, 9.9027F, -6.2408F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(150, 57).addBox(-7.4473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(168, 146).addBox(4.2473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition Layer48 = Layer47.addOrReplaceChild("Layer48", CubeListBuilder.create().texOffs(150, 0).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(92, 82).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 81).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(168, 175).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(116, 178).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer49 = Layer48.addOrReplaceChild("Layer49", CubeListBuilder.create().texOffs(150, 19).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(202, 199).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(202, 203).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 180).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(40, 181).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer50 = Layer49.addOrReplaceChild("Layer50", CubeListBuilder.create().texOffs(150, 38).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(0, 204).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(40, 205).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 57).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 110).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Tendril4 = Layer1.addOrReplaceChild("Tendril4", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5.84F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 70).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 76).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 0).mirror().addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 35).mirror().addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(8.75F, -3.75F, 0.0F, -3.0349F, -0.2903F, -0.4136F));

		PartDefinition Layer51 = Tendril4.addOrReplaceChild("Layer51", CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-5.84F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 86).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 92).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 111).mirror().addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 113).mirror().addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer52 = Layer51.addOrReplaceChild("Layer52", CubeListBuilder.create().texOffs(0, 58).mirror().addBox(-5.84F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 98).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 104).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(138, 111).mirror().addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(58, 146).mirror().addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer53 = Layer52.addOrReplaceChild("Layer53", CubeListBuilder.create().texOffs(0, 87).mirror().addBox(-5.256F, -4.0F, -5.256F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 134).mirror().addBox(-6.57F, -4.0F, 6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 140).mirror().addBox(-6.57F, -4.0F, -6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 146).mirror().addBox(6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 148).mirror().addBox(-6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer54 = Layer53.addOrReplaceChild("Layer54", CubeListBuilder.create().texOffs(80, 87).mirror().addBox(-4.6778F, -4.0F, -4.6778F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(156, 199).mirror().addBox(-5.8473F, -4.0F, 5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 202).mirror().addBox(-5.8473F, -4.0F, -5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(150, 57).mirror().addBox(5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 146).mirror().addBox(-5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, 0.4363F, 0.0F));

		PartDefinition Layer55 = Layer54.addOrReplaceChild("Layer55", CubeListBuilder.create().texOffs(150, 0).mirror().addBox(-3.9762F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 82).mirror().addBox(-4.9702F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 81).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 175).mirror().addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 178).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer56 = Layer55.addOrReplaceChild("Layer56", CubeListBuilder.create().texOffs(150, 19).mirror().addBox(-3.9762F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 199).mirror().addBox(-4.9702F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 203).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 180).mirror().addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 181).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer57 = Layer56.addOrReplaceChild("Layer57", CubeListBuilder.create().texOffs(150, 38).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 204).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 205).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 57).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 110).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.6F, -15.8908F, 0.3935F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer58 = Layer57.addOrReplaceChild("Layer58", CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-4.24F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 86).mirror().addBox(-5.7F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 92).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 111).mirror().addBox(8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 113).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.6F, 0.8804F, 0.3935F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer59 = Layer58.addOrReplaceChild("Layer59", CubeListBuilder.create().texOffs(0, 58).mirror().addBox(-4.24F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 98).mirror().addBox(-5.7F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 104).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(138, 111).mirror().addBox(8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(58, 146).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer60 = Layer59.addOrReplaceChild("Layer60", CubeListBuilder.create().texOffs(0, 87).mirror().addBox(-3.656F, 9.9027F, -5.6495F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 134).mirror().addBox(-4.97F, 9.9027F, 6.1765F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 140).mirror().addBox(-4.97F, 9.9027F, -6.9635F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 146).mirror().addBox(8.17F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 148).mirror().addBox(-4.97F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer61 = Layer60.addOrReplaceChild("Layer61", CubeListBuilder.create().texOffs(80, 87).mirror().addBox(-3.0779F, 9.9027F, -5.0713F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(156, 199).mirror().addBox(-4.2473F, 9.9027F, 5.4538F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 202).mirror().addBox(-4.2473F, 9.9027F, -6.2408F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(150, 57).mirror().addBox(7.4473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 146).mirror().addBox(-4.2473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, 0.4363F, 0.0F));

		PartDefinition Layer62 = Layer61.addOrReplaceChild("Layer62", CubeListBuilder.create().texOffs(150, 0).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 82).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 81).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 175).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 178).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer63 = Layer62.addOrReplaceChild("Layer63", CubeListBuilder.create().texOffs(150, 19).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 199).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 203).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 180).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 181).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer64 = Layer63.addOrReplaceChild("Layer64", CubeListBuilder.create().texOffs(150, 38).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 204).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 205).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 57).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 110).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Tendril7 = Layer1.addOrReplaceChild("Tendril7", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5.84F, -4.0F, -6.16F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 70).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 76).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 0).mirror().addBox(7.3F, -4.0F, -7.7F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 35).mirror().addBox(-7.3F, -4.0F, -7.7F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-0.25F, 2.25F, 4.0F, -0.3964F, -0.0229F, 3.0807F));

		PartDefinition Layer93 = Tendril7.addOrReplaceChild("Layer93", CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-5.84F, -4.0F, -6.16F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 86).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 92).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 111).mirror().addBox(7.3F, -4.0F, -7.7F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 113).mirror().addBox(-7.3F, -4.0F, -7.7F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0039F, 0.2617F, 0.0445F));

		PartDefinition Layer94 = Layer93.addOrReplaceChild("Layer94", CubeListBuilder.create().texOffs(0, 58).mirror().addBox(-5.84F, -4.0F, -6.16F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 98).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 104).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(138, 111).mirror().addBox(7.3F, -4.0F, -7.7F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(58, 146).mirror().addBox(-7.3F, -4.0F, -7.7F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer95 = Layer94.addOrReplaceChild("Layer95", CubeListBuilder.create().texOffs(0, 87).mirror().addBox(-5.256F, -4.0F, -4.744F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 134).mirror().addBox(-6.57F, -4.0F, -6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 140).mirror().addBox(-6.57F, -4.0F, 6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 146).mirror().addBox(6.57F, -4.0F, -6.43F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 148).mirror().addBox(-6.57F, -4.0F, -6.43F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0039F, 0.2617F, 0.0445F));

		PartDefinition Layer96 = Layer95.addOrReplaceChild("Layer96", CubeListBuilder.create().texOffs(80, 87).mirror().addBox(-4.6778F, -4.0F, -4.3222F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(156, 199).mirror().addBox(-5.8473F, -4.0F, -5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 202).mirror().addBox(-5.8473F, -4.0F, 5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(150, 57).mirror().addBox(5.8473F, -4.0F, -6.1527F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 146).mirror().addBox(-5.8473F, -4.0F, -6.1527F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition Layer97 = Layer96.addOrReplaceChild("Layer97", CubeListBuilder.create().texOffs(150, 0).mirror().addBox(-3.9762F, -3.0F, -4.0238F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 82).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 81).mirror().addBox(-4.9702F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 175).mirror().addBox(4.9702F, -3.0F, -5.0298F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 178).mirror().addBox(-4.9702F, -3.0F, -5.0298F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, 0.0039F, 0.2617F, 0.0445F));

		PartDefinition Layer98 = Layer97.addOrReplaceChild("Layer98", CubeListBuilder.create().texOffs(150, 19).mirror().addBox(-3.9762F, -3.0F, -4.0238F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 199).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 203).mirror().addBox(-4.9702F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 180).mirror().addBox(4.9702F, -3.0F, -5.0298F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 181).mirror().addBox(-4.9702F, -3.0F, -5.0298F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, -0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer99 = Layer98.addOrReplaceChild("Layer99", CubeListBuilder.create().texOffs(150, 38).mirror().addBox(-2.3762F, 10.9027F, -3.6303F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 204).mirror().addBox(-3.3702F, 10.9027F, -4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 205).mirror().addBox(-3.3702F, 10.9027F, 5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 57).mirror().addBox(6.5702F, 10.9027F, -4.6363F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 110).mirror().addBox(-3.3702F, 10.9027F, -4.6363F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.6F, -15.8908F, -0.3935F, 0.0039F, 0.2617F, 0.0445F));

		PartDefinition Layer100 = Layer99.addOrReplaceChild("Layer100", CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-4.24F, 9.9027F, -5.7665F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 86).mirror().addBox(-5.7F, 9.9027F, -6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 92).mirror().addBox(-5.7F, 9.9027F, 7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 111).mirror().addBox(8.9F, 9.9027F, -7.3065F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 113).mirror().addBox(-5.7F, 9.9027F, -7.3065F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.6F, 0.8804F, -0.3935F, 0.0039F, 0.2617F, 0.0445F));

		PartDefinition Layer101 = Layer100.addOrReplaceChild("Layer101", CubeListBuilder.create().texOffs(0, 58).mirror().addBox(-4.24F, 9.9027F, -5.7665F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 98).mirror().addBox(-5.7F, 9.9027F, -6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 104).mirror().addBox(-5.7F, 9.9027F, 7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(138, 111).mirror().addBox(8.9F, 9.9027F, -7.3065F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(58, 146).mirror().addBox(-5.7F, 9.9027F, -7.3065F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer102 = Layer101.addOrReplaceChild("Layer102", CubeListBuilder.create().texOffs(0, 87).mirror().addBox(-3.656F, 9.9027F, -4.3505F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 134).mirror().addBox(-4.97F, 9.9027F, -6.1765F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 140).mirror().addBox(-4.97F, 9.9027F, 6.9635F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 146).mirror().addBox(8.17F, 9.9027F, -6.0365F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 148).mirror().addBox(-4.97F, 9.9027F, -6.0365F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0039F, 0.2617F, 0.0445F));

		PartDefinition Layer103 = Layer102.addOrReplaceChild("Layer103", CubeListBuilder.create().texOffs(80, 87).mirror().addBox(-3.0779F, 9.9027F, -3.9287F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(156, 199).mirror().addBox(-4.2473F, 9.9027F, -5.4538F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 202).mirror().addBox(-4.2473F, 9.9027F, 6.2408F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(150, 57).mirror().addBox(7.4473F, 9.9027F, -5.7592F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 146).mirror().addBox(-4.2473F, 9.9027F, -5.7592F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition Layer104 = Layer103.addOrReplaceChild("Layer104", CubeListBuilder.create().texOffs(150, 0).mirror().addBox(-2.3762F, 10.9027F, -3.6303F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 82).mirror().addBox(-3.3702F, 10.9027F, -4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 81).mirror().addBox(-3.3702F, 10.9027F, 5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 175).mirror().addBox(6.5702F, 10.9027F, -4.6363F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 178).mirror().addBox(-3.3702F, 10.9027F, -4.6363F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, 0.0039F, 0.2617F, 0.0445F));

		PartDefinition Layer105 = Layer104.addOrReplaceChild("Layer105", CubeListBuilder.create().texOffs(150, 19).mirror().addBox(-2.3762F, 10.9027F, -3.6303F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 199).mirror().addBox(-3.3702F, 10.9027F, -4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 203).mirror().addBox(-3.3702F, 10.9027F, 5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 180).mirror().addBox(6.5702F, 10.9027F, -4.6363F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 181).mirror().addBox(-3.3702F, 10.9027F, -4.6363F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, -0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer106 = Layer105.addOrReplaceChild("Layer106", CubeListBuilder.create().texOffs(150, 38).mirror().addBox(-2.3762F, 10.9027F, -3.6303F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 204).mirror().addBox(-3.3702F, 10.9027F, -4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 205).mirror().addBox(-3.3702F, 10.9027F, 5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 57).mirror().addBox(6.5702F, 10.9027F, -4.6363F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 110).mirror().addBox(-3.3702F, 10.9027F, -4.6363F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0039F, 0.2617F, 0.0445F));

		PartDefinition Tendril6 = Layer1.addOrReplaceChild("Tendril6", CubeListBuilder.create().texOffs(0, 0).addBox(-5.16F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(92, 70).addBox(-7.7F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(92, 76).addBox(-7.7F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(92, 0).addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(92, 35).addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.25F, 2.25F, -4.0F, 0.3586F, 0.1741F, 2.7151F));

		PartDefinition Layer79 = Tendril6.addOrReplaceChild("Layer79", CubeListBuilder.create().texOffs(0, 29).addBox(-5.16F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 86).addBox(-7.7F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 92).addBox(-7.7F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 111).addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(0, 113).addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer80 = Layer79.addOrReplaceChild("Layer80", CubeListBuilder.create().texOffs(0, 58).addBox(-5.16F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 98).addBox(-7.7F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 104).addBox(-7.7F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(138, 111).addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(58, 146).addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer81 = Layer80.addOrReplaceChild("Layer81", CubeListBuilder.create().texOffs(0, 87).addBox(-4.744F, -4.0F, -5.256F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 134).addBox(-6.43F, -4.0F, 6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 140).addBox(-6.43F, -4.0F, -6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(116, 146).addBox(-6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(0, 148).addBox(6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer82 = Layer81.addOrReplaceChild("Layer82", CubeListBuilder.create().texOffs(80, 87).addBox(-4.3222F, -4.0F, -4.6778F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(156, 199).addBox(-5.1527F, -4.0F, 5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 202).addBox(-5.1527F, -4.0F, -5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(150, 57).addBox(-5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(168, 146).addBox(5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition Layer83 = Layer82.addOrReplaceChild("Layer83", CubeListBuilder.create().texOffs(150, 0).addBox(-4.0238F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(92, 82).addBox(-5.0298F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 81).addBox(-5.0298F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(168, 175).addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(116, 178).addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer84 = Layer83.addOrReplaceChild("Layer84", CubeListBuilder.create().texOffs(150, 19).addBox(-4.0238F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(202, 199).addBox(-5.0298F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(202, 203).addBox(-5.0298F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 180).addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(40, 181).addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer85 = Layer84.addOrReplaceChild("Layer85", CubeListBuilder.create().texOffs(150, 38).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(0, 204).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(40, 205).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 57).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 110).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.6F, -15.8908F, 0.3935F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer86 = Layer85.addOrReplaceChild("Layer86", CubeListBuilder.create().texOffs(0, 29).addBox(-6.76F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 86).addBox(-9.3F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 92).addBox(-9.3F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 111).addBox(-8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(0, 113).addBox(5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.6F, 0.8804F, 0.3935F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer87 = Layer86.addOrReplaceChild("Layer87", CubeListBuilder.create().texOffs(0, 58).addBox(-6.76F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(152, 98).addBox(-9.3F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(152, 104).addBox(-9.3F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(138, 111).addBox(-8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F))
		.texOffs(58, 146).addBox(5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer88 = Layer87.addOrReplaceChild("Layer88", CubeListBuilder.create().texOffs(0, 87).addBox(-6.344F, 9.9027F, -5.6495F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 134).addBox(-8.03F, 9.9027F, 6.1765F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 140).addBox(-8.03F, 9.9027F, -6.9635F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(116, 146).addBox(-8.17F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(0, 148).addBox(4.97F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer89 = Layer88.addOrReplaceChild("Layer89", CubeListBuilder.create().texOffs(80, 87).addBox(-5.9221F, 9.9027F, -5.0713F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(156, 199).addBox(-6.7527F, 9.9027F, 5.4538F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(80, 202).addBox(-6.7527F, 9.9027F, -6.2408F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(150, 57).addBox(-7.4473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(168, 146).addBox(4.2473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, -0.4363F, 0.0F));

		PartDefinition Layer90 = Layer89.addOrReplaceChild("Layer90", CubeListBuilder.create().texOffs(150, 0).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(92, 82).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 81).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(168, 175).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(116, 178).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Layer91 = Layer90.addOrReplaceChild("Layer91", CubeListBuilder.create().texOffs(150, 19).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(202, 199).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(202, 203).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 180).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(40, 181).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, -1.0036F, 0.0F));

		PartDefinition Layer92 = Layer91.addOrReplaceChild("Layer92", CubeListBuilder.create().texOffs(150, 38).addBox(-5.6238F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(0, 204).addBox(-6.6298F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(40, 205).addBox(-6.6298F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(196, 57).addBox(-6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(196, 110).addBox(3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, -0.0039F, 0.2617F, -0.0445F));

		PartDefinition Tendril5 = Layer1.addOrReplaceChild("Tendril5", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5.84F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 70).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 76).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 0).mirror().addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 35).mirror().addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-0.25F, 2.25F, -4.0F, 0.3586F, -0.1741F, -2.7151F));

		PartDefinition Layer65 = Tendril5.addOrReplaceChild("Layer65", CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-5.84F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 86).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 92).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 111).mirror().addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 113).mirror().addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer66 = Layer65.addOrReplaceChild("Layer66", CubeListBuilder.create().texOffs(0, 58).mirror().addBox(-5.84F, -4.0F, -5.84F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 98).mirror().addBox(-7.3F, -4.0F, 7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 104).mirror().addBox(-7.3F, -4.0F, -7.3F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(138, 111).mirror().addBox(7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(58, 146).mirror().addBox(-7.3F, -4.0F, -7.3F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer67 = Layer66.addOrReplaceChild("Layer67", CubeListBuilder.create().texOffs(0, 87).mirror().addBox(-5.256F, -4.0F, -5.256F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 134).mirror().addBox(-6.57F, -4.0F, 6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 140).mirror().addBox(-6.57F, -4.0F, -6.57F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 146).mirror().addBox(6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 148).mirror().addBox(-6.57F, -4.0F, -6.57F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer68 = Layer67.addOrReplaceChild("Layer68", CubeListBuilder.create().texOffs(80, 87).mirror().addBox(-4.6778F, -4.0F, -4.6778F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(156, 199).mirror().addBox(-5.8473F, -4.0F, 5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 202).mirror().addBox(-5.8473F, -4.0F, -5.8473F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(150, 57).mirror().addBox(5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 146).mirror().addBox(-5.8473F, -4.0F, -5.8473F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, 0.4363F, 0.0F));

		PartDefinition Layer69 = Layer68.addOrReplaceChild("Layer69", CubeListBuilder.create().texOffs(150, 0).mirror().addBox(-3.9762F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 82).mirror().addBox(-4.9702F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 81).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 175).mirror().addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 178).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer70 = Layer69.addOrReplaceChild("Layer70", CubeListBuilder.create().texOffs(150, 19).mirror().addBox(-3.9762F, -3.0F, -3.9762F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 199).mirror().addBox(-4.9702F, -3.0F, 4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 203).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 180).mirror().addBox(4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 181).mirror().addBox(-4.9702F, -3.0F, -4.9702F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer71 = Layer70.addOrReplaceChild("Layer71", CubeListBuilder.create().texOffs(150, 38).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 204).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 205).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 57).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 110).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.6F, -15.8908F, 0.3935F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer72 = Layer71.addOrReplaceChild("Layer72", CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-4.24F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 86).mirror().addBox(-5.7F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 92).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 111).mirror().addBox(8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 113).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.6F, 0.8804F, 0.3935F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer73 = Layer72.addOrReplaceChild("Layer73", CubeListBuilder.create().texOffs(0, 58).mirror().addBox(-4.24F, 9.9027F, -6.2335F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 98).mirror().addBox(-5.7F, 9.9027F, 6.9065F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(152, 104).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(138, 111).mirror().addBox(8.9F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(58, 146).mirror().addBox(-5.7F, 9.9027F, -7.6935F, 0.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer74 = Layer73.addOrReplaceChild("Layer74", CubeListBuilder.create().texOffs(0, 87).mirror().addBox(-3.656F, 9.9027F, -5.6495F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 134).mirror().addBox(-4.97F, 9.9027F, 6.1765F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 140).mirror().addBox(-4.97F, 9.9027F, -6.9635F, 13.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 146).mirror().addBox(8.17F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 148).mirror().addBox(-4.97F, 9.9027F, -6.9635F, 0.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.92F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer75 = Layer74.addOrReplaceChild("Layer75", CubeListBuilder.create().texOffs(80, 87).mirror().addBox(-3.0779F, 9.9027F, -5.0713F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(156, 199).mirror().addBox(-4.2473F, 9.9027F, 5.4538F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(80, 202).mirror().addBox(-4.2473F, 9.9027F, -6.2408F, 11.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(150, 57).mirror().addBox(7.4473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 146).mirror().addBox(-4.2473F, 9.9027F, -6.2408F, 0.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.628F, 0.0F, 0.0F, 0.4363F, 0.0F));

		PartDefinition Layer76 = Layer75.addOrReplaceChild("Layer76", CubeListBuilder.create().texOffs(150, 0).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(92, 82).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 81).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(168, 175).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(116, 178).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -2.3389F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		PartDefinition Layer77 = Layer76.addOrReplaceChild("Layer77", CubeListBuilder.create().texOffs(150, 19).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 199).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(202, 203).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 180).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 181).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, 0.0873F, 1.0036F, 0.0F));

		PartDefinition Layer78 = Layer77.addOrReplaceChild("Layer78", CubeListBuilder.create().texOffs(150, 38).mirror().addBox(-2.3762F, 10.9027F, -4.3697F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 204).mirror().addBox(-3.3702F, 10.9027F, 4.5767F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(40, 205).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 57).mirror().addBox(6.5702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(196, 110).mirror().addBox(-3.3702F, 10.9027F, -5.3637F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -1.9881F, 0.0F, -0.0039F, -0.2617F, 0.0445F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public void setupAnim(BloodElemental entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        animationTime = ageInTicks;
        visibleTendrils = entity.tendrils();
        Layer1.yRot = ageInTicks * (entity.phaseTwo() ? 0.055F : 0.032F);
        Layer1.xRot = (float)Math.sin(ageInTicks * 0.045F) * 0.035F;
        Layer1.zRot = entity.rolling() ? (float)Math.sin(ageInTicks * 0.55F) * 0.58F
            : (float)Math.cos(ageInTicks * 0.04F) * 0.025F;
        float swell = 0;
        if (entity.bubbleTicks() > 0) {
            float t = 1.0F - entity.bubbleTicks() / 40.0F;
            swell = Math.max(swell, (float)Math.sin(t * Math.PI) * .23F);
        }
        if (entity.mistState() == 1) {
            float t = 1.0F - entity.mistTicks() / 50.0F;
            swell = Math.max(swell, (float)Math.sin(t * Math.PI) * .18F);
        }
        Layer1.xScale = Layer1.yScale = Layer1.zScale = 1.0F + swell;
        // Use one articulated Blockbench tendril as a template and fan it into ten limbs.
        // This keeps the model's irregular segmented style while matching the boss's ten-part health.
        Tendril.visible = false;
        Tendril2.visible = false;
        Tendril3.visible = false;
        Tendril4.visible = false;
        Tendril5.visible = false;
        Tendril6.visible = false;
        Tendril7.visible = false;
        float phase = ageInTicks * 0.075F;
        float lash = Math.max(0.0F, 1.0F - (entity.tickCount - entity.lashAnimation()) / 8.0F);
        Tendril.xRot = (float)Math.sin(phase) * 0.11F;
        Tendril.yRot = (float)Math.cos(phase * 0.7F) * 0.12F;
        Tendril.zRot = (float)Math.sin(phase * 0.55F) * 0.14F + lash * 0.35F;
    }

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int packedColor) {
		Layer1.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
		if (visibleTendrils <= 0) return;
		poseStack.pushPose();
		Layer1.translateAndRotate(poseStack);
		poseStack.scale(Layer1.xScale, Layer1.yScale, Layer1.zScale);
		Tendril.visible = true;
		for (int i = 0; i < visibleTendrils; i++) {
			poseStack.pushPose();
			poseStack.mulPose(Axis.YP.rotationDegrees(i * 36.0F));
			float sway = (float)Math.sin(animationTime * 0.08F + i * 0.8F) * 0.08F;
			Tendril.zRot += sway;
			Tendril.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
			Tendril.zRot -= sway;
			poseStack.popPose();
		}
		Tendril.visible = false;
		poseStack.popPose();
	}
}
