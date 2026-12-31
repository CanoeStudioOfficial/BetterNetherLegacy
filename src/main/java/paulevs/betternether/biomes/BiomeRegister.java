package paulevs.betternether.biomes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.sounds.SoundRegister;

public class BiomeRegister
{
	public static int biomeCount;
	//public static NetherBiome[] usedBiomes;
	//public static List<NetherBiome> usedBiomesList;
	public static final Map<String, NetherBiome> BIOME_REGISTRY = new HashMap<>();
	private static final Object2ObjectMap<Biome, List<NetherBiome>> SPAWN_MAP = new Object2ObjectOpenHashMap<>();
	private static final List<NetherBiome> CLIMATE_BIOMES = new ArrayList<>();
	public static final NetherBiome BIOME_EMPTY_NETHER = register("empty_nether", new NetherBiome("Empty Nether"));
	public static final NetherBiome BIOME_GRAVEL_DESERT = register("gravel_desert", new NetherBiomeGravelDesert("Gravel Desert"));
	public static final NetherBiome BIOME_NETHER_JUNGLE = register("nether_jungle", new NetherBiomeJungle("Nether Jungle"));
	public static final NetherBiome BIOME_WART_FOREST = register("wart_forest", new NetherWartForest("Wart Forest"));
	public static final NetherBiome BIOME_GRASSLANDS = register("grasslands", new NetherGrasslands("Nether Grasslands"));
	public static final NetherBiome BIOME_MUSHROOM_FOREST = register("mushroom_forest", new NetherMushroomForest("Nether Mushroom Forest"));
	public static final NetherBiome BIOME_MUSHROOM_FOREST_EDGE = register("mushroom_forest_edge", new NetherMushroomForestEdge("Nether Mushroom Forest Edge"));
	public static final NetherBiome BIOME_WART_FOREST_EDGE = register("wart_forest_edge", new NetherWartForestEdge("Nether Wart Forest Edge"));
	public static final NetherBiome BIOME_BONE_REEF = register("bone_reef", new NetherBoneReef("Bone Reef"));
	public static final NetherBiome BIOME_POOR_GRASSLANDS = register("poor_grasslands", new NetherPoorGrasslands("Poor Nether Grasslands"));

	// ported BetterNether 26.3 biomes
	public static final NetherBiome BIOME_CRIMSON_GLOWING_WOODS = register("crimson_glowing_woods", new NewNetherBiomes.CrimsonGlowingWoods());
	public static final NetherBiome BIOME_CRIMSON_PINEWOOD = register("crimson_pinewood", new NewNetherBiomes.CrimsonPinewood());
	public static final NetherBiome BIOME_FLOODED_DELTAS = register("flooded_deltas", new NewNetherBiomes.FloodedDeltas());
	public static final NetherBiome BIOME_GLOOMWOOD = register("gloomwood", new NewNetherBiomes.Gloomwood());
	public static final NetherBiome BIOME_MAGMA_LAND = register("magma_land", new NewNetherBiomes.MagmaLand());
	public static final NetherBiome BIOME_NETHER_GRASSLANDS = register("nether_grasslands", new NewNetherBiomes.ModernNetherGrasslands());
	public static final NetherBiome BIOME_NETHER_MUSHROOM_FOREST = register("nether_mushroom_forest", new NewNetherBiomes.ModernNetherMushroomForest());
	public static final NetherBiome BIOME_NETHER_MUSHROOM_FOREST_EDGE = register("nether_mushroom_forest_edge", new NewNetherBiomes.ModernNetherMushroomForestEdge());
	public static final NetherBiome BIOME_NETHER_SWAMPLAND = register("nether_swampland", new NewNetherBiomes.NetherSwampland());
	public static final NetherBiome BIOME_NETHER_SWAMPLAND_TERRACES = register("nether_swampland_terraces", new NewNetherBiomes.NetherSwamplandTerraces());
	public static final NetherBiome BIOME_OLD_FUNGIWOODS = register("old_fungiwoods", new NewNetherBiomes.OldFungiwoods());
	public static final NetherBiome BIOME_OLD_SWAMPLAND = register("old_swampland", new NewNetherBiomes.OldSwampland());
	public static final NetherBiome BIOME_OLD_WARPED_WOODS = register("old_warped_woods", new NewNetherBiomes.OldWarpedWoods());
	public static final NetherBiome BIOME_POOR_NETHER_GRASSLANDS = register("poor_nether_grasslands", new NewNetherBiomes.PoorNetherGrasslands());
	public static final NetherBiome BIOME_SOUL_PLAIN = register("soul_plain", new NewNetherBiomes.SoulPlain());
	public static final NetherBiome BIOME_SULFURIC_BONE_REEF = register("sulfuric_bone_reef", new NewNetherBiomes.SulfuricBoneReef());
	public static final NetherBiome BIOME_UPSIDE_DOWN_FOREST = register("upside_down_forest", new NewNetherBiomes.UpsideDownForest());
	public static final NetherBiome BIOME_UPSIDE_DOWN_FOREST_CLEARED = register("upside_down_forest_cleared", new NewNetherBiomes.UpsideDownForestCleared());

