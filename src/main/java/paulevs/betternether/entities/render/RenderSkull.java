package paulevs.betternether.entities.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.entities.EntitySkull;
import paulevs.betternether.entities.model.ModelSkull;

public class RenderSkull extends RenderLiving<EntitySkull>
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("betternether", "textures/entity/skull.png");

	public RenderSkull(RenderManager rendermanagerIn)
	{
		super(rendermanagerIn, new ModelSkull(), 0.25F);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntitySkull entity)
	{
		return TEXTURE;
	}
}
