package paulevs.betternether.structures.plants;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;

public class StructureReeds
{
	public static boolean generate(World world, BlockPos pos, Random random)
	{
		if (checkLava(world, pos))
		{
			int h = 1 + random.nextInt(4);
			for (int i = 1; i < h; i++)
				WorldUtils.setBlockState(world, pos.up(i), BlocksRegister.BLOCK_NETHER_REED.getDefaultState());
			return true;
		}
		return false;
	}

	private static boolean checkLava(World world, BlockPos pos)
	{
		boolean b = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.north()).getBlock() == Blocks.LAVA;
		if (b)
			return true;
		b = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.south()).getBlock() == Blocks.LAVA;
		if (b)
			return true;
		b = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.east()).getBlock() == Blocks.LAVA;
		if (b)
			return true;
		b = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.west()).getBlock() == Blocks.LAVA;
		if (b)
			return true;
		return false;
	}
}
