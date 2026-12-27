package paulevs.betternether.entities.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public class ModelHydrogenJellyfish extends ModelBase
{
	private final ModelRenderer body;
	private final ModelRenderer bodyTop;
	private final ModelRenderer[] legs1 = new ModelRenderer[8];
	private final ModelRenderer[] legs2 = new ModelRenderer[8];
	private final ModelRenderer[] legs3 = new ModelRenderer[8];
	private final ModelRenderer[] wings = new ModelRenderer[8];

	public ModelHydrogenJellyfish()
	{
		this.textureWidth = 128;
		this.textureHeight = 128;
		this.body = new ModelRenderer(this, 0, 0);
		this.body.setRotationPoint(0.0F, -48.0F, 0.0F);
		this.body.addBox(-14.0F, 0.0F, -14.0F, 28, 18, 28);

		this.bodyTop = new ModelRenderer(this, 0, 46);
		this.bodyTop.setRotationPoint(0.0F, -6.0F, 0.0F);
		this.bodyTop.addBox(-10.0F, 0.0F, -10.0F, 20, 6, 20);
		this.body.addChild(this.bodyTop);

		for (int i = 0; i < 8; i++)
		{
			float angle = (float) (i * Math.PI * 2 / 8);
			float x = (float) Math.sin(angle) * 10.0F;
			float z = (float) Math.cos(angle) * 10.0F;

			ModelRenderer leg1 = new ModelRenderer(this, 60, 46);
			leg1.setRotationPoint(x, 18.0F, z);
			leg1.rotateAngleY = angle;
			leg1.addBox(-3.0F, 0.0F, -3.0F, 6, 14, 6);
			this.body.addChild(leg1);
			this.legs1[i] = leg1;

			ModelRenderer leg2 = new ModelRenderer(this, 0, 72);
			leg2.setRotationPoint(0.0F, 14.0F, 0.0F);
			leg2.addBox(-2.0F, -24.0F, -2.0F, 4, 28, 4);
			leg1.addChild(leg2);
			this.legs2[i] = leg2;

			ModelRenderer leg3 = new ModelRenderer(this, 16, 72);
			leg3.setRotationPoint(0.0F, -28.0F, 0.0F);
			leg3.addBox(-1.0F, -24.0F, -1.0F, 2, 28, 2);
			leg2.addChild(leg3);
			this.legs3[i] = leg3;

			ModelRenderer wing = new ModelRenderer(this, 60, 4);
			wing.setRotationPoint((float) Math.sin(angle) * 12.0F, 2.0F, (float) Math.cos(angle) * 12.0F);
			wing.rotateAngleY = angle;
			wing.addBox(-8.0F, 0.0F, -8.0F, 16, 16, 0);
			this.body.addChild(wing);
			this.wings[i] = wing;
		}
	}

	@Override
	public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale)
	{
		this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);
		this.body.render(scale);
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn)
	{
		this.body.rotationPointY = -48.0F + MathHelper.sin(ageInTicks * 0.08F) * 2.0F;
		this.body.rotateAngleY = netHeadYaw * 0.017453292F * 0.5F;
		for (int i = 0; i < 8; i++)
		{
			float sway = MathHelper.sin(ageInTicks * 0.12F + i) * 0.25F;
			this.legs1[i].rotateAngleX = sway;
			this.legs2[i].rotateAngleX = sway * 0.8F;
			this.legs3[i].rotateAngleX = sway * 0.6F;
			this.wings[i].rotateAngleX = MathHelper.cos(ageInTicks * 0.15F + i) * 0.2F;
		}
	}
}