	static
	{
		configureLegacyBiomes();
		configureClimates();
	}

	/**
	 * 26.3 Nether biome climate targets (temperature, humidity/erosion, third axis)
	 * used by the RetroFuture Simplex based 3D biome selector.
	 */
	private static void configureClimates()
	{
		BIOME_GRAVEL_DESERT.configureClimate(-0.1F, 0.1F, 0.2F);
		BIOME_NETHER_JUNGLE.configureClimate(0.5F, 0.8F, 0.0F);
		BIOME_WART_FOREST.configureClimate(-0.5F, 0.5F, 0.0F);
		BIOME_WART_FOREST_EDGE.configureClimate(-0.5F, 0.45F, 0.0F);
		BIOME_GRASSLANDS.configureClimate(0.0F, 0.7F, 0.0F);
		BIOME_MUSHROOM_FOREST.configureClimate(0.0F, 0.7F, 0.0F);
		BIOME_MUSHROOM_FOREST_EDGE.configureClimate(0.0F, 0.7F, 0.1F);
		BIOME_BONE_REEF.configureClimate(-0.01F, -0.05F, 0.0F);
		BIOME_POOR_GRASSLANDS.configureClimate(0.0F, 0.3F, 0.0F);

		BIOME_CRIMSON_GLOWING_WOODS.configureClimate(0.4F, -0.05F, 0.0F);
		BIOME_CRIMSON_PINEWOOD.configureClimate(0.35F, 0.1F, 0.0F);
		BIOME_FLOODED_DELTAS.configureClimate(-0.3F, -0.01F, 0.175F);
		BIOME_GLOOMWOOD.configureClimate(-0.25F, -0.35F, 0.0F);
		BIOME_MAGMA_LAND.configureClimate(0.8F, -0.7F, 0.0F);
		BIOME_NETHER_GRASSLANDS.configureClimate(0.0F, 0.7F, 0.0F);
		BIOME_NETHER_MUSHROOM_FOREST.configureClimate(0.0F, 0.7F, 0.0F);
		BIOME_NETHER_MUSHROOM_FOREST_EDGE.configureClimate(0.0F, 0.7F, 0.1F);
		BIOME_NETHER_SWAMPLAND.configureClimate(0.1F, 0.8F, 0.1F);
		BIOME_NETHER_SWAMPLAND_TERRACES.configureClimate(0.08F, 0.85F, 0.1F);
		BIOME_OLD_FUNGIWOODS.configureClimate(0.0F, 0.65F, 0.0F);
		BIOME_OLD_SWAMPLAND.configureClimate(0.1F, 0.75F, 0.1F);
		BIOME_OLD_WARPED_WOODS.configureClimate(0.0F, 0.55F, 0.375F);
		BIOME_POOR_NETHER_GRASSLANDS.configureClimate(0.0F, 0.3F, 0.0F);
		BIOME_SOUL_PLAIN.configureClimate(0.01F, -0.5F, 0.0F);
		BIOME_SULFURIC_BONE_REEF.configureClimate(0.0F, 0.6F, 0.37F);
		BIOME_UPSIDE_DOWN_FOREST.configureClimate(0.45F, 0.8F, 0.125F);
		BIOME_UPSIDE_DOWN_FOREST.configureVertical(true);
		BIOME_UPSIDE_DOWN_FOREST_CLEARED.configureClimate(0.45F, 0.3F, 0.125F);
	}

