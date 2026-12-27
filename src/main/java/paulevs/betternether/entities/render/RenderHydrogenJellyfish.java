package paulevs.betternether.entities.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.entities.EntityHydrogenJellyfish;
import paulevs.betternether.entities.model.ModelHydrogenJellyfish;

public class RenderHydrogenJellyfish extends RenderLiving<EntityHydrogenJellyfish>
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("betternether", "textures/entity/jellyfish.png");

	public RenderHydrogenJellyfish(RenderManager rendermanagerIn)
	{
		super(rendermanagerIn, new ModelHydrogenJellyfish(), 0.5F);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityHydrogenJellyfish entity)
	{
		return TEXTURE;
	}
}
