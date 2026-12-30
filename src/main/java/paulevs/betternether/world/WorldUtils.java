package paulevs.betternether.world;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Safe world access helpers for world generation. They never load/populate
 * neighbouring chunks. The default write uses flag 18, while the overload
 * preserves the caller's requested update flags.
 */
public final class WorldUtils
{
	private WorldUtils() {}

	public static IBlockState getBlockState(World world, BlockPos pos)
	{
		if (!world.isBlockLoaded(pos))
		{
			return Blocks.AIR.getDefaultState();
		}
		return world.getBlockState(pos);
	}

	public static IBlockState getBlockState(net.minecraft.world.IBlockAccess access, BlockPos pos)
	{
		if (access instanceof World)
		{
			return getBlockState((World) access, pos);
		}
		return access.getBlockState(pos);
	}

	public static boolean isAirBlock(World world, BlockPos pos)
	{
		if (!world.isBlockLoaded(pos))
		{
			return false;
		}
		return world.isAirBlock(pos);
	}

	public static boolean setBlockState(World world, BlockPos pos, IBlockState state)
	{
		if (!world.isBlockLoaded(pos))
		{
			return false;
		}
		return world.setBlockState(pos, state, 18);
	}

	public static boolean setBlockState(World world, BlockPos pos, IBlockState state, int flags)
	{
		if (!world.isBlockLoaded(pos))
		{
			return false;
		}
		return world.setBlockState(pos, state, flags);
	}
}
