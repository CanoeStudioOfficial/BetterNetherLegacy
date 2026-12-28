package paulevs.betternether.entities.model;

import java.util.Random;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

/**
 * 对应高版本 ModelJungleSkeleton：在原版骷髅模型头部添加 4 片固定角度的树叶。
 */
public class ModelJungleSkeleton extends ModelBiped
{
	private static final float ANGLE45 = (float) Math.PI * 0.25F;
	private static final float ANGLE90 = (float) Math.PI * 0.5F;
	private static final float BOUND_MIN = ANGLE90 * 2F / 3F;
	private static final float BOUND_MAX = ANGLE90 * 4F / 5F;

	public ModelJungleSkeleton()
	{
		super();
		Random random = new Random(130520220100L);
		for (int i = 0; i < 4; i++)
		{
			float angle = ANGLE45 + (i / 4F) * (float) (Math.PI * 2.0D);
			ModelRenderer leaf = new ModelRenderer(this, 24, 0);
			leaf.setRotationPoint((float) -Math.sin(angle), -8.0F, (float) -Math.cos(angle));
			leaf.addBox(-3.0F, -8.0F, 0.0F, 6, 8, 0);
			leaf.rotateAngleX = BOUND_MIN + random.nextFloat() * (BOUND_MAX - BOUND_MIN);
			leaf.rotateAngleY = angle;
			this.bipedHead.addChild(leaf);
		}
	}
}
