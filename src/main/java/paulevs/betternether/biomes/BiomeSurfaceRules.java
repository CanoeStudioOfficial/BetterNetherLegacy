package paulevs.betternether.biomes;


import paulevs.betternether.world.WorldUtils;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.config.ConfigLoader;
import com.canoestudio.retrofuturecore.worldgen.pack.noise.Simplex;

/**
 * 1.12.2 群系表层规则工具：移植高版本 SurfaceRules 的 floor / ceiling / belowFloor / noise 规则。
 * 可调用 RetroFuture 的 1.16+ 方块（soul_soil、crimson_nylium、blackstone、deepslate）作为表层材料。
 */
public final class BiomeSurfaceRules
{
	// 使用 RetroFutureCore 的 Simplex 噪声
	private static final Simplex NOISE = new Simplex(new java.util.Random(1337L));

	private BiomeSurfaceRules() {}

	public static IBlockState modern(String id, IBlockState fallback)
	{
		Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
		return block == null || block == Blocks.AIR ? fallback : block.getDefaultState();
	}

	public static IBlockState soulSoil()
	{
		return modern("retrofuturenetherupdate:soul_soil", Blocks.SOUL_SAND.getDefaultState());
	}

	public static IBlockState crimsonNylium()
	{
		return modern("retrofuturenetherupdate:crimson_nylium", Blocks.NETHERRACK.getDefaultState());
	}

	public static IBlockState blackstone()
	{
		return modern("retrofuturenetherupdate:blackstone", Blocks.NETHERRACK.getDefaultState());
	}

	public static IBlockState deepslate()
	{
		return modern("retrofuturelushcave:deepslate", Blocks.NETHERRACK.getDefaultState());
	}

	public static boolean canReplace(Block block)
	{
		if (block == Blocks.NETHERRACK || block == Blocks.SOUL_SAND || block == Blocks.GRAVEL
				|| block == Blocks.MYCELIUM || block == Blocks.MAGMA)
		{
			return true;
		}
		try
		{
			return ConfigLoader.isGenTerrain(block) || ConfigLoader.isTerrain(block);
		}
		catch (Throwable ignored)
		{
			return false;
		}
	}

	public static double noise(BlockPos pos, double scale)
	{
		return NOISE.get(pos.getX() * scale, pos.getY() * scale, pos.getZ() * scale);
	}

	public static double volumeNoise(BlockPos pos)
	{
		return noise(pos, 0.035D);
	}

	public static void setFloor(World world, BlockPos pos, IBlockState state)
	{
		if (state != null && canReplace(paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock()))
		{
			WorldUtils.setBlockState(world, pos, state, 18);
		}
	}

	public static void setBelow(World world, BlockPos pos, int depth, IBlockState state)
	{
		if (state == null)
		{
			return;
		}
		for (int i = 1; i <= depth; i++)
		{
			BlockPos below = pos.down(i);
			if (below.getY() > 0 && canReplace(paulevs.betternether.world.WorldUtils.getBlockState(world, below).getBlock()))
			{
				WorldUtils.setBlockState(world, below, state, 18);
			}
		}
	}

	public static void setCeiling(World world, BlockPos pos, IBlockState state)
	{
		if (state != null && canReplace(paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock()))
		{
			WorldUtils.setBlockState(world, pos, state, 18);
		}
	}

	public static IBlockState pickNoise(BlockPos pos, double scale, IBlockState... states)
	{
		if (states.length == 0)
		{
			return null;
		}
		double n = noise(pos, scale);
		int index = (int) ((n * 0.5D + 0.5D) * states.length);
		if (index < 0)
		{
			index = 0;
		}
		if (index >= states.length)
		{
			index = states.length - 1;
		}
		return states[index];
	}

	public static void floorMix(World world, BlockPos pos, double scale, IBlockState... states)
	{
		if (!canReplace(paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock()))
		{
			return;
		}
		IBlockState state = pickNoise(pos, scale, states);
		if (state != null)
		{
			WorldUtils.setBlockState(world, pos, state, 18);
		}
	}
}
