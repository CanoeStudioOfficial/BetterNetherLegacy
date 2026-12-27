package paulevs.betternether.world;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.biomes.NetherBiome;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.BuildingBlocksRegister;
import paulevs.betternether.blocks.DecorBlocksRegister;
import paulevs.betternether.blocks.FunctionalBlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;

/**
 * Data driven port of BetterNether 26.3 placed features.
 * Feature counts / rarities are taken from the generated placed_feature JSON files,
 * and each biome only receives the features listed in its high-version biome JSON.
 */
public final class FeatureGenerator
{
	private static final class Def
	{
		final int count;
		final int rarity;
		final int patchTries;

		Def(int count, int rarity, int patchTries)
		{
			this.count = count;
			this.rarity = Math.max(1, rarity);
			this.patchTries = patchTries;
		}
	}

	private static final Map<String, Def> FEATURES = new HashMap<String, Def>();

	private static void def(String id, int count, int rarity)
	{
		FEATURES.put(id, new Def(count, rarity, 6));
	}

	private static void defPatch(String id, int count, int rarity, int tries)
	{
		FEATURES.put(id, new Def(count, rarity, tries));
	}

	static
	{
		// Trees
		def("tree_gloomwood", 8, 1);
		def("tree_gloomwood_edge", 3, 1);
		def("tree_gloomwood_solitary", 1, 3);
		def("tree_crimson_glowing", 12, 1);
		def("tree_crimson_pine", 12, 1);
		def("tree_mushroom_fir", 14, 1);
		def("tree_old_willow", 14, 16);
		def("tree_willow", 14, 3);
		def("tree_rubeus", 12, 1);
		def("tree_sakura", 5, 6);
		def("tree_wart", 14, 3);
		def("big_warped_tree", 6, 2);
		def("anchor_tree", 5, 15);
		def("anchor_tree_sparse", 1, 7);
		def("anchor_tree_branch", 3, 11);
		def("anchor_tree_root", 2, 5);
		def("old_red_mushroom", 5, 3);
		def("old_brown_mushroom", 4, 3);
		def("patch_big_red_mushroom", 6, 2);
		def("patch_big_brown_mushroom", 6, 2);
		def("patch_giant_mold", 6, 5);
		def("patch_jellyfish_mushroom", 6, 4);
		def("patch_jellyfish_mushroom_dense", 4, 2);
		def("patch_soul_lily", 6, 1);
		def("patch_lucis", 5, 2);
		def("wart_cap", 32, 1);

		// Vegetation patches
		defPatch("vegetation_crimson_glowing_woods", 12, 1, 12);
		defPatch("vegetation_mushroom_forrest", 12, 1, 10);
		defPatch("vegetation_mushroom_forrest_edge", 8, 2, 8);
		defPatch("vegetation_nether_grasslands", 12, 1, 10);
		defPatch("vegetation_nether_poor_grassland", 8, 3, 8);
		defPatch("vegetation_nether_jungle", 18, 1, 14);
		defPatch("vegetation_nether_swampland", 20, 1, 14);
		defPatch("vegetation_old_swampland", 22, 1, 14);
		defPatch("vegetation_old_warped_woods", 8, 1, 10);
		defPatch("vegetation_magma_land", 8, 1, 8);
		defPatch("vegetation_soul_plain", 8, 1, 8);
		defPatch("vegetation_bone_reef", 24, 1, 16);
		defPatch("vegetation_sulfuric_bone_reef", 8, 1, 12);
		defPatch("vegetation_nether_gravel_desert", 9, 5, 8);
		defPatch("vegetation_wart_forest", 10, 1, 10);
		defPatch("vegetation_wart_forest_edge", 5, 1, 8);
		defPatch("vegetation_gloomwood_bleached", 10, 1, 10);
		defPatch("vegetation_gloomwood_sculk", 10, 1, 10);

		// Floor / wall / ceiling plants
		def("patch_stalagmite", 1, 2);
		def("patch_stalactite", 1, 2);
		def("patch_basalt_stalagmite", 1, 1);
		def("patch_basalt_stalagmite_sparse", 1, 5);
		def("patch_blackstone_stalagmite_on_ground", 1, 2);
		def("patch_basalt_stalactite", 8, 1);
		def("patch_basalt_stalactite_sparse", 1, 5);
		def("patch_blackstone_stalactite_on_ceil", 4, 1);
		def("patch_bone_stalagmite_on_ground", 1, 2);
		def("patch_nether_reed", 6, 1);
		def("patch_nether_cactus", 4, 5);
		def("patch_back_bush", 6, 1);
		def("patch_black_bush_sparse", 3, 2);
		def("patch_wart_bush", 4, 3);
		def("patch_willow_bush", 4, 3);
		def("patch_rubeus_bush", 4, 2);
		def("patch_sakura_bush", 4, 6);
		def("patch_moss_cover", 8, 1);
		def("patch_neon_equisetum", 12, 2);
		def("patch_hook_mushroom", 8, 2);
		def("patch_wall_mushrooms", 25, 1);
		def("patch_wall_mushrooms_with_moss", 25, 1);
		def("patch_wall_mushroom_red_with_moss", 25, 1);
		def("patch_wall_jungle", 50, 1);
		def("patch_smoker", 3, 2);
		def("patch_smoker_sparse", 1, 4);
		def("patch_stalagnate", 6, 7);
		def("patch_golden_vine", 4, 2);
		def("patch_golden_vine_sparse", 4, 3);
		def("patch_black_vine", 4, 2);
		def("patch_blooming_vine", 4, 2);
		def("patch_eye_vine", 4, 2);
		def("patch_twisting_vine", 12, 2);
		def("patch_gloomwisp_vine", 2, 2);
		def("patch_gloomwisp_vine_head", 1, 3);
		def("patch_gloomsculk_vine", 6, 1);
		def("patch_lumabus_vine", 12, 2);
		def("patch_lumabus_vine_sparse", 3, 4);
		def("patch_golden_lumabus_vine", 8, 2);
		def("patch_whispering_gourd_vine", 4, 2);
		def("patch_upside_down", 50, 1);

		// Terrain features
		def("lava_pits_sparse", 4, 6);
		def("lava_pits_dense", 6, 2);
		def("lava_swamp", 3, 1);
		def("lava_terrace", 3, 1);
		def("flooded_lava_pit", 3, 1);
		def("magma_blob", 3, 1);
		def("molten_gloomsculk", 2, 4);
		def("molten_gloomsculk_near_lava", 2, 2);
		def("bones", 1, 5);
		def("jungle_bones", 1, 6);
		def("forest_litter", 4, 2);
		def("war_deadwood", 8, 2);
		def("replace_soul_sandstone", 2, 2);
		def("gloomsculk_geode_floor", 8, 1);
		def("gloomwood_ceiling_debris", 8, 1);
		def("obsidian_crystal", 6, 2);
		def("gloomsculk_geode_on_floor", 4, 1);
		def("gloomsculk_geode_ceiling", 3, 1);
		def("gloomsculk_crystal_floor", 10, 1);
		def("gloomsculk_crystal_ceiling", 10, 1);
		def("sculk_vein_floor", 8, 1);
		def("sculk_vein_wall", 8, 1);
		def("sculk_vein_ceiling", 8, 1);

		// Ores
		def("cincinnasite_ore", 10, 1);
		def("nether_ruby_ore", 3, 1);
		def("nether_ruby_rare_ore", 2, 2);
		def("nether_ruby_large_ore", 5, 1);
		def("nether_ruby_soul_ore", 5, 1);
		def("nether_lapis_ore", 14, 1);
		def("nether_redstone_ore", 4, 1);
	}

