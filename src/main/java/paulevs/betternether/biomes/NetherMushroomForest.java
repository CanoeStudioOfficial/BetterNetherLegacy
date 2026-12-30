package paulevs.betternether.biomes;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;

/**
 * Nether Mushroom Forest (26.3: mycelium floor, netherrack filler).
 */
public class NetherMushroomForest extends NetherBiome
{
	public NetherMushroomForest(String name)
	{
		super(name);
	}

	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random)
	{
		BiomeSurfaceRules.setFloor(world, pos, BlocksRegister.BLOCK_NETHER_MYCELIUM.getDefaultState());
		BiomeSurfaceRules.setBelow(world, pos, 2, Blocks.NETHERRACK.getDefaultState());
	}
}