	private static void configureLegacyBiomes()
	{
		// High-version generation weights (genChance * 1.25 * 100)
		BIOME_EMPTY_NETHER.configureWeight(1);
		BIOME_GRAVEL_DESERT.configureWeight(125);
		BIOME_NETHER_JUNGLE.configureWeight(125);
		BIOME_WART_FOREST.configureWeight(125);
		BIOME_GRASSLANDS.configureWeight(125);
		BIOME_MUSHROOM_FOREST.configureWeight(125);
		BIOME_MUSHROOM_FOREST_EDGE.configureWeight(125);
		BIOME_WART_FOREST_EDGE.configureWeight(125);
		BIOME_BONE_REEF.configureWeight(125);
		BIOME_POOR_GRASSLANDS.configureWeight(38);

		// Per-biome features from BetterNether 26.3 placed_feature data
		BIOME_GRAVEL_DESERT.configureExtraFeatures("patch_stalactite", "cincinnasite_ore", "nether_ruby_rare_ore",
				"nether_lapis_ore", "nether_redstone_ore", "wart_cap", "patch_nether_cactus",
				"vegetation_nether_gravel_desert");
		BIOME_NETHER_JUNGLE.configureExtraFeatures("jungle_bones", "patch_stalagmite", "patch_stalactite",
				"cincinnasite_ore", "nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "wart_cap",
				"patch_nether_reed", "tree_rubeus", "patch_stalagnate", "patch_rubeus_bush",
				"vegetation_nether_jungle", "patch_jellyfish_mushroom", "patch_black_vine", "patch_blooming_vine",
				"patch_eye_vine", "patch_golden_vine_sparse", "patch_lucis", "patch_wall_jungle");
		BIOME_WART_FOREST.configureExtraFeatures("replace_soul_sandstone", "patch_basalt_stalagmite_sparse",
				"patch_basalt_stalactite_sparse", "cincinnasite_ore", "nether_ruby_rare_ore", "nether_lapis_ore",
				"nether_redstone_ore", "nether_ruby_ore", "wart_cap", "war_deadwood", "patch_soul_lily",
				"tree_wart", "patch_back_bush", "vegetation_wart_forest");
		BIOME_WART_FOREST_EDGE.configureExtraFeatures("replace_soul_sandstone", "patch_basalt_stalagmite",
				"cincinnasite_ore", "nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore",
				"nether_ruby_ore", "wart_cap", "patch_back_bush", "vegetation_wart_forest_edge");
		BIOME_GRASSLANDS.configureExtraFeatures("patch_smoker", "patch_stalactite", "cincinnasite_ore",
				"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "wart_cap", "patch_nether_reed",
				"patch_black_bush_sparse", "vegetation_nether_grasslands", "patch_wall_mushrooms_with_moss");
		BIOME_MUSHROOM_FOREST.configureExtraFeatures("patch_stalagmite", "patch_stalactite", "cincinnasite_ore",
				"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore", "wart_cap",
				"tree_mushroom_fir", "patch_big_red_mushroom", "patch_big_brown_mushroom", "patch_giant_mold",
				"vegetation_mushroom_forrest", "patch_lucis", "patch_wall_mushrooms");
		BIOME_MUSHROOM_FOREST_EDGE.configureExtraFeatures("patch_stalagmite", "cincinnasite_ore",
				"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore", "wart_cap",
				"vegetation_mushroom_forrest_edge");
		BIOME_BONE_REEF.configureExtraFeatures("lava_pits_sparse", "bones", "patch_bone_stalagmite_on_ground",
				"patch_stalactite", "cincinnasite_ore", "nether_ruby_rare_ore", "nether_lapis_ore",
				"nether_redstone_ore", "wart_cap", "patch_nether_reed", "vegetation_bone_reef",
				"patch_jellyfish_mushroom", "patch_lumabus_vine");
		BIOME_POOR_GRASSLANDS.configureExtraFeatures("patch_smoker_sparse", "cincinnasite_ore",
				"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "wart_cap", "patch_nether_reed",
				"patch_black_bush_sparse", "vegetation_nether_poor_grassland");

		// City eligibility
		BIOME_MUSHROOM_FOREST_EDGE.configureCity(false, 0F);
		BIOME_WART_FOREST_EDGE.configureCity(false, 0F);

		// Fog, ambient sound, music and particles
		BIOME_GRAVEL_DESERT.configureAmbience(0xAA3000, SoundRegister.AMBIENT_GRAVEL_DESERT, SoundEvents.AMBIENT_CAVE,
				0.0111F, SoundEvents.MUSIC_NETHER, 12000, 24000, NetherBiome.PARTICLE_ASH, 0.02F);
		BIOME_NETHER_JUNGLE.configureAmbience(0x3EA93D, SoundRegister.AMBIENT_NETHER_JUNGLE, SoundEvents.AMBIENT_CAVE,
				0.0111F, SoundEvents.MUSIC_NETHER, 12000, 24000, NetherBiome.PARTICLE_NONE, 0F);
		BIOME_WART_FOREST.configureAmbience(0x970606, null, SoundEvents.AMBIENT_CAVE, 0.0111F,
				SoundEvents.MUSIC_NETHER, 12000, 24000, NetherBiome.PARTICLE_CRIMSON_SPORE, 0.05F);
		BIOME_WART_FOREST_EDGE.configureAmbience(0xBF1C1C, null, SoundEvents.AMBIENT_CAVE, 0.0111F,
				SoundEvents.MUSIC_NETHER, 12000, 24000, NetherBiome.PARTICLE_NONE, 0F);
		BIOME_GRASSLANDS.configureAmbience(0x714985, null, SoundEvents.AMBIENT_CAVE, 0.0111F,
				SoundEvents.MUSIC_NETHER, 12000, 24000, NetherBiome.PARTICLE_NONE, 0F);
		BIOME_MUSHROOM_FOREST.configureAmbience(0xA6265F, SoundRegister.AMBIENT_MUSHROOM_FOREST,
				SoundEvents.AMBIENT_CAVE, 0.0111F, SoundEvents.MUSIC_NETHER, 12000, 24000,
				NetherBiome.PARTICLE_MYCELIUM, 0.1F);
		BIOME_MUSHROOM_FOREST_EDGE.configureAmbience(0xC8799D, null, SoundEvents.AMBIENT_CAVE, 0.0111F,
				SoundEvents.MUSIC_NETHER, 12000, 24000, NetherBiome.PARTICLE_NONE, 0F);
		BIOME_BONE_REEF.configureAmbience(0x2FDDCA, null, SoundEvents.AMBIENT_CAVE, 0.0111F,
				SoundEvents.MUSIC_NETHER, 12000, 24000, NetherBiome.PARTICLE_WARPED_SPORE, 0.01F);
		BIOME_POOR_GRASSLANDS.configureAmbience(0x714985, null, SoundEvents.AMBIENT_CAVE, 0.0111F,
				SoundEvents.MUSIC_NETHER, 12000, 24000, NetherBiome.PARTICLE_NONE, 0F);
	}

