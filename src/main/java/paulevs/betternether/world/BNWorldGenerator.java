package paulevs.betternether.world;

import java.util.Random;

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

	private static CityStructureManager cityManager;

	private static final int SURFACE_MIN_Y = 5;
	private static final int SURFACE_MAX_Y = 124;

	public static void init(World world)
	{
		long seed = world.getSeed();
		noise3d = new WorleyNoiseIDDistorted3D(seed, Integer.MAX_VALUE);
		subbiomesNoise = new WorleyNoiseIDDistorted3D(~seed, 256);
		dither = new Dither(seed);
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
	}

	public static void save(World world)
	{
		if (cityManager != null)
			cityManager.save(world);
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
	public static void generateStructures(World world, int cx, int cz)
	{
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

	private static NetherBiome getBiome(World world, int x, int y, int z)
	{
		double px = (double) dither.ditherX(x, y, z) * biomeSizeXZ;
		double py = (double) dither.ditherY(x, y, z) * biomeSizeY;
		double pz = (double) dither.ditherZ(x, y, z) * biomeSizeXZ;
		Biome biome = world.getBiome(new BlockPos(x, y, z));
		return WeightedRandom.getRandomItem(new Random(noise3d.GetValue(px, py, pz)), BiomeRegister.getBiomesForMCBiome(biome));
	}

	public static void updateGenSettings()
	{
		biomeSizeXZ = 1.0 / (double) ConfigLoader.getBiomeSizeXZ();
		biomeSizeY = 1.0 / (double) ConfigLoader.getBiomeSizeY();
		subBiomeSize = biomeSizeXZ * 3;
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
		// With Nether API installed the registered MC biome already contains the
		// exact BetterNether biome (including sub-biomes and edge biomes).
		Biome mcBiome = world.getBiome(pos);
		NetherBiome direct = NetherAPIBiomes.getNetherBiome(mcBiome);
		if (direct != null)
		{
			return direct;
		}
		NetherBiome biome = getBiome(world, pos.getX(), pos.getY(), pos.getZ());
		if (isEdge(world, biome, pos.getX(), pos.getY(), pos.getZ(), biome.getEdgeSize()))
			biome = biome.getEdge();
		else
			biome = biome.getSubBiome(pos.getX(), pos.getY(), pos.getZ());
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
