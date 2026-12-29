package paulevs.betternether.proxy;

import com.canoestudio.retrofuturecore.wood.client.WoodSignRenderer;
import com.canoestudio.retrofuturetrailsandtales.hangingsign.TileHangingSign;
import com.canoestudio.retrofuturetrailsandtales.hangingsign.client.HangingSignRenderer;
import com.canoestudio.retrofuturetrickytrials.shelf.TileEntityShelf;
import com.canoestudio.retrofuturetrickytrials.shelf.client.RenderShelf;

import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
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
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBHSign.class, new WoodSignRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBHChest.class, new EmptyTileEntityRenderer());
	}

	@Override
	public void init(FMLInitializationEvent event)
	{
		super.init(event);
		ClientRegistry.bindTileEntitySpecialRenderer(TileHangingSign.class, new HangingSignRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityShelf.class, new RenderShelf());
		BlocksRegister.registerRender();
		BuildingBlocksRegister.registerRender();
		WoodsBlocksRegister.registerRender();
		DecorBlocksRegister.registerRender();
		PlantsBlocksRegister.registerRender();
		QuartzGlassBlocksRegister.registerRender();
		RoofsBlocksRegister.registerRender();
		FunctionalBlocksRegister.registerRender();
		FurnitureBlocksRegister.registerRender();
		VinesPlantsBlocksRegister.registerRender();
		StructuresBlocksRegister.registerRender();
		StalagnateWartBlocksRegister.registerRender();
		EquipmentRegister.registerRender();
		BoatsRegister.registerRender();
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