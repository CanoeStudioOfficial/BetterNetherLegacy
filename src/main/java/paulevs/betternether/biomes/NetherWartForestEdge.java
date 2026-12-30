package paulevs.betternether.biomes;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;

/**
 * Wart Forest Edge (26.3: soul soil / soul sand / moss floor and volume-noise soul sand below).
 */
public class NetherWartForestEdge extends NetherWartForest
{
	public NetherWartForestEdge(String name)
	{
		super(name);
	}

	public boolean isEdge()
	{
		return true;
	}

	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random)
	{
		IBlockState top = BiomeSurfaceRules.pickNoise(pos, 0.055D,
				BiomeSurfaceRules.soulSoil(), Blocks.SOUL_SAND.getDefaultState(),
				BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(), Blocks.NETHERRACK.getDefaultState());
		BiomeSurfaceRules.setFloor(world, pos, top);
		for (int i = 1; i <= 4; i++)
		{
			BlockPos below = pos.down(i);
			IBlockState sub = BiomeSurfaceRules.volumeNoise(below) > -0.15D
					? Blocks.SOUL_SAND.getDefaultState()
					: Blocks.NETHERRACK.getDefaultState();
			BiomeSurfaceRules.setFloor(world, below, sub);
		}
	}
}