	private FeatureGenerator() {}

	public static void decorateChunk(World world, int cx, int cz, Random random)
	{
		int baseX = cx << 4;
		int baseZ = cz << 4;
		Set<String> present = new HashSet<String>();
		BlockPos.MutableBlockPos sample = new BlockPos.MutableBlockPos();
		for (int i = 0; i < 5; i++)
		{
			int sx = baseX + (i == 0 ? 8 : (i == 1 ? 0 : (i == 2 ? 15 : (i == 3 ? 0 : 15))));
			int sz = baseZ + (i == 0 ? 8 : (i == 1 ? 0 : (i == 2 ? 0 : 15)));
			int sy = 20 + (i * 25);
			sample.setPos(sx, sy, sz);
			NetherBiome biome = BNWorldGenerator.getBiome(world, sample);
			present.addAll(biome.getExtraFeatures());
		}

		// MegaLavaLake is a multi-chunk structure: every chunk in reach carves its slice.
		LavaFeatures.generateMegaLake(world, cx, cz);

		for (String id : present)
		{
			Def def = FEATURES.get(id);
			if (def == null)
			{
				continue;
			}
			for (int i = 0; i < def.count; i++)
			{
				if (def.rarity > 1 && random.nextInt(def.rarity) != 0)
				{
					continue;
				}
				int x = baseX + random.nextInt(16);
				int z = baseZ + random.nextInt(16);
				int y = 6 + random.nextInt(116);
				placeFeature(id, world, x, y, z, random, def);
			}
		}
	}

