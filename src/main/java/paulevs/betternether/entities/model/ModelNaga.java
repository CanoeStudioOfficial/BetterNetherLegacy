package paulevs.betternether.entities.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public class ModelNaga extends ModelBase
{
	private final ModelRenderer head;
	private final ModelRenderer body;
	private final ModelRenderer[] tail = new ModelRenderer[4];
	private final ModelRenderer[] spikes = new ModelRenderer[2];

	public ModelNaga()
	{
		this.textureWidth = 64;
		this.textureHeight = 64;

		this.head = new ModelRenderer(this, 0, 0);
		this.head.setRotationPoint(0.0F, -9.0F, 0.0F);
		this.head.addBox(-5.0F, -10.0F, -7.0F, 10, 10, 10);

		this.body = new ModelRenderer(this, 40, 0);
		this.body.setRotationPoint(0.0F, -10.0F, 0.0F);
		this.body.addBox(-2.0F, 0.0F, -1.0F, 4, 20, 2);
		this.body.setTextureOffset(0, 20);
		this.body.addBox(-5.0F, 3.0F, -6.0F, 10, 16, 6);

		this.spikes[0] = new ModelRenderer(this, 33, 25);
		this.spikes[0].addBox(0.0F, 0.0F, 0.0F, 10, 18, 0);
		this.spikes[0].rotateAngleY = (float) Math.toRadians(-40.0D);
		this.body.addChild(this.spikes[0]);

		this.spikes[1] = new ModelRenderer(this, 33, 25);
		this.spikes[1].addBox(0.0F, 0.0F, 0.0F, 10, 18, 0);
		this.spikes[1].rotateAngleY = (float) Math.toRadians(-140.0D);
		this.body.addChild(this.spikes[1]);

		ModelRenderer parent = this.body;
		for (int i = 0; i < 4; i++)
		{
			int height = (4 - i) * 4 / 4;
			int width = (4 - i) * 4 / 4;
			ModelRenderer segment = new ModelRenderer(this, 40, 0);
			segment.addBox(-height * 0.5F, 0.0F, -width * 0.5F, height, 20, width);
			segment.setRotationPoint(0.0F, i == 0 ? 19.0F : 19.0F, 0.0F);
			parent.addChild(segment);
			this.tail[i] = segment;
			parent = segment;
		}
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
		this.body.rotateAngleY = MathHelper.sin(ageInTicks * 0.08F) * 0.15F;
		for (int i = 0; i < 4; i++)
		{
			this.tail[i].rotateAngleY = MathHelper.sin(ageInTicks * 0.1F - i * 0.6F) * 0.25F;
			this.tail[i].rotateAngleX = MathHelper.cos(ageInTicks * 0.07F - i * 0.5F) * 0.12F;
		}
	}
}
