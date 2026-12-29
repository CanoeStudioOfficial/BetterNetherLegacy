package paulevs.betternether.biomes;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.world.BNWorldGenerator;

public class NetherMushroomForestEdge extends NetherMushroomForest
{
	public NetherMushroomForestEdge(String name)
	{
		super(name);
	}
	
	public boolean isEdge() {
		return true;
	}

	@Override
	public void genFloorObjects(World world, BlockPos pos, Random random)
	{
		if (random.nextFloat() <= plantDensity)
		{
			if (paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() == BlocksRegister.BLOCK_NETHER_MYCELIUM || paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() == Blocks.MYCELIUM)
			{
				if (BNWorldGenerator.hasRedMushroomGen && random.nextInt(27) == 0)
					BNWorldGenerator.redMushroomGen.generate(world, pos, random);
				else if (BNWorldGenerator.hasBrownMushroomGen && random.nextInt(26) == 0)
					BNWorldGenerator.brownMushroomGen.generate(world, pos, random);
				else if (BNWorldGenerator.hasOrangeMushroomGen && random.nextInt(40) == 0)
					BNWorldGenerator.orangeMushroomGen.generate(world, pos, random);
				else if (BNWorldGenerator.hasRedMoldGen && random.nextInt(32) == 0)
					BNWorldGenerator.redMoldGen.generate(world, pos, random);
				else if (BNWorldGenerator.hasGrayMoldGen && random.nextInt(30) == 0)
					BNWorldGenerator.grayMoldGen.generate(world, pos, random);
				else if (random.nextInt(8) == 0)
					if (random.nextBoolean())
						WorldUtils.setBlockState(world, pos.up(), Blocks.RED_MUSHROOM.getDefaultState());
					else
						WorldUtils.setBlockState(world, pos.up(), Blocks.BROWN_MUSHROOM.getDefaultState());
			}
			else if (ConfigLoader.isTerrain(paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock()) && random.nextBoolean() && BlocksRegister.BLOCK_NETHER_GRASS != Blocks.AIR)
			{
				WorldUtils.setBlockState(world, pos.up(), BlocksRegister.BLOCK_NETHER_GRASS.getDefaultState());
			}
		}
	}
	
	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random) {
		IBlockState top = BiomeSurfaceRules.noise(pos, 0.06D) < -0.25D
				? net.minecraft.init.Blocks.SOUL_SAND.getDefaultState()
				: BlocksRegister.BLOCK_NETHER_MYCELIUM.getDefaultState();
		BiomeSurfaceRules.setFloor(world, pos, top);
		BiomeSurfaceRules.setBelow(world, pos, 2, net.minecraft.init.Blocks.NETHERRACK.getDefaultState());
	}
}