	private static void placeFeature(String id, World world, int x, int y, int z, Random random, Def def)
	{
		BlockPos probe = new BlockPos(x, y, z);
		NetherBiome biome = BNWorldGenerator.getBiome(world, probe);
		if (!biome.hasExtraFeature(id))
		{
			return;
		}

		// Trees and giant structures
		if (id.startsWith("tree_") || id.startsWith("anchor_tree") || id.equals("big_warped_tree")
				|| id.equals("old_red_mushroom") || id.equals("old_brown_mushroom"))
		{
			BlockPos floor = findFloor(world, x, y, z);
			if (floor != null)
			{
				TreeGenerator.generateTree(id, world, floor, random);
			}
			return;
		}

		// Lava / terrain features
		if (id.startsWith("lava_") || id.equals("magma_blob") || id.equals("flooded_lava_pit")
				|| id.startsWith("molten_gloomsculk"))
		{
			LavaFeatures.placeLavaFeature(id, world, x, y, z, random);
			return;
		}

		// Ores
		if (id.endsWith("_ore"))
		{
			placeOre(id, world, x, y, z, random);
			return;
		}

		// Vegetation patches
		if (id.startsWith("vegetation_"))
		{
			BlockPos floor = findFloor(world, x, y, z);
			if (floor != null)
			{
				placeVegetation(world, floor, random, biome, def.patchTries);
			}
			return;
		}

		// Vines (ceiling attached)
		if (id.contains("vine") && !id.contains("lumabus"))
		{
			placeVine(id, world, x, y, z, random);
			return;
		}
		if (id.contains("lumabus"))
		{
			placeVine(id, world, x, y, z, random);
			return;
		}

		// Ceiling features
		if (id.equals("patch_stalactite") || id.equals("patch_basalt_stalactite")
				|| id.equals("patch_basalt_stalactite_sparse") || id.equals("patch_blackstone_stalactite_on_ceil")
				|| id.equals("patch_upside_down") || id.equals("gloomsculk_crystal_ceiling")
				|| id.equals("gloomsculk_geode_ceiling") || id.equals("sculk_vein_ceiling")
				|| id.equals("gloomwood_ceiling_debris"))
		{
			placeCeilingFeature(id, world, x, y, z, random);
			return;
		}

		// Ground patches / plants
		BlockPos floor = findFloor(world, x, y, z);
		if (floor == null)
		{
			return;
		}
		BlockPos above = floor.up();

		if (id.equals("patch_lucis"))
		{
			BNWorldGenerator.lucisGen.generate(world, above, random);
		}
		else if (id.equals("patch_giant_mold"))
		{
			TreeGenerator.generateGiantMold(world, floor, random);
		}
		else if (id.equals("patch_jellyfish_mushroom") || id.equals("patch_jellyfish_mushroom_dense"))
		{
			TreeGenerator.generateJellyfishMushroom(world, floor, random);
			if (id.endsWith("_dense") || random.nextInt(3) == 0)
			{
				int dx = random.nextInt(5) - 2;
				int dz = random.nextInt(5) - 2;
				BlockPos extra = findFloor(world, x + dx, y, z + dz);
				if (extra != null)
				{
					TreeGenerator.generateJellyfishMushroom(world, extra, random);
				}
			}
		}
		else if (id.equals("patch_soul_lily"))
		{
			TreeGenerator.generateSoulLily(world, floor, random);
		}
		else if (id.equals("patch_big_red_mushroom"))
		{
			BNWorldGenerator.redMushroomGen.generate(world, above, random);
		}
		else if (id.equals("patch_big_brown_mushroom"))
		{
			BNWorldGenerator.brownMushroomGen.generate(world, above, random);
		}
		else if (id.equals("wart_cap"))
		{
			BNWorldGenerator.wartCapGen.generate(world, above, random);
		}
		else if (id.equals("patch_stalagnate"))
		{
			BNWorldGenerator.stalagnateGen.generate(world, above, random);
		}
		else if (id.equals("patch_smoker") || id.equals("patch_smoker_sparse"))
		{
			BNWorldGenerator.smokerGen.generate(world, above, random);
		}
		else if (id.equals("patch_nether_reed"))
		{
			placeStack(world, floor, BlocksRegister.BLOCK_NETHER_REED, 2 + random.nextInt(3), random);
		}
		else if (id.equals("patch_nether_cactus"))
		{
			placeStack(world, floor, BlocksRegister.BLOCK_NETHER_CACTUS, 1 + random.nextInt(3), random);
		}
		else if (id.equals("patch_back_bush") || id.equals("patch_black_bush_sparse"))
		{
			setIfAir(world, above, BlocksRegister.BLOCK_BLACK_BUSH.getDefaultState());
		}
		else if (id.equals("patch_wart_bush"))
		{
			setIfAir(world, above, PlantsBlocksRegister.WART_ROOTS.getDefaultState());
		}
		else if (id.equals("patch_willow_bush"))
		{
			setIfAir(world, above, PlantsBlocksRegister.WILLOW_SAPLING.getDefaultState());
		}
		else if (id.equals("patch_rubeus_bush"))
		{
			setIfAir(world, above, PlantsBlocksRegister.RUBEUS_SAPLING.getDefaultState());
		}
		else if (id.equals("patch_sakura_bush"))
		{
			setIfAir(world, above, PlantsBlocksRegister.NETHER_SAKURA_SAPLING.getDefaultState());
		}
		else if (id.equals("patch_moss_cover"))
		{
			placePatch(world, floor, PlantsBlocksRegister.MOSS_COVER.getDefaultState(), random, 3);
		}
		else if (id.equals("patch_neon_equisetum"))
		{
			setIfAir(world, above, PlantsBlocksRegister.NEON_EQUISETUM.getDefaultState());
		}
		else if (id.equals("patch_hook_mushroom"))
		{
			setIfAir(world, above, PlantsBlocksRegister.HOOK_MUSHROOM.getDefaultState());
		}
		else if (id.equals("patch_wall_mushrooms") || id.equals("patch_wall_mushrooms_with_moss"))
		{
			setIfAir(world, above, VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN.getDefaultState());
		}
		else if (id.equals("patch_wall_mushroom_red_with_moss"))
		{
			setIfAir(world, above, VinesPlantsBlocksRegister.WALL_MUSHROOM_RED.getDefaultState());
		}
		else if (id.equals("patch_wall_jungle"))
		{
			setIfAir(world, above, VinesPlantsBlocksRegister.JUNGLE_PLANT.getDefaultState());
		}
		else if (id.equals("patch_stalagmite"))
		{
			setIfAir(world, above, DecorBlocksRegister.NETHERRACK_STALACTITE.getDefaultState());
		}
		else if (id.equals("patch_basalt_stalagmite") || id.equals("patch_basalt_stalagmite_sparse"))
		{
			setIfAir(world, above, DecorBlocksRegister.BASALT_STALACTITE.getDefaultState());
		}
		else if (id.equals("patch_blackstone_stalagmite_on_ground"))
		{
			setIfAir(world, above, DecorBlocksRegister.BLACKSTONE_STALACTITE.getDefaultState());
		}
		else if (id.equals("patch_bone_stalagmite_on_ground"))
		{
			setIfAir(world, above, DecorBlocksRegister.BONE_STALACTITE.getDefaultState());
		}
		else if (id.equals("bones"))
		{
			placeBones(world, floor, random, Blocks.BONE_BLOCK);
		}
		else if (id.equals("jungle_bones"))
		{
			placeBones(world, floor, random, Blocks.BONE_BLOCK);
		}
		else if (id.equals("forest_litter"))
		{
			placePatch(world, floor, BlocksRegister.BLOCK_NETHER_GRASS.getDefaultState(), random, 3);
		}
		else if (id.equals("war_deadwood"))
		{
			TreeGenerator.placeNBT(world, floor, random, "tree_wart_fallen_log");
		}
		else if (id.equals("replace_soul_sandstone"))
		{
			placeSoulSandstonePatch(world, floor, random);
		}
		else if (id.equals("gloomsculk_geode_floor") || id.equals("gloomsculk_geode_on_floor"))
		{
			setIfAir(world, above, FunctionalBlocksRegister.GLOOMSCULK_GEODE.getDefaultState());
		}
		else if (id.equals("gloomsculk_crystal_floor"))
		{
			setIfAir(world, above, VinesPlantsBlocksRegister.GLOOMSCULK_GEODE_CRYSTAL.getDefaultState());
		}
		else if (id.equals("sculk_vein_floor") || id.equals("sculk_vein_wall"))
		{
			setIfAir(world, above, VinesPlantsBlocksRegister.GLOOMSCULK_VINE.getDefaultState());
		}
		else if (id.equals("obsidian_crystal"))
		{
			for (int i = 0; i < 3; i++)
			{
				int dx = random.nextInt(3) - 1;
				int dz = random.nextInt(3) - 1;
				BlockPos p = findFloorNear(world, floor.getX() + dx, floor.getY(), floor.getZ() + dz);
				if (p != null)
				{
					placeStack(world, p, BuildingBlocksRegister.WEEPING_OBSIDIAN, 1 + random.nextInt(3), random);
				}
			}
		}
	}

