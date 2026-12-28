package paulevs.betternether.entities.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.entities.EntityFlyingPig;
import paulevs.betternether.entities.model.ModelFlyingPig;

public class RenderFlyingPig extends RenderLiving<EntityFlyingPig>
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("betternether", "textures/entity/flying_pig.png");
	private static final ResourceLocation TEXTURE_WARTED = new ResourceLocation("betternether", "textures/entity/flying_pig_warted.png");

	public RenderFlyingPig(RenderManager rendermanagerIn)
	{
		super(rendermanagerIn, new ModelFlyingPig(), 0.6F);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityFlyingPig entity)
	{
		return entity.isWarted() ? TEXTURE_WARTED : TEXTURE;
	}
}
