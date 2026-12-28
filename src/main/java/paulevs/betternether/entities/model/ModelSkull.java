package paulevs.betternether.entities.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/**
 * 1.12.2 移植高版本 ModelSkull：包含游动时的俯仰插值动画。
 */
public class ModelSkull extends ModelBase
{
	private final ModelRenderer head;

	public ModelSkull()
	{
		this.textureWidth = 32;
		this.textureHeight = 16;
		this.head = new ModelRenderer(this, 0, 0);
		this.head.setRotationPoint(0.0F, 20.0F, 0.0F);
		this.head.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
	}

	@Override
	public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale)
	{
		this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);
		this.head.render(scale);
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn)
	{
		float pitch = entityIn != null && entityIn.isInWater() ? 1.0F : 0.0F;
		this.head.rotateAngleY = netHeadYaw * 0.017453292F;
		if (pitch > 0.0F)
		{
			this.head.rotateAngleX = this.lerpAngle(this.head.rotateAngleX, headPitch * 0.017453292F, pitch);
		}
		else
		{
			this.head.rotateAngleX = headPitch * 0.017453292F;
		}
	}

	private float lerpAngle(float from, float to, float position)
	{
		float angle = (to - from) % 6.2831855F;
		if (angle < -3.1415927F)
		{
			angle += 6.2831855F;
		}
		if (angle >= 3.1415927F)
		{
			angle -= 6.2831855F;
		}
		return from + position * angle;
	}
}
