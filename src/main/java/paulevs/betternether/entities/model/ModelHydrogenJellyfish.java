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

			// 高版本腿部十字装饰面
			ModelRenderer leg1Detail = new ModelRenderer(this, 97, 46);
			leg1Detail.setRotationPoint(0.0F, 0.0F, 0.0F);
			leg1Detail.rotateAngleY = angle;
			leg1Detail.addBox(-8.0F, 0.0F, 0.0F, 16, 14, 0);
			leg1Detail.setTextureOffset(97, 30);
			leg1Detail.addBox(0.0F, 0.0F, -8.0F, 0, 14, 16);
			leg1.addChild(leg1Detail);

			ModelRenderer leg2Detail = new ModelRenderer(this, 98, 60);
			leg2Detail.setRotationPoint(0.0F, 0.0F, 0.0F);
			leg2Detail.rotateAngleY = (float) Math.toRadians(45.0D);
			leg2Detail.addBox(-7.0F, -24.0F, 0.0F, 14, 28, 0);
			leg2Detail.setTextureOffset(98, 48);
			leg2Detail.addBox(0.0F, -24.0F, -7.0F, 0, 28, 14);
			leg2.addChild(leg2Detail);

			ModelRenderer leg3Detail = new ModelRenderer(this, 99, 88);
			leg3Detail.setRotationPoint(0.0F, 0.0F, 0.0F);
			leg3Detail.rotateAngleY = (float) Math.toRadians(45.0D);
			leg3Detail.addBox(-6.0F, -28.0F, 0.0F, 12, 32, 0);
			leg3Detail.setTextureOffset(99, 76);
			leg3Detail.addBox(0.0F, -28.0F, -6.0F, 0, 32, 12);
			leg3.addChild(leg3Detail);

			float wx = (float) Math.sin(angle);
			float wz = (float) Math.cos(angle);
			wx = Math.signum(wx) * (float) Math.pow(Math.abs(wx), 0.25F);
			wz = Math.signum(wz) * (float) Math.pow(Math.abs(wz), 0.25F);
			wx *= 12.0F;
			wz *= 12.0F;

			ModelRenderer wing = new ModelRenderer(this, 60, 4);
			wing.setRotationPoint(wx, 12.0F - (i & 1) * 6.0F, wz);
			wing.rotateAngleY = angle;
			wing.addBox(-12.0F, 0.0F, 0.0F, 24, 0, 24);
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
		double time = ageInTicks * 0.03D;
		this.body.setRotationPoint(0.0F, (float) Math.sin(time) * 8.0F - 42.0F, 0.0F);

		double sin1 = Math.sin(time);
		double sin2 = Math.sin(time + Math.PI * 0.5D);
		for (int i = 0; i < 8; i++)
		{
			double sinIn = (i & 1) == 0 ? sin1 : sin2;
			double rot = 10.0D + ((i + 1) & 1) * 10.0D;
			sinIn *= 10.0D;
			this.legs1[i].rotateAngleX = (float) Math.toRadians(rot + sinIn + 10.0D);
			this.legs2[i].rotateAngleX = (float) Math.toRadians(180.0D - rot + sinIn + 5.0D);
			this.legs3[i].rotateAngleX = (float) Math.toRadians(sinIn);
		}

		time = System.currentTimeMillis() * 0.0006D;
		sin1 = Math.sin(time);
		sin2 = Math.sin(time + Math.PI * 0.5D);
		for (int i = 0; i < 8; i++)
		{
			double sinIn = (i & 1) == 0 ? sin1 : sin2;
			this.wings[i].rotateAngleX = (float) Math.toRadians(sinIn * 20.0D - 20.0D);
		}
	}
}
