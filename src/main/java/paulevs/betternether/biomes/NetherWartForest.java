package paulevs.betternether.biomes;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.world.BNWorldGenerator;

public class NetherWartForest extends NetherBiome
{
	public NetherWartForest(String name)
	{
		super(name);
	}

	@Override
	public void genFloorObjects(World world, BlockPos pos, Random random)
	{
			if (random.nextFloat() <= plantDensity && paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() == Blocks.SOUL_SAND)
			{
				if (BNWorldGenerator.hasWartTreeGen && random.nextInt(15) == 0)
				{
					BNWorldGenerator.wartTreeGen.generate(world, pos, random);
				}
				else if (BNWorldGenerator.hasWartsGen && random.nextInt(3) == 0 && paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() == Blocks.SOUL_SAND && paulevs.betternether.world.WorldUtils.getBlockState(world, pos.up()).getBlock() == Blocks.AIR)
					WorldUtils.setBlockState(world, pos.up(), Blocks.NETHER_WART.getDefaultState().withProperty(BlockNetherWart.AGE, Integer.valueOf(random.nextInt(4))));
		}
	}
	
	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random) {
		IBlockState top = BiomeSurfaceRules.pickNoise(pos, 0.055D,
				BiomeSurfaceRules.soulSoil(), net.minecraft.init.Blocks.SOUL_SAND.getDefaultState(),
				BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(), net.minecraft.init.Blocks.SOUL_SAND.getDefaultState(),
				net.minecraft.init.Blocks.NETHERRACK.getDefaultState());
		BiomeSurfaceRules.setFloor(world, pos, top);
		for (int i = 1; i <= 4; i++) {
			BlockPos below = pos.down(i);
			IBlockState sub = BiomeSurfaceRules.pickNoise(below, 0.055D,
					paulevs.betternether.blocks.BuildingBlocksRegister.SOUL_SANDSTONE.getDefaultState(),
					net.minecraft.init.Blocks.SOUL_SAND.getDefaultState(),
					net.minecraft.init.Blocks.NETHERRACK.getDefaultState());
			BiomeSurfaceRules.setFloor(world, below, sub);
		}
	}
}

