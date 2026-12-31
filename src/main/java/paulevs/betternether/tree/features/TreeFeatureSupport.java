package paulevs.betternether.tree.features;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import paulevs.betternether.blocks.BlockBHLeaves;
import paulevs.betternether.blocks.BlocksRegister;

/**
 * Shared 1.12.2 support used by the exact tree feature ports.
 */
public final class TreeFeatureSupport
{
	public static final EnumFacing[] HORIZONTAL = new EnumFacing[] {
			EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST
	};

	private static final Vec3i[] OFFSETS = new Vec3i[] {
			new Vec3i(-1, -1, -1), new Vec3i(-1, -1, 0), new Vec3i(-1, -1, 1),
			new Vec3i(-1, 0, -1), new Vec3i(-1, 0, 0), new Vec3i(-1, 0, 1),
			new Vec3i(-1, 1, -1), new Vec3i(-1, 1, 0), new Vec3i(-1, 1, 1),
			new Vec3i(0, -1, -1), new Vec3i(0, -1, 0), new Vec3i(0, -1, 1),
			new Vec3i(0, 0, -1), new Vec3i(0, 0, 1),
			new Vec3i(0, 1, -1), new Vec3i(0, 1, 0), new Vec3i(0, 1, 1),
			new Vec3i(1, -1, -1), new Vec3i(1, -1, 0), new Vec3i(1, -1, 1),
			new Vec3i(1, 0, -1), new Vec3i(1, 0, 0), new Vec3i(1, 0, 1),
			new Vec3i(1, 1, -1), new Vec3i(1, 1, 0), new Vec3i(1, 1, 1)
	};

	private TreeFeatureSupport() {}

	public static Block block(String name)
	{
		Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", name));
		return b == null ? Blocks.AIR : b;
	}

	public static IBlockState state(String name)
	{
		return block(name).getDefaultState();
	}

	public static IBlockState log(String woodName)
	{
		Block log = block(woodName + "_log");
		return log != Blocks.AIR ? log.getDefaultState() : Blocks.NETHER_BRICK.getDefaultState();
	}

	public static IBlockState bark(String woodName)
	{
		Block bark = block(woodName + "_bark");
		return bark != Blocks.AIR ? bark.getDefaultState() : log(woodName);
	}

	private static IBlockState withTripleShape(Block block, String shapeName)
	{
		if (block == null || block == Blocks.AIR)
		{
			return Blocks.AIR.getDefaultState();
		}
		IBlockState state = block.getDefaultState();
		for (net.minecraft.block.properties.IProperty<?> property : state.getPropertyKeys())
		{
			if ("shape".equals(property.getName()) && property.getValueClass().isEnum())
			{
				Object[] values = property.getValueClass().getEnumConstants();
				if (values != null)
				{
					for (Object value : values)
					{
						if (value instanceof Enum && ((Enum<?>) value).name().equalsIgnoreCase(shapeName))
						{
							@SuppressWarnings({"unchecked", "rawtypes"})
							IBlockState result = state.withProperty((net.minecraft.block.properties.IProperty) property, (Comparable) value);
							return result;
						}
					}
				}
			}
		}
		return state;
	}

	public static IBlockState willowTrunk(paulevs.betternether.blocks.BlockGloomwispVine.TripleShape shape)
	{
		Block b = block("willow_trunk");
		if (b instanceof paulevs.betternether.blocks.BlockWillowTrunk)
		{
			return b.getDefaultState().withProperty(paulevs.betternether.blocks.BlockWillowTrunk.SHAPE, shape);
		}
		return log("willow");
	}

	public static IBlockState rubeusLog(paulevs.betternether.blocks.BlockGloomwispVine.TripleShape shape)
	{
		Block b = block("rubeus_log");
		if (b != Blocks.AIR)
		{
			return withTripleShape(b, shape.getName());
		}
		return log("rubeus");
	}

	public static IBlockState rubeusBark(paulevs.betternether.blocks.BlockGloomwispVine.TripleShape shape)
	{
		Block b = block("rubeus_bark");
		if (b != Blocks.AIR)
		{
			return withTripleShape(b, shape.getName());
		}
		return bark("rubeus");
	}

