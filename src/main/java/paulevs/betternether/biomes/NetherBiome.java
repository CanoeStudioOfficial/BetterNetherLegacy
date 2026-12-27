package paulevs.betternether.biomes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import paulevs.betternether.world.BNWorldGenerator;

public class NetherBiome extends WeightedRandom.Item
{
	public static final int PARTICLE_NONE = 0;
	public static final int PARTICLE_CRIMSON_SPORE = 1;
	public static final int PARTICLE_WARPED_SPORE = 2;
	public static final int PARTICLE_WHITE_ASH = 3;
	public static final int PARTICLE_ASH = 4;
	public static final int PARTICLE_MYCELIUM = 5;
	public static final int PARTICLE_PORTAL = 6;

	static NoiseGeneratorOctaves featureScatter  = new NoiseGeneratorOctaves(new Random(1337), 3);
	float plantDensity = 1;
	String name;
	NetherBiome edge;
	int edgeSize;
	List<NetherBiome> subbiomes;
	int sl;

	// BetterNether 26.3 per-biome data
	protected int fogColor = -1;
	protected SoundEvent ambientSound;
	protected SoundEvent randomAmbientSound;
	protected float randomAmbientChance = 0.0111F;
	protected SoundEvent music;
	protected int musicMinDelay = 12000;
	protected int musicMaxDelay = 24000;
	protected int ambientParticle = PARTICLE_NONE;
	protected float ambientParticleChance = 0F;
	protected boolean hasNetherCity = true;
	protected float cityWeight = 1F;
	protected float terrainHeight = 0.1F;
	protected final Set<String> extraFeatures = new HashSet<String>();
	protected int baseDefaultWeight = 1;
	
	public NetherBiome(String name)
	{
		super(1);
		this.name = name;
		edge = this;
		edgeSize = 0;
		subbiomes = new ArrayList<NetherBiome>();
	}
	
	public boolean isEdge() {
		return false;
	}
	public boolean isSub() {
		return false;
	}
	public int getDefaultWeight() {
		return baseDefaultWeight;
	}

	public void configureWeight(int weight) {
		this.baseDefaultWeight = weight;
	}
	
	public void genSurfColumn(World world, BlockPos pos, Random random) {}

	public void genCeilColumn(World world, BlockPos pos, Random random) {}
	
	public void genFloorObjects(World world, BlockPos pos, Random random) {}
	
	public void genWallObjects(World world, BlockPos origin, BlockPos pos, Random random) {}
	
	public void genCeilObjects(World world, BlockPos pos, Random random) {}

	/** Floor plant used by the high-version vegetation feature port. */
	public Block getFloorPlant(Random random)
	{
		return null;
	}

	public Block getWallPlant(Random random)
	{
		return null;
	}

	public Block getCeilPlant(Random random)
	{
		return null;
	}

	public int getFogColor()
	{
		return fogColor;
	}

	public SoundEvent getAmbientSound()
	{
		return ambientSound;
	}

	public SoundEvent getRandomAmbientSound()
	{
		return randomAmbientSound;
	}

	public float getRandomAmbientChance()
	{
		return randomAmbientChance;
	}

	public SoundEvent getMusic()
	{
		return music;
	}

	public int getMusicMinDelay()
	{
		return musicMinDelay;
	}

	public int getMusicMaxDelay()
	{
		return musicMaxDelay;
	}

	public int getAmbientParticle()
	{
		return ambientParticle;
	}

	public float getAmbientParticleChance()
	{
		return ambientParticleChance;
	}

	public boolean hasNetherCity()
	{
		return hasNetherCity;
	}

	public float getCityWeight()
	{
		return cityWeight;
	}

	public float getTerrainHeight()
	{
		return terrainHeight;
	}

	public boolean hasExtraFeature(String id)
	{
		return extraFeatures.contains(id);
	}

	public Set<String> getExtraFeatures()
	{
		return extraFeatures;
	}

	protected void addFeatures(String... ids)
	{
		for (String id : ids)
		{
			extraFeatures.add(id);
		}
	}

	public void configureAmbience(int fog, SoundEvent ambient, SoundEvent random, float randomChance, SoundEvent music, int minDelay, int maxDelay, int particle, float particleChance)
	{
		this.fogColor = fog;
		this.ambientSound = ambient;
		this.randomAmbientSound = random;
		this.randomAmbientChance = randomChance;
		this.music = music;
		this.musicMinDelay = minDelay;
		this.musicMaxDelay = maxDelay;
		this.ambientParticle = particle;
		this.ambientParticleChance = particleChance;
	}

	public void configureCity(boolean enabled, float weight)
	{
		this.hasNetherCity = enabled;
		this.cityWeight = weight;
	}

	public void configureTerrain(float height)
	{
		this.terrainHeight = height;
	}

	public void configureExtraFeatures(String... ids)
	{
		this.addFeatures(ids);
	}
	
	protected double getFeatureNoise(BlockPos pos)
	{
		double[] value = new double[1];
		value = featureScatter.generateNoiseOctaves(value, pos.getX(), pos.getZ(), 1, 1, 0.1, 0.1, 1.0);
		return value[0];
	}
	
	public void setDensity(float density)
	{
		plantDensity = density;
	}
	
	public String getName()
	{
		return name;
	}

	public NetherBiome getEdge()
	{
		return edge;
	}
	
	public void setEdge(NetherBiome edge)
	{
		this.edge = edge;
	}

	public int getEdgeSize()
	{
		return edgeSize;
	}
	
	public void setEdgeSize(int size)
	{
		edgeSize = size;
	}
	
	public void addSubBiome(NetherBiome biome)
	{
		subbiomes.add(biome);
	}
	
	public NetherBiome getSubBiome(int x, int y, int z)
	{
		if (subbiomes.size() > 0)
		{
			int id = BNWorldGenerator.getSubBiome(x, y, z);
			NetherBiome b;
			return (b = WeightedRandom.getRandomItem(new Random(id), subbiomes, 1000)) != null ? b : this;
		}
		else
			return this;
	}
	
	public String toString() {
		return name;
	}
}
