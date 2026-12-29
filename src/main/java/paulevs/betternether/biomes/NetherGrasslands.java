package paulevs.betternether.biomes;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.structures.plants.StructureReeds;
import paulevs.betternether.world.BNWorldGenerator;

public class NetherGrasslands extends NetherBiome 
{
	public NetherGrasslands(String name)
	{
		super(name);
	}

	@Override
	public void genFloorObjects(World world, BlockPos pos, Random random)
	{
		Block ground = paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock();
		if (random.nextFloat() <= plantDensity && ConfigLoader.isGenTerrain(ground) || ground == Blocks.SOUL_SAND)
		{
			boolean reeds = false;
			if (BlocksRegister.BLOCK_NETHER_REED != Blocks.AIR && random.nextInt(4) == 0)
				reeds = StructureReeds.generate(world, pos, random);
			if (!reeds)
			{
				if (BNWorldGenerator.hasWartsGen && ground == Blocks.SOUL_SAND && random.nextInt(2) == 0)
					WorldUtils.setBlockState(world, pos.up(), Blocks.NETHER_WART.getDefaultState().withProperty(BlockNetherWart.AGE, Integer.valueOf(random.nextInt(4))));
				else if (BNWorldGenerator.hasMagmaFlowerGen && pos.getY() < 37 && pos.getY() > 23 && random.nextInt(32) == 0)
					BNWorldGenerator.magmaFlowerGen.generate(world, pos, random);
				else if (BNWorldGenerator.hasSmokerGen && random.nextInt(16) == 0)
					BNWorldGenerator.smokerGen.generate(world, pos, random);
				else if (BNWorldGenerator.hasInkBushGen && random.nextInt(16) == 0)
					BNWorldGenerator.inkBushGen.generate(world, pos, random);
				else if (BNWorldGenerator.hasEggPlantGen && random.nextInt(16) == 0)
					BNWorldGenerator.eggPlantGen.generate(world, pos, random);
				else if (BNWorldGenerator.hasBlackAppleGen && random.nextInt(16) == 0)
					BNWorldGenerator.blackAppleGen.generate(world, pos, random);
				else if (BlocksRegister.BLOCK_BLACK_BUSH != Blocks.AIR && random.nextInt(6) == 0 && getFeatureNoise(pos) > 0.3)
					WorldUtils.setBlockState(world, pos.up(), BlocksRegister.BLOCK_BLACK_BUSH.getDefaultState());
				else if (BlocksRegister.BLOCK_WART_SEED != Blocks.AIR && random.nextInt(5) == 0)
					WorldUtils.setBlockState(world, pos.up(), BlocksRegister.BLOCK_WART_SEED.getDefaultState().withProperty(BlockDirectional.FACING, EnumFacing.UP));
				else if (BlocksRegister.BLOCK_NETHER_GRASS != Blocks.AIR && random.nextInt(4) != 0)
					WorldUtils.setBlockState(world, pos.up(), BlocksRegister.BLOCK_NETHER_GRASS.getDefaultState());
			}
		}
	}

	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random) {
		BiomeSurfaceRules.floorMix(world, pos, 0.055D,
				BiomeSurfaceRules.soulSoil(), net.minecraft.init.Blocks.SOUL_SAND.getDefaultState(),
				BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(), net.minecraft.init.Blocks.NETHERRACK.getDefaultState());
		for (int i = 1; i <= 2; i++) {
			BlockPos below = pos.down(i);
			IBlockState sub = BiomeSurfaceRules.pickNoise(below, 0.055D,
					BiomeSurfaceRules.soulSoil(), net.minecraft.init.Blocks.SOUL_SAND.getDefaultState(),
					net.minecraft.init.Blocks.NETHERRACK.getDefaultState());
			BiomeSurfaceRules.setFloor(world, below, sub);
		}
	}
}

