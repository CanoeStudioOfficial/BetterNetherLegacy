package paulevs.betternether.events;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockNetherrack;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.ServerCommandManager;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import paulevs.betternether.blocks.BlockBrownLargeMushroom;
import paulevs.betternether.blocks.BlockNetherMycelium;
import paulevs.betternether.blocks.BlockRedLargeMushroom;
import paulevs.betternether.blocks.BlockTerrain;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.TerrainBonemeal;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.commands.CommandsRegister;
import paulevs.betternether.world.BNWorldGenerator;

public class EventsHandler
{
	static NoiseGeneratorOctaves featureScatter;
	static MinecraftServer server;

	public static void init()
	{
		featureScatter = new NoiseGeneratorOctaves(new Random(1337), 3);
	}

	@SubscribeEvent
	public void onFurnaceFuel(FurnaceFuelBurnTimeEvent event)
	{
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty())
		{
			return;
		}
		Item item = stack.getItem();
		if (item == Item.getItemFromBlock(VinesPlantsBlocksRegister.GLOOMSCULK_GEODE_CRYSTAL))
		{
			event.setBurnTime(16000);
		}
		else if (item == Item.getItemFromBlock(VinesPlantsBlocksRegister.GLOOMSCULK_CRYSTAL))
		{
			event.setBurnTime(1600);
		}
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event)
	{
		if (event.getWorld().provider.getDimensionType() == DimensionType.NETHER && !event.getWorld().isRemote)
		{
			BNWorldGenerator.init(event.getWorld());
			installBiomeProvider(event.getWorld());
			server = event.getWorld().getMinecraftServer();
			CommandsRegister.register((ServerCommandManager) server.getCommandManager());
		}
	}
	
	private static void installBiomeProvider(World world)
	{
		try
		{
			net.minecraft.world.WorldProvider provider = world.provider;
			for (java.lang.reflect.Field field : net.minecraft.world.WorldProvider.class.getDeclaredFields())
			{
				if (field.getType() == net.minecraft.world.biome.BiomeProvider.class)
				{
					field.setAccessible(true);
					field.set(provider, new paulevs.betternether.world.BNBiomeProvider(world));
					return;
				}
			}
		}
		catch (Throwable ignored)
		{
		}
	}

	@SubscribeEvent
	public void onWorldSave(WorldEvent.Save event)
	{
		if (event.getWorld().provider.getDimensionType() == DimensionType.NETHER && !event.getWorld().isRemote)
		{
			BNWorldGenerator.save(event.getWorld());
		}
	}

	@SubscribeEvent
	public void onChunkLoad(ChunkEvent.Load event)
	{
		if (!event.getWorld().isRemote && event.getWorld().provider.getDimensionType() == DimensionType.NETHER
				&& event.getChunk() != null)
		{
			BNWorldGenerator.onChunkLoad(event.getWorld(), event.getChunk().x, event.getChunk().z);
		}
	}

	@SubscribeEvent
	public void onPopulate(PopulateChunkEvent.Post event)
	{
		if (!event.getWorld().isRemote && event.getWorld().provider.getDimensionType() == DimensionType.NETHER)
		{
			World world = event.getWorld();
			BNWorldGenerator.generate(world, event.getChunkX(), event.getChunkZ(), world.rand);
		}
	}
	@SubscribeEvent (priority = EventPriority.HIGHEST)
	public void onPrePopulate(PopulateChunkEvent.Pre event)
	{
		if (!event.getWorld().isRemote && event.getWorld().provider.getDimensionType() == DimensionType.NETHER)
		{
			// BetterNether 26.3 carves its SDF caves before population. The base
			// height and lava sea remain owned by 1.12.2's NetherChunkGenerator.
			BNWorldGenerator.generateTerrain(event.getWorld(), event.getChunkX(), event.getChunkZ());
			BNWorldGenerator.generateStructures(event.getWorld(), event.getChunkX(), event.getChunkZ());
		}
	}

	@SubscribeEvent
	public void boneGrow(BonemealEvent event)
	{
		Block block = event.getBlock().getBlock();
		World world = event.getWorld();
		Random random = world.rand;
		if (!world.isRemote && block instanceof BlockTerrain)
		{
			BlockPos pos = event.getPos();
			if (((BlockTerrain) block).canGrow(world, pos, event.getBlock(), false))
			{
				((BlockTerrain) block).grow(world, random, pos, event.getBlock());
				event.setResult(Result.ALLOW);
			}
			return;
		}
		if (!world.isRemote && block instanceof BlockNetherMycelium)
		{
			BlockPos pos = event.getPos();
			if (((BlockNetherMycelium) block).canGrow(world, pos, event.getBlock(), false))
			{
				((BlockNetherMycelium) block).grow(world, random, pos, event.getBlock());
				event.setResult(Result.ALLOW);
			}
			return;
		}
		if (!world.isRemote && (block == Blocks.SOUL_SAND || TerrainBonemeal.isSoulSoil(block)))
		{
			TerrainBonemeal.grow(world, random, event.getPos(), TerrainBonemeal.Feature.SOUL_SOIL);
			event.setResult(Result.ALLOW);
			return;
		}
		if (!world.isRemote && block instanceof BlockNetherrack)
		{
			if (TerrainBonemeal.spreadNetherrack(world, random, event.getPos()))
			{
				event.setResult(Result.ALLOW);
			}
		}
		else if (!world.isRemote && (block == Blocks.RED_MUSHROOM || block == Blocks.BROWN_MUSHROOM))
		{
			BlockPos pos = event.getPos();
			if (world.getBlockState(pos.down()).getBlock() == BlocksRegister.BLOCK_NETHER_MYCELIUM)
			{
				IBlockState old = event.getBlock();
				world.setBlockToAir(pos);
				boolean placed;
				if (block == Blocks.RED_MUSHROOM)
				{
					placed = paulevs.betternether.world.FeatureGenerator.placeRedLargeMushroom(world, pos, random);
				}
				else
				{
					placed = paulevs.betternether.world.FeatureGenerator.placeBigBrownMushroom(world, pos, random);
				}
				if (!placed)
				{
					world.setBlockState(pos, old, 2);
				}
				event.setResult(Result.ALLOW);
			}
		}
	}
}
