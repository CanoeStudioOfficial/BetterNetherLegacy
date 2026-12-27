package paulevs.betternether.biomes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.block.Block;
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
	public static final NetherBiome BIOME_NETHER_GRASSLANDS = register("nether_grasslands", new NewNetherBiomes.NetherGrasslands());
	public static final NetherBiome BIOME_NETHER_MUSHROOM_FOREST = register("nether_mushroom_forest", new NewNetherBiomes.NetherMushroomForest());
	public static final NetherBiome BIOME_NETHER_MUSHROOM_FOREST_EDGE = register("nether_mushroom_forest_edge", new NewNetherBiomes.NetherMushroomForestEdge());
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
		BIOME_BONE_REEF.configureWeight(125);
		BIOME_POOR_GRASSLANDS.configureWeight(125);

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

	private static Block[] blocks(Block... blocks)
	{
		return blocks;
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
		useEdgeBiome(BIOME_MUSHROOM_FOREST_EDGE, BIOME_MUSHROOM_FOREST, 10);
		useEdgeBiome(BIOME_WART_FOREST_EDGE, BIOME_WART_FOREST, 9);
		useEdgeBiome(BIOME_NETHER_MUSHROOM_FOREST_EDGE, BIOME_NETHER_MUSHROOM_FOREST, 6);
		useSubBiome(BIOME_BONE_REEF, BIOME_GRASSLANDS);
		useSubBiome(BIOME_POOR_GRASSLANDS, BIOME_GRASSLANDS);
		useSubBiome(BIOME_NETHER_SWAMPLAND_TERRACES, BIOME_NETHER_SWAMPLAND);
		useSubBiome(BIOME_OLD_FUNGIWOODS, BIOME_NETHER_MUSHROOM_FOREST);
		useSubBiome(BIOME_OLD_SWAMPLAND, BIOME_NETHER_SWAMPLAND);
		useSubBiome(BIOME_POOR_NETHER_GRASSLANDS, BIOME_NETHER_GRASSLANDS);
		useSubBiome(BIOME_SULFURIC_BONE_REEF, BIOME_BONE_REEF);
		useSubBiome(BIOME_UPSIDE_DOWN_FOREST_CLEARED, BIOME_UPSIDE_DOWN_FOREST);
		/*biomeCount = biomes.size();
		usedBiomesList = biomes;
		usedBiomes = new NetherBiome[biomeCount];
		for (int i = 0; i < biomeCount; i++)
			usedBiomes[i] = biomes.get(i);*/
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
	
	/*public static NetherBiome getBiomeID(int id)
	{
		return usedBiomes[id];
	}
	
	public static NetherBiome[] getBiomes()
	{
		return usedBiomes;
	}*/
}