	public static void registerBiomes()
	{
		List<NetherBiome> everywhereBiomes = ConfigLoader.getEverywhereBiomes();
		Map<String, List<NetherBiome>> restrictedBiomes = ConfigLoader.getRestrictedBiomes();
		for(Map.Entry<String, List<NetherBiome>> e : restrictedBiomes.entrySet()) {
			List<NetherBiome> list = new ArrayList<>();
			list.addAll(everywhereBiomes);
			list.addAll(e.getValue());
			SPAWN_MAP.put(ForgeRegistries.BIOMES.getValue(new ResourceLocation(e.getKey())), list);
		}
		for (Map.Entry<NetherBiome, Biome> e : NetherAPIBiomes.getAllWrappers().entrySet())
		{
			List<NetherBiome> list = new ArrayList<>();
			list.add(e.getKey());
			SPAWN_MAP.put(e.getValue(), list);
		}
		SPAWN_MAP.defaultReturnValue(everywhereBiomes);
		useEdgeBiome(BIOME_MUSHROOM_FOREST_EDGE, BIOME_MUSHROOM_FOREST, 6);
		useEdgeBiome(BIOME_WART_FOREST_EDGE, BIOME_WART_FOREST, 9);
		useEdgeBiome(BIOME_NETHER_MUSHROOM_FOREST_EDGE, BIOME_NETHER_MUSHROOM_FOREST, 6);
		useSubBiome(BIOME_POOR_GRASSLANDS, BIOME_GRASSLANDS);
		useSubBiome(BIOME_NETHER_SWAMPLAND_TERRACES, BIOME_NETHER_SWAMPLAND);
		useSubBiome(BIOME_OLD_FUNGIWOODS, BIOME_NETHER_MUSHROOM_FOREST);
		useSubBiome(BIOME_OLD_SWAMPLAND, BIOME_NETHER_SWAMPLAND);
		useSubBiome(BIOME_POOR_NETHER_GRASSLANDS, BIOME_NETHER_GRASSLANDS);
		useSubBiome(BIOME_SULFURIC_BONE_REEF, BIOME_BONE_REEF);
		useSubBiome(BIOME_UPSIDE_DOWN_FOREST_CLEARED, BIOME_UPSIDE_DOWN_FOREST);
		buildClimateBiomes();
		registerBiomeTags();
		/*biomeCount = biomes.size();
		usedBiomesList = biomes;
		usedBiomes = new NetherBiome[biomeCount];
		for (int i = 0; i < biomeCount; i++)
			usedBiomes[i] = biomes.get(i);*/
	}
	
