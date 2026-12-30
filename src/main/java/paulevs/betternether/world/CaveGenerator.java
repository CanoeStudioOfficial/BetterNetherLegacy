package paulevs.betternether.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.noise.OpenSimplexNoise;

/**
 * 1.12.2 port of BetterNether 26.3 StructureCaves (SDF cave carver).
 */
public final class CaveGenerator
{
	private static OpenSimplexNoise heightNoise;
	private static OpenSimplexNoise rigidNoise;
	private static OpenSimplexNoise distortX;
	private static OpenSimplexNoise distortY;
	private static long noiseSeed = Long.MIN_VALUE;

	private static final IBlockState AIR = Blocks.AIR.getDefaultState();

	private CaveGenerator() {}

	private static synchronized void initNoise(long seed)
	{
		if (noiseSeed == seed)
		{
			return;
		}
		Random random = new Random(seed);
		heightNoise = new OpenSimplexNoise(random.nextLong());
		rigidNoise = new OpenSimplexNoise(random.nextLong());
		distortX = new OpenSimplexNoise(random.nextLong());
		distortY = new OpenSimplexNoise(random.nextLong());
		noiseSeed = seed;
	}

	private static double getHeight(int x, int z)
	{
		return heightNoise.eval(x * 0.01, z * 0.01) * 32 + 64;
	}

	private static double getRigid(int x, int z)
	{
		return Math.abs(rigidNoise.eval(
				x * 0.02 + distortX.eval(x * 0.05, z * 0.05) * 0.2,
				z * 0.02 + distortY.eval(x * 0.05, z * 0.05) * 0.2)) * 0.6;
	}

	private static double mix(double dist1, double dist2, double blend)
	{
		return dist1 * (1 - blend) + dist2 * blend;
	}

	private static double opSmoothUnion(double dist1, double dist2, double blend)
	{
		double h = 0.5 + 0.5 * (dist2 - dist1) / blend;
		h = h > 1 ? 1 : h < 0 ? 0 : h;
		return mix(dist2, dist1, h) - blend * h * (1 - h);
	}

	public static void carveChunk(World world, int cx, int cz)
	{
		initNoise(world.getSeed());
		int baseX = cx << 4;
		int baseZ = cz << 4;
		int offset = (int) (getHeight(baseX + 8, baseZ + 8) - 12);
		// Keep the mask per invocation. Chunk generation can overlap when a
		// server generates neighbouring chunks asynchronously.
		boolean[][][] mask = new boolean[16][24][16];
		boolean isVoid = true;

		for (int x = 0; x < 16; x++)
		{
			int wx = baseX + x;
			for (int z = 0; z < 16; z++)
			{
				int wz = baseZ + z;
				double height = getHeight(wx, wz);
				double rigid = getRigid(wx, wz);
				for (int y = 0; y < 24; y++)
				{
					int wy = offset + y;
					if (wy < 1 || wy > 126)
					{
						mask[x][y][z] = false;
						continue;
					}
					double hRigid = Math.abs(wy - height);
					double sdf = -opSmoothUnion(-hRigid / 30, -rigid, 0.15);
					if (sdf < 0.15)
					{
						mask[x][y][z] = true;
						isVoid = false;
					}
					else
					{
						mask[x][y][z] = false;
					}
				}
			}
		}

		if (isVoid)
		{
			return;
		}

		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int x = 0; x < 16; x++)
		{
			int wx = baseX + x;
			for (int z = 0; z < 16; z++)
			{
				int wz = baseZ + z;
				for (int y = 23; y >= 0; y--)
				{
					if (!mask[x][y][z])
					{
						continue;
					}
					int wy = offset + y;
					cursor.setPos(wx, wy, wz);
					Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
					if (!isTerrain(block))
					{
						continue;
					}
					// BetterNether 26.3's StructureCaves only carves natural terrain.
					// The vanilla Nether generator owns the lava sea and must keep its
					// fluid states intact.
					paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, AIR, 18);
				}
			}
		}
	}

	private static boolean isTerrain(Block block)
	{
		return block == Blocks.NETHERRACK || block == Blocks.SOUL_SAND || block == Blocks.GRAVEL
				|| ConfigLoader.isGenTerrain(block);
	}
}
