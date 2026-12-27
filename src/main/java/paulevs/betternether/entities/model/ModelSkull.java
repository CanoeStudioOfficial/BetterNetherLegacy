package paulevs.betternether.entities.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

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
		this.head.rotateAngleY = netHeadYaw * 0.017453292F;
		this.head.rotateAngleX = headPitch * 0.017453292F;
		this.head.rotationPointY = 20.0F + (float) Math.sin(ageInTicks * 0.1F) * 1.5F;
	}
}
