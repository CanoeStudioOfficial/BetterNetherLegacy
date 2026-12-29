package paulevs.betternether.biomes;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.BuildingBlocksRegister;
import paulevs.betternether.blocks.FunctionalBlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.sounds.SoundRegister;

/**
 * Unique subclasses for ported 26.3 biomes so Nether API can generate unique
 * BiomeBetterNether wrapper registry names (it uses getClass().getSimpleName()).
 * All surface rules, feature distributions, weights and ambience values are
 * taken from BetterNether 26.3 generated biome data.
 */
public final class NewNetherBiomes
{
	private NewNetherBiomes() {}

	private static Block[] blocks(Block... blocks) { return blocks; }

	private static final int CRIMSON_FOG = 0x330303;
	private static final int MUSHROOM_FOG = 0xA6265F;
	private static final int SWAMP_FOG = 0x89134E;
	private static final int GRASSLAND_FOG = 0x714985;

	private static void standardAmbience(ConfigurableNetherBiome biome, int fog, int particle, float particleChance)
	{
		biome.setAmbience(fog, null, SoundEvents.AMBIENT_CAVE, 0.0111F, SoundEvents.MUSIC_NETHER, 12000, 24000, particle, particleChance);
	}

	public static final class CrimsonGlowingWoods extends ConfigurableNetherBiome {
		public CrimsonGlowingWoods() {
			super("Crimson Glowing Woods", BiomeSurfaceRules.crimsonNylium(),
					blocks(BlocksRegister.BLOCK_NETHER_GRASS, PlantsBlocksRegister.RUBEUS_CONE, PlantsBlocksRegister.HOOK_MUSHROOM),
					blocks(VinesPlantsBlocksRegister.WALL_MUSHROOM_RED), blocks(VinesPlantsBlocksRegister.GOLDEN_VINE));
			setWeight(38)
				.setSecondary(Blocks.NETHER_WART_BLOCK.getDefaultState(), -0.55)
				.setCeiling(Blocks.NETHERRACK.getDefaultState(), null, 0.0)
				.setSubsurface(Blocks.NETHERRACK.getDefaultState(), 2)
				.addExtraFeatures("patch_stalagmite", "patch_stalactite", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore",
						"wart_cap", "tree_crimson_glowing", "patch_wart_bush", "vegetation_crimson_glowing_woods",
						"patch_golden_vine", "patch_wall_mushroom_red_with_moss");
			standardAmbience(this, CRIMSON_FOG, PARTICLE_CRIMSON_SPORE, 0.025F);
		}
	}

	public static final class CrimsonPinewood extends ConfigurableNetherBiome {
		public CrimsonPinewood() {
			super("Crimson Pinewood", BiomeSurfaceRules.crimsonNylium(),
					blocks(PlantsBlocksRegister.MUSHROOM_GRASS, PlantsBlocksRegister.RUBEUS_CONE),
					null, blocks(VinesPlantsBlocksRegister.BLACK_VINE));
			setWeight(38)
				.setSecondary(Blocks.NETHER_WART_BLOCK.getDefaultState(), -0.55)
				.setCeiling(Blocks.NETHERRACK.getDefaultState(), null, 0.0)
				.setSubsurface(Blocks.NETHERRACK.getDefaultState(), 2)
				.addExtraFeatures("patch_stalagmite", "patch_stalactite", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore",
						"wart_cap", "tree_crimson_pine", "patch_wart_bush", "vegetation_crimson_glowing_woods",
						"patch_golden_vine", "patch_wall_mushroom_red_with_moss");
			standardAmbience(this, CRIMSON_FOG, PARTICLE_CRIMSON_SPORE, 0.025F);
		}
	}