	/**
	 * Runs in post-init so the 26.3 spawn table overrides Nether API's legacy
	 * BetterNetherHandler.init() firefly/ghast edits regardless of mod event order.
	 */
	public static void registerPerBiomeSpawns()
	{
		for (Map.Entry<NetherBiome, Biome> entry : NetherAPIBiomes.getAllWrappers().entrySet())
		{
			Biome biome = entry.getValue();
			if (biome == null)
			{
				continue;
			}
			NetherBiome legacy = entry.getKey();
			removeManagedSpawns(biome);
			// 26.3 NetherBiomeConfig.spawnWeight defaults: only firefly, jellyfish, naga and skull spawn by default.
			int firefly = 5;
			int flyingPig = 0;
			int jellyfish = 5;
			int skeleton = 0;
			int naga = 8;
			int skull = 2;

			if (legacy == BIOME_GLOOMWOOD || legacy == BIOME_NETHER_GRASSLANDS || legacy == BIOME_GRASSLANDS)
			{
				firefly = 15; // Gloomwood / NetherGrasslands: FIREFLY weight * 3
			}
			if (legacy == BIOME_GRAVEL_DESERT)
			{
				naga = 20; // GravelDesert: NAGA 20
				// Restore the 26.3 base ghast spawn that Nether API's legacy handler removed.
				ensureSpawn(biome, net.minecraft.entity.EnumCreatureType.MONSTER,
						net.minecraft.entity.monster.EntityGhast.class, 50, 4, 4);
			}
			if (legacy == BIOME_CRIMSON_GLOWING_WOODS || legacy == BIOME_CRIMSON_PINEWOOD
					|| legacy == BIOME_WART_FOREST || legacy == BIOME_WART_FOREST_EDGE)
			{
				naga = 0; // Crimson / Wart forests: NAGA 0
				flyingPig = 20; // Crimson / Wart forests: FLYING_PIG 20
			}
			if (legacy == BIOME_NETHER_JUNGLE)
			{
				skeleton = 40; // NetherJungle: JUNGLE_SKELETON 40
			}

			// 26.3 vanilla-mob spawnWeight overrides. BiomeBetterNether extends BiomeHell,
			// so these remove or reweight the inherited 1.12.2 nether spawn list entries.
			boolean jungle = legacy == BIOME_NETHER_JUNGLE;
			boolean swampland = legacy == BIOME_NETHER_SWAMPLAND
					|| legacy == BIOME_NETHER_SWAMPLAND_TERRACES
					|| legacy == BIOME_OLD_SWAMPLAND;
			boolean oldWarped = legacy == BIOME_OLD_WARPED_WOODS;
			if (jungle || swampland || oldWarped)
			{
				removeSpawn(biome, net.minecraft.entity.EnumCreatureType.MONSTER, net.minecraft.entity.monster.EntityGhast.class);
				removeSpawn(biome, net.minecraft.entity.EnumCreatureType.MONSTER, net.minecraft.entity.monster.EntityPigZombie.class);
			}
			if (jungle || oldWarped)
			{
				removeSpawn(biome, net.minecraft.entity.EnumCreatureType.MONSTER, net.minecraft.entity.monster.EntityMagmaCube.class);
			}
			if (jungle || swampland)
			{
				removeSpawn(biome, net.minecraft.entity.EnumCreatureType.MONSTER, net.minecraft.entity.monster.EntityEnderman.class);
			}
			if (swampland)
			{
				setSpawnWeight(biome, net.minecraft.entity.EnumCreatureType.MONSTER,
						net.minecraft.entity.monster.EntityMagmaCube.class, 40);
			}

			if (firefly > 0)
			{
				addSpawn(biome, net.minecraft.entity.EnumCreatureType.AMBIENT,
						paulevs.betternether.entities.EntityFirefly.class, firefly, 1, 3);
			}
			if (flyingPig > 0)
			{
				addSpawn(biome, net.minecraft.entity.EnumCreatureType.AMBIENT,
						paulevs.betternether.entities.EntityFlyingPig.class, flyingPig, 2, 4);
			}
			if (jellyfish > 0)
			{
				addSpawn(biome, net.minecraft.entity.EnumCreatureType.AMBIENT,
						paulevs.betternether.entities.EntityHydrogenJellyfish.class, jellyfish, 2, 6);
			}
			if (skeleton > 0)
			{
				addSpawn(biome, net.minecraft.entity.EnumCreatureType.MONSTER,
						paulevs.betternether.entities.EntityJungleSkeleton.class, skeleton, 2, 4);
			}
			if (naga > 0)
			{
				addSpawn(biome, net.minecraft.entity.EnumCreatureType.MONSTER,
						paulevs.betternether.entities.EntityNaga.class, naga, 3, 5);
			}
			if (skull > 0)
			{
				addSpawn(biome, net.minecraft.entity.EnumCreatureType.MONSTER,
						paulevs.betternether.entities.EntitySkull.class, skull, 2, 4);
			}
		}
	}

