package paulevs.betternether.biomes;


import paulevs.betternether.world.WorldUtils;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.config.ConfigLoader;
import com.canoestudio.retrofuturecore.worldgen.pack.noise.Simplex;

/**
 * Configurable biome used to port BetterNether 26.3 biomes.
 * Holds the high-version surface rules, feature set, city weight and ambience data.
 */
public class ConfigurableNetherBiome extends NetherBiome
{
	// 使用 RetroFutureCore 的 Simplex 噪声
	private static final Simplex SURFACE_NOISE = new Simplex(new java.util.Random(1337L));

	private final IBlockState surface;
	private IBlockState secondarySurface;
	private IBlockState tertiarySurface;
	private IBlockState ceilingSurface;
	private IBlockState ceilingSecondarySurface;
	private IBlockState subsurface;
	private double secondaryThreshold = -0.25D;
	private double tertiaryThreshold = 0.85D;
	private double ceilingThreshold = -0.25D;
	private int surfaceDepth = 1;

	private final Block[] floorPlants;
	private final Block[] wallPlants;
	private final Block[] ceilPlants;

	private boolean subBiome;
	private boolean edgeBiome;
	private int defaultWeight = 1;

	public ConfigurableNetherBiome(String name, IBlockState surface, Block[] floorPlants, Block[] wallPlants, Block[] ceilPlants)
	{
		super(name);
		this.surface = surface;
		this.floorPlants = floorPlants;
		this.wallPlants = wallPlants;
		this.ceilPlants = ceilPlants;
	}

	public IBlockState getSurfaceState()
	{
		return this.surface;
	}

	public ConfigurableNetherBiome setSecondary(IBlockState state, double threshold)
	{
		this.secondarySurface = state;
		this.secondaryThreshold = threshold;
		return this;
	}

	public ConfigurableNetherBiome setTertiary(IBlockState state, double threshold)
	{
		this.tertiarySurface = state;
		this.tertiaryThreshold = threshold;
		return this;
	}

	public ConfigurableNetherBiome setCeiling(IBlockState state, IBlockState secondary, double threshold)
	{
		this.ceilingSurface = state;
		this.ceilingSecondarySurface = secondary;
		this.ceilingThreshold = threshold;
		return this;
	}

	public ConfigurableNetherBiome setSubsurface(IBlockState state, int depth)
	{
		this.subsurface = state;
		this.surfaceDepth = Math.max(1, depth);
		return this;
	}

	public ConfigurableNetherBiome setSubBiome(boolean sub, int weight)
	{
		this.subBiome = sub;
		this.defaultWeight = weight;
		return this;
	}

	public ConfigurableNetherBiome setEdgeBiome(boolean edge)
	{
		this.edgeBiome = edge;
		return this;
	}

	public ConfigurableNetherBiome setWeight(int weight)
	{
		this.defaultWeight = weight;
		return this;
	}

	public ConfigurableNetherBiome addExtraFeatures(String... ids)
	{
		this.addFeatures(ids);
		return this;
	}

	public ConfigurableNetherBiome setCity(boolean enabled, float weight)
	{
		this.hasNetherCity = enabled;
		this.cityWeight = weight;
		return this;
	}

	public ConfigurableNetherBiome setTerrainHeight(float height)
	{
		this.terrainHeight = height;
		return this;
	}

	public ConfigurableNetherBiome setAmbience(int fog, SoundEvent ambient, SoundEvent random, float randomChance,
			SoundEvent music, int minDelay, int maxDelay, int particle, float particleChance)
	{
		super.configureAmbience(fog, ambient, random, randomChance, music, minDelay, maxDelay, particle, particleChance);
		return this;
	}

	@Override
	public boolean isSub()
	{
		return this.subBiome;
	}

	@Override
	public boolean isEdge()
	{
		return this.edgeBiome;
	}

	@Override
	public int getDefaultWeight()
	{
		return this.defaultWeight;
	}

	@Override
	public Block getFloorPlant(Random random)
	{
		return pick(this.floorPlants, random);
	}

	@Override
	public Block getWallPlant(Random random)
	{
		return pick(this.wallPlants, random);
	}

	@Override
	public Block getCeilPlant(Random random)
	{
		return pick(this.ceilPlants, random);
	}

	private static Block pick(Block[] blocks, Random random)
	{
		if (blocks == null || blocks.length == 0)
		{
			return null;
		}
		return blocks[random.nextInt(blocks.length)];
	}

	private static boolean canReplaceSurface(Block block)
	{
		return block == Blocks.NETHERRACK || block == Blocks.SOUL_SAND || block == Blocks.GRAVEL
				|| block == Blocks.MYCELIUM || ConfigLoader.isGenTerrain(block);
	}

	private double noiseAt(BlockPos pos, double scale)
	{
		return SURFACE_NOISE.get(pos.getX() * scale, pos.getY() * scale, pos.getZ() * scale);
	}

	@Override
	public void genSurfColumn(World world, BlockPos pos, Random random)
	{
		IBlockState current = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
		if (!canReplaceSurface(current.getBlock()))
		{
			return;
		}

		IBlockState top = this.surface;
		if (this.tertiarySurface != null || this.secondarySurface != null)
		{
			double n = this.noiseAt(pos, 0.055D);
			if (this.tertiarySurface != null && n > this.tertiaryThreshold)
			{
				top = this.tertiarySurface;
			}
			else if (this.secondarySurface != null && n < this.secondaryThreshold)
			{
				top = this.secondarySurface;
			}
		}

		if (top != null)
		{
			WorldUtils.setBlockState(world, pos, top, 2);
		}
		if (this.subsurface != null && this.surfaceDepth > 1)
		{
			for (int i = 1; i < this.surfaceDepth; i++)
			{
				BlockPos below = pos.down(i);
				if (below.getY() > 0 && canReplaceSurface(paulevs.betternether.world.WorldUtils.getBlockState(world, below).getBlock()))
				{
					WorldUtils.setBlockState(world, below, this.subsurface, 2);
				}
			}
		}
	}

	@Override
	public void genCeilColumn(World world, BlockPos pos, Random random)
	{
		if (this.ceilingSurface == null)
		{
			return;
		}
		if (!canReplaceSurface(paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock()))
		{
			return;
		}
		IBlockState top = this.ceilingSurface;
		if (this.ceilingSecondarySurface != null && this.noiseAt(pos, 0.055D) < this.ceilingThreshold)
		{
			top = this.ceilingSecondarySurface;
		}
		WorldUtils.setBlockState(world, pos, top, 2);
	}

	@Override
	public void genFloorObjects(World world, BlockPos pos, Random random)
	{
		// High-version vegetation, trees and patches are placed by FeatureGenerator.
	}

	@Override
	public void genCeilObjects(World world, BlockPos pos, Random random)
	{
		// High-version vines and ceiling features are placed by FeatureGenerator.
	}

	@Override
	public void genWallObjects(World world, BlockPos origin, BlockPos pos, Random random)
	{
		// High-version wall plants are placed by FeatureGenerator.
	}
}
