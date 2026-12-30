package paulevs.betternether.biomes;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;

/**
 * Nether Mushroom Forest Edge (26.3: mycelium / netherrack moss / netherrack floor noise).
 */
public class NetherMushroomForestEdge extends NetherMushroomForest
{
	public NetherMushroomForestEdge(String name)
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
		IBlockState top = BiomeSurfaceRules.pickNoise(pos, 0.06D,
				BlocksRegister.BLOCK_NETHER_MYCELIUM.getDefaultState(),
				BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(),
				Blocks.NETHERRACK.getDefaultState());
		BiomeSurfaceRules.setFloor(world, pos, top);
		BiomeSurfaceRules.setBelow(world, pos, 2, Blocks.NETHERRACK.getDefaultState());
	}
}
