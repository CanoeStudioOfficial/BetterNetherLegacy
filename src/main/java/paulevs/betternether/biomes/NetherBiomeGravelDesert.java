package paulevs.betternether.biomes;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlockNetherCactus;
import paulevs.betternether.blocks.BlocksRegister;

public class NetherBiomeGravelDesert extends NetherBiome {
	public NetherBiomeGravelDesert(String name) {
		super(name);
	}

	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random) {
		BiomeSurfaceRules.setFloor(world, pos, net.minecraft.init.Blocks.GRAVEL.getDefaultState());
		for (int i = 1; i <= 4; i++) {
			if (BiomeSurfaceRules.volumeNoise(pos.down(i)) > -0.15D) {
				BiomeSurfaceRules.setFloor(world, pos.down(i), net.minecraft.init.Blocks.GRAVEL.getDefaultState());
			}
		}
	}

	@Override
	public void genFloorObjects(World world, BlockPos pos, Random random) {
		if (random.nextFloat() <= plantDensity && paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() == Blocks.GRAVEL && ((random.nextInt(16) == 0 || getFeatureNoise(pos) > 0.3))) {
			if (BlocksRegister.BLOCK_NETHER_CACTUS != Blocks.AIR && random.nextInt(8) == 0) {
				int h = 1 + random.nextInt(3);
				for (int i = 1; i < h; i++) {
					if (paulevs.betternether.world.WorldUtils.getBlockState(world, pos.up(i)).getBlock() != Blocks.AIR) {
						h = i;
						break;
					}
				}
				for (int i = 1; i < h; i++) {
					WorldUtils.setBlockState(world, pos.up(i), BlocksRegister.BLOCK_NETHER_CACTUS.getDefaultState().withProperty(BlockNetherCactus.SHAPE, BlockNetherCactus.EnumShape.SIDE));
				}
				WorldUtils.setBlockState(world, pos.up(h), BlocksRegister.BLOCK_NETHER_CACTUS.getDefaultState());
			} else if (random.nextInt(7) == 0) {
				if (BlocksRegister.BLOCK_BARREL_CACTUS != Blocks.AIR && random.nextBoolean()) {
					WorldUtils.setBlockState(world, pos.up(), BlocksRegister.BLOCK_BARREL_CACTUS.getDefaultState());
				} else if (BlocksRegister.BLOCK_AGAVE != Blocks.AIR) {
					WorldUtils.setBlockState(world, pos.up(), BlocksRegister.BLOCK_AGAVE.getDefaultState());
				}
			}
		}
	}
}