	private static void registerBiomeTags()
	{
		List<String> all = new ArrayList<String>();
		Map<String, List<String>> tags = new HashMap<String, List<String>>();
		for (Map.Entry<NetherBiome, Biome> entry : NetherAPIBiomes.getAllWrappers().entrySet())
		{
			Biome biome = entry.getValue();
			if (biome == null || biome.getRegistryName() == null)
			{
				continue;
			}
			String id = biome.getRegistryName().toString();
			all.add(id);
			NetherBiome legacy = entry.getKey();
			if (legacy == BIOME_GLOOMWOOD)
			{
				addTag(tags, "betternether:gloomwood", id);
			}
			if (legacy == BIOME_NETHER_JUNGLE)
			{
				addTag(tags, "betternether:nether_jungle", id);
				addTag(tags, "betternether:nether_forests", id);
			}
			if (legacy == BIOME_NETHER_SWAMPLAND || legacy == BIOME_NETHER_SWAMPLAND_TERRACES
					|| legacy == BIOME_OLD_SWAMPLAND || legacy == BIOME_MUSHROOM_FOREST
					|| legacy == BIOME_NETHER_MUSHROOM_FOREST || legacy == BIOME_NETHER_MUSHROOM_FOREST_EDGE
					|| legacy == BIOME_OLD_FUNGIWOODS || legacy == BIOME_WART_FOREST || legacy == BIOME_WART_FOREST_EDGE)
			{
				addTag(tags, "betternether:nether_forests", id);
			}
			if (legacy == BIOME_NETHER_SWAMPLAND || legacy == BIOME_NETHER_SWAMPLAND_TERRACES || legacy == BIOME_OLD_SWAMPLAND)
			{
				addTag(tags, "betternether:nether_swamplands", id);
			}
			if (legacy == BIOME_SOUL_PLAIN)
			{
				addTag(tags, "betternether:soul_biomes", id);
			}
			if (legacy == BIOME_BONE_REEF || legacy == BIOME_SULFURIC_BONE_REEF)
			{
				addTag(tags, "betternether:bone_reefs", id);
			}
			if (legacy == BIOME_UPSIDE_DOWN_FOREST || legacy == BIOME_UPSIDE_DOWN_FOREST_CLEARED)
			{
				addTag(tags, "betternether:upside_down_forests", id);
			}
			if (legacy == BIOME_GRASSLANDS || legacy == BIOME_NETHER_GRASSLANDS
					|| legacy == BIOME_POOR_GRASSLANDS || legacy == BIOME_POOR_NETHER_GRASSLANDS)
			{
				addTag(tags, "betternether:grasslands", id);
			}
			if (legacy == BIOME_GRAVEL_DESERT)
			{
				addTag(tags, "betternether:deserts", id);
			}
			if (legacy == BIOME_MAGMA_LAND)
			{
				addTag(tags, "betternether:magma_land", id);
			}
			if (legacy == BIOME_FLOODED_DELTAS)
			{
				addTag(tags, "betternether:flooded_deltas", id);
			}
			if (legacy == BIOME_OLD_FUNGIWOODS || legacy == BIOME_OLD_SWAMPLAND || legacy == BIOME_OLD_WARPED_WOODS)
			{
				addTag(tags, "betternether:old_biomes", id);
			}
		}
		if (!all.isEmpty())
		{
			paulevs.betternether.compat.RetroFutureCompat.addBiomeTag(
					"minecraft:is_nether", all.toArray(new String[all.size()]));
			paulevs.betternether.compat.RetroFutureCompat.addBiomeTag(
					"betternether:nether_biomes", all.toArray(new String[all.size()]));
		}
		for (Map.Entry<String, List<String>> tag : tags.entrySet())
		{
			paulevs.betternether.compat.RetroFutureCompat.addBiomeTag(
					tag.getKey(), tag.getValue().toArray(new String[tag.getValue().size()]));
		}
	}

