package paulevs.betternether.biomes;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.block.BlockNetherWart;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.world.BNWorldGenerator;

public class NetherWartForestEdge extends NetherWartForest
{
	public NetherWartForestEdge(String name)
	{
		super(name);
	}
	
	public boolean isEdge() {
		return true;
	}

	@Override
	public void genFloorObjects(World world, BlockPos pos, Random random)
	{
		if (random.nextFloat() <= plantDensity && paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() == Blocks.SOUL_SAND)
		{
			if (BNWorldGenerator.hasWartTreeGen && random.nextInt(35) == 0)
			{
				BNWorldGenerator.wartTreeGen.generate(world, pos, random);
			}
			else if (BNWorldGenerator.hasWartsGen && random.nextInt(3) == 0 && paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() == Blocks.SOUL_SAND && paulevs.betternether.world.WorldUtils.getBlockState(world, pos.up()).getBlock() == Blocks.AIR)
				WorldUtils.setBlockState(world, pos.up(), Blocks.NETHER_WART.getDefaultState().withProperty(BlockNetherWart.AGE, Integer.valueOf(random.nextInt(4))));
			else if (BlocksRegister.BLOCK_BLACK_BUSH != Blocks.AIR && random.nextInt(3) == 0)
				WorldUtils.setBlockState(world, pos.up(), BlocksRegister.BLOCK_BLACK_BUSH.getDefaultState());
		}
	}
}
