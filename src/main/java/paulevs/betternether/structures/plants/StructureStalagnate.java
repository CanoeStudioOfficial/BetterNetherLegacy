package paulevs.betternether.structures.plants;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.structures.IStructure;

public class StructureStalagnate implements IStructure
{
	@Override
	public void generate(World chunk, BlockPos pos, Random random)
	{
		BlockPos up = upRay(chunk, pos);
		if (up != BlockPos.ORIGIN)
		{
			IBlockState bottom = BlocksRegister.BLOCK_STALAGNATE_BOTTOM.getDefaultState();
			IBlockState middle = BlocksRegister.BLOCK_STALAGNATE_MIDDLE.getDefaultState();
			IBlockState top = BlocksRegister.BLOCK_STALAGNATE_TOP.getDefaultState();
			WorldUtils.setBlockState(chunk, pos.up(), bottom);
			for (int y = 2; y < up.getY() - pos.getY() - 1; y++)
				WorldUtils.setBlockState(chunk, pos.up(y), middle);
			WorldUtils.setBlockState(chunk, up.down(), top);
		}
	}

	private BlockPos upRay(World chunk, BlockPos start)
	{
		int dist = 0;
		for (int j = start.getY() + 1; j < 126; j++)
		{
			if (paulevs.betternether.world.WorldUtils.getBlockState(chunk, new BlockPos(start.getX(), j, start.getZ())).getBlock() != Blocks.AIR)
			{
				dist = j;
				break;
			}
		}
		int h = dist;
		dist = dist - start.getY();
		BlockPos result = new BlockPos(start.getX(), h, start.getZ());
		if (dist < 25 && dist > 2 && ConfigLoader.isTerrain(paulevs.betternether.world.WorldUtils.getBlockState(chunk, result).getBlock()))
		{
			return result;
		}
		else
			return BlockPos.ORIGIN;
	}
}