	public static void setWithUpdate(World world, BlockPos pos, IBlockState state)
	{
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, state, 18);
	}

	public static void setWithoutUpdate(World world, BlockPos pos, IBlockState state)
	{
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, state, 18);
	}

	public static boolean isEmpty(World world, BlockPos pos)
	{
		return paulevs.betternether.world.WorldUtils.isAirBlock(world, pos);
	}

	public static boolean isReplaceable(World world, BlockPos pos)
	{
		IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
		return state.getBlock() == Blocks.AIR || state.getMaterial().isReplaceable()
				|| state.getMaterial() == Material.PLANTS || state.getMaterial() == Material.VINE
				|| state.getBlock() == Blocks.NETHER_WART;
	}

	public static boolean isNetherGround(IBlockState state)
	{
		Block block = state.getBlock();
		if (block == Blocks.NETHERRACK || block == Blocks.SOUL_SAND || block == Blocks.MYCELIUM
				|| block == BlocksRegister.BLOCK_NETHER_MYCELIUM
				|| block == BlocksRegister.BLOCK_NETHERRACK_MOSS)
		{
			return true;
		}
		String id = block.getRegistryName() == null ? "" : block.getRegistryName().toString();
		return id.equals("retrofuturenetherupdate:soul_soil")
				|| id.equals("retrofuturenetherupdate:crimson_nylium")
				|| id.equals("retrofuturenetherupdate:warped_nylium")
				|| id.equals("retrofuturenetherupdate:netherrack")
				|| id.equals("retrofuturenetherupdate:blackstone")
				|| id.equals("retrofuturenetherupdate:crimson_wart_block")
				|| id.equals("retrofuturenetherupdate:warped_wart_block");
	}

	public static boolean isSoulSand(IBlockState state)
	{
		Block block = state.getBlock();
		if (block == Blocks.SOUL_SAND)
		{
			return true;
		}
		String id = block.getRegistryName() == null ? "" : block.getRegistryName().toString();
		return id.equals("retrofuturenetherupdate:soul_soil");
	}

	public static boolean isMycelium(IBlockState state)
	{
		Block block = state.getBlock();
		return block == Blocks.MYCELIUM || block == BlocksRegister.BLOCK_NETHER_MYCELIUM;
	}

	public static boolean isWartBlock(IBlockState state)
	{
		Block block = state.getBlock();
		return block == Blocks.NETHER_WART_BLOCK
				|| block == block("wart_log")
				|| block == block("wart_root")
				|| block == block("wart_seed");
	}

	public static int upRay(World world, BlockPos pos, int maxDist)
	{
		int length = 0;
		for (int j = 1; j < maxDist && paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(j)); j++)
		{
			length++;
		}
		return length;
	}

	public static int downRay(World world, BlockPos pos, int maxDist)
	{
		int length = 0;
		for (int j = 1; j < maxDist && paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.down(j)); j++)
		{
			length++;
		}
		return length;
	}

	public static int randRange(int min, int max, Random random)
	{
		if (min >= max)
		{
			return min;
		}
		return min + random.nextInt(max - min + 1);
	}

	public static float randRange(float min, float max, Random random)
	{
		return min >= max ? min : min + random.nextFloat() * (max - min);
	}

	public static IBlockState leavesState(Block leaves, boolean persistent)
	{
		IBlockState state = leaves.getDefaultState();
		if (leaves instanceof BlockBHLeaves)
		{
			state = state.withProperty(BlockLeaves.DECAYABLE, Boolean.valueOf(!persistent))
					.withProperty(BlockLeaves.CHECK_DECAY, Boolean.valueOf(!persistent));
		}
		return state;
	}

	public static void cover(World world, BlockPos center, Block ground, IBlockState cover, int radius, Random random)
	{
		Set<BlockPos> points = new HashSet<BlockPos>();
		Set<BlockPos> points2 = new HashSet<BlockPos>();
		if (paulevs.betternether.world.WorldUtils.getBlockState(world, center).getBlock() == ground)
		{
			points.add(center);
			points2.add(center);
			for (int i = 0; i < radius; i++)
			{
				for (BlockPos pos : points)
				{
					for (Vec3i offset : OFFSETS)
					{
						if (random.nextBoolean())
						{
							BlockPos pos2 = pos.add(offset);
							if (random.nextBoolean() && paulevs.betternether.world.WorldUtils.getBlockState(world, pos2).getBlock() == ground && !points.contains(pos2))
							{
								points2.add(pos2);
							}
						}
					}
				}
				points.addAll(points2);
				points2.clear();
			}
			for (BlockPos pos : points)
			{
				setWithoutUpdate(world, pos, cover);
			}
		}
	}
}
