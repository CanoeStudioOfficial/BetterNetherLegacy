package paulevs.betternether.proxy;

import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import paulevs.betternether.BetterNether;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.BuildingBlocksRegister;
import paulevs.betternether.blocks.DecorBlocksRegister;
import paulevs.betternether.blocks.FunctionalBlocksRegister;
import paulevs.betternether.blocks.FurnitureBlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.QuartzGlassBlocksRegister;
import paulevs.betternether.blocks.RoofsBlocksRegister;
import paulevs.betternether.blocks.StructuresBlocksRegister;
import paulevs.betternether.blocks.StalagnateWartBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.blocks.WoodsBlocksRegister;
import paulevs.betternether.client.EmptyTileEntityRenderer;
import paulevs.betternether.client.BHSignRenderer;
import paulevs.betternether.client.RetroFutureClientCompat;
import paulevs.betternether.client.particle.ObsidianParticleSprites;
import paulevs.betternether.entities.render.EntityRenderRegister;
import paulevs.betternether.items.ItemsRegister;
import paulevs.betternether.items.BoatsRegister;
import paulevs.betternether.items.EquipmentRegister;
import paulevs.betternether.tileentities.TileEntityBHChest;
import paulevs.betternether.tileentities.TileEntityBHSign;

public class ClientProxy extends CommonProxy
{
	@Override
	public void preInit(FMLPreInitializationEvent event)
	{
		super.preInit(event);
		MinecraftForge.EVENT_BUS.register(ObsidianParticleSprites.class);
		MinecraftForge.EVENT_BUS.register(FunctionalBlocksRegister.class);
		MinecraftForge.EVENT_BUS.register(EquipmentRegister.class);
		EntityRenderRegister.register();
		if (BetterNether.hasRetroFuture())
		{
			RetroFutureClientCompat.registerCore();
		}
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBHChest.class, new EmptyTileEntityRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBHSign.class, new BHSignRenderer());
	}

	@Override
	public void init(FMLInitializationEvent event)
	{
		super.init(event);
		if (BetterNether.hasRetroFuture())
		{
			RetroFutureClientCompat.registerModules();
		}
		BlocksRegister.registerRender();
		BuildingBlocksRegister.registerRender();
		if (paulevs.betternether.compat.ModernCompat.hasModernProvider())
		{
			WoodsBlocksRegister.registerRender();
		}
		DecorBlocksRegister.registerRender();
		PlantsBlocksRegister.registerRender();
		QuartzGlassBlocksRegister.registerRender();
		RoofsBlocksRegister.registerRender();
		FunctionalBlocksRegister.registerRender();
		if (paulevs.betternether.compat.ModernCompat.hasFurnitureProvider())
		{
			FurnitureBlocksRegister.registerRender();
		}
		if (paulevs.betternether.compat.ModernCompat.hasModernProvider())
		{
			StalagnateWartBlocksRegister.registerRender();
		}
		if (BetterNether.hasRetroFuture())
		{
			BoatsRegister.registerRender();
		}
		else if (paulevs.betternether.compat.ModernCompat.isFarmerFutureDelight())
		{
			paulevs.betternether.items.BoatsFFDRegister.registerRender();
		}
		VinesPlantsBlocksRegister.registerRender();
		StructuresBlocksRegister.registerRender();
		EquipmentRegister.registerRender();
		ItemsRegister.registerRender();
		//EntityRenderRegister.register();
	}

	@Override
	public void postInit(FMLPostInitializationEvent event)
	{
		super.postInit(event);
	}

	@Override
	public void spawnObsidianDrip(World world, double x, double y, double z, int variant)
	{
		ObsidianParticleSprites.spawnHang(world, x, y, z, variant);
	}
}