	private static void placeCeilingFeature(String id, World world, int x, int y, int z, Random random)
	{
		BlockPos ceiling = findCeiling(world, x, y, z);
		if (ceiling == null)
		{
			return;
		}
		BlockPos pos = ceiling.down();
		if (id.equals("patch_stalactite"))
		{
			setIfAir(world, pos, DecorBlocksRegister.NETHERRACK_STALACTITE.getDefaultState());
		}
		else if (id.equals("patch_basalt_stalactite") || id.equals("patch_basalt_stalactite_sparse"))
		{
			setIfAir(world, pos, DecorBlocksRegister.BASALT_STALACTITE.getDefaultState());
		}
		else if (id.equals("patch_blackstone_stalactite_on_ceil"))
		{
			setIfAir(world, pos, DecorBlocksRegister.BLACKSTONE_STALACTITE.getDefaultState());
		}
		else if (id.equals("patch_upside_down"))
		{
			setIfAir(world, pos, PlantsBlocksRegister.CEILING_MUSHROOMS.getDefaultState());
		}
		else if (id.equals("gloomsculk_crystal_ceiling"))
		{
			setIfAir(world, pos, VinesPlantsBlocksRegister.GLOOMSCULK_GEODE_CRYSTAL.getDefaultState());
		}
		else if (id.equals("gloomsculk_geode_ceiling"))
		{
			setIfAir(world, pos, FunctionalBlocksRegister.GLOOMSCULK_GEODE.getDefaultState());
		}
		else if (id.equals("sculk_vein_ceiling"))
		{
			setIfAir(world, pos, VinesPlantsBlocksRegister.GLOOMSCULK_VINE.getDefaultState());
		}
		else if (id.equals("gloomwood_ceiling_debris"))
		{
			setIfAir(world, pos, FunctionalBlocksRegister.VEINED_GLOOMSCULK.getDefaultState());
			if (random.nextBoolean())
			{
				setIfAir(world, pos.down(), VinesPlantsBlocksRegister.GLOOMSCULK_VINE.getDefaultState());
			}
		}
	}

