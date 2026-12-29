package paulevs.betternether.structures.plants;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.structures.IStructure;

public class StructureEggPlant implements IStructure
{
	@Override
	public void generate(World world, BlockPos pos, Random random)
	{
		Block under = paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock();
		if (ConfigLoader.isTerrain(under) || under == Blocks.SOUL_SAND)
		{
			IBlockState state = BlocksRegister.BLOCK_EGG_PLANT.getDefaultState();
			for (int i = 0; i < 18; i++)
			{
				int x = pos.getX() + (int) (random.nextGaussian() * 2);
				int z = pos.getZ() + (int) (random.nextGaussian() * 2);
				int y = pos.getY() + random.nextInt(6);
				for (int j = 0; j < 6; j++)
				{
					BlockPos npos = new BlockPos(x, y - j, z);
					if (npos.getY() > 31)
					{
						under = paulevs.betternether.world.WorldUtils.getBlockState(world, npos.down()).getBlock();
						if ((ConfigLoader.isTerrain(under) || under == Blocks.SOUL_SAND) && (paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() == Blocks.AIR || paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getMaterial() != Material.LAVA))
						{
							if (paulevs.betternether.world.WorldUtils.getBlockState(world, npos).getMaterial().isReplaceable())
								WorldUtils.setBlockState(world, npos, state);
							break;
						}
					}
					else
						break;
				}
			}
		}
	}
}
