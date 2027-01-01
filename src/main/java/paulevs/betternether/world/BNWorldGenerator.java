package paulevs.betternether.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import paulevs.betternether.noise.SimplexNoise;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import paulevs.betternether.biomes.BiomeRegister;
import paulevs.betternether.biomes.NetherAPIBiomes;
import paulevs.betternether.biomes.NetherBiome;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.noise.Dither;
import paulevs.betternether.noise.WorleyNoiseIDDistorted3D;
import paulevs.betternether.structures.city.CityStructureManager;

/**
 * 1.12.2 entry point for the modern BetterNether world generation pipeline.
 *
 * <p>The old 1.12 populator (legacy structure density, global structures and the
 * per-block biome object loop) has been removed. Generation is split into the
 * same phases as BetterNether 26.3:</p>
 * <ol>
 *     <li>terrain shaping + SDF caves ({@link TerrainShaper}, {@link CaveGenerator});</li>
 *     <li>biome structure pass ({@link CityStructureManager});</li>
 *     <li>biome surface rules ({@link NetherBiome#genSurfColumn}/{@link NetherBiome#genCeilColumn});</li>
 *     <li>data-driven placed/configured features ({@link FeatureGenerator}).</li>
 * </ol>
 */
public class BNWorldGenerator
{
	public static boolean enablePlayerDamage;
	public static boolean enableMobDamage;

	private static WorleyNoiseIDDistorted3D noise3d;
	private static WorleyNoiseIDDistorted3D subbiomesNoise;
	private static Dither dither;
	private static double biomeSizeXZ;
	private static double biomeSizeY;
	private static double subBiomeSize;

	// RetroFuture 3D climate simulation (26.3 WoVer 3D biome data approximation)
	private static SimplexNoise climateNoiseX;
	private static SimplexNoise climateNoiseY;
	private static SimplexNoise climateNoiseZ;
	private static long climateSeed = Long.MIN_VALUE;
	private static long climateCacheSalt = 0L;
	private static double climateScaleXZ = 0.0025D;
	private static double climateScaleY = 0.005D;
	private static final ThreadLocal<HashMap<Long, NetherBiome>> BIOME_CACHE =
			ThreadLocal.<HashMap<Long, NetherBiome>>withInitial(HashMap::new);

	private static CityStructureManager cityManager;
	private static NetherStructureGenerator structureGenerator;

	private static final int SURFACE_MIN_Y = 5;
	private static final int SURFACE_MAX_Y = 124;

	public static void init(World world)
	{
		long seed = world.getSeed();
		noise3d = new WorleyNoiseIDDistorted3D(seed, Integer.MAX_VALUE);
		subbiomesNoise = new WorleyNoiseIDDistorted3D(~seed, 256);
		dither = new Dither(seed);
		initClimateNoise(seed);
		climateCacheSalt = ((long) System.identityHashCode(world) << 32) ^ System.nanoTime();
		BIOME_CACHE.get().clear();
		if (ConfigLoader.hasCities())
		{
			cityManager = new CityStructureManager(seed);
			cityManager.load(world);
			cityManager.setDistance(ConfigLoader.getCityDistance());
		}
		else
		{
			cityManager = null;
		}
		structureGenerator = new NetherStructureGenerator(seed);
		structureGenerator.load(world);
	}

	public static void save(World world)
	{
		if (cityManager != null)
			cityManager.save(world);
		if (structureGenerator != null)
			structureGenerator.save(world);
	}

	/**
	 * Modern terrain phase (runs before population): height shaping + SDF cave carving.
	 */
	public static void generateTerrain(World world, int cx, int cz)
	{
		if (!world.isRemote)
		{
			TerrainShaper.shapeChunk(world, cx, cz);
			CaveGenerator.carveChunk(world, cx, cz);
		}
	}

	/**
	 * Modern structure phase: BetterNether 26.3 nether city placement.
	 */
	public static void onChunkLoad(World world, int cx, int cz)
	{
		if (structureGenerator != null)
		{
			structureGenerator.onChunkLoad(world, cx, cz);
		}
	}

	public static void generateStructures(World world, int cx, int cz)
	{
		if (structureGenerator != null)
		{
			structureGenerator.generate(world, cx, cz);
		}
		if (cityManager != null)
		{
			cityManager.generate(world, cx, cz);
		}
	}