	private static void addTag(Map<String, List<String>> tags, String tag, String id)
	{
		List<String> list = tags.get(tag);
		if (list == null)
		{
			list = new ArrayList<String>();
			tags.put(tag, list);
		}
		if (!list.contains(id))
		{
			list.add(id);
		}
	}

	private static void addSpawn(Biome biome, net.minecraft.entity.EnumCreatureType type,
			Class<? extends net.minecraft.entity.EntityLiving> entityClass, int weight, int min, int max)
	{
		java.util.List<Biome.SpawnListEntry> list = biome.getSpawnableList(type);
		for (Biome.SpawnListEntry entry : list)
		{
			if (entry.entityClass == entityClass)
			{
				return;
			}
		}
		list.add(new Biome.SpawnListEntry(entityClass, weight, min, max));
	}

	private static void removeManagedSpawns(Biome biome)
	{
		Class<?>[] managed = new Class<?>[] {
				paulevs.betternether.entities.EntityFirefly.class,
				paulevs.betternether.entities.EntityFlyingPig.class,
				paulevs.betternether.entities.EntityHydrogenJellyfish.class,
				paulevs.betternether.entities.EntityJungleSkeleton.class,
				paulevs.betternether.entities.EntityNaga.class,
				paulevs.betternether.entities.EntitySkull.class
		};
		for (net.minecraft.entity.EnumCreatureType type : new net.minecraft.entity.EnumCreatureType[] {
				net.minecraft.entity.EnumCreatureType.AMBIENT, net.minecraft.entity.EnumCreatureType.MONSTER })
		{
			java.util.Iterator<Biome.SpawnListEntry> iterator = biome.getSpawnableList(type).iterator();
			while (iterator.hasNext())
			{
				Class<? extends net.minecraft.entity.EntityLiving> entityClass = iterator.next().entityClass;
				for (Class<?> managedClass : managed)
				{
					if (entityClass == managedClass)
					{
						iterator.remove();
						break;
					}
				}
			}
		}
	}