	public static final class FloodedDeltas extends ConfigurableNetherBiome {
		public FloodedDeltas() {
			super("Flooded Deltas", BiomeSurfaceRules.deepslate(),
					blocks(PlantsBlocksRegister.WART_ROOTS, PlantsBlocksRegister.SWAMP_GRASS),
					blocks(VinesPlantsBlocksRegister.SOUL_VEIN), null);
			setWeight(38)
				.setCity(false, 0F)
				.setSecondary(BiomeSurfaceRules.blackstone(), 0.0)
				.setCeiling(BiomeSurfaceRules.deepslate(), BiomeSurfaceRules.blackstone(), 0.0)
				.setSubsurface(BiomeSurfaceRules.deepslate(), 2)
				.addExtraFeatures("flooded_lava_pit", "patch_basalt_stalagmite", "patch_blackstone_stalagmite_on_ground",
						"patch_basalt_stalactite", "patch_blackstone_stalactite_on_ceil", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "wart_cap");
			standardAmbience(this, 0x685F70, PARTICLE_WHITE_ASH, 0.12F);
		}
	}

	public static final class Gloomwood extends ConfigurableNetherBiome {
		public Gloomwood() {
			super("Gloomwood", FunctionalBlocksRegister.BLEACHED_GLOOMSCULK.getDefaultState(),
					blocks(PlantsBlocksRegister.GLOOMGRASS, PlantsBlocksRegister.PALE_GLOOMGRASS, PlantsBlocksRegister.HOOK_MUSHROOM),
					blocks(VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN), blocks(VinesPlantsBlocksRegister.GLOOMWISP_VINE));
			setWeight(38)
				.setSecondary(BiomeSurfaceRules.modern("retrofuturethewildupdate:sculk",
						FunctionalBlocksRegister.BLEACHED_GLOOMSCULK.getDefaultState()), -0.25)
				.setTertiary(FunctionalBlocksRegister.MOLTEN_GLOOMSCULK.getDefaultState(), 0.98)
				.setCeiling(BiomeSurfaceRules.modern("retrofuturethewildupdate:sculk",
						FunctionalBlocksRegister.BLEACHED_GLOOMSCULK.getDefaultState()), Blocks.NETHERRACK.getDefaultState(), -0.35)
				.setSubsurface(FunctionalBlocksRegister.VEINED_GLOOMSCULK.getDefaultState(), 2)
				.addExtraFeatures("lava_pits_sparse", "molten_gloomsculk_near_lava", "molten_gloomsculk",
						"gloomsculk_geode_floor", "gloomsculk_geode_on_floor", "gloomsculk_geode_ceiling",
						"bones", "patch_bone_stalagmite_on_ground", "patch_stalactite", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "gloomwood_ceiling_debris",
						"wart_cap", "patch_gloomwisp_vine", "patch_gloomwisp_vine_head", "tree_gloomwood",
						"tree_gloomwood_edge", "tree_gloomwood_solitary", "vegetation_gloomwood_bleached",
						"vegetation_gloomwood_sculk", "gloomsculk_crystal_floor", "gloomsculk_crystal_ceiling",
						"sculk_vein_floor", "sculk_vein_wall", "sculk_vein_ceiling", "patch_gloomsculk_vine",
						"patch_lumabus_vine_sparse");
			setAmbience(0x54747A, null, SoundEvents.AMBIENT_CAVE, 0.0111F, SoundRegister.MUSIC_GLOOMWOOD, 1800, 7200,
					PARTICLE_WARPED_SPORE, 0.015F);
		}
	}

	public static final class MagmaLand extends ConfigurableNetherBiome {
		public MagmaLand() {
			super("Magma Land", Blocks.NETHERRACK.getDefaultState(),
					blocks(PlantsBlocksRegister.SOUL_GRASS, BlocksRegister.BLOCK_MAGMA_FLOWER),
					null, blocks(VinesPlantsBlocksRegister.GLOOMSCULK_VINE));
			setWeight(125)
				.setSecondary(Blocks.MAGMA.getDefaultState(), -0.35)
				.setTertiary(Blocks.SAND.getStateFromMeta(1), 0.45)
				.setSubsurface(Blocks.NETHERRACK.getDefaultState(), 2)
				.addExtraFeatures("lava_pits_dense", "magma_blob", "obsidian_crystal", "patch_stalagmite",
						"patch_stalactite", "cincinnasite_ore", "nether_ruby_rare_ore", "nether_lapis_ore",
						"nether_redstone_ore", "wart_cap", "patch_back_bush", "vegetation_magma_land",
						"patch_golden_vine");
			standardAmbience(this, 0xF89E44, PARTICLE_NONE, 0F);
		}
	}

