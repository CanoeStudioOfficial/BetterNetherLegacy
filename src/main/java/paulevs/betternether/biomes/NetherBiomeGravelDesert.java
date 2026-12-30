package paulevs.betternether.biomes;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Gravel Desert (26.3: gravel floor + noise-driven gravel under-floor depth 4).
 */
public class NetherBiomeGravelDesert extends NetherBiome
{
	public NetherBiomeGravelDesert(String name)
	{
		super(name);
	}

	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random)
	{
		BiomeSurfaceRules.setFloor(world, pos, Blocks.GRAVEL.getDefaultState());
		for (int i = 1; i <= 4; i++)
		{
			if (BiomeSurfaceRules.volumeNoise(pos.down(i)) > -0.15D)
			{
				BiomeSurfaceRules.setFloor(world, pos.down(i), Blocks.GRAVEL.getDefaultState());
			}
		}
	}

	@Override
	public void genCeilColumn(World world, BlockPos pos, Random random)
	{
		BiomeSurfaceRules.setCeiling(world, pos, Blocks.NETHERRACK.getDefaultState());
	}
}