	/**
	 * Modern feature phase (runs after terrain and structures): applies the
	 * per-biome surface rules and the 26.3 placed features.
	 */
	public static void generate(World world, int cx, int cz, Random r)
	{
		if (!world.isRemote)
		{
			Random random = new Random(world.getSeed() ^ (new ChunkPos(cx, cz).hashCode() * 49376522L));
			applySurfaceRules(world, cx, cz, random);
			FeatureGenerator.decorateChunk(world, cx, cz, random);
		}
	}

	/**
	 * Applies the modern biome surface predicates to exposed natural terrain.
	 * Floor blocks (air above) and ceiling blocks (air below) are resolved by
	 * {@link NetherBiome#genSurfColumn} / {@link NetherBiome#genCeilColumn}.
	 */
	private static void applySurfaceRules(World world, int cx, int cz, Random random)
	{
		int baseX = cx << 4;
		int baseZ = cz << 4;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int x = 0; x < 16; x++)
		{
			int wx = baseX + x;
			for (int z = 0; z < 16; z++)
			{
				int wz = baseZ + z;
				for (int y = SURFACE_MAX_Y; y >= SURFACE_MIN_Y; y--)
				{
					cursor.setPos(wx, y, wz);
					IBlockState state = WorldUtils.getBlockState(world, cursor);
					if (!state.getMaterial().isSolid() || state.getBlock() == Blocks.BEDROCK)
					{
						continue;
					}
					boolean floor = WorldUtils.isAirBlock(world, cursor.up());
					boolean ceiling = !floor && WorldUtils.isAirBlock(world, cursor.down());
					if (!floor && !ceiling)
					{
						continue;
					}
					NetherBiome biome = getBiome(world, cursor);
					if (biome == null)
					{
						continue;
					}
					if (floor)
					{
						biome.genSurfColumn(world, cursor, random);
					}
					else
					{
						biome.genCeilColumn(world, cursor, random);
					}
				}
			}
		}
	}

	private static boolean isEdge(World world, NetherBiome centerID, int x, int y, int z, int distance)
	{
		return distance > 0 && (centerID != getBiome(world, x + distance, y, z) ||
				centerID != getBiome(world, x - distance, y, z) ||
				centerID != getBiome(world, x, y + distance, z) ||
				centerID != getBiome(world, x, y - distance, z) ||
				centerID != getBiome(world, x, y, z + distance) ||
				centerID != getBiome(world, x, y, z - distance));
	}

	private static void initClimateNoise(long seed)
	{
		if (climateSeed != seed)
		{
			Random random = new Random(seed);
			climateNoiseX = new SimplexNoise(new Random(random.nextLong()));
			climateNoiseY = new SimplexNoise(new Random(random.nextLong()));
			climateNoiseZ = new SimplexNoise(new Random(random.nextLong()));
			climateSeed = seed;
		}
	}

	private static NetherBiome getBiome(World world, int x, int y, int z)
	{
		if (climateNoiseX != null && !BiomeRegister.getClimateBiomes().isEmpty())
		{
			HashMap<Long, NetherBiome> cache = BIOME_CACHE.get();
			long key = climateKey(x, y, z);
			NetherBiome cached = cache.get(key);
			if (cached != null)
			{
				return cached;
			}
			NetherBiome selected = selectClimateBiome(world, x, y, z);
			if (selected != null)
			{
				if (cache.size() > 8192)
				{
					cache.clear();
				}
				cache.put(key, selected);
				return selected;
			}
		}
		// Legacy fallback (used only before the climate table is initialized).
		if (dither == null || noise3d == null)
		{
			return null;
		}
		double px = (double) dither.ditherX(x, y, z) * biomeSizeXZ;
		double py = (double) dither.ditherY(x, y, z) * biomeSizeY;
		double pz = (double) dither.ditherZ(x, y, z) * biomeSizeXZ;
		List<NetherBiome> fallback = BiomeRegister.getClimateBiomes();
		if (fallback == null || fallback.isEmpty())
		{
			return null;
		}
		return WeightedRandom.getRandomItem(new Random(noise3d.GetValue(px, py, pz)), fallback);
	}

	private static long climateKey(int x, int y, int z)
	{
		return ((((long) (x >> 2) & 0x3FFFFFFL) << 36)
				| (((long) (z >> 2) & 0x3FFFFFFL) << 10)
				| (((long) (y >> 2) & 0xFFL) << 2)) ^ climateCacheSalt;
	}

	/**
	 * Simulates 26.3's 3D nether biome climate placement with RetroFuture's
	 * 3D Simplex noise. Each biome stores its 26.3 climate target and is picked
	 * by the nearest 3D climate point; equal targets share their cell by config weight.
	 */
	private static NetherBiome selectClimateBiome(World world, int x, int y, int z)
	{
		List<NetherBiome> candidates = BiomeRegister.getClimateBiomes();
		float cx = climateNoiseX.get(x * climateScaleXZ, y * climateScaleY, z * climateScaleXZ) * 1.5F;
		float cy = climateNoiseY.get(x * climateScaleXZ, y * climateScaleY, z * climateScaleXZ) * 1.5F;
		float cz = climateNoiseZ.get(x * climateScaleXZ, y * climateScaleY, z * climateScaleXZ) * 1.5F;
		cx = Math.max(-1.0F, Math.min(1.0F, cx));
		cy = Math.max(-1.0F, Math.min(1.0F, cy));
		cz = Math.max(-1.0F, Math.min(1.0F, cz));

		double bestScore = Double.MAX_VALUE;
		List<NetherBiome> ties = new ArrayList<NetherBiome>();
		for (int i = 0; i < candidates.size(); i++)
		{
			NetherBiome biome = candidates.get(i);
			double dx = cx - biome.getClimateX();
			double dy = cy - biome.getClimateY();
			double dz = cz - biome.getClimateZ();
			if (biome.isVertical())
			{
				dy *= 0.6D;
			}
			double score = dx * dx + dy * dy + dz * dz;
			if (score < bestScore - 1.0E-7D)
			{
				bestScore = score;
				ties.clear();
				ties.add(biome);
			}
			else if (score <= bestScore + 1.0E-7D)
			{
				ties.add(biome);
			}
		}
		if (ties.isEmpty())
		{
			return null;
		}
		if (ties.size() == 1)
		{
			return ties.get(0);
		}
		int totalWeight = 0;
		for (int i = 0; i < ties.size(); i++)
		{
			totalWeight += Math.max(1, ties.get(i).itemWeight);
		}
		long seed = (long) x * 341873128712L ^ (long) y * 132897987541L ^ (long) z * 42317861L;
		if (world != null)
		{
			seed ^= world.getSeed();
		}
		int roll = new Random(seed).nextInt(totalWeight);
		for (int i = 0; i < ties.size(); i++)
		{
			roll -= Math.max(1, ties.get(i).itemWeight);
			if (roll < 0)
			{
				return ties.get(i);
			}
		}
		return ties.get(0);
	}

	public static void updateGenSettings()
	{
		biomeSizeXZ = 1.0 / (double) ConfigLoader.getBiomeSizeXZ();
		biomeSizeY = 1.0 / (double) ConfigLoader.getBiomeSizeY();
		subBiomeSize = biomeSizeXZ * 3;
		climateScaleXZ = 0.0025D * (100.0D / Math.max(1, ConfigLoader.getBiomeSizeXZ()));
		climateScaleY = 0.005D * (32.0D / Math.max(1, ConfigLoader.getBiomeSizeY()));
	}

	public static void setPlantDensity(float density)
	{
		// Modern placed features use the 26.3 data-driven counts instead of the old global plant density.
	}

	public static void setStructureDensity(float density)
	{
		// Modern structures are placed through the 26.3 structure pass.
	}

	public static int getSubBiome(int x, int y, int z)
	{
		double px = (double) dither.ditherX(x, y, z) * subBiomeSize;
		double py = (double) dither.ditherY(x, y, z) * subBiomeSize;
		double pz = (double) dither.ditherZ(x, y, z) * subBiomeSize;
		return subbiomesNoise.GetValue(px, py, pz);
	}

	public static NetherBiome getBiome(World world, BlockPos pos)
	{
		NetherBiome biome = getBiome(world, pos.getX(), pos.getY(), pos.getZ());
		if (biome != null
				&& isEdge(world, biome, pos.getX(), pos.getY(), pos.getZ(), biome.getEdgeSize()))
		{
			biome = biome.getEdge();
		}
		return biome;
	}

	public static BlockPos getNearestCity(World world, int cx, int cz)
	{
		return cityManager != null ? cityManager.getNearestStructure(world, cx, cz) : null;
	}

	public static boolean isInsideCity(World world, BlockPos pos)
	{
		return cityManager != null && cityManager.isInsideCity(world, pos);
	}

	public static void setOreDensity(float density)
	{
		// Ores are generated by the placed ore features in FeatureGenerator.
	}
}
