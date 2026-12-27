package paulevs.betternether.entities.render;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import paulevs.betternether.entities.EntityFirefly;
import paulevs.betternether.entities.EntityFlyingPig;
import paulevs.betternether.entities.EntityHydrogenJellyfish;
import paulevs.betternether.entities.EntityJungleSkeleton;
import paulevs.betternether.entities.EntityNaga;
import paulevs.betternether.entities.EntityNagaProjectile;
import paulevs.betternether.entities.EntitySkull;

public class EntityRenderRegister
{
	public static void register()
	{
		RenderingRegistry.registerEntityRenderingHandler(EntityFirefly.class, new IRenderFactory<EntityFirefly>()
		{
			@Override
			public Render<? super EntityFirefly> createRenderFor(RenderManager manager)
			{
				return new RenderFirefly(manager);
			}
		});
		RenderingRegistry.registerEntityRenderingHandler(EntityFlyingPig.class, new IRenderFactory<EntityFlyingPig>()
		{
			@Override
			public Render<? super EntityFlyingPig> createRenderFor(RenderManager manager)
			{
				return new RenderFlyingPig(manager);
			}
		});
		RenderingRegistry.registerEntityRenderingHandler(EntityHydrogenJellyfish.class, new IRenderFactory<EntityHydrogenJellyfish>()
		{
			@Override
			public Render<? super EntityHydrogenJellyfish> createRenderFor(RenderManager manager)
			{
				return new RenderHydrogenJellyfish(manager);
			}
		});
		RenderingRegistry.registerEntityRenderingHandler(EntityJungleSkeleton.class, new IRenderFactory<EntityJungleSkeleton>()
		{
			@Override
			public Render<? super EntityJungleSkeleton> createRenderFor(RenderManager manager)
			{
				return new RenderJungleSkeleton(manager);
			}
		});
		RenderingRegistry.registerEntityRenderingHandler(EntityNaga.class, new IRenderFactory<EntityNaga>()
		{
			@Override
			public Render<? super EntityNaga> createRenderFor(RenderManager manager)
			{
				return new RenderNaga(manager);
			}
		});
		RenderingRegistry.registerEntityRenderingHandler(EntitySkull.class, new IRenderFactory<EntitySkull>()
		{
			@Override
			public Render<? super EntitySkull> createRenderFor(RenderManager manager)
			{
				return new RenderSkull(manager);
			}
		});
		RenderingRegistry.registerEntityRenderingHandler(EntityNagaProjectile.class, new IRenderFactory<EntityNagaProjectile>()
		{
			@Override
			public Render<? super EntityNagaProjectile> createRenderFor(RenderManager manager)
			{
				return new RenderNagaProjectile(manager);
			}
		});
		RenderingRegistry.registerEntityRenderingHandler(paulevs.betternether.entities.EntitySeat.class, new IRenderFactory<paulevs.betternether.entities.EntitySeat>()
		{
			@Override
			public Render<? super paulevs.betternether.entities.EntitySeat> createRenderFor(RenderManager manager)
			{
				return new RenderSeat(manager);
			}
		});
	}
}