	public static final class ModernNetherGrasslands extends ConfigurableNetherBiome {
		public ModernNetherGrasslands() {
			super("Nether Grasslands", BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(),
					blocks(BlocksRegister.BLOCK_NETHER_GRASS, PlantsBlocksRegister.GLOOMGRASS),
					null, blocks(PlantsBlocksRegister.CEILING_MUSHROOMS));
			setWeight(125)
				.setSecondary(BiomeSurfaceRules.soulSoil(), -0.25)
				.setTertiary(Blocks.SOUL_SAND.getDefaultState(), 0.55)
				.setSubsurface(Blocks.NETHERRACK.getDefaultState(), 2)
				.addExtraFeatures("patch_smoker", "patch_stalactite", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "wart_cap",
						"patch_nether_reed", "patch_black_bush_sparse", "vegetation_nether_grasslands",
						"patch_wall_mushrooms_with_moss");
			standardAmbience(this, GRASSLAND_FOG, PARTICLE_NONE, 0F);
		}
	}

	public static final class ModernNetherMushroomForest extends ConfigurableNetherBiome {
		public ModernNetherMushroomForest() {
			super("Nether Mushroom Forest", BlocksRegister.BLOCK_NETHER_MYCELIUM.getDefaultState(),
					blocks(PlantsBlocksRegister.MUSHROOM_GRASS, PlantsBlocksRegister.HOOK_MUSHROOM),
					blocks(VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN, VinesPlantsBlocksRegister.WALL_MUSHROOM_RED),
					blocks(PlantsBlocksRegister.CEILING_MUSHROOMS));
			setWeight(125)
				.setSecondary(Blocks.SOUL_SAND.getDefaultState(), -0.3)
				.setSubsurface(Blocks.NETHERRACK.getDefaultState(), 2)
				.addExtraFeatures("patch_stalagmite", "patch_stalactite", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore",
						"wart_cap", "tree_mushroom_fir", "patch_big_red_mushroom", "patch_big_brown_mushroom",
						"patch_giant_mold", "vegetation_mushroom_forrest", "patch_lucis", "patch_wall_mushrooms");
			setAmbience(MUSHROOM_FOG, SoundRegister.AMBIENT_MUSHROOM_FOREST, SoundEvents.AMBIENT_CAVE, 0.0111F,
					SoundEvents.MUSIC_NETHER, 12000, 24000, PARTICLE_MYCELIUM, 0.1F);
		}
	}

	public static final class ModernNetherMushroomForestEdge extends ConfigurableNetherBiome {
		public ModernNetherMushroomForestEdge() {
			super("Nether Mushroom Forest Edge", BlocksRegister.BLOCK_NETHER_MYCELIUM.getDefaultState(),
					blocks(PlantsBlocksRegister.MUSHROOM_GRASS), null, blocks(PlantsBlocksRegister.CEILING_MUSHROOMS));
			setEdgeBiome(true)
				.setWeight(125)
				.setCity(false, 0F)
				.setSecondary(Blocks.SOUL_SAND.getDefaultState(), -0.2)
				.addExtraFeatures("patch_stalagmite", "cincinnasite_ore", "nether_ruby_rare_ore",
						"nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore", "wart_cap",
						"vegetation_mushroom_forrest_edge");
			standardAmbience(this, 0xC8799D, PARTICLE_NONE, 0F);
		}
	}

