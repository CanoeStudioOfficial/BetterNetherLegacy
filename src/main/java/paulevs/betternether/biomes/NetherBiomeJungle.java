package paulevs.betternether.biomes;

import java.util.Random;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.PlantsBlocksRegister;

/**
 * Nether Jungle (26.3: jungle grass floor; features come from FeatureGenerator).
 */
public class NetherBiomeJungle extends NetherBiome
{
	public NetherBiomeJungle(String name)
	{
		super(name);
	}

	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random)
	{
		BiomeSurfaceRules.setFloor(world, pos, PlantsBlocksRegister.JUNGLE_GRASS.getDefaultState());
	}
}
