package paulevs.betternether.structures.city.palette;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.properties.IProperty;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import paulevs.betternether.blocks.BlockPottedPlant;
import paulevs.betternether.blocks.BlockSmallLantern;
import paulevs.betternether.blocks.BlocksRegister;

/**
 * 1.12.2 移植高版本 CityPalette：城市建筑调色板，按原方块注册名确定性随机替换方块并保留状态属性。
 */
public class CityPalette
{
	private final String name;

	private final List<Block> foundationBlocks = new ArrayList<Block>();
	private final List<Block> foundationSlabs = new ArrayList<Block>();
	private final List<Block> foundationStairs = new ArrayList<Block>();
	private final List<Block> foundationWalls = new ArrayList<Block>();

	private final List<Block> roofBlocks = new ArrayList<Block>();
	private final List<Block> roofSlabs = new ArrayList<Block>();
	private final List<Block> roofStairs = new ArrayList<Block>();

	private final List<Block> planksBlocks = new ArrayList<Block>();
	private final List<Block> planksSlabs = new ArrayList<Block>();
	private final List<Block> planksStairs = new ArrayList<Block>();

	private final List<Block> fences = new ArrayList<Block>();
	private final List<Block> walls = new ArrayList<Block>();
	private final List<Block> gates = new ArrayList<Block>();

	private final List<Block> logs = new ArrayList<Block>();
	private final List<Block> bark = new ArrayList<Block>();
	private final List<Block> stoneBlocks = new ArrayList<Block>();
	private final List<Block> stoneSlabs = new ArrayList<Block>();
	private final List<Block> stoneStairs = new ArrayList<Block>();

	private final List<Block> glowingBlocks = new ArrayList<Block>();
	private final List<Block> wallLights = new ArrayList<Block>();
	private final List<Block> ceilingLights = new ArrayList<Block>();
	private final List<Block> floorLights = new ArrayList<Block>();

	private final List<Block> doors = new ArrayList<Block>();
	private final List<Block> trapdoors = new ArrayList<Block>();
	private final List<Block> platesStone = new ArrayList<Block>();
	private final List<Block> platesWood = new ArrayList<Block>();

	private final List<Block> glassBlocks = new ArrayList<Block>();
	private final List<Block> glassPanes = new ArrayList<Block>();
	private final List<Block> pots = new ArrayList<Block>();

	public CityPalette(String name)
	{
		this.name = name;
	}

	public String getName()
	{
		return name;
	}

	private CityPalette putBlocks(Block[] blocks, List<Block> list)
	{
		for (Block b : blocks)
		{
			if (b != null && b != Blocks.AIR)
			{
				list.add(b);
			}
		}
		return this;
	}

	public CityPalette addFoundationBlocks(Block... blocks) { return putBlocks(blocks, foundationBlocks); }
	public CityPalette addFoundationSlabs(Block... blocks) { return putBlocks(blocks, foundationSlabs); }
	public CityPalette addFoundationStairs(Block... blocks) { return putBlocks(blocks, foundationStairs); }
	public CityPalette addFoundationWalls(Block... blocks) { return putBlocks(blocks, foundationWalls); }
	public CityPalette addRoofBlocks(Block... blocks) { return putBlocks(blocks, roofBlocks); }
	public CityPalette addRoofSlabs(Block... blocks) { return putBlocks(blocks, roofSlabs); }
	public CityPalette addRoofStairs(Block... blocks) { return putBlocks(blocks, roofStairs); }
	public CityPalette addPlanksBlocks(Block... blocks) { return putBlocks(blocks, planksBlocks); }
	public CityPalette addPlanksSlabs(Block... blocks) { return putBlocks(blocks, planksSlabs); }
	public CityPalette addPlanksStairs(Block... blocks) { return putBlocks(blocks, planksStairs); }
	public CityPalette addFences(Block... blocks) { return putBlocks(blocks, fences); }
	public CityPalette addWalls(Block... blocks) { return putBlocks(blocks, walls); }
	public CityPalette addGates(Block... blocks) { return putBlocks(blocks, gates); }
	public CityPalette addLogs(Block... blocks) { return putBlocks(blocks, logs); }
	public CityPalette addBark(Block... blocks) { return putBlocks(blocks, bark); }
	public CityPalette addStoneBlocks(Block... blocks) { return putBlocks(blocks, stoneBlocks); }
	public CityPalette addStoneSlabs(Block... blocks) { return putBlocks(blocks, stoneSlabs); }
	public CityPalette addStoneStairs(Block... blocks) { return putBlocks(blocks, stoneStairs); }
	public CityPalette addGlowingBlocks(Block... blocks) { return putBlocks(blocks, glowingBlocks); }
	public CityPalette addWallLights(Block... blocks) { return putBlocks(blocks, wallLights); }
	public CityPalette addCeilingLights(Block... blocks) { return putBlocks(blocks, ceilingLights); }
	public CityPalette addFloorLights(Block... blocks) { return putBlocks(blocks, floorLights); }
	public CityPalette addDoors(Block... blocks) { return putBlocks(blocks, doors); }
	public CityPalette addTrapdoors(Block... blocks) { return putBlocks(blocks, trapdoors); }
	public CityPalette addStonePlates(Block... blocks) { return putBlocks(blocks, platesStone); }
	public CityPalette addWoodPlates(Block... blocks) { return putBlocks(blocks, platesWood); }
	public CityPalette addGlassBlocks(Block... blocks) { return putBlocks(blocks, glassBlocks); }
	public CityPalette addGlassPanes(Block... blocks) { return putBlocks(blocks, glassPanes); }
	public CityPalette addPotsPanes(Block... blocks) { return putBlocks(blocks, pots); }