	public static final class NetherSwampland extends ConfigurableNetherBiome {
		public NetherSwampland() {
			super("Nether Swampland", PlantsBlocksRegister.SWAMPLAND_GRASS.getDefaultState(),
					blocks(PlantsBlocksRegister.SWAMP_GRASS, PlantsBlocksRegister.SWAMPLAND_GRASS),
					blocks(VinesPlantsBlocksRegister.SOUL_VEIN), blocks(VinesPlantsBlocksRegister.BLACK_VINE));
			setWeight(125)
				.setSecondary(Blocks.SOUL_SAND.getDefaultState(), -0.1)
				.setTertiary(BiomeSurfaceRules.soulSoil(), 0.3)
				.setSubsurface(Blocks.NETHERRACK.getDefaultState(), 2)
				.addExtraFeatures("lava_swamp", "patch_stalagmite", "patch_smoker", "patch_stalactite", "wart_cap",
						"patch_nether_reed", "tree_willow", "patch_willow_bush", "patch_black_bush_sparse",
						"vegetation_nether_swampland", "patch_jellyfish_mushroom", "patch_black_vine",
						"patch_blooming_vine", "patch_wall_mushrooms_with_moss");
			setAmbience(SWAMP_FOG, SoundRegister.AMBIENT_SWAMPLAND, SoundEvents.AMBIENT_CAVE, 0.0111F,
					SoundEvents.MUSIC_NETHER, 12000, 24000, PARTICLE_NONE, 0F);
		}
	}

	public static final class NetherSwamplandTerraces extends ConfigurableNetherBiome {
		public NetherSwamplandTerraces() {
			super("Nether Swampland Terraces", Blocks.SOUL_SAND.getDefaultState(),
					blocks(PlantsBlocksRegister.SWAMPLAND_GRASS, PlantsBlocksRegister.NEON_EQUISETUM),
					null, blocks(VinesPlantsBlocksRegister.BLOOMING_VINE));
			setSubBiome(true, 125)
				.setSecondary(BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(), -0.1)
				.setTertiary(Blocks.NETHERRACK.getDefaultState(), 0.8)
				.setSubsurface(Blocks.NETHERRACK.getDefaultState(), 2)
				.addExtraFeatures("lava_terrace", "patch_stalagmite", "patch_smoker", "patch_stalactite", "wart_cap",
						"patch_nether_reed", "tree_willow", "patch_willow_bush", "patch_black_bush_sparse",
						"vegetation_nether_swampland", "patch_jellyfish_mushroom", "patch_black_vine",
						"patch_blooming_vine", "patch_wall_mushrooms_with_moss");
			setAmbience(SWAMP_FOG, SoundRegister.AMBIENT_SWAMPLAND, SoundEvents.AMBIENT_CAVE, 0.0111F,
					SoundEvents.MUSIC_NETHER, 12000, 24000, PARTICLE_NONE, 0F);
		}
	}

	public static final class OldFungiwoods extends ConfigurableNetherBiome {
		public OldFungiwoods() {
			super("Old Fungiwoods", BlocksRegister.BLOCK_NETHER_MYCELIUM.getDefaultState(),
					blocks(PlantsBlocksRegister.SEPIA_MUSHROOM_GRASS, PlantsBlocksRegister.FEATHER_FERN),
					null, blocks(VinesPlantsBlocksRegister.GLOOMSCULK_VINE));
			setSubBiome(true, 38)
				.addExtraFeatures("patch_stalagmite", "patch_stalactite", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore",
						"wart_cap", "old_red_mushroom", "old_brown_mushroom", "patch_big_red_mushroom",
						"patch_big_brown_mushroom", "vegetation_mushroom_forrest", "patch_wall_mushroom_red_with_moss");
			setAmbience(MUSHROOM_FOG, SoundRegister.AMBIENT_MUSHROOM_FOREST, SoundEvents.AMBIENT_CAVE, 0.0111F,
					SoundEvents.MUSIC_NETHER, 12000, 24000, PARTICLE_MYCELIUM, 0.1F);
		}
	}

