package paulevs.betternether.structures.plants;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlockNetherMycelium;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.structures.IStructure;

public class StructureRedMold implements IStructure {
	@Override
	public void generate(World world, BlockPos pos, Random random) {
		Block under = paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock();
		if (under instanceof BlockNetherMycelium) {
			BlockPos[] positions = new BlockPos[32];
			int count = 0;

			for (int i = 0; i < 32; i++) {
				int x = pos.getX() + (int) (random.nextGaussian() * 2);
				int z = pos.getZ() + (int) (random.nextGaussian() * 2);
				int y = pos.getY() + random.nextInt(6);

				boolean foundValidPosition = false;

				for (int j = 0; j < 6; j++) {
					BlockPos npos = new BlockPos(x, y - j, z);
					if (npos.getY() > 31) {
						under = paulevs.betternether.world.WorldUtils.getBlockState(world, npos.down()).getBlock();
						if (under == BlocksRegister.BLOCK_NETHER_MYCELIUM && paulevs.betternether.world.WorldUtils.getBlockState(world, npos).getBlock() == Blocks.AIR) {
							positions[count++] = npos;
							foundValidPosition = true;
						}
					} else {
						break;
					}
				}

				if (foundValidPosition) {
					break;
				}
			}

			if (count > 0) {
				IBlockState moldState = BlocksRegister.BLOCK_RED_MOLD.getDefaultState();

				world.captureBlockSnapshots = true;

				for (int i = 0; i < count; i++) {
					BlockPos npos = positions[i];
					WorldUtils.setBlockState(world, npos, moldState);
				}

				world.captureBlockSnapshots = false;
				world.capturedBlockSnapshots.clear();
			}
		}
	}
}
