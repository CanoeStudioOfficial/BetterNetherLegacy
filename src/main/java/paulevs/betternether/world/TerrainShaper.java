package paulevs.betternether.world;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.biomes.NetherBiome;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.noise.OpenSimplexNoise;

/**
 * Applies high-version style terrain height variation and the nether lava sea (y <= 31)
 * to newly populated chunks.
 */
public final class TerrainShaper
{
	public static final int LAVA_SEA_LEVEL = 31;
	private static final IBlockState NETHERRACK = Blocks.NETHERRACK.getDefaultState();
	private static final IBlockState LAVA = Blocks.LAVA.getDefaultState();
	private static final IBlockState AIR = Blocks.AIR.getDefaultState();
	private static OpenSimplexNoise heightNoise;
	private static long noiseSeed = Long.MIN_VALUE;

	private TerrainShaper() {}

	private static void initNoise(long seed)
	{
		if (noiseSeed != seed)
		{
			heightNoise = new OpenSimplexNoise(seed ^ 0x5DEECE66DL);
			noiseSeed = seed;
		}
	}

	public static void shapeChunk(World world, int cx, int cz)
	{
		initNoise(world.getSeed());
		int baseX = cx << 4;
		int baseZ = cz << 4;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		NetherBiome chunkBiome = BNWorldGenerator.getBiome(world, new BlockPos(baseX + 8, 64, baseZ + 8));
		double amplitude = chunkBiome == null ? 1.5D : 1.5D + chunkBiome.getTerrainHeight() * 10D;

		for (int x = 0; x < 16; x++)
		{
			int wx = baseX + x;
			for (int z = 0; z < 16; z++)
			{
				int wz = baseZ + z;
				int floorY = -1;
				int ceilY = -1;
				// Floor: scan upward from the bottom until the floor layer ends.
				for (int y = 5; y <= 100; y++)
				{
					cursor.setPos(wx, y, wz);
					if (isNaturalTerrain(paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock()))
					{
						floorY = y;
					}
					else if (floorY > 0)
					{
						break;
					}
				}
				// Ceiling: scan downward from the top until the ceiling layer ends.
				for (int y = 124; y >= 28; y--)
				{
					cursor.setPos(wx, y, wz);
					if (isNaturalTerrain(paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock()))
					{
						ceilY = y;
					}
					else if (ceilY > 0)
					{
						break;
					}
				}

				double n = heightNoise.eval(wx * 0.035D, wz * 0.035D);
				int floorOffset = clamp((int) Math.round(n * amplitude), -4, 4);

				if (floorY > 0 && floorOffset != 0)
				{
					if (floorOffset > 0)
					{
						for (int i = 1; i <= floorOffset; i++)
						{
							int y = floorY + i;
							if (y >= 124)
							{
								break;
							}
							cursor.setPos(wx, y, wz);
							Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
							if (block == Blocks.AIR || block == Blocks.LAVA)
							{
								paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, NETHERRACK, 18);
							}
						}
					}
					else
					{
						for (int i = 0; i < -floorOffset; i++)
						{
							int y = floorY - i;
							if (y <= 5)
							{
								break;
							}
							cursor.setPos(wx, y, wz);
							if (isNaturalTerrain(paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock()))
							{
								paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, AIR, 18);
							}
						}
					}
				}

				int ceilOffset = clamp((int) Math.round(-n * amplitude * 0.5D), -3, 3);
				if (ceilY > 0 && ceilOffset != 0)
				{
					if (ceilOffset > 0)
					{
						for (int i = 1; i <= ceilOffset; i++)
						{
							int y = ceilY + i;
							if (y >= 124)
							{
								break;
							}
							cursor.setPos(wx, y, wz);
							if (isNaturalTerrain(paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock()))
							{
								paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, AIR, 18);
							}
						}
					}
					else
					{
						for (int i = 0; i < -ceilOffset; i++)
						{
							int y = ceilY - i;
							if (y <= 5)
							{
								break;
							}
							cursor.setPos(wx, y, wz);
							Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
							if (block == Blocks.AIR)
							{
								paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, NETHERRACK, 18);
							}
						}
					}
				}

				// Nether lava sea
				for (int y = 5; y <= LAVA_SEA_LEVEL; y++)
				{
					cursor.setPos(wx, y, wz);
					if (paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock() == Blocks.AIR)
					{
						paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, LAVA, 18);
					}
				}
			}
		}
	}

	private static int clamp(int value, int min, int max)
	{
		return value < min ? min : (value > max ? max : value);
	}

	public static boolean isNaturalTerrain(Block block)
	{
		return block == Blocks.NETHERRACK || block == Blocks.SOUL_SAND || block == Blocks.GRAVEL
				|| ConfigLoader.isGenTerrain(block);
	}
}
