package paulevs.betternether.entities.render;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.entities.EntityJungleSkeleton;
import paulevs.betternether.entities.model.ModelJungleSkeleton;

public class RenderJungleSkeleton extends RenderLiving<EntityJungleSkeleton>
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("betternether", "textures/entity/jungle_skeleton.png");

	public RenderJungleSkeleton(RenderManager rendermanagerIn)
	{
		super(rendermanagerIn, new ModelJungleSkeleton(), 0.5F);
		this.addLayer(new LayerHeldItem(this));
		this.addLayer(new LayerBipedArmor(this));
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityJungleSkeleton entity)
	{
		return TEXTURE;
	}
}
