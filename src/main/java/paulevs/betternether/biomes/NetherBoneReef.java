package paulevs.betternether.biomes;

import java.util.Random;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.PlantsBlocksRegister;

/**
 * Bone Reef (26.3: mushroom grass floor; bones/vegetation come from FeatureGenerator).
 */
public class NetherBoneReef extends NetherGrasslands
{
	public NetherBoneReef(String name)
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
		BiomeSurfaceRules.setFloor(world, pos, PlantsBlocksRegister.MUSHROOM_GRASS.getDefaultState());
	}
}
