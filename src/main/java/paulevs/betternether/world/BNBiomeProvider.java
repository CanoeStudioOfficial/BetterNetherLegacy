package paulevs.betternether.world;

import java.util.List;
import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.init.Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import paulevs.betternether.biomes.NetherAPIBiomes;
import paulevs.betternether.biomes.NetherBiome;

/**
 * 3D climate-backed 1.12.2 BiomeProvider. The vanilla chunk format stores a 2D
 * biome column array, so this provider samples the climate selector at mid-height
 * (y=64) to keep MC biome-based spawns/ambience aligned with generated terrain;
 * BNWorldGenerator still uses the full (x,y,z) selector for surfaces and features.
 */
public final class BNBiomeProvider extends BiomeProvider
{
	private final World world;

	public BNBiomeProvider(World world)
	{
		super();
		this.world = world;
	}

	private Biome biomeAt(int x, int z)
	{
		NetherBiome nether = BNWorldGenerator.getBiome(world, new BlockPos(x, 64, z));
		if (nether == null)
		{
			return Biomes.HELL;
		}
		Biome biome = NetherAPIBiomes.getWrapper(nether);
		return biome == null ? Biomes.HELL : biome;
	}

	@Override
	public Biome getBiome(BlockPos pos, Biome defaultBiome)
	{
		NetherBiome nether = BNWorldGenerator.getBiome(world, pos);
		if (nether != null)
		{
			Biome biome = NetherAPIBiomes.getWrapper(nether);
			if (biome != null)
			{
				return biome;
			}
		}
		return defaultBiome == null ? Biomes.HELL : defaultBiome;
	}

	@Override
	public Biome[] getBiomesForGeneration(Biome[] biomes, int x, int z, int width, int height)
	{
		if (biomes == null || biomes.length < width * height)
		{
			biomes = new Biome[width * height];
		}
		for (int dx = 0; dx < width; dx++)
		{
			for (int dz = 0; dz < height; dz++)
			{
				biomes[dx + dz * width] = biomeAt(x + dx, z + dz);
			}
		}
		return biomes;
	}

	@Override
	public Biome[] getBiomes(@Nullable Biome[] listToReuse, int x, int z, int width, int length, boolean cacheFlag)
	{
		if (listToReuse == null || listToReuse.length < width * length)
		{
			listToReuse = new Biome[width * length];
		}
		for (int dx = 0; dx < width; dx++)
		{
			for (int dz = 0; dz < length; dz++)
			{
				listToReuse[dx + dz * width] = biomeAt(x + dx, z + dz);
			}
		}
		return listToReuse;
	}

	@Override
	public boolean areBiomesViable(int x, int z, int radius, List<Biome> allowed)
	{
		int step = Math.max(4, radius / 4);
		for (int dx = -radius; dx <= radius; dx += step)
		{
			for (int dz = -radius; dz <= radius; dz += step)
			{
				if (!allowed.contains(biomeAt(x + dx, z + dz)))
				{
					return false;
				}
			}
		}
		return true;
	}

	@Nullable
	@Override
	public BlockPos findBiomePosition(int x, int z, int range, List<Biome> biomes, Random random)
	{
		int step = 16;
		for (int dx = -range; dx <= range; dx += step)
		{
			for (int dz = -range; dz <= range; dz += step)
			{
				if (biomes.contains(biomeAt(x + dx, z + dz)))
				{
					return new BlockPos(x + dx, 0, z + dz);
				}
			}
		}
		return null;
	}
}
