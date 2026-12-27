package paulevs.betternether.entities.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.entities.EntityNaga;
import paulevs.betternether.entities.model.ModelNaga;

public class RenderNaga extends RenderLiving<EntityNaga>
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("betternether", "textures/entity/naga.png");

	public RenderNaga(RenderManager rendermanagerIn)
	{
		super(rendermanagerIn, new ModelNaga(), 0.7F);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityNaga entity)
	{
		return TEXTURE;
	}

}