	private static void placeVine(String id, World world, int x, int y, int z, Random random)
	{
		Block vine;
		if (id.equals("patch_golden_vine") || id.equals("patch_golden_vine_sparse"))
		{
			vine = VinesPlantsBlocksRegister.GOLDEN_VINE;
		}
		else if (id.equals("patch_black_vine"))
		{
			vine = VinesPlantsBlocksRegister.BLACK_VINE;
		}
		else if (id.equals("patch_blooming_vine"))
		{
			vine = VinesPlantsBlocksRegister.BLOOMING_VINE;
		}
		else if (id.equals("patch_eye_vine"))
		{
			vine = BlocksRegister.BLOCK_EYE_VINE;
		}
		else if (id.equals("patch_gloomwisp_vine") || id.equals("patch_gloomwisp_vine_head"))
		{
			vine = VinesPlantsBlocksRegister.GLOOMWISP_VINE;
		}
		else if (id.equals("patch_gloomsculk_vine"))
		{
			vine = VinesPlantsBlocksRegister.GLOOMSCULK_VINE;
		}
		else if (id.equals("patch_lumabus_vine") || id.equals("patch_lumabus_vine_sparse"))
		{
			vine = VinesPlantsBlocksRegister.LUMABUS_VINE;
		}
		else if (id.equals("patch_golden_lumabus_vine"))
		{
			vine = VinesPlantsBlocksRegister.GOLDEN_LUMABUS_VINE;
		}
		else if (id.equals("patch_whispering_gourd_vine"))
		{
			vine = VinesPlantsBlocksRegister.WHISPERING_GOURD_VINE;
		}
		else
		{
			vine = VinesPlantsBlocksRegister.BLACK_VINE;
		}
		if (vine == null || vine == Blocks.AIR)
		{
			return;
		}
		// Try ceiling first, then wall
		BlockPos ceiling = findCeiling(world, x, y, z);
		if (ceiling != null)
		{
			int length = 1 + random.nextInt(4);
			for (int i = 0; i < length; i++)
			{
				BlockPos pos = ceiling.down(1 + i);
				if (!isAir(world, pos))
				{
					break;
				}
				world.setBlockState(pos, vine.getDefaultState(), 2);
			}
			return;
		}
		BlockPos wall = findWall(world, x, y, z);
		if (wall != null && isAir(world, wall))
		{
			world.setBlockState(wall, vine.getDefaultState(), 2);
		}
	}

