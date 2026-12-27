package paulevs.betternether.entities.model;

import java.util.Random;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public class ModelJungleSkeleton extends ModelBiped
{
	private final ModelRenderer[] leaves = new ModelRenderer[8];
	private final Random rand = new Random(1234L);

	public ModelJungleSkeleton()
	{
		super();
		for (int i = 0; i < 8; i++)
		{
			ModelRenderer leaf = new ModelRenderer(this, 24, 0);
			double angle = i * Math.PI * 2.0D / 8.0D;
			leaf.setRotationPoint((float) -Math.sin(angle), -8.0F, (float) -Math.cos(angle));
			leaf.addBox(-3.0F, -8.0F, 0.0F, 6, 8, 0);
			leaf.rotateAngleX = -0.4F + rand.nextFloat() * 0.8F;
			leaf.rotateAngleY = (float) angle;
			this.bipedHead.addChild(leaf);
			this.leaves[i] = leaf;
		}
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn)
	{
		super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor, entityIn);
		for (int i = 0; i < 8; i++)
		{
			this.leaves[i].rotateAngleX = MathHelper.cos(ageInTicks * 0.08F + i) * 0.2F - 0.2F;
		}
	}
}
