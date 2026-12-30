package paulevs.betternether.biomes;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;

/**
 * Nether Grasslands (26.3 surface rules + FeatureGenerator features).
 */
public class NetherGrasslands extends NetherBiome
{
	public NetherGrasslands(String name)
	{
		super(name);
	}

	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random)
	{
		IBlockState top = BiomeSurfaceRules.pickNoise(pos, 0.055D,
				BiomeSurfaceRules.soulSoil(), Blocks.SOUL_SAND.getDefaultState(),
				BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(), Blocks.NETHERRACK.getDefaultState());
		BiomeSurfaceRules.setFloor(world, pos, top);
		for (int i = 1; i <= 2; i++)
		{
			BlockPos below = pos.down(i);
			IBlockState sub = BiomeSurfaceRules.pickNoise(below, 0.055D,
					BiomeSurfaceRules.soulSoil(), Blocks.SOUL_SAND.getDefaultState(),
					Blocks.NETHERRACK.getDefaultState());
			BiomeSurfaceRules.setFloor(world, below, sub);
		}
	}
}
