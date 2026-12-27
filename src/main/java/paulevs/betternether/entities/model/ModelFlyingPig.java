package paulevs.betternether.entities.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public class ModelFlyingPig extends ModelBase
{
	private final ModelRenderer head;
	private final ModelRenderer body;
	private final ModelRenderer rightWing;
	private final ModelRenderer rightWingTip;
	private final ModelRenderer leftWing;
	private final ModelRenderer leftWingTip;
	private final ModelRenderer tail;
	private final ModelRenderer legA;
	private final ModelRenderer legB;

	public ModelFlyingPig()
	{
		this.textureWidth = 128;
		this.textureHeight = 64;

		this.head = new ModelRenderer(this, 0, 0);
		this.head.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
		this.head.setRotationPoint(0.0F, 0.0F, 0.0F);

		ModelRenderer earLeft = new ModelRenderer(this, 32, 4);
		earLeft.setRotationPoint(-7.0F, -7.0F, -2.0F);
		earLeft.addBox(0.0F, 0.0F, 0.0F, 5, 5, 1);
		this.head.addChild(earLeft);

		ModelRenderer earRight = new ModelRenderer(this, 32, 4);
		earRight.setRotationPoint(2.0F, -7.0F, -2.0F);
		earRight.mirror = true;
		earRight.addBox(0.0F, 0.0F, 0.0F, 5, 5, 1);
		this.head.addChild(earRight);

		ModelRenderer nose = new ModelRenderer(this, 32, 0);
		nose.setRotationPoint(-2.0F, -1.0F, -5.0F);
		nose.addBox(0.0F, 0.0F, 0.0F, 4, 3, 1);
		this.head.addChild(nose);

		this.body = new ModelRenderer(this, 0, 16);
		this.body.addBox(-5.0F, 3.0F, -4.0F, 10, 14, 8);

		this.rightWing = new ModelRenderer(this, 36, 10);
		this.rightWing.setRotationPoint(5.0F, 2.5F, 0.0F);
		this.rightWing.addBox(0.0F, 0.0F, 0.0F, 16, 16, 0);
		this.body.addChild(this.rightWing);

		this.rightWingTip = new ModelRenderer(this, 36, 26);
		this.rightWingTip.setRotationPoint(16.0F, 0.0F, 0.0F);
		this.rightWingTip.addBox(0.0F, 0.0F, 0.0F, 16, 16, 0);
		this.rightWing.addChild(this.rightWingTip);

		this.leftWing = new ModelRenderer(this, 36, 10);
		this.leftWing.mirror = true;
		this.leftWing.setRotationPoint(-5.0F, 2.5F, 0.0F);
		this.leftWing.addBox(-16.0F, 0.0F, 0.0F, 16, 16, 0);
		this.body.addChild(this.leftWing);

		this.leftWingTip = new ModelRenderer(this, 36, 26);
		this.leftWingTip.mirror = true;
		this.leftWingTip.setRotationPoint(-16.0F, 0.0F, 0.0F);
		this.leftWingTip.addBox(-16.0F, 0.0F, 0.0F, 16, 16, 0);
		this.leftWing.addChild(this.leftWingTip);

		this.tail = new ModelRenderer(this, 0, 40);
		this.tail.setRotationPoint(0.0F, 17.0F, 0.0F);
		this.tail.addBox(-4.0F, 0.0F, 0.0F, 8, 8, 0);
		this.body.addChild(this.tail);

		this.legA = new ModelRenderer(this, 0, 48);
		this.legA.setRotationPoint(1.5F, 15.0F, -4.0F);
		this.legA.addBox(0.0F, 0.0F, 0.0F, 3, 6, 3);
		this.body.addChild(this.legA);

		this.legB = new ModelRenderer(this, 0, 48);
		this.legB.setRotationPoint(-4.5F, 15.0F, -4.0F);
		this.legB.addBox(0.0F, 0.0F, 0.0F, 3, 6, 3);
		this.body.addChild(this.legB);
	}

	@Override
	public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale)
	{
		this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);
		this.head.render(scale);
		this.body.render(scale);
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn)
	{
		this.head.rotateAngleY = netHeadYaw * 0.017453292F;
		this.head.rotateAngleX = headPitch * 0.017453292F;
		float flap = MathHelper.cos(ageInTicks * 0.5F) * 0.5F;
		this.rightWing.rotateAngleZ = flap;
		this.leftWing.rotateAngleZ = -flap;
		this.rightWingTip.rotateAngleZ = flap * 0.8F;
		this.leftWingTip.rotateAngleZ = -flap * 0.8F;
		this.tail.rotateAngleX = MathHelper.cos(ageInTicks * 0.3F) * 0.15F;
		this.legA.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * limbSwingAmount * 0.5F;
		this.legB.rotateAngleX = -MathHelper.cos(limbSwing * 0.6662F) * limbSwingAmount * 0.5F;
	}
}