	private static void placeVegetation(World world, BlockPos floor, Random random, NetherBiome biome, int tries)
	{
		for (int i = 0; i < tries; i++)
		{
			int dx = random.nextInt(5) - 2;
			int dz = random.nextInt(5) - 2;
			BlockPos pos = findFloorNear(world, floor.getX() + dx, floor.getY(), floor.getZ() + dz);
			if (pos == null)
			{
				continue;
			}
			BlockPos up = pos.up();
			if (!isAir(world, up))
			{
				continue;
			}
			Block plant = biome.getFloorPlant(random);
			if (plant == null || plant == Blocks.AIR)
			{
				plant = BlocksRegister.BLOCK_NETHER_GRASS;
			}
			if (plant == VinesPlantsBlocksRegister.SOUL_LILY)
			{
				TreeGenerator.generateSoulLily(world, pos, random);
			}
			else if (plant == PlantsBlocksRegister.GLOOMGRASS || plant == PlantsBlocksRegister.PALE_GLOOMGRASS
					|| plant == PlantsBlocksRegister.MUSHROOM_GRASS || plant == PlantsBlocksRegister.SWAMP_GRASS
					|| plant == PlantsBlocksRegister.SWAMPLAND_GRASS || plant == PlantsBlocksRegister.SEPIA_MUSHROOM_GRASS
					|| plant == PlantsBlocksRegister.SEPIA_BONE_GRASS || plant == PlantsBlocksRegister.BONE_GRASS
					|| plant == PlantsBlocksRegister.SOUL_GRASS || plant == PlantsBlocksRegister.JUNGLE_GRASS
					|| plant == PlantsBlocksRegister.JUNGLE_MOSS || plant == PlantsBlocksRegister.MOSS_COVER
					|| plant == PlantsBlocksRegister.WART_ROOTS || plant == PlantsBlocksRegister.FEATHER_FERN
					|| plant == PlantsBlocksRegister.NEON_EQUISETUM || plant == PlantsBlocksRegister.HOOK_MUSHROOM
					|| plant == BlocksRegister.BLOCK_NETHER_GRASS || plant == BlocksRegister.BLOCK_BLACK_BUSH
					|| plant == BlocksRegister.BLOCK_MAGMA_FLOWER || plant == BlocksRegister.BLOCK_SMOKER
					|| plant == BlocksRegister.BLOCK_LUCIS_MUSHROOM)
			{
				world.setBlockState(up, plant.getDefaultState(), 2);
			}
		}
	}