	public static final class OldSwampland extends ConfigurableNetherBiome {
		public OldSwampland() {
			super("Old Swampland", PlantsBlocksRegister.SWAMPLAND_GRASS.getDefaultState(),
					blocks(PlantsBlocksRegister.SWAMP_GRASS, PlantsBlocksRegister.WART_ROOTS),
					blocks(VinesPlantsBlocksRegister.SOUL_VEIN), null);
			setSubBiome(true, 125)
				.setSecondary(Blocks.SOUL_SAND.getDefaultState(), -0.1)
				.setTertiary(BiomeSurfaceRules.soulSoil(), 0.3)
				.setSubsurface(Blocks.NETHERRACK.getDefaultState(), 2)
				.addExtraFeatures("lava_pits_sparse", "patch_stalagmite", "patch_smoker", "patch_stalactite",
						"cincinnasite_ore", "nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore",
						"wart_cap", "patch_nether_reed", "tree_old_willow", "tree_willow", "patch_willow_bush",
						"patch_black_bush_sparse", "vegetation_old_swampland", "patch_jellyfish_mushroom_dense",
						"patch_black_vine", "patch_blooming_vine", "patch_wall_mushrooms_with_moss");
			setAmbience(SWAMP_FOG, SoundRegister.AMBIENT_SWAMPLAND, SoundEvents.AMBIENT_CAVE, 0.0111F,
					SoundEvents.MUSIC_NETHER, 12000, 24000, PARTICLE_NONE, 0F);
		}
	}

	public static final class OldWarpedWoods extends ConfigurableNetherBiome {
		public OldWarpedWoods() {
			super("Old Warped Woods", BiomeSurfaceRules.modern("retrofuturenetherupdate:warped_nylium",
					BlocksRegister.BLOCK_NETHER_MYCELIUM.getDefaultState()),
					blocks(PlantsBlocksRegister.JUNGLE_MOSS, PlantsBlocksRegister.JUNGLE_GRASS),
					null, blocks(VinesPlantsBlocksRegister.GLOOMWISP_VINE));
			setWeight(125)
				.addExtraFeatures("patch_stalagmite", "patch_stalactite", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore",
						"wart_cap", "big_warped_tree", "vegetation_old_warped_woods", "patch_black_vine",
						"patch_twisting_vine");
			standardAmbience(this, 0x1A051A, PARTICLE_WARPED_SPORE, 0.025F);
		}
	}

	public static final class PoorNetherGrasslands extends ConfigurableNetherBiome {
		public PoorNetherGrasslands() {
			super("Poor Nether Grasslands", Blocks.NETHERRACK.getDefaultState(),
					blocks(PlantsBlocksRegister.BONE_GRASS, PlantsBlocksRegister.SEPIA_BONE_GRASS),
					null, null);
			setSubBiome(true, 38)
				.setSecondary(BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(), -0.2)
				.setTertiary(Blocks.SOUL_SAND.getDefaultState(), 0.8)
				.addExtraFeatures("patch_smoker_sparse", "cincinnasite_ore", "nether_ruby_rare_ore",
						"nether_lapis_ore", "nether_redstone_ore", "wart_cap", "patch_nether_reed",
						"patch_black_bush_sparse", "vegetation_nether_poor_grassland");
			standardAmbience(this, GRASSLAND_FOG, PARTICLE_NONE, 0F);
		}
	}

	public static final class SoulPlain extends ConfigurableNetherBiome {
		public SoulPlain() {
			super("Soul Plain", Blocks.SOUL_SAND.getDefaultState(),
					blocks(PlantsBlocksRegister.SOUL_GRASS, VinesPlantsBlocksRegister.SOUL_LILY),
					blocks(VinesPlantsBlocksRegister.SOUL_VEIN), blocks(VinesPlantsBlocksRegister.SOUL_VEIN));
			setWeight(125)
				.setSecondary(BiomeSurfaceRules.soulSoil(), -0.25)
				.setCeiling(BuildingBlocksRegister.SOUL_SANDSTONE.getDefaultState(), BiomeSurfaceRules.soulSoil(), -0.2)
				.setSubsurface(BuildingBlocksRegister.SOUL_SANDSTONE.getDefaultState(), 2)
				.addExtraFeatures("replace_soul_sandstone", "patch_basalt_stalagmite_sparse",
						"patch_basalt_stalactite_sparse", "cincinnasite_ore", "nether_ruby_rare_ore",
						"nether_lapis_ore", "nether_redstone_ore", "nether_ruby_soul_ore", "wart_cap",
						"patch_back_bush", "vegetation_soul_plain");
			standardAmbience(this, 0xC471EF, PARTICLE_PORTAL, 0.02F);
		}
	}

