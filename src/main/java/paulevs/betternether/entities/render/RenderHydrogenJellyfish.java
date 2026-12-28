package paulevs.betternether.entities.render;

import net.minecraft.client.renderer.GlStateManager;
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
		super(rendermanagerIn, new ModelHydrogenJellyfish(), 1.0F);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityHydrogenJellyfish entity)
	{
		return TEXTURE;
	}

	@Override
	public void doRender(EntityHydrogenJellyfish entity, double x, double y, double z, float entityYaw, float partialTicks)
	{
		// 高版本 RenderHydrogenJellyfish 固定 15 级方块光照，这里用关闭光照达到全亮效果。
		GlStateManager.disableLighting();
		super.doRender(entity, x, y, z, entityYaw, partialTicks);
		GlStateManager.enableLighting();
	}
}