	private static void placeOre(String id, World world, int x, int y, int z, Random random)
	{
		Block ore;
		if (id.equals("cincinnasite_ore"))
		{
			ore = BlocksRegister.BLOCK_CINCINNASITE_ORE;
		}
		else if (id.equals("nether_lapis_ore"))
		{
			ore = BuildingBlocksRegister.NETHER_LAPIS_ORE;
		}
		else if (id.equals("nether_redstone_ore"))
		{
			ore = BuildingBlocksRegister.NETHER_REDSTONE_ORE;
		}
		else
		{
			ore = BuildingBlocksRegister.NETHER_RUBY_ORE;
		}
		if (ore == null || ore == Blocks.AIR)
		{
			return;
		}
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int cluster = 2 + random.nextInt(4);
		for (int i = 0; i < cluster * 4; i++)
		{
			int ox = random.nextInt(5) - 2;
			int oy = random.nextInt(5) - 2;
			int oz = random.nextInt(5) - 2;
			cursor.setPos(x + ox, y + oy, z + oz);
			if (cursor.getY() > 4 && cursor.getY() < 124
					&& world.getBlockState(cursor).getBlock() == Blocks.NETHERRACK)
			{
				world.setBlockState(cursor, ore.getDefaultState(), 2);
			}
		}
	}

	private static void placeBones(World world, BlockPos floor, Random random, Block boneBlock)
	{
		int height = 1 + random.nextInt(3);
		for (int i = 0; i < height; i++)
		{
			BlockPos pos = floor.up(1 + i);
			if (!isAir(world, pos))
			{
				break;
			}
			world.setBlockState(pos, boneBlock.getDefaultState(), 2);
		}
	}

