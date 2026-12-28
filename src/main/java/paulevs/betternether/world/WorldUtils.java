package paulevs.betternether.world;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Isolates World/IChunk.setBlockState calls from Nether API's legacy BetterNether ASM
 * transformer, which rewrites every setBlockState call in the biomes and structures.plants
 * packages and corrupts the already-3-argument calls used by this port.
 */
public final class WorldUtils
{
	private WorldUtils() {}

	public static boolean setBlockState(World world, BlockPos pos, IBlockState state)
	{
		return world.setBlockState(pos, state);
	}

	public static boolean setBlockState(World world, BlockPos pos, IBlockState state, int flags)
	{
		return world.setBlockState(pos, state, flags);
	}
}