	public static final class SulfuricBoneReef extends ConfigurableNetherBiome {
		public SulfuricBoneReef() {
			super("Sulfuric Bone Reef", PlantsBlocksRegister.SEPIA_MUSHROOM_GRASS.getDefaultState(),
					blocks(PlantsBlocksRegister.BONE_GRASS, PlantsBlocksRegister.SEPIA_BONE_GRASS),
					null, blocks(PlantsBlocksRegister.CEILING_MUSHROOMS));
			setSubBiome(true, 38)
				.addExtraFeatures("bones", "patch_bone_stalagmite_on_ground", "patch_stalactite",
						"cincinnasite_ore", "nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore",
						"wart_cap", "patch_nether_reed", "vegetation_sulfuric_bone_reef",
						"patch_jellyfish_mushroom", "patch_golden_lumabus_vine");
			standardAmbience(this, 0x9A9031, PARTICLE_ASH, 0.01F);
		}
	}

	public static final class UpsideDownForest extends ConfigurableNetherBiome {
		public UpsideDownForest() {
			super("Upside Down Forest", PlantsBlocksRegister.MUSHROOM_GRASS.getDefaultState(),
					blocks(PlantsBlocksRegister.GLOOMGRASS),
					blocks(VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN),
					blocks(VinesPlantsBlocksRegister.ANCHOR_TREE_VINE, VinesPlantsBlocksRegister.GOLDEN_VINE));
			setWeight(31)
				.setSecondary(BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(), -0.15)
				.setCeiling(PlantsBlocksRegister.CEILING_MUSHROOMS.getDefaultState(), Blocks.NETHERRACK.getDefaultState(), -0.1)
				.addExtraFeatures("forest_litter", "patch_stalagmite", "patch_stalactite", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore",
						"wart_cap", "anchor_tree", "tree_sakura", "anchor_tree_branch", "anchor_tree_root",
						"patch_sakura_bush", "patch_moss_cover", "patch_neon_equisetum",
						"patch_whispering_gourd_vine", "patch_hook_mushroom", "patch_lucis", "patch_upside_down");
			standardAmbience(this, 0x6FBC6F, PARTICLE_NONE, 0F);
		}
	}

	public static final class UpsideDownForestCleared extends ConfigurableNetherBiome {
		public UpsideDownForestCleared() {
			super("Dead Upside Down Forest", PlantsBlocksRegister.MUSHROOM_GRASS.getDefaultState(),
					blocks(PlantsBlocksRegister.PALE_GLOOMGRASS), null, blocks(VinesPlantsBlocksRegister.BLACK_VINE));
			setSubBiome(true, 63)
				.setSecondary(BlocksRegister.BLOCK_NETHERRACK_MOSS.getDefaultState(), -0.15)
				.setCeiling(PlantsBlocksRegister.CEILING_MUSHROOMS.getDefaultState(), Blocks.NETHERRACK.getDefaultState(), -0.1)
				.addExtraFeatures("patch_stalagmite", "patch_stalactite", "cincinnasite_ore",
						"nether_ruby_rare_ore", "nether_lapis_ore", "nether_redstone_ore", "nether_ruby_ore",
						"wart_cap", "anchor_tree_sparse", "anchor_tree_root", "patch_sakura_bush",
						"patch_moss_cover", "patch_neon_equisetum",
						"patch_whispering_gourd_vine", "patch_hook_mushroom", "patch_lucis", "patch_upside_down");
			standardAmbience(this, 0x6FBC79, PARTICLE_NONE, 0F);
		}
	}
}
