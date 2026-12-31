package paulevs.betternether.biomes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import net.minecraft.util.SoundEvent;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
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
	protected float climateX = 0.0F;
	protected float climateY = 0.0F;
	protected float climateZ = 0.0F;
	protected boolean vertical = false;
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
	
	/**
	 * Modern surface rule hook: applies the biome floor material (and optional
	 * subsurface/below-floor rules) to an exposed floor block.
	 */
	public void genSurfColumn(World world, BlockPos pos, Random random) {}

	/**
	 * Modern surface rule hook: applies the biome ceiling material to an
	 * exposed ceiling block.
	 */
	public void genCeilColumn(World world, BlockPos pos, Random random) {}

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

	public void configureClimate(float x, float y, float z)
	{
		this.climateX = x;
		this.climateY = y;
		this.climateZ = z;
	}

	public void configureVertical(boolean vertical)
	{
		this.vertical = vertical;
	}

	public float getClimateX()
	{
		return climateX;
	}

	public float getClimateY()
	{
		return climateY;
	}

	public float getClimateZ()
	{
		return climateZ;
	}

	public boolean isVertical()
	{
		return vertical;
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
	
	public void setDensity(float density)
	{
		// Kept for configuration compatibility; modern feature counts come from 26.3 placed features.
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
