package paulevs.betternether.biomes;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;

/**
 * Poor Nether Grasslands (26.3: moss / soul soil / netherrack floor and noise-driven soul soil below).
 */
public class NetherPoorGrasslands extends NetherGrasslands
{
	public NetherPoorGrasslands(String name)
	{
		super(name);
	}

	public boolean isSub()
	{
		return true;
	}

	public int getDefaultWeight()
	{
		return 125;
	}

	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random)
	{
		IBlockState top = BiomeSurfaceRules.pickNoise(pos, 0.055D,
				BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(),
				BiomeSurfaceRules.soulSoil(),
				Blocks.NETHERRACK.getDefaultState());
		BiomeSurfaceRules.setFloor(world, pos, top);
		for (int i = 1; i <= 4; i++)
		{
			BlockPos below = pos.down(i);
			IBlockState sub = BiomeSurfaceRules.volumeNoise(below) > -0.15D
					? BiomeSurfaceRules.soulSoil()
					: Blocks.NETHERRACK.getDefaultState();
			BiomeSurfaceRules.setFloor(world, below, sub);
		}
	}
}
