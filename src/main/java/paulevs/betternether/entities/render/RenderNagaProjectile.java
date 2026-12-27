package paulevs.betternether.entities.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.init.Items;
import paulevs.betternether.entities.EntityNagaProjectile;

public class RenderNagaProjectile extends RenderSnowball<EntityNagaProjectile>
{
	public RenderNagaProjectile(RenderManager renderManagerIn)
	{
		super(renderManagerIn, Items.FIRE_CHARGE, Minecraft.getMinecraft().getRenderItem());
	}
}