	private static void ensureSpawn(Biome biome, net.minecraft.entity.EnumCreatureType type,
			Class<? extends net.minecraft.entity.EntityLiving> entityClass, int weight, int min, int max)
	{
		java.util.List<Biome.SpawnListEntry> list = biome.getSpawnableList(type);
		for (Biome.SpawnListEntry entry : list)
		{
			if (entry.entityClass == entityClass)
			{
				return;
			}
		}
		list.add(new Biome.SpawnListEntry(entityClass, weight, min, max));
	}

	private static void removeSpawn(Biome biome, net.minecraft.entity.EnumCreatureType type,
			Class<? extends net.minecraft.entity.EntityLiving> entityClass)
	{
		java.util.List<Biome.SpawnListEntry> list = biome.getSpawnableList(type);
		java.util.Iterator<Biome.SpawnListEntry> iterator = list.iterator();
		while (iterator.hasNext())
		{
			if (iterator.next().entityClass == entityClass)
			{
				iterator.remove();
			}
		}
	}

	private static void setSpawnWeight(Biome biome, net.minecraft.entity.EnumCreatureType type,
			Class<? extends net.minecraft.entity.EntityLiving> entityClass, int weight)
	{
		java.util.List<Biome.SpawnListEntry> list = biome.getSpawnableList(type);
		for (Biome.SpawnListEntry entry : list)
		{
			if (entry.entityClass == entityClass)
			{
				entry.itemWeight = weight;
				return;
			}
		}
	}

	private static NetherBiome register(String id, NetherBiome biome) {
		BIOME_REGISTRY.put(id, biome);
		return biome;
	}
	
	private static void useEdgeBiome(NetherBiome biome, NetherBiome mainBiome, int size)
	{
		if (ConfigLoader.mustInitBiome(biome))
		{
			mainBiome.setEdge(biome);
			mainBiome.setEdgeSize(size);
		}
	}
	
	private static void useSubBiome(NetherBiome biome, NetherBiome mainBiome)
	{
		if (ConfigLoader.mustInitBiome(biome))
		{
			mainBiome.addSubBiome(biome);
		}
	}
	
	public static List<NetherBiome> getBiomesForMCBiome(Biome biome) {
		return SPAWN_MAP.get(biome);
	}

	private static void buildClimateBiomes()
	{
		CLIMATE_BIOMES.clear();
		for (NetherBiome biome : BIOME_REGISTRY.values())
		{
			if (biome == BIOME_EMPTY_NETHER || biome.isEdge() || !ConfigLoader.mustInitBiome(biome))
			{
				continue;
			}
			// Legacy duplicates are only used when the 26.3 biome is disabled in config.
			if (biome == BIOME_GRASSLANDS && ConfigLoader.mustInitBiome(BIOME_NETHER_GRASSLANDS))
			{
				continue;
			}
			if (biome == BIOME_MUSHROOM_FOREST && ConfigLoader.mustInitBiome(BIOME_NETHER_MUSHROOM_FOREST))
			{
				continue;
			}
			if (biome == BIOME_MUSHROOM_FOREST_EDGE && ConfigLoader.mustInitBiome(BIOME_NETHER_MUSHROOM_FOREST_EDGE))
			{
				continue;
			}
			if (biome == BIOME_POOR_GRASSLANDS && ConfigLoader.mustInitBiome(BIOME_POOR_NETHER_GRASSLANDS))
			{
				continue;
			}
			CLIMATE_BIOMES.add(biome);
		}
	}

	public static List<NetherBiome> getClimateBiomes()
	{
		return CLIMATE_BIOMES;
	}
	
	/*public static NetherBiome getBiomeID(int id)
	{
		return usedBiomes[id];
	}
	
	public static NetherBiome[] getBiomes()
	{
		return usedBiomes;
	}*/
}