	private Block getRandomBlock(IBlockState state, List<Block> list)
	{
		if (list.isEmpty())
		{
			return state.getBlock();
		}
		if (list.size() == 1)
		{
			return list.get(0);
		}
		String seed = state.getBlock().getRegistryName() == null ? "" : state.getBlock().getRegistryName().getPath();
		Random random = new Random(seed.hashCode());
		return list.get(random.nextInt(list.size()));
	}

	private IBlockState getFullState(IBlockState input, List<Block> list)
	{
		if (list.isEmpty())
		{
			return input;
		}
		if (list.size() == 1)
		{
			return list.get(0).getDefaultState();
		}
		return getRandomBlock(input, list).getDefaultState();
	}

	private IBlockState copyState(IBlockState source, Block target)
	{
		IBlockState result = target.getDefaultState();
		for (IProperty<?> prop : target.getBlockState().getProperties())
		{
			if (prop.getName().equals("waterlogged") || prop.getName().equals("check_decay") || prop.getName().equals("decayable"))
			{
				continue;
			}
			IProperty<?> src = findProperty(source, prop.getName());
			if (src == null)
			{
				continue;
			}
			result = copyProperty(source, result, prop, src);
		}
		return result;
	}

	private IProperty<?> findProperty(IBlockState state, String name)
	{
		for (IProperty<?> prop : state.getPropertyKeys())
		{
			if (prop.getName().equals(name))
			{
				return prop;
			}
		}
		return null;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private IBlockState copyProperty(IBlockState source, IBlockState target, IProperty<?> targetProp, IProperty<?> sourceProp)
	{
		try
		{
			if (targetProp.getValueClass() == sourceProp.getValueClass())
			{
				Comparable value = (Comparable) source.getValue((IProperty) sourceProp);
				if (targetProp.getAllowedValues().contains(value))
				{
					return target.withProperty((IProperty) targetProp, value);
				}
			}
		}
		catch (Exception ignored)
		{
		}
		return target;
	}

	private IBlockState copySlab(IBlockState input, Block block)
	{
		return copyState(input, block);
	}

	private IBlockState copyStair(IBlockState input, Block block)
	{
		return copyState(input, block);
	}

	private IBlockState copyWall(IBlockState input, Block block)
	{
		return copyState(input, block);
	}

	private IBlockState copyFence(IBlockState input, Block block)
	{
		return copyState(input, block);
	}

	private IBlockState copyGate(IBlockState input, Block block)
	{
		return copyState(input, block);
	}

	private IBlockState copyPillar(IBlockState input, Block block)
	{
		return copyState(input, block);
	}

	private IBlockState copyDoor(IBlockState input, Block block)
	{
		return copyState(input, block);
	}

	private IBlockState copyTrapdoor(IBlockState input, Block block)
	{
		return copyState(input, block);
	}

	private IBlockState copyPane(IBlockState input, Block block)
	{
		return copyState(input, block);
	}

	private IBlockState copyLanternWall(IBlockState source, Block block)
	{
		IBlockState state = block.getDefaultState();
		if (source.getBlock() instanceof BlockSmallLantern && !(block instanceof BlockSmallLantern))
		{
			if (block == Blocks.TORCH)
			{
				return state;
			}
		}
		if (source.getBlock() instanceof BlockSmallLantern && block instanceof BlockSmallLantern)
		{
			EnumFacing facing = source.getValue(BlockSmallLantern.FACING);
			if (facing.getAxis().isHorizontal())
			{
				return state.withProperty(BlockSmallLantern.FACING, facing);
			}
			return state.withProperty(BlockSmallLantern.FACING, EnumFacing.NORTH);
		}
		return copyState(source, block);
	}

	private IBlockState copyLanternCeiling(IBlockState source, Block block)
	{
		if (source.getBlock() instanceof BlockSmallLantern && block instanceof BlockSmallLantern)
		{
			return block.getDefaultState().withProperty(BlockSmallLantern.FACING, EnumFacing.DOWN);
		}
		return block.getDefaultState();
	}

	public IBlockState getFoundationBlock(IBlockState input) { return getFullState(input, foundationBlocks); }
	public IBlockState getFoundationSlab(IBlockState input) { return foundationSlabs.isEmpty() ? input : copySlab(input, getRandomBlock(input, foundationSlabs)); }
	public IBlockState getFoundationStair(IBlockState input) { return foundationStairs.isEmpty() ? input : copyStair(input, getRandomBlock(input, foundationStairs)); }
	public IBlockState getFoundationWall(IBlockState input) { return foundationWalls.isEmpty() ? input : copyWall(input, getRandomBlock(input, foundationWalls)); }

	public IBlockState getRoofBlock(IBlockState input) { return getFullState(input, roofBlocks); }
	public IBlockState getRoofSlab(IBlockState input) { return roofSlabs.isEmpty() ? input : copySlab(input, getRandomBlock(input, roofSlabs)); }
	public IBlockState getRoofStair(IBlockState input) { return roofStairs.isEmpty() ? input : copyStair(input, getRandomBlock(input, roofStairs)); }

	public IBlockState getPlanksBlock(IBlockState input) { return getFullState(input, planksBlocks); }
	public IBlockState getPlanksSlab(IBlockState input) { return planksSlabs.isEmpty() ? input : copySlab(input, getRandomBlock(input, planksSlabs)); }
	public IBlockState getPlanksStair(IBlockState input) { return planksStairs.isEmpty() ? input : copyStair(input, getRandomBlock(input, planksStairs)); }

	public IBlockState getFence(IBlockState input) { return fences.isEmpty() ? input : copyFence(input, getRandomBlock(input, fences)); }
	public IBlockState getWall(IBlockState input) { return walls.isEmpty() ? input : copyWall(input, getRandomBlock(input, walls)); }
	public IBlockState getGate(IBlockState input) { return gates.isEmpty() ? input : copyGate(input, getRandomBlock(input, gates)); }

	public IBlockState getLog(IBlockState input) { return logs.isEmpty() ? input : copyPillar(input, getRandomBlock(input, logs)); }
	public IBlockState getBark(IBlockState input) { return bark.isEmpty() ? input : copyPillar(input, getRandomBlock(input, bark)); }

	public IBlockState getStoneBlock(IBlockState input) { return getFullState(input, stoneBlocks); }
	public IBlockState getStoneSlab(IBlockState input) { return stoneSlabs.isEmpty() ? input : copySlab(input, getRandomBlock(input, stoneSlabs)); }
	public IBlockState getStoneStair(IBlockState input) { return stoneStairs.isEmpty() ? input : copyStair(input, getRandomBlock(input, stoneStairs)); }

	public IBlockState getGlowingBlock(IBlockState input) { return getFullState(input, glowingBlocks); }
	public IBlockState getWallLight(IBlockState input) { return wallLights.isEmpty() ? input : copyLanternWall(input, getRandomBlock(input, wallLights)); }
	public IBlockState getCeilingLight(IBlockState input) { return ceilingLights.isEmpty() ? input : copyLanternCeiling(input, getRandomBlock(input, ceilingLights)); }
	public IBlockState getFloorLight(IBlockState input) { return getFullState(input, floorLights); }

	public IBlockState getDoor(IBlockState input) { return doors.isEmpty() ? input : copyDoor(input, getRandomBlock(input, doors)); }
	public IBlockState getTrapdoor(IBlockState input) { return trapdoors.isEmpty() ? input : copyTrapdoor(input, getRandomBlock(input, trapdoors)); }
	public IBlockState getWoodenPlate(IBlockState input) { return getFullState(input, platesWood); }
	public IBlockState getStonePlate(IBlockState input) { return getFullState(input, platesStone); }
	public IBlockState getGlassBlock(IBlockState input) { return getFullState(input, glassBlocks); }
	public IBlockState getGlassPane(IBlockState input) { return glassPanes.isEmpty() ? input : copyPane(input, getRandomBlock(input, glassPanes)); }
	public IBlockState getPot(IBlockState input) { return getFullState(input, pots); }

	public IBlockState getPlant(IBlockState input)
	{
		Block block = BlocksRegister.BLOCK_POTTED_PLANT;
		if (block instanceof BlockPottedPlant)
		{
			String seed = input.getBlock().getRegistryName() == null ? "" : input.getBlock().getRegistryName().getPath();
			Random random = new Random(seed.hashCode());
			BlockPottedPlant.EnumPlant[] values = BlockPottedPlant.EnumPlant.values();
			return block.getDefaultState().withProperty(BlockPottedPlant.PLANT, values[random.nextInt(values.length)]);
		}
		return input;
	}
}