	private static void placeSoulSandstonePatch(World world, BlockPos floor, Random random)
	{
		for (int dx = -2; dx <= 2; dx++)
		{
			for (int dz = -2; dz <= 2; dz++)
			{
				if (dx * dx + dz * dz > 5 || random.nextInt(3) == 0)
				{
					continue;
				}
				BlockPos pos = findFloorNear(world, floor.getX() + dx, floor.getY(), floor.getZ() + dz);
				if (pos != null && world.getBlockState(pos).getBlock() == Blocks.SOUL_SAND)
				{
					world.setBlockState(pos, BuildingBlocksRegister.SOUL_SANDSTONE.getDefaultState(), 2);
				}
			}
		}
	}

	private static void placeStack(World world, BlockPos floor, Block block, int height, Random random)
	{
		if (block == null || block == Blocks.AIR)
		{
			return;
		}
		for (int i = 0; i < height; i++)
		{
			BlockPos pos = floor.up(1 + i);
			if (!isAir(world, pos))
			{
				break;
			}
			world.setBlockState(pos, block.getDefaultState(), 2);
		}
	}

	private static void placePatch(World world, BlockPos floor, IBlockState state, Random random, int radius)
	{
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dz = -radius; dz <= radius; dz++)
			{
				if (dx * dx + dz * dz > radius * radius || random.nextInt(3) == 0)
				{
					continue;
				}
				BlockPos pos = findFloorNear(world, floor.getX() + dx, floor.getY(), floor.getZ() + dz);
				if (pos != null && isAir(world, pos.up()))
				{
					world.setBlockState(pos.up(), state, 2);
				}
			}
		}
	}

	private static BlockPos findFloor(World world, int x, int y, int z)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int top = Math.min(123, y + 4);
		int bottom = Math.max(6, y - 14);
		for (int wy = top; wy >= bottom; wy--)
		{
			cursor.setPos(x, wy, z);
			IBlockState state = world.getBlockState(cursor);
			if (isSolid(state) && isAir(world, cursor.up()))
			{
				return cursor.toImmutable();
			}
		}
		return null;
	}

	private static BlockPos findFloorNear(World world, int x, int y, int z)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int top = Math.min(123, y + 3);
		int bottom = Math.max(6, y - 4);
		for (int wy = top; wy >= bottom; wy--)
		{
			cursor.setPos(x, wy, z);
			IBlockState state = world.getBlockState(cursor);
			if (isSolid(state) && isAir(world, cursor.up()))
			{
				return cursor.toImmutable();
			}
		}
		return null;
	}

	private static BlockPos findCeiling(World world, int x, int y, int z)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int bottom = Math.max(7, y - 4);
		int top = Math.min(123, y + 16);
		for (int wy = bottom; wy <= top; wy++)
		{
			cursor.setPos(x, wy, z);
			IBlockState state = world.getBlockState(cursor);
			if (isSolid(state) && isAir(world, cursor.down()))
			{
				return cursor.toImmutable();
			}
		}
		return null;
	}

	private static BlockPos findWall(World world, int x, int y, int z)
	{
		BlockPos pos = new BlockPos(x, y, z);
		if (!isAir(world, pos))
		{
			return null;
		}
		if (isSolid(world.getBlockState(pos.north())))
		{
			return pos.north().offset(net.minecraft.util.EnumFacing.SOUTH);
		}
		if (isSolid(world.getBlockState(pos.south())))
		{
			return pos;
		}
		if (isSolid(world.getBlockState(pos.east())))
		{
			return pos;
		}
		if (isSolid(world.getBlockState(pos.west())))
		{
			return pos;
		}
		return null;
	}

	private static boolean isSolid(IBlockState state)
	{
		return state.getMaterial().isSolid() && !state.getMaterial().isReplaceable();
	}

	private static boolean isAir(World world, BlockPos pos)
	{
		return world.getBlockState(pos).getBlock() == Blocks.AIR;
	}

	private static void setIfAir(World world, BlockPos pos, IBlockState state)
	{
		if (isAir(world, pos))
		{
			world.setBlockState(pos, state, 2);
		}
	}
}
