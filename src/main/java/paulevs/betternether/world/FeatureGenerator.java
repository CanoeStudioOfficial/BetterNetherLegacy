package paulevs.betternether.world;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockColored;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockGlazedTerracotta;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.biomes.NetherBiome;
import com.canoestudio.retrofuturecore.worldgen.pack.noise.Simplex;
import paulevs.betternether.blocks.BlockGloomwispVine;
import paulevs.betternether.blocks.BlockStalactite;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.BuildingBlocksRegister;
import paulevs.betternether.blocks.DecorBlocksRegister;
import paulevs.betternether.blocks.FunctionalBlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;

/**
 * Data driven implementation of the BetterNether 26.3 placed/configured worldgen features.
 * Counts, rarities, height ranges, random patch tries/spreads and surface predicates are taken
 * from the generated placed_feature/configured feature data of 26.3.
 */
public final class FeatureGenerator
{
	private static final int MIN_Y = 4;
	private static final int MAX_Y = 124;
	private static final int MAX_LAYERS = 4;
	// 26.3 placed_feature/lava_pits_sparse.json 与 lava_pits_dense.json 中的 wover:stencil 掩码（16×16 区块列）。
	// 256 个字符：'1' 表示该区块内对应列允许尝试生成熔岩坑，'0' 表示跳过。
	// 索引方式：lz * 16 + lx（lz 为 Z 行，lx 为 X 列，均从 0 到 15）。
	private static final String STENCIL_MASK =
			"0100000100001100" +
			"0000000100001100" +
			"1110001100010011" +
			"1001111011110001" +
			"1001110000010000" +
			"1000100000001000" +
			"0000100000001111" +
			"1000111100011011" +
			"1111100110110001" +
			"0010000011100001" +
			"0010000001000010" +
			"0011000001000010" +
			"1000100001000010" +
			"1100100011111101" +
			"0111111100001000" +
			"0110001000001100";

	private enum Mode
	{
		LAYER, FLOOR, CEIL, WALL, ORE, LAVA
	}

	private enum Surface
	{
		TERRAIN, SOUL, MYCELIUM, NYLIUM, SCULK_LIKE, SCULK, ANY
	}

	private static final class Def
	{
		final String id;
		final Mode mode;
		final int count;
		final int rarity;
		final int minY;
		final int maxY;
		final Surface surface;
		int tries;
		int xz;
		int y;
		int scatter;
		boolean trapezoid;
		float noiseMin = Float.NaN;
		float noiseMax = Float.NaN;

		Def(String id, Mode mode, int count, int rarity, int minY, int maxY, Surface surface)
		{
			this.id = id;
			this.mode = mode;
			this.count = Math.max(1, count);
			this.rarity = Math.max(1, rarity);
			this.minY = minY;
			this.maxY = maxY;
			this.surface = surface;
		}

		Def patch(int tries, int xz, int y)
		{
			this.tries = tries;
			this.xz = xz;
			this.y = y;
			return this;
		}

		Def scatter(int count)
		{
			this.scatter = count;
			return this;
		}

		Def trapezoid()
		{
			this.trapezoid = true;
			return this;
		}

		Def noise(float min, float max)
		{
			this.noiseMin = min;
			this.noiseMax = max;
			return this;
		}
	}

	private static final Map<String, Def> FEATURES = new HashMap<String, Def>();
	private static final Simplex NOISE = new Simplex(new Random(1337L));

	private static final Block SCULK = modern("retrofuturethewildupdate:sculk");
	private static final Block SCULK_VEIN = modern("retrofuturethewildupdate:sculk_vein");
	private static final Block SCULK_CATALYST = modern("retrofuturethewildupdate:sculk_catalyst");
	private static final Block SCULK_SHRIEKER = modern("retrofuturethewildupdate:sculk_shrieker");
	private static final Block SOUL_SOIL = modern("retrofuturenetherupdate:soul_soil");
	private static final Block CRIMSON_NYLIUM = modern("retrofuturenetherupdate:crimson_nylium");
	private static final Block WARPED_NYLIUM = modern("retrofuturenetherupdate:warped_nylium");
	private static final Block BASALT = modern("retrofuturenetherupdate:basalt");
	private static final Block BLACKSTONE = modern("retrofuturenetherupdate:blackstone");
	private static final Block DEEPSLATE = modern("retrofuturenetherupdate:deepslate");
	private static final Block ANCIENT_DEBRIS = modern("retrofuturenetherupdate:ancient_debris");
	private static final Block CRIMSON_ROOTS = modern("retrofuturenetherupdate:crimson_roots");
	private static final Block CRIMSON_FUNGUS = modern("retrofuturenetherupdate:crimson_fungus");
	private static final Block WARPED_FUNGUS = modern("retrofuturenetherupdate:warped_fungus");
	private static final Block WARPED_ROOTS = modern("retrofuturenetherupdate:warped_roots");
	private static final Block TWISTING_VINES = modern("retrofuturenetherupdate:twisting_vines");
	private static final Block TWISTING_VINES_PLANT = modern("retrofuturenetherupdate:twisting_vines_plant");
	private static final IBlockState GLAZED_BLACK = Blocks.BLACK_GLAZED_TERRACOTTA.getDefaultState().withProperty(BlockGlazedTerracotta.FACING, EnumFacing.NORTH);

	private static Block modern(String id)
	{
		Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
		return block == null ? Blocks.AIR : block;
	}

	private static Block named(String name)
	{
		Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", name));
		return block == null ? Blocks.AIR : block;
	}

	private static Def reg(String id, Mode mode, int count, int rarity, Surface surface)
	{
		Def def = new Def(id, mode, count, rarity, MIN_Y, MAX_Y, surface);
		FEATURES.put(id, def);
		return def;
	}

	private static Def regY(String id, Mode mode, int count, int rarity, int minY, int maxY, Surface surface)
	{
		Def def = new Def(id, mode, count, rarity, minY, maxY, surface);
		FEATURES.put(id, def);
		return def;
	}

	static
	{
		// ------------------------------------------------------------------
		// Trees (count_on_every_layer on nether ground / betterNetherCeiling)
		// ------------------------------------------------------------------
		reg("tree_gloomwood", Mode.LAYER, 8, 1, Surface.SCULK_LIKE).noise(0.25F, Float.NaN);
		reg("tree_gloomwood_edge", Mode.LAYER, 3, 1, Surface.SCULK_LIKE).noise(0.05F, 0.25F);
		reg("tree_gloomwood_solitary", Mode.LAYER, 1, 3, Surface.SCULK_LIKE).noise(Float.NaN, 0.05F);
		reg("tree_crimson_glowing", Mode.LAYER, 12, 1, Surface.TERRAIN);
		reg("tree_crimson_pine", Mode.LAYER, 12, 1, Surface.TERRAIN);
		reg("tree_mushroom_fir", Mode.LAYER, 14, 1, Surface.TERRAIN);
		reg("tree_old_willow", Mode.LAYER, 14, 16, Surface.TERRAIN);
		reg("tree_willow", Mode.LAYER, 14, 3, Surface.TERRAIN);
		reg("tree_rubeus", Mode.LAYER, 12, 1, Surface.TERRAIN);
		reg("tree_wart", Mode.LAYER, 14, 3, Surface.SOUL);
		reg("big_warped_tree", Mode.LAYER, 6, 2, Surface.TERRAIN);
		reg("old_red_mushroom", Mode.LAYER, 5, 3, Surface.MYCELIUM);
		reg("old_brown_mushroom", Mode.LAYER, 4, 3, Surface.MYCELIUM);
		reg("tree_sakura", Mode.CEIL, 5, 6, Surface.TERRAIN);
		reg("anchor_tree", Mode.CEIL, 5, 15, Surface.TERRAIN);
		reg("anchor_tree_sparse", Mode.CEIL, 1, 7, Surface.TERRAIN);
		reg("anchor_tree_branch", Mode.CEIL, 3, 11, Surface.TERRAIN);
		reg("anchor_tree_root", Mode.CEIL, 2, 5, Surface.TERRAIN);

		// ------------------------------------------------------------------
		// Large plants / patches on the ground
		// ------------------------------------------------------------------
		reg("patch_big_red_mushroom", Mode.LAYER, 6, 2, Surface.TERRAIN).patch(30, 6, 3);
		reg("patch_big_brown_mushroom", Mode.LAYER, 6, 2, Surface.TERRAIN).patch(30, 7, 4);
		reg("patch_giant_mold", Mode.LAYER, 6, 5, Surface.TERRAIN).patch(30, 6, 3);
		reg("patch_jellyfish_mushroom", Mode.LAYER, 6, 4, Surface.TERRAIN).patch(6, 6, 4);
		reg("patch_jellyfish_mushroom_dense", Mode.LAYER, 4, 2, Surface.TERRAIN).patch(6, 6, 4);
		reg("patch_soul_lily", Mode.LAYER, 6, 1, Surface.SOUL).patch(96, 3, 3);
		reg("patch_stalagnate", Mode.LAYER, 6, 7, Surface.TERRAIN).patch(30, 6, 3);
		reg("patch_smoker", Mode.LAYER, 3, 2, Surface.TERRAIN).patch(18, 4, 3);
		reg("patch_smoker_sparse", Mode.LAYER, 1, 4, Surface.TERRAIN).patch(18, 4, 3);
		reg("patch_nether_reed", Mode.LAYER, 6, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("patch_nether_cactus", Mode.FLOOR, 4, 5, Surface.TERRAIN).patch(16, 7, 3);
		reg("patch_back_bush", Mode.LAYER, 6, 1, Surface.TERRAIN).patch(64, 8, 4);
		reg("patch_black_bush_sparse", Mode.LAYER, 3, 2, Surface.TERRAIN).patch(64, 8, 4);
		reg("patch_wart_bush", Mode.LAYER, 4, 3, Surface.TERRAIN).patch(64, 8, 4);
		reg("patch_willow_bush", Mode.LAYER, 4, 3, Surface.TERRAIN).patch(64, 8, 4);
		reg("patch_rubeus_bush", Mode.LAYER, 4, 2, Surface.TERRAIN).patch(64, 8, 4);
		reg("patch_sakura_bush", Mode.LAYER, 4, 6, Surface.TERRAIN).patch(64, 8, 4);
		reg("patch_moss_cover", Mode.LAYER, 8, 1, Surface.TERRAIN).patch(120, 8, 3);
		reg("patch_upside_down", Mode.WALL, 50, 1, Surface.TERRAIN).patch(120, 4, 7);
		reg("wart_cap", Mode.WALL, 32, 1, Surface.TERRAIN);
		reg("patch_lucis", Mode.WALL, 5, 2, Surface.TERRAIN).patch(120, 12, 10);
		reg("patch_wall_mushrooms", Mode.WALL, 25, 1, Surface.TERRAIN).patch(120, 4, 7);
		reg("patch_wall_mushrooms_with_moss", Mode.WALL, 25, 1, Surface.TERRAIN).patch(120, 4, 7);
		reg("patch_wall_mushroom_red_with_moss", Mode.WALL, 25, 1, Surface.TERRAIN).patch(120, 4, 7);
		reg("patch_wall_jungle", Mode.WALL, 50, 1, Surface.TERRAIN).patch(120, 7, 7);

		// ------------------------------------------------------------------
		// Stalagmites / stalactites
		// ------------------------------------------------------------------
		reg("patch_stalagmite", Mode.LAYER, 1, 2, Surface.TERRAIN).patch(96, 7, 3);
		reg("patch_stalactite", Mode.CEIL, 1, 2, Surface.TERRAIN).patch(96, 7, 3);
		reg("patch_basalt_stalagmite", Mode.LAYER, 1, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("patch_basalt_stalagmite_sparse", Mode.LAYER, 1, 5, Surface.TERRAIN).patch(96, 7, 3);
		reg("patch_basalt_stalactite", Mode.CEIL, 8, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("patch_basalt_stalactite_sparse", Mode.CEIL, 1, 5, Surface.TERRAIN).patch(96, 7, 3);
		reg("patch_blackstone_stalagmite_on_ground", Mode.LAYER, 1, 2, Surface.TERRAIN).patch(96, 7, 3);
		reg("patch_blackstone_stalactite_on_ceil", Mode.CEIL, 4, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("patch_bone_stalagmite_on_ground", Mode.LAYER, 1, 2, Surface.TERRAIN).patch(96, 4, 3);

		// ------------------------------------------------------------------
		// Vines (betterNetherCeiling / count_on_every_layer)
		// ------------------------------------------------------------------
		reg("patch_golden_vine", Mode.CEIL, 4, 2, Surface.TERRAIN).patch(64, 6, 3);
		reg("patch_golden_vine_sparse", Mode.CEIL, 4, 3, Surface.TERRAIN).patch(32, 6, 3);
		reg("patch_black_vine", Mode.CEIL, 4, 2, Surface.TERRAIN).patch(24, 5, 3);
		reg("patch_blooming_vine", Mode.CEIL, 4, 2, Surface.TERRAIN).patch(32, 5, 3);
		reg("patch_eye_vine", Mode.CEIL, 4, 2, Surface.TERRAIN).patch(48, 5, 3);
		reg("patch_twisting_vine", Mode.LAYER, 12, 2, Surface.TERRAIN).patch(10, 5, 3);
		reg("patch_gloomsculk_vine", Mode.CEIL, 6, 1, Surface.SCULK_LIKE).patch(20, 5, 3);
		reg("patch_gloomwisp_vine", Mode.LAYER, 2, 2, Surface.SCULK_LIKE).patch(32, 8, 3);
		reg("patch_gloomwisp_vine_head", Mode.LAYER, 1, 3, Surface.SCULK_LIKE).patch(12, 8, 3);
		reg("patch_lumabus_vine", Mode.CEIL, 12, 2, Surface.TERRAIN).patch(48, 5, 3);
		reg("patch_lumabus_vine_sparse", Mode.CEIL, 3, 4, Surface.SCULK_LIKE).patch(16, 5, 3);
		reg("patch_golden_lumabus_vine", Mode.CEIL, 8, 2, Surface.TERRAIN).patch(64, 6, 3);
		reg("patch_whispering_gourd_vine", Mode.CEIL, 4, 2, Surface.TERRAIN).patch(16, 3, 3);
		reg("patch_neon_equisetum", Mode.CEIL, 12, 2, Surface.TERRAIN).patch(32, 5, 3);
		reg("patch_hook_mushroom", Mode.CEIL, 8, 2, Surface.TERRAIN).patch(64, 8, 4);

		// ------------------------------------------------------------------
		// Gloomwood sculk features
		// ------------------------------------------------------------------
		reg("gloomsculk_geode_floor", Mode.FLOOR, 8, 1, Surface.TERRAIN);
		reg("gloomsculk_geode_on_floor", Mode.FLOOR, 4, 1, Surface.SCULK_LIKE);
		reg("gloomsculk_geode_ceiling", Mode.CEIL, 3, 1, Surface.TERRAIN);
		reg("gloomsculk_crystal_floor", Mode.FLOOR, 3, 1, Surface.TERRAIN).scatter(10);
		reg("gloomsculk_crystal_ceiling", Mode.CEIL, 3, 1, Surface.TERRAIN).scatter(10);
		reg("sculk_vein_floor", Mode.FLOOR, 12, 1, Surface.SCULK_LIKE);
		reg("sculk_vein_ceiling", Mode.CEIL, 8, 1, Surface.SCULK_LIKE);
		reg("sculk_vein_wall", Mode.WALL, 8, 1, Surface.TERRAIN);
		reg("sculk_hidden", Mode.LAYER, 8, 4, Surface.SCULK_LIKE);
		reg("sculk_top", Mode.LAYER, 8, 5, Surface.SCULK_LIKE);
		reg("sculk_vegetation", Mode.FLOOR, 12, 2, Surface.SCULK).patch(96, 7, 3);
		reg("gloomwood_ceiling_debris", Mode.CEIL, 1, 5, Surface.TERRAIN);

		// ------------------------------------------------------------------
		// Vegetation patches (wover:random_patch with inner surface predicates)
		// ------------------------------------------------------------------
		reg("vegetation_crimson_glowing_woods", Mode.FLOOR, 12, 1, Surface.TERRAIN).patch(64, 7, 3);
		reg("vegetation_mushroom_forrest", Mode.LAYER, 12, 1, Surface.TERRAIN).patch(96, 7, 6);
		reg("vegetation_mushroom_forrest_edge", Mode.LAYER, 8, 2, Surface.TERRAIN).patch(96, 7, 6);
		reg("vegetation_nether_grasslands", Mode.FLOOR, 12, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("vegetation_nether_poor_grassland", Mode.LAYER, 8, 3, Surface.TERRAIN).patch(96, 7, 3);
		reg("vegetation_nether_jungle", Mode.LAYER, 18, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("vegetation_nether_swampland", Mode.LAYER, 20, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("vegetation_old_swampland", Mode.LAYER, 22, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("vegetation_old_warped_woods", Mode.LAYER, 8, 1, Surface.TERRAIN).patch(64, 8, 4);
		reg("vegetation_magma_land", Mode.FLOOR, 8, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("vegetation_soul_plain", Mode.LAYER, 8, 1, Surface.SOUL).patch(96, 7, 3);
		reg("vegetation_bone_reef", Mode.LAYER, 24, 1, Surface.TERRAIN).patch(64, 7, 3);
		reg("vegetation_sulfuric_bone_reef", Mode.LAYER, 8, 1, Surface.TERRAIN).patch(64, 7, 3);
		reg("vegetation_nether_gravel_desert", Mode.LAYER, 9, 5, Surface.TERRAIN).patch(96, 7, 3);
		reg("vegetation_wart_forest", Mode.LAYER, 10, 1, Surface.SOUL).patch(96, 7, 3);
		reg("vegetation_wart_forest_edge", Mode.LAYER, 5, 1, Surface.SOUL).patch(96, 7, 3);
		reg("vegetation_gloomwood_bleached", Mode.FLOOR, 10, 1, Surface.TERRAIN).patch(96, 7, 3);
		reg("vegetation_gloomwood_sculk", Mode.FLOOR, 10, 1, Surface.TERRAIN).patch(96, 7, 3);

		// ------------------------------------------------------------------
		// Terrain objects and lava features
		// ------------------------------------------------------------------
		reg("bones", Mode.LAYER, 1, 5, Surface.TERRAIN);
		reg("jungle_bones", Mode.LAYER, 1, 6, Surface.TERRAIN);
		reg("forest_litter", Mode.LAYER, 4, 2, Surface.TERRAIN);
		reg("war_deadwood", Mode.LAYER, 8, 2, Surface.TERRAIN);
		reg("replace_soul_sandstone", Mode.LAYER, 1, 1, Surface.ANY);
		reg("obsidian_crystal", Mode.LAYER, 1, 2, Surface.TERRAIN);
		reg("lava_pits_sparse", Mode.LAVA, 1, 6, Surface.TERRAIN);
		reg("lava_pits_dense", Mode.LAVA, 1, 2, Surface.TERRAIN);
		reg("lava_swamp", Mode.LAVA, 1, 1, Surface.TERRAIN).noise(0.1F, Float.NaN);
		reg("lava_terrace", Mode.LAVA, 1, 1, Surface.TERRAIN);
		reg("flooded_lava_pit", Mode.LAVA, 1, 1, Surface.TERRAIN);
		reg("magma_blob", Mode.LAVA, 2, 1, Surface.TERRAIN);
		reg("molten_gloomsculk", Mode.LAVA, 2, 4, Surface.TERRAIN);
		reg("molten_gloomsculk_near_lava", Mode.LAVA, 4, 1, Surface.TERRAIN);

		// ------------------------------------------------------------------
		// Ores
		// ------------------------------------------------------------------
		regY("cincinnasite_ore", Mode.ORE, 10, 1, 10, 118, Surface.TERRAIN);
		regY("nether_ruby_ore", Mode.ORE, 3, 1, 32, 96, Surface.TERRAIN);
		regY("nether_ruby_rare_ore", Mode.ORE, 1, 2, 70, 128, Surface.TERRAIN).trapezoid();
		regY("nether_ruby_large_ore", Mode.ORE, 5, 1, 32, 128, Surface.TERRAIN);
		regY("nether_ruby_soul_ore", Mode.ORE, 5, 1, 32, 128, Surface.TERRAIN);
		regY("nether_lapis_ore", Mode.ORE, 14, 1, 32, 118, Surface.TERRAIN).trapezoid();
		regY("nether_redstone_ore", Mode.ORE, 1, 1, 8, 40, Surface.TERRAIN).trapezoid();
	}

	// ------------------------------------------------------------------
	// Entry point
	// ------------------------------------------------------------------

	public static void decorateChunk(World world, int cx, int cz, Random random)
	{
		LavaFeatures.generateMegaLake(world, cx, cz);

		int x0 = cx << 4;
		int z0 = cz << 4;
		Set<String> present = new HashSet<String>();
		int[] probes = new int[] { 8, 8, 3, 3, 3, 12, 12, 3, 12, 12 };
		for (int i = 0; i < probes.length; i += 2)
		{
			NetherBiome biome = BNWorldGenerator.getBiome(world, new BlockPos(x0 + probes[i], 64, z0 + probes[i + 1]));
			if (biome != null)
			{
				Set<String> features = biome.getExtraFeatures();
				if (features != null)
				{
					present.addAll(features);
				}
			}
		}

		for (String id : present)
		{
			Def def = FEATURES.get(id);
			if (def == null)
			{
				continue;
			}
			runFeature(world, x0, z0, random, def);
		}
	}

	private static void runFeature(World world, int x0, int z0, Random random, Def def)
	{
		switch (def.mode)
		{
			case ORE:
				placeOreMode(world, x0, z0, random, def);
				break;
			case LAVA:
				placeLavaMode(world, x0, z0, random, def);
				break;
			case WALL:
				placeWallMode(world, x0, z0, random, def);
				break;
			case CEIL:
				placeCeilMode(world, x0, z0, random, def);
				break;
			default:
				placeFloorMode(world, x0, z0, random, def);
				break;
		}
	}

	private static void placeFloorMode(World world, int x0, int z0, Random random, Def def)
	{
		for (int i = 0; i < def.count; i++)
		{
			int x = x0 + random.nextInt(16);
			int z = z0 + random.nextInt(16);
			int layers = 0;
			for (int y = def.maxY; y >= def.minY && layers < MAX_LAYERS; y--)
			{
				BlockPos ground = new BlockPos(x, y, z);
				if (isAir(world, ground.up()) && matchesSurface(world, ground, def.surface))
				{
					layers++;
					BlockPos pos = ground.up();
					if (!hasFeature(world, pos, def.id))
					{
						continue;
					}
					if (def.rarity > 1 && random.nextInt(def.rarity) != 0)
					{
						continue;
					}
					placeOnGround(def, world, ground, pos, random);
				}
			}
		}
	}

	private static void placeCeilMode(World world, int x0, int z0, Random random, Def def)
	{
		boolean sparseAnchor = "anchor_tree_sparse".equals(def.id);
		for (int i = 0; i < def.count; i++)
		{
			int x = x0 + random.nextInt(16);
			int z = z0 + random.nextInt(16);
			if (sparseAnchor)
			{
				int y = def.minY + random.nextInt(def.maxY - def.minY + 1);
				for (int d = 1; d <= 5; d++)
				{
					BlockPos ceiling = new BlockPos(x, y + d, z);
					if (isSolid(paulevs.betternether.world.WorldUtils.getBlockState(world, ceiling)) && isAir(world, ceiling.down()) && matchesSurface(world, ceiling, def.surface))
					{
						BlockPos pos = ceiling.down();
						if (hasFeature(world, pos, def.id) && random.nextInt(def.rarity) == 0)
						{
							placeOnCeiling(def, world, ceiling, pos, random);
						}
						break;
					}
				}
				continue;
			}
			int layers = 0;
			for (int y = def.maxY; y >= def.minY && layers < MAX_LAYERS; y--)
			{
				BlockPos ceiling = new BlockPos(x, y, z);
				if (isAir(world, ceiling.down()) && matchesSurface(world, ceiling, def.surface))
				{
					layers++;
					BlockPos pos = ceiling.down();
					if (!hasFeature(world, pos, def.id))
					{
						continue;
					}
					if (def.rarity > 1 && random.nextInt(def.rarity) != 0)
					{
						continue;
					}
					placeOnCeiling(def, world, ceiling, pos, random);
				}
			}
		}
	}

	private static void placeWallMode(World world, int x0, int z0, Random random, Def def)
	{
		for (int i = 0; i < def.count; i++)
		{
			int x = x0 + random.nextInt(16);
			int z = z0 + random.nextInt(16);
			int y = def.minY + random.nextInt(def.maxY - def.minY + 1);
			BlockPos origin = new BlockPos(x, y, z);
			if (!isAir(world, origin))
			{
				continue;
			}
			if ("wart_cap".equals(def.id))
			{
				if (y < 32 || y > 57)
				{
					continue;
				}
				if (def.rarity > 1 && random.nextInt(def.rarity) != 0)
				{
					continue;
				}
				if (!hasFeature(world, origin, def.id))
				{
					continue;
				}
				placeWartCap(world, origin, random);
				continue;
			}

			EnumFacing wallDir = null;
			BlockPos wallPos = null;
			for (EnumFacing facing : EnumFacing.HORIZONTALS)
			{
				for (int d = 1; d <= 16; d++)
				{
					BlockPos probe = origin.offset(facing, d);
					if (isSolid(paulevs.betternether.world.WorldUtils.getBlockState(world, probe)))
					{
						wallDir = facing;
						wallPos = probe.offset(facing.getOpposite());
						break;
					}
				}
				if (wallDir != null)
				{
					break;
				}
			}
			if (wallDir == null || !isAir(world, wallPos))
			{
				continue;
			}
			if (!hasFeature(world, wallPos, def.id))
			{
				continue;
			}
			if (def.rarity > 1 && random.nextInt(def.rarity) != 0)
			{
				continue;
			}
			placeOnWall(def, world, wallPos, wallDir, random);
		}
	}

	private static void placeOreMode(World world, int x0, int z0, Random random, Def def)
	{
		for (int i = 0; i < def.count; i++)
		{
			if (def.rarity > 1 && random.nextInt(def.rarity) != 0)
			{
				continue;
			}
			int x = x0 + random.nextInt(16);
			int z = z0 + random.nextInt(16);
			int y = sampleHeight(random, def);
			BlockPos origin = new BlockPos(x, y, z);
			if (!hasFeature(world, origin, def.id))
			{
				continue;
			}
			placeOreVein(world, origin, random, def.id);
		}
	}

	private static void placeLavaMode(World world, int x0, int z0, Random random, Def def)
	{
		if ("lava_pits_sparse".equals(def.id) || "lava_pits_dense".equals(def.id)
				|| "lava_swamp".equals(def.id) || "lava_terrace".equals(def.id)
				|| "flooded_lava_pit".equals(def.id))
		{
			placeLavaChunkScan(world, x0, z0, random, def);
			return;
		}
		if ("magma_blob".equals(def.id) || "molten_gloomsculk".equals(def.id))
		{
			placeLavaStencilBlob(world, x0, z0, random, def);
			return;
		}
		for (int i = 0; i < def.count; i++)
		{
			int x = x0 + random.nextInt(16);
			int z = z0 + random.nextInt(16);
			int layers = 0;
			for (int y = def.maxY; y >= def.minY && layers < MAX_LAYERS; y--)
			{
				BlockPos ground = new BlockPos(x, y, z);
				if (isAir(world, ground.up()) && matchesSurface(world, ground, def.surface))
				{
					layers++;
					if (!Float.isNaN(def.noiseMin) && !noiseAbove(world, ground, def.noiseMin, 2F, 1F))
					{
						continue;
					}
					if (def.rarity > 1 && random.nextInt(def.rarity) != 0)
					{
						continue;
					}
					if (!hasFeature(world, ground.up(), def.id))
					{
						continue;
					}
					if ("molten_gloomsculk_near_lava".equals(def.id) && !isNextToLava(world, ground))
					{
						continue;
					}
					int count = 1;
					if ("magma_blob".equals(def.id) || "molten_gloomsculk".equals(def.id))
					{
						count = 1 + random.nextInt(2);
					}
					else if ("molten_gloomsculk_near_lava".equals(def.id))
					{
						count = 2 + random.nextInt(3);
					}
					for (int n = 0; n < count; n++)
					{
						int ox = random.nextInt(3) - 1;
						int oz = random.nextInt(3) - 1;
						LavaFeatures.placeLavaFeature(def.id, world, x + ox, ground.getY() + 1, z + oz, random);
					}
				}
			}
		}
	}

	private static void placeLavaChunkScan(World world, int x0, int z0, Random random, Def def)
	{
		boolean pit = "lava_pits_sparse".equals(def.id) || "lava_pits_dense".equals(def.id);
		boolean swamp = "lava_swamp".equals(def.id);
		boolean flooded = "flooded_lava_pit".equals(def.id);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int lx = 0; lx < 16; lx++)
		{
			for (int lz = 0; lz < 16; lz++)
			{
				// 26.3 的 stencil 掩码过滤：'0' 列不生成熔岩坑
				if (pit && STENCIL_MASK.charAt(lz * 16 + lx) != '1')
				{
					continue;
				}
				int wx = x0 + lx;
				int wz = z0 + lz;
				for (int y = def.maxY; y >= def.minY; y--)
				{
					cursor.setPos(wx, y, wz);
					IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor);
					if (!TerrainShaper.isNaturalTerrain(state.getBlock()))
					{
						continue;
					}
					cursor.setPos(wx, y + 1, wz);
					if (paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock() != Blocks.AIR)
					{
						continue;
					}
					BlockPos ground = new BlockPos(wx, y, wz);
					if (!hasFeature(world, ground.up(), def.id))
					{
						continue;
					}
					if (swamp && !noiseAbove(world, ground, def.noiseMin, 20F, 10F))
					{
						continue;
					}
					if (flooded)
					{
						LavaFeatures.placeFloodedPitAtFloor(world, wx, y, wz, random);
						continue;
					}
					if (pit && def.rarity > 1 && random.nextInt(def.rarity) != 0)
					{
						continue;
					}
					LavaFeatures.placeBasinLavaAtFloor(world, wx, y, wz);
				}
			}
		}
	}

	/**
	 * High-version magma_blob / molten_gloomsculk: count 1..2 + clamped_normal offset
	 * + 16x16 stencil mask + every_layer surface + extendDown.
	 */
	private static void placeLavaStencilBlob(World world, int x0, int z0, Random random, Def def)
	{
		boolean magma = "magma_blob".equals(def.id);
		int maxOffset = magma ? 4 : 3;
		int attempts = 1 + random.nextInt(2);
		for (int a = 0; a < attempts; a++)
		{
			int dx = clampedNormal(random, 0.0F, 2.0F, -maxOffset, maxOffset);
			int dz = clampedNormal(random, 0.0F, 2.0F, -maxOffset, maxOffset);
			int lx = dx & 15;
			int lz = dz & 15;
			if (STENCIL_MASK.charAt(lz * 16 + lx) != '1')
			{
				continue;
			}
			if (!magma && random.nextInt(4) != 0)
			{
				continue;
			}
			int wx = x0 + lx;
			int wz = z0 + lz;
			for (int y = def.maxY; y >= def.minY; y--)
			{
				BlockPos ground = new BlockPos(wx, y, wz);
				if (!matchesSurface(world, ground, def.surface))
				{
					continue;
				}
				if (!isAir(world, ground.up()))
				{
					continue;
				}
				if (!hasFeature(world, ground.up(), def.id))
				{
					continue;
				}
				if (!magma)
				{
					Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, ground).getBlock();
					if (block != FunctionalBlocksRegister.BLEACHED_GLOOMSCULK
							&& block != FunctionalBlocksRegister.VEINED_GLOOMSCULK
							&& block != Blocks.NETHERRACK
							&& block != SCULK)
					{
						continue;
					}
				}
				int depth = random.nextInt(magma ? 4 : 3);
				IBlockState fill = magma ? Blocks.MAGMA.getDefaultState()
						: FunctionalBlocksRegister.MOLTEN_GLOOMSCULK.getDefaultState();
				for (int i = 0; i <= depth; i++)
				{
					BlockPos pos = ground.down(i);
					if (pos.getY() < 5)
					{
						break;
					}
					IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
					if (state.getBlock() == Blocks.AIR || state.getMaterial().isLiquid())
					{
						break;
					}
					paulevs.betternether.world.WorldUtils.setBlockState(world, pos, fill, 18);
				}
				break;
			}
		}
	}

	private static int sampleHeight(Random random, Def def)
	{
		int min = def.minY;
		int max = def.maxY;
		if (def.trapezoid)
		{
			int range = max - min + 1;
			return min + (random.nextInt(range) + random.nextInt(range)) / 2;
		}
		return min + random.nextInt(max - min + 1);
	}

	// ------------------------------------------------------------------
	// Ground placement dispatch
	// ------------------------------------------------------------------

	private static void placeOnGround(Def def, World world, BlockPos ground, BlockPos pos, Random random)
	{
		String id = def.id;

		// Trees and giant mushrooms handled by TreeGenerator
		if (isTreeId(id))
		{
			TreeGenerator.generateTree(id, world, ground, random);
			return;
		}
		if ("patch_giant_mold".equals(id))
		{
			patchGround(world, pos, random, def, Surface.MYCELIUM, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					new paulevs.betternether.tree.features.GiantMoldFeature().grow(w, p, r);
				}
			});
			return;
		}
		if ("patch_big_red_mushroom".equals(id))
		{
			patchGround(world, pos, random, def, Surface.MYCELIUM, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					placeRedLargeMushroom(w, p, r);
				}
			});
			return;
		}
		if ("patch_big_brown_mushroom".equals(id))
		{
			patchGround(world, pos, random, def, Surface.MYCELIUM, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					placeBigBrownMushroom(w, p, r);
				}
			});
			return;
		}
		if ("patch_jellyfish_mushroom".equals(id) || "patch_jellyfish_mushroom_dense".equals(id))
		{
			patchGround(world, pos, random, def, Surface.NYLIUM, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					new paulevs.betternether.tree.features.JellyfishMushroomFeature().place(w, p, r, 128);
				}
			});
			return;
		}
		if ("patch_soul_lily".equals(id))
		{
			patchGround(world, pos, random, def, Surface.SOUL, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					new paulevs.betternether.tree.features.SoulLilyFeature().place(w, p, r, 128);
				}
			});
			return;
		}
		if ("patch_stalagnate".equals(id))
		{
			patchGround(world, pos, random, def, Surface.TERRAIN, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					placeStalagnate(w, p, r);
				}
			});
			return;
		}
		if ("patch_smoker".equals(id) || "patch_smoker_sparse".equals(id))
		{
			patchGround(world, pos, random, def, Surface.TERRAIN, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					placeSmokerColumn(w, p, r);
				}
			});
			return;
		}
		if ("patch_nether_reed".equals(id))
		{
			patchGround(world, pos, random, def, Surface.TERRAIN, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					if (isNextToLava(w, g))
					{
						placeReedColumn(w, p, r);
					}
				}
			});
			return;
		}
		if ("patch_nether_cactus".equals(id))
		{
			patchGround(world, pos, random, def, Surface.TERRAIN, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					Block b = paulevs.betternether.world.WorldUtils.getBlockState(w, g).getBlock();
					if (b == Blocks.GRAVEL || b == Blocks.SAND)
					{
						placeCactusColumn(w, p, r);
					}
				}
			});
			return;
		}
		if ("patch_back_bush".equals(id) || "patch_black_bush_sparse".equals(id))
		{
			patchGround(world, pos, random, def, Surface.TERRAIN, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					setIfAir(w, p, BlocksRegister.BLOCK_BLACK_BUSH.getDefaultState());
				}
			});
			return;
		}
		if ("patch_wart_bush".equals(id))
		{
			patchGround(world, pos, random, def, Surface.TERRAIN, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					placeWartBush(w, p, r);
				}
			});
			return;
		}
		if ("patch_willow_bush".equals(id) || "patch_rubeus_bush".equals(id) || "patch_sakura_bush".equals(id))
		{
			final String bushId = id;
			patchGround(world, pos, random, def, Surface.TERRAIN, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					if ("patch_willow_bush".equals(bushId))
					{
						TreeGenerator.generateWillowBush(w, p, r);
					}
					else if ("patch_rubeus_bush".equals(bushId))
					{
						TreeGenerator.generateRubeusBush(w, p, r);
					}
					else
					{
						TreeGenerator.generateSakuraBush(w, p, r);
					}
				}
			});
			return;
		}
		if ("patch_moss_cover".equals(id))
		{
			patchGround(world, pos, random, def, Surface.TERRAIN, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					setIfAir(w, p, PlantsBlocksRegister.MOSS_COVER.getDefaultState());
				}
			});
			return;
		}
		if ("patch_twisting_vine".equals(id))
		{
			patchGround(world, pos, random, def, Surface.TERRAIN, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					placeTwistingVines(w, p, r);
				}
			});
			return;
		}
		if ("patch_gloomwisp_vine".equals(id))
		{
			patchGround(world, pos, random, def, Surface.SCULK_LIKE, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					placeGloomwispVine(w, p, r, false);
				}
			});
			return;
		}
		if ("patch_gloomwisp_vine_head".equals(id))
		{
			patchGround(world, pos, random, def, Surface.SCULK_LIKE, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					placeGloomwispVine(w, p, r, true);
				}
			});
			return;
		}

		// Stalagmites
		if ("patch_stalagmite".equals(id))
		{
			patchPillar(world, pos, random, def, DecorBlocksRegister.NETHERRACK_STALACTITE, true, 2, 7, 0);
			return;
		}
		if ("patch_basalt_stalagmite".equals(id) || "patch_basalt_stalagmite_sparse".equals(id))
		{
			patchPillar(world, pos, random, def, DecorBlocksRegister.BASALT_STALACTITE, true, 3, 9, 3);
			return;
		}
		if ("patch_blackstone_stalagmite_on_ground".equals(id))
		{
			patchTerracottaClump(world, ground, random, false);
			patchPillar(world, pos, random, def, DecorBlocksRegister.BLACKSTONE_STALACTITE, true, 3, 8, 1);
			return;
		}
		if ("patch_bone_stalagmite_on_ground".equals(id))
		{
			patchBoneClump(world, ground, random);
			patchPillar(world, pos, random, def, DecorBlocksRegister.BONE_STALACTITE, true, 2, 7, 2);
			return;
		}

		// Gloomwood sculk / geode / crystal features
		if ("gloomsculk_geode_floor".equals(id))
		{
			if (isSculkLike(paulevs.betternether.world.WorldUtils.getBlockState(world, ground).getBlock()) || isTerrain(paulevs.betternether.world.WorldUtils.getBlockState(world, ground).getBlock()))
			{
				paulevs.betternether.world.WorldUtils.setBlockState(world, ground, FunctionalBlocksRegister.GLOOMSCULK_GEODE.getDefaultState(), 18);
			}
			return;
		}
		if ("gloomsculk_geode_on_floor".equals(id))
		{
			if (isSculkLike(paulevs.betternether.world.WorldUtils.getBlockState(world, ground).getBlock()))
			{
				setIfAir(world, pos, FunctionalBlocksRegister.GLOOMSCULK_GEODE.getDefaultState());
			}
			return;
		}
		if ("gloomsculk_crystal_floor".equals(id))
		{
			scatterCrystal(world, pos, random, def, true);
			return;
		}
		if ("sculk_vein_floor".equals(id))
		{
			if (isSculkLike(paulevs.betternether.world.WorldUtils.getBlockState(world, ground).getBlock()))
			{
				setIfAir(world, pos, sculkVeinState());
			}
			return;
		}
		if ("sculk_hidden".equals(id))
		{
			if (isSculkLike(paulevs.betternether.world.WorldUtils.getBlockState(world, ground).getBlock()))
			{
				placeScatteredSculk(world, pos, random, false);
			}
			return;
		}
		if ("sculk_top".equals(id))
		{
			if (isSculkLike(paulevs.betternether.world.WorldUtils.getBlockState(world, ground).getBlock()))
			{
				placeScatteredSculk(world, pos, random, true);
			}
			return;
		}
		if ("sculk_vegetation".equals(id))
		{
			patchGround(world, pos, random, def, Surface.SCULK, new GroundPlacer()
			{
				public void place(World w, BlockPos g, BlockPos p, Random r)
				{
					if (r.nextInt(4) == 0)
					{
						setIfAir(w, p, randomAgeState(BlocksRegister.BLOCK_MAGMA_FLOWER, r));
					}
					else
					{
						setIfAir(w, p, PlantsBlocksRegister.SWAMP_GRASS.getDefaultState());
					}
				}
			});
			return;
		}

		// Terrain objects
		if ("bones".equals(id) || "jungle_bones".equals(id))
		{
			placeBones(world, pos, random, "jungle_bones".equals(id));
			return;
		}
		if ("forest_litter".equals(id))
		{
			placeForestLitter(world, ground, random);
			return;
		}
		if ("war_deadwood".equals(id))
		{
			TreeGenerator.placeNBT(world, ground, random, "tree_wart_root_01", "tree_wart_root_02", "tree_wart_root_03", "tree_wart_fallen_log");
			return;
		}
		if ("replace_soul_sandstone".equals(id))
		{
			if (paulevs.betternether.world.WorldUtils.getBlockState(world, ground).getBlock() == BuildingBlocksRegister.SOUL_SANDSTONE)
			{
				paulevs.betternether.world.WorldUtils.setBlockState(world, ground, Blocks.SOUL_SAND.getDefaultState(), 18);
			}
			return;
		}
		if ("obsidian_crystal".equals(id))
		{
			placeObsidianCrystal(world, pos, random);
			return;
		}

		// Vegetation patches
		if (id.startsWith("vegetation_"))
		{
			placeVegetation(id, world, pos, random, def);
			return;
		}
	}

	// ------------------------------------------------------------------
	// Ceiling placement dispatch
	// ------------------------------------------------------------------

	private static void placeOnCeiling(Def def, World world, BlockPos ceiling, BlockPos pos, Random random)
	{
		String id = def.id;

		if ("tree_sakura".equals(id))
		{
			new paulevs.betternether.tree.features.NetherSakuraFeature().place(world, ceiling, random, 128);
			return;
		}
		if ("anchor_tree".equals(id) || "anchor_tree_sparse".equals(id))
		{
			paulevs.betternether.tree.features.AnchorTreeFeature.place(world, ceiling, random);
			return;
		}
		if ("anchor_tree_branch".equals(id))
		{
			paulevs.betternether.tree.features.AnchorTreeBranchFeature.place(world, ceiling, random);
			return;
		}
		if ("anchor_tree_root".equals(id))
		{
			paulevs.betternether.tree.features.AnchorTreeRootFeature.place(world, ceiling, random);
			return;
		}
		if ("patch_stalactite".equals(id))
		{
			patchPillar(world, pos, random, def, DecorBlocksRegister.NETHERRACK_STALACTITE, false, 2, 7, 0);
			return;
		}
		if ("patch_basalt_stalactite".equals(id) || "patch_basalt_stalactite_sparse".equals(id))
		{
			patchPillar(world, pos, random, def, DecorBlocksRegister.BASALT_STALACTITE, false, 4, 11, 3);
			return;
		}
		if ("patch_blackstone_stalactite_on_ceil".equals(id))
		{
			patchTerracottaClump(world, ceiling, random, true);
			patchPillar(world, pos, random, def, DecorBlocksRegister.BLACKSTONE_STALACTITE, false, 3, 9, 1);
			return;
		}
		if ("patch_golden_vine".equals(id))
		{
			patchVine(world, pos, random, def, VinesPlantsBlocksRegister.GOLDEN_VINE, 3, 23, 12, 3);
			return;
		}
		if ("patch_golden_vine_sparse".equals(id))
		{
			patchVine(world, pos, random, def, VinesPlantsBlocksRegister.GOLDEN_VINE, 3, 23, 12, 3);
			return;
		}
		if ("patch_black_vine".equals(id))
		{
			patchVine(world, pos, random, def, VinesPlantsBlocksRegister.BLACK_VINE, 3, 16, 12, 2.3F);
			return;
		}
		if ("patch_blooming_vine".equals(id))
		{
			patchVine(world, pos, random, def, VinesPlantsBlocksRegister.BLOOMING_VINE, 3, 21, 14, 2.0F);
			return;
		}
		if ("patch_eye_vine".equals(id))
		{
			patchVine(world, pos, random, def, BlocksRegister.BLOCK_EYE_VINE, 2, 11, 7, 2.0F);
			return;
		}
		if ("patch_gloomsculk_vine".equals(id))
		{
			patchVine(world, pos, random, def, VinesPlantsBlocksRegister.GLOOMSCULK_VINE, 4, 13, 9, 2.0F);
			return;
		}
		if ("patch_lumabus_vine".equals(id) || "patch_lumabus_vine_sparse".equals(id))
		{
			patchVine(world, pos, random, def, VinesPlantsBlocksRegister.LUMABUS_VINE, 5, 23, 12, 3.0F);
			return;
		}
		if ("patch_golden_lumabus_vine".equals(id))
		{
			patchVine(world, pos, random, def, VinesPlantsBlocksRegister.GOLDEN_LUMABUS_VINE, 4, 25, 14, 3.3F);
			return;
		}
		if ("patch_whispering_gourd_vine".equals(id))
		{
			patchVine(world, pos, random, def, VinesPlantsBlocksRegister.WHISPERING_GOURD_VINE, 1, 5, 3, 1.0F);
			return;
		}
		if ("patch_neon_equisetum".equals(id))
		{
			patchCeilingPlant(world, pos, random, def, PlantsBlocksRegister.NEON_EQUISETUM);
			return;
		}
		if ("patch_hook_mushroom".equals(id))
		{
			patchCeilingPlant(world, pos, random, def, PlantsBlocksRegister.HOOK_MUSHROOM);
			return;
		}
		if ("gloomsculk_geode_ceiling".equals(id))
		{
			Block b = paulevs.betternether.world.WorldUtils.getBlockState(world, ceiling).getBlock();
			if (isSculkLike(b) || isTerrain(b))
			{
				paulevs.betternether.world.WorldUtils.setBlockState(world, ceiling, FunctionalBlocksRegister.GLOOMSCULK_GEODE.getDefaultState(), 18);
			}
			return;
		}
		if ("gloomsculk_crystal_ceiling".equals(id))
		{
			scatterCrystal(world, pos, random, def, false);
			return;
		}
		if ("sculk_vein_ceiling".equals(id))
		{
			if (isSculkLike(paulevs.betternether.world.WorldUtils.getBlockState(world, ceiling).getBlock()))
			{
				setIfAir(world, pos, sculkVeinState());
			}
			return;
		}
		if ("gloomwood_ceiling_debris".equals(id))
		{
			placeCeilingDebris(world, ceiling, pos, random);
			return;
		}
	}

	// ------------------------------------------------------------------
	// Wall placement dispatch
	// ------------------------------------------------------------------

	private static void placeOnWall(Def def, World world, BlockPos pos, EnumFacing wallDir, Random random)
	{
		String id = def.id;
		if ("patch_upside_down".equals(id))
		{
			patchWall(world, pos, wallDir, random, def, new WallPlacer()
			{
				public void place(World w, BlockPos p, EnumFacing dir, Random r)
				{
					int roll = r.nextInt(125);
					Block block;
					if (roll < 20)
					{
						block = VinesPlantsBlocksRegister.WALL_MUSHROOM_RED;
					}
					else if (roll < 35)
					{
						block = VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN;
					}
					else
					{
						block = PlantsBlocksRegister.JUNGLE_MOSS;
					}
					placeFacing(w, p, block, dir);
				}
			});
			return;
		}
		if ("patch_wall_mushrooms".equals(id))
		{
			patchWall(world, pos, wallDir, random, def, new WallPlacer()
			{
				public void place(World w, BlockPos p, EnumFacing dir, Random r)
				{
					Block block = r.nextInt(75) < 40 ? VinesPlantsBlocksRegister.WALL_MUSHROOM_RED : VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN;
					placeFacing(w, p, block, dir);
				}
			});
			return;
		}
		if ("patch_wall_mushrooms_with_moss".equals(id))
		{
			patchWall(world, pos, wallDir, random, def, new WallPlacer()
			{
				public void place(World w, BlockPos p, EnumFacing dir, Random r)
				{
					int roll = r.nextInt(95);
					Block block;
					if (roll < 40)
					{
						block = VinesPlantsBlocksRegister.WALL_MUSHROOM_RED;
					}
					else if (roll < 75)
					{
						block = VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN;
					}
					else
					{
						block = paulevs.betternether.blocks.StructuresBlocksRegister.WALL_MOSS;
					}
					placeFacing(w, p, block, dir);
				}
			});
			return;
		}
		if ("patch_wall_mushroom_red_with_moss".equals(id))
		{
			patchWall(world, pos, wallDir, random, def, new WallPlacer()
			{
				public void place(World w, BlockPos p, EnumFacing dir, Random r)
				{
					Block block = r.nextInt(60) < 40 ? VinesPlantsBlocksRegister.WALL_MUSHROOM_RED : paulevs.betternether.blocks.StructuresBlocksRegister.WALL_MOSS;
					placeFacing(w, p, block, dir);
				}
			});
			return;
		}
		if ("patch_wall_jungle".equals(id))
		{
			patchWall(world, pos, wallDir, random, def, new WallPlacer()
			{
				public void place(World w, BlockPos p, EnumFacing dir, Random r)
				{
					int roll = r.nextInt(115);
					Block block;
					if (roll < 20)
					{
						block = VinesPlantsBlocksRegister.WALL_MUSHROOM_RED;
					}
					else if (roll < 35)
					{
						block = VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN;
					}
					else if (roll < 75)
					{
						block = PlantsBlocksRegister.JUNGLE_MOSS;
					}
					else
					{
						block = paulevs.betternether.blocks.StructuresBlocksRegister.WALL_MOSS;
					}
					placeFacing(w, p, block, dir);
				}
			});
			return;
		}
		if ("patch_lucis".equals(id))
		{
			for (int i = 0; i < def.tries; i++)
			{
				int dx = random.nextInt(def.xz * 2 + 1) - def.xz;
				int dy = random.nextInt(def.y * 2 + 1) - def.y;
				int dz = random.nextInt(def.xz * 2 + 1) - def.xz;
				BlockPos p = pos.add(dx, dy, dz);
				if (isAir(world, p) && placeLucis(world, p, random))
				{
					return;
				}
			}
			return;
		}
		if ("sculk_vein_wall".equals(id))
		{
			setIfAir(world, pos, sculkVeinState());
			return;
		}
	}

	// ------------------------------------------------------------------
	// Random patch helpers
	// ------------------------------------------------------------------

	private interface GroundPlacer
	{
		void place(World world, BlockPos ground, BlockPos pos, Random random);
	}

	private interface WallPlacer
	{
		void place(World world, BlockPos pos, EnumFacing dir, Random random);
	}

	private static void patchGround(World world, BlockPos base, Random random, Def def, Surface inner, GroundPlacer placer)
	{
		for (int i = 0; i < def.tries; i++)
		{
			int dx = trapezoid(random, def.xz);
			int dy = trapezoid(random, def.y);
			int dz = trapezoid(random, def.xz);
			BlockPos p = base.add(dx, dy, dz);
			if (!isAir(world, p))
			{
				continue;
			}
			BlockPos g = p.down();
			if (!matchesSurface(world, g, inner))
			{
				continue;
			}
			placer.place(world, g, p, random);
		}
	}

	private static void patchWall(World world, BlockPos base, EnumFacing baseDir, Random random, Def def, WallPlacer placer)
	{
		for (int i = 0; i < def.tries; i++)
		{
			int dx = trapezoid(random, def.xz);
			int dy = trapezoid(random, def.y);
			int dz = trapezoid(random, def.xz);
			BlockPos p = base.add(dx, dy, dz);
			if (!isAir(world, p))
			{
				continue;
			}
			for (EnumFacing dir : EnumFacing.HORIZONTALS)
			{
				if (isSolid(paulevs.betternether.world.WorldUtils.getBlockState(world, p.offset(dir))))
				{
					// dir points toward the supporting wall; wall plants face away from it.
					placer.place(world, p, dir.getOpposite(), random);
					break;
				}
			}
		}
	}

	private static void patchPillar(World world, BlockPos base, Random random, Def def, Block stateBlock, boolean up, int minH, int maxH, int groundKind)
	{
		for (int i = 0; i < def.tries; i++)
		{
			int dx = trapezoid(random, def.xz);
			int dy = trapezoid(random, def.y);
			int dz = trapezoid(random, def.xz);
			BlockPos p = base.add(dx, dy, dz);
			if (!isAir(world, p))
			{
				continue;
			}
			BlockPos ground = up ? p.down() : p.up();
			Block gb = paulevs.betternether.world.WorldUtils.getBlockState(world, ground).getBlock();
			boolean valid;
			if (groundKind == 0)
			{
				valid = isTerrain(gb);
			}
			else if (groundKind == 1)
			{
				valid = gb == BASALT || paulevs.betternether.world.WorldUtils.getBlockState(world, ground).equals(GLAZED_BLACK);
			}
			else if (groundKind == 3)
			{
				valid = isTerrain(gb) || gb == BASALT;
			}
			else
			{
				valid = gb == Blocks.BONE_BLOCK || gb == BlocksRegister.BLOCK_BONE;
			}
			if (!valid || !world.isSideSolid(ground, up ? EnumFacing.UP : EnumFacing.DOWN))
			{
				continue;
			}
			// High-version wover:pillar samples max_height directly (min_height is only
			// a lower clamp, default 0).
			int height = biasedToBottom(random, minH, maxH);
			boolean blocked = false;
			for (int h = 0; h < height; h++)
			{
				BlockPos q = up ? p.up(h) : p.down(h);
				if (!isAir(world, q))
				{
					blocked = true;
					break;
				}
			}
			if (blocked)
			{
				continue;
			}
			for (int h = 0; h < height; h++)
			{
				BlockPos q = up ? p.up(h) : p.down(h);
				int size = Math.min(7, height - 1 - h);
				paulevs.betternether.world.WorldUtils.setBlockState(world, q, stateBlock.getDefaultState().withProperty(BlockStalactite.SIZE, size), 18);
			}
		}
	}

	private static void patchVine(World world, BlockPos base, Random random, Def def, Block vine, int minH, int maxH, int mean, float dev)
	{
		for (int i = 0; i < def.tries; i++)
		{
			int dx = trapezoid(random, def.xz);
			int dy = trapezoid(random, def.y);
			int dz = trapezoid(random, def.xz);
			BlockPos p = base.add(dx, dy, dz);
			if (!isAir(world, p) || !matchesSurface(world, p.up(), def.surface)
					|| !world.isSideSolid(p.up(), EnumFacing.DOWN))
			{
				continue;
			}
			int height = clampedNormal(random, mean, dev, minH, maxH);
			boolean blocked = false;
			for (int h = 0; h < height; h++)
			{
				if (!isAir(world, p.down(h)))
				{
					blocked = true;
					break;
				}
			}
			if (blocked)
			{
				continue;
			}
			for (int h = 0; h < height; h++)
			{
				BlockPos q = p.down(h);
				IBlockState state = vine.getDefaultState();
				state = setBottom(state, h == height - 1);
				if (height == 1)
				{
					state = setShape(state, BlockGloomwispVine.TripleShape.BOTTOM);
				}
				else if (h == 0)
				{
					state = setShape(state, BlockGloomwispVine.TripleShape.TOP);
				}
				else if (h == height - 1)
				{
					state = setShape(state, BlockGloomwispVine.TripleShape.BOTTOM);
				}
				else
				{
					state = setShape(state, BlockGloomwispVine.TripleShape.MIDDLE);
				}
				paulevs.betternether.world.WorldUtils.setBlockState(world, q, state, 18);
			}
		}
	}

	private static void patchCeilingPlant(World world, BlockPos base, Random random, Def def, Block plant)
	{
		for (int i = 0; i < def.tries; i++)
		{
			int dx = trapezoid(random, def.xz);
			int dy = trapezoid(random, def.y);
			int dz = trapezoid(random, def.xz);
			BlockPos p = base.add(dx, dy, dz);
			if (!isAir(world, p) || !matchesSurface(world, p.up(), def.surface)
					|| !world.isSideSolid(p.up(), EnumFacing.DOWN))
			{
				continue;
			}
			setIfAir(world, p, plant.getDefaultState());
		}
	}

	// ------------------------------------------------------------------
	// Feature specific implementations
	// ------------------------------------------------------------------

	private static boolean isTreeId(String id)
	{
		return "tree_gloomwood".equals(id) || "tree_gloomwood_edge".equals(id) || "tree_gloomwood_solitary".equals(id)
				|| "tree_crimson_glowing".equals(id) || "tree_crimson_pine".equals(id) || "tree_mushroom_fir".equals(id)
				|| "tree_old_willow".equals(id) || "tree_willow".equals(id) || "tree_rubeus".equals(id)
				|| "tree_wart".equals(id) || "big_warped_tree".equals(id) || "old_red_mushroom".equals(id)
				|| "old_brown_mushroom".equals(id) || "tree_sakura".equals(id) || "anchor_tree".equals(id)
				|| "anchor_tree_sparse".equals(id) || "anchor_tree_branch".equals(id) || "anchor_tree_root".equals(id);
	}

	public static boolean placeRedLargeMushroom(World world, BlockPos pos, Random random)
	{
		Block block = BlocksRegister.BLOCK_RED_LARGE_MUSHROOM;
		if (block == null || block == Blocks.AIR)
		{
			return false;
		}
		int middle = clampedNormal(random, 6.0F, 2.1F, 3, 9);
		for (int h = 0; h < middle + 2; h++)
		{
			if (!isAir(world, pos.up(h)))
			{
				return false;
			}
		}
		IBlockState base = block.getDefaultState();
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, withShape(base, "bottom"), 18);
		for (int h = 1; h <= middle; h++)
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(h), withShape(base, "middle"), 18);
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(middle + 1), withShape(base, "top"), 18);
		return true;
	}

	private static IBlockState withShape(IBlockState state, String name)
	{
		for (IProperty<?> property : state.getPropertyKeys())
		{
			if (property.getName().equals("shape"))
			{
				return setEnumProperty(state, property, name);
			}
		}
		return state;
	}

	@SuppressWarnings("unchecked")
	private static <T extends Comparable<T>> IBlockState setEnumProperty(IBlockState state, IProperty<T> property, String name)
	{
		for (T value : property.getAllowedValues())
		{
			if (value.toString().equals(name))
			{
				return state.withProperty(property, value);
			}
		}
		return state;
	}

	private static IBlockState setBottom(IBlockState state, boolean bottom)
	{
		for (IProperty<?> property : state.getPropertyKeys())
		{
			if (property.getName().equals("bottom") && property instanceof net.minecraft.block.properties.PropertyBool)
			{
				return state.withProperty((net.minecraft.block.properties.PropertyBool) property, bottom);
			}
		}
		return state;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static IBlockState setShape(IBlockState state, BlockGloomwispVine.TripleShape shape)
	{
		for (IProperty property : state.getPropertyKeys())
		{
			if (property.getName().equals("shape") && property instanceof PropertyEnum
					&& ((PropertyEnum) property).getValueClass() == BlockGloomwispVine.TripleShape.class)
			{
				return state.withProperty(property, shape);
			}
		}
		return state;
	}

	private static void placeSmokerColumn(World world, BlockPos pos, Random random)
	{
		Block block = BlocksRegister.BLOCK_SMOKER;
		if (block == null || block == Blocks.AIR)
		{
			return;
		}
		int middle = biasedToBottom(random, 0, 4);
		int height = middle + 2;
		for (int h = 0; h < height; h++)
		{
			if (!isAir(world, pos.up(h)))
			{
				return;
			}
		}
		IBlockState state = block.getDefaultState();
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, withShape(state, "bottom"), 18);
		for (int h = 1; h <= middle; h++)
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(h), withShape(state, "middle"), 18);
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(height - 1), withShape(state, "top"), 18);
	}

	private static void placeReedColumn(World world, BlockPos pos, Random random)
	{
		Block block = BlocksRegister.BLOCK_NETHER_REED;
		if (block == null || block == Blocks.AIR)
		{
			return;
		}
		int stems = biasedToBottom(random, 0, 3);
		int height = stems + 1;
		for (int h = 0; h < height; h++)
		{
			if (!isAir(world, pos.up(h)))
			{
				return;
			}
		}
		IBlockState state = block.getDefaultState();
		for (int h = 0; h < stems; h++)
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(h), withShape(state, "bottom"), 18);
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(height - 1), withShape(state, "top"), 18);
	}

	private static void placeCactusColumn(World world, BlockPos pos, Random random)
	{
		Block block = BlocksRegister.BLOCK_NETHER_CACTUS;
		if (block == null || block == Blocks.AIR)
		{
			return;
		}
		int stems = biasedToBottom(random, 1, 4);
		int height = stems + 1;
		for (int h = 0; h < height; h++)
		{
			if (!isAir(world, pos.up(h)))
			{
				return;
			}
		}
		IBlockState state = block.getDefaultState();
		for (int h = 0; h < stems; h++)
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(h), withShape(state, "side"), 18);
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(height - 1), withShape(state, "top"), 18);
	}

	private static void placeTwistingVines(World world, BlockPos pos, Random random)
	{
		if (TWISTING_VINES == Blocks.AIR)
		{
			return;
		}
		Block ground = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down()).getBlock();
		if (ground != WARPED_NYLIUM)
		{
			return;
		}
		int h = 1 + random.nextInt(20);
		for (int n = 0; n < h; n++)
		{
			BlockPos p = pos.up(n);
			if (!isAir(world, p))
			{
				break;
			}
			if (!isAir(world, p.up()))
			{
				paulevs.betternether.world.WorldUtils.setBlockState(world, p, TWISTING_VINES.getDefaultState(), 18);
				return;
			}
			paulevs.betternether.world.WorldUtils.setBlockState(world, p, TWISTING_VINES_PLANT.getDefaultState(), 18);
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(Math.max(0, h - 1)), TWISTING_VINES.getDefaultState(), 18);
	}

	private static void placeGloomwispVine(World world, BlockPos pos, Random random, boolean head)
	{
		Block vine = VinesPlantsBlocksRegister.GLOOMWISP_VINE;
		if (vine == null || vine == Blocks.AIR)
		{
			return;
		}
		int h = head ? 1 : 1 + random.nextInt(4);
		for (int n = 0; n < h; n++)
		{
			BlockPos p = pos.up(n);
			if (!isAir(world, p))
			{
				break;
			}
			paulevs.betternether.world.WorldUtils.setBlockState(world, p, vine.getDefaultState(), 18);
		}
	}

	private static void placeWartBush(World world, BlockPos pos, Random random)
	{
		if (!isAir(world, pos))
		{
			return;
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, Blocks.NETHER_WART_BLOCK.getDefaultState(), 18);
		Block seed = BlocksRegister.BLOCK_WART_SEED;
		if (seed != null && seed != Blocks.AIR)
		{
			EnumFacing[] dirs = new EnumFacing[] { EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST };
			for (EnumFacing dir : dirs)
			{
				BlockPos p = pos.offset(dir);
				if (isAir(world, p))
				{
					IBlockState state = seed.getDefaultState();
					if (state.getPropertyKeys().contains(BlockDirectional.FACING))
					{
						state = state.withProperty(BlockDirectional.FACING, dir);
					}
					paulevs.betternether.world.WorldUtils.setBlockState(world, p, state, 18);
				}
			}
		}
	}

	private static void placeBones(World world, BlockPos pos, Random random, boolean jungle)
	{
		String[] templates = jungle
				? new String[] { "jungle_bones_1", "jungle_bones_2", "jungle_bones_3" }
				: new String[] { "bone_01", "bone_02", "bone_03" };
		String name = templates[random.nextInt(templates.length)];
		// NBT structures are resolved from the same template folder as other BN structures
		TreeGenerator.placeNBT(world, pos.down(), random, name);
	}

	private static void placeForestLitter(World world, BlockPos ground, Random random)
	{
		TreeGenerator.placeNBT(world, ground, random,
				"upside_down_tree_fallen", "upside_down_tree_needle", "upside_down_tree_root",
				"upside_down_tree_stump", "upside_down_tree_small_branch");
	}

	private static void patchTerracottaClump(World world, BlockPos base, Random random, boolean ceiling)
	{
		placeClump(world, base, random, GLAZED_BLACK, BASALT, ceiling);
	}

	private static void patchBoneClump(World world, BlockPos base, Random random)
	{
		BlockPos origin = base.add(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
		placeClump(world, origin, random, Blocks.BONE_BLOCK.getDefaultState(), null, false);
	}

	private static void placeClump(World world, BlockPos center, Random random, IBlockState fill, Block replaceOnly, boolean ceiling)
	{
		int radius = 3 + random.nextInt(2);
		float height = 0.8F + random.nextFloat() * 0.7F;
		float border = 0.1F + random.nextFloat() * 0.2F;
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dz = -radius; dz <= radius; dz++)
			{
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius)
				{
					continue;
				}
				double density = dist / radius > 0.7D ? border : 1.0D;
				if (random.nextFloat() > density)
				{
					continue;
				}
				int dy = (int) Math.round(height * (1.0D - dist / radius) * 2.0D);
				for (int d = 0; d <= dy; d++)
				{
					BlockPos p = center.add(dx, -d, dz);
					Block current = paulevs.betternether.world.WorldUtils.getBlockState(world, p).getBlock();
					if (replaceOnly == null ? isTerrain(current) : current == replaceOnly)
					{
						paulevs.betternether.world.WorldUtils.setBlockState(world, p, fill, 18);
					}
				}
			}
		}
	}

	private static void scatterCrystal(World world, BlockPos base, Random random, Def def, boolean up)
	{
		int scatter = def.scatter <= 0 ? 1 : def.scatter;
		for (int i = 0; i < scatter; i++)
		{
			int dx = trapezoid(random, 5);
			int dy = trapezoid(random, 1);
			int dz = trapezoid(random, 5);
			BlockPos p = base.add(dx, dy, dz);
			if (!isAir(world, p))
			{
				continue;
			}
			BlockPos support = up ? p.down() : p.up();
			Block sb = paulevs.betternether.world.WorldUtils.getBlockState(world, support).getBlock();
			if (!isSculkLike(sb) && !isTerrain(sb))
			{
				continue;
			}
			Block crystal = VinesPlantsBlocksRegister.GLOOMSCULK_CRYSTAL;
			if (crystal == null || crystal == Blocks.AIR)
			{
				crystal = VinesPlantsBlocksRegister.GLOOMSCULK_GEODE_CRYSTAL;
			}
			IBlockState state = crystal.getDefaultState();
			for (IProperty<?> property : state.getPropertyKeys())
			{
				if (property.getName().equals("facing"))
				{
					state = setEnumProperty(state, (PropertyDirection) property, up ? "up" : "down");
				}
			}
			paulevs.betternether.world.WorldUtils.setBlockState(world, p, state, 18);
		}
	}

	private static void placeScatteredSculk(World world, BlockPos pos, Random random, boolean top)
	{
		BlockPos p = pos.add(random.nextInt(5) - 2, random.nextInt(5) - 2, random.nextInt(5) - 2);
		if (!isAir(world, p))
		{
			return;
		}
		BlockPos g = p.down();
		if (!isSculkLike(paulevs.betternether.world.WorldUtils.getBlockState(world, g).getBlock()))
		{
			return;
		}
		if (top && random.nextInt(2) == 0)
		{
			setIfAir(world, p, (SCULK_CATALYST == Blocks.AIR ? BlocksRegister.BLOCK_GRAY_MOLD : SCULK_CATALYST).getDefaultState());
		}
		else if (!top && random.nextInt(2) == 0)
		{
			setIfAir(world, p, (SCULK_SHRIEKER == Blocks.AIR ? BlocksRegister.BLOCK_GRAY_MOLD : SCULK_SHRIEKER).getDefaultState());
		}
		else
		{
			setIfAir(world, p, sculkVeinState());
		}
	}

	private static IBlockState sculkVeinState()
	{
		if (SCULK_VEIN != Blocks.AIR)
		{
			return SCULK_VEIN.getDefaultState();
		}
		return VinesPlantsBlocksRegister.GLOOMSCULK_VINE.getDefaultState();
	}

	private static void placeCeilingDebris(World world, BlockPos ceiling, BlockPos pos, Random random)
	{
		Block debris = ANCIENT_DEBRIS;
		if (debris == Blocks.AIR)
		{
			return;
		}
		for (int i = 0; i < 2; i++)
		{
			BlockPos p = ceiling.add(random.nextInt(3) - 1, random.nextInt(2) - 1, random.nextInt(3) - 1);
			Block b = paulevs.betternether.world.WorldUtils.getBlockState(world, p).getBlock();
			if (b == SCULK || b == Blocks.NETHERRACK)
			{
				paulevs.betternether.world.WorldUtils.setBlockState(world, p, debris.getDefaultState(), 18);
			}
		}
	}

	private static void placeWartCap(World world, BlockPos pos, Random random)
	{
		if (pos.getY() < 32 || pos.getY() > 57 || !isAir(world, pos))
		{
			return;
		}
		boolean wall = false;
		for (EnumFacing dir : EnumFacing.HORIZONTALS)
		{
			if (paulevs.betternether.world.WorldUtils.getBlockState(world, pos.offset(dir)).getBlock() == Blocks.NETHER_BRICK)
			{
				wall = true;
				break;
			}
		}
		if (!wall || isAir(world, pos.down(3)))
		{
			return;
		}
		int radius = 3 + random.nextInt(3);
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dy = -radius; dy <= radius; dy++)
			{
				for (int dz = -radius; dz <= radius; dz++)
				{
					double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
					if (dist > radius || dist < radius - 1.5D)
					{
						continue;
					}
					BlockPos p = pos.add(dx, dy, dz);
					if (!isAir(world, p))
					{
						continue;
					}
					Block b = dist > radius - 0.6D ? Blocks.NETHER_WART_BLOCK : Blocks.RED_MUSHROOM_BLOCK;
					paulevs.betternether.world.WorldUtils.setBlockState(world, p, b.getDefaultState(), 18);
				}
			}
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, Blocks.NETHER_WART_BLOCK.getDefaultState(), 18);
	}

	public static boolean placeBigBrownMushroom(World world, BlockPos pos, Random random)
	{
		int max = 2 + random.nextInt(3);
		int size = 0;
		for (int i = 0; i < max; i++)
		{
			if (!isAir(world, pos.up(i)))
			{
				break;
			}
			size++;
		}
		if (size < 3)
		{
			return false;
		}
		for (int x = -1; x < 2; x++)
		{
			for (int z = -1; z < 2; z++)
			{
				if (!isAir(world, pos.up(size).add(x, 0, z)))
				{
					return false;
				}
			}
		}
		paulevs.betternether.blocks.BlockBrownLargeMushroom mushroom = (paulevs.betternether.blocks.BlockBrownLargeMushroom) named("brown_large_mushroom");
		if (mushroom == null || mushroom == Blocks.AIR)
		{
			return false;
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.BOTTOM), 18);
		for (int y = 1; y < size; y++)
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(y), mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.MIDDLE), 18);
		}
		BlockPos top = pos.up(size);
		paulevs.betternether.world.WorldUtils.setBlockState(world, top, mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.TOP), 18);
		paulevs.betternether.world.WorldUtils.setBlockState(world, top.north(), mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.SIDE_N), 18);
		paulevs.betternether.world.WorldUtils.setBlockState(world, top.south(), mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.SIDE_S), 18);
		paulevs.betternether.world.WorldUtils.setBlockState(world, top.east(), mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.SIDE_E), 18);
		paulevs.betternether.world.WorldUtils.setBlockState(world, top.west(), mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.SIDE_W), 18);
		paulevs.betternether.world.WorldUtils.setBlockState(world, top.north().east(), mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.CORNER_N), 18);
		paulevs.betternether.world.WorldUtils.setBlockState(world, top.north().west(), mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.CORNER_W), 18);
		paulevs.betternether.world.WorldUtils.setBlockState(world, top.south().east(), mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.CORNER_E), 18);
		paulevs.betternether.world.WorldUtils.setBlockState(world, top.south().west(), mushroom.getDefaultState().withProperty(paulevs.betternether.blocks.BlockBrownLargeMushroom.SHAPE, paulevs.betternether.blocks.BlockBrownLargeMushroom.EnumShape.CORNER_S), 18);
		return true;
	}

	private static final double CRYSTAL_SQRT05 = Math.sqrt(0.5D);
	private static final paulevs.betternether.noise.OpenSimplexNoise CRYSTAL_NOISE = new paulevs.betternether.noise.OpenSimplexNoise(0);

	private static void placeObsidianCrystal(World world, BlockPos pos, Random random)
	{
		final int maxHeight = 128;
		float scaleFactor = ((maxHeight / 128.0F) - 1.0F) * 0.5F + 1.0F;
		int index = random.nextInt(2);
		boolean isBlue = index == 1;
		double a = random.nextDouble();
		double radius = 2.0D + a * a * 5.0D * scaleFactor;
		int sideXZ = (int) Math.ceil(radius * 2.0D);
		int sideY = (int) Math.ceil(radius * 3.0D);
		float angleX = (float) Math.toRadians(random.nextFloat() * 45.0F);
		float angleY = (float) (random.nextFloat() * Math.PI * 2.0F);
		float angleZ = (random.nextFloat() * 2.0F - 1.0F) * (float) Math.toRadians(30.0F);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		Block[] palettes = new Block[] {
				BuildingBlocksRegister.OBSIDIAN_GLASS,
				Blocks.OBSIDIAN,
				BuildingBlocksRegister.BLUE_OBSIDIAN_GLASS,
				BuildingBlocksRegister.BLUE_OBSIDIAN
		};
		Block weeping = isBlue ? BuildingBlocksRegister.BLUE_WEEPING_OBSIDIAN : BuildingBlocksRegister.WEEPING_OBSIDIAN;
		Block crying = isBlue ? BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN : cryingObsidian();

		for (int y = -sideY; y <= sideY; y++)
		{
			for (int x = -sideXZ; x <= sideXZ; x++)
			{
				for (int z = -sideXZ; z <= sideXZ; z++)
				{
					double[] v = rotateCrystal(x, y, z, angleX, angleY, angleZ);
					double d = crystalDepth(v[0], v[1], v[2], radius);
					if (d > 0.0D)
					{
						continue;
					}
					int bx = pos.getX() + x;
					int by = pos.getY() + y;
					int bz = pos.getZ() + z;
					if (by <= 0 || by >= maxHeight - 2)
					{
						continue;
					}
					cursor.setPos(bx, by, bz);
					Block block;
					if (d <= -0.3D)
					{
						block = random.nextInt(12) == 0 ? weeping : crystalState(palettes, index, v[0], v[1], v[2]);
					}
					else if (d <= -0.15D)
					{
						block = random.nextInt(9) == 0 ? crying : crystalState(palettes, index, v[0], v[1], v[2]);
					}
					else if (crystalNotEdge(v[0], v[1], v[2], radius))
					{
						block = random.nextInt(20) == 0 ? Blocks.GLOWSTONE : crystalState(palettes, index, v[0], v[1], v[2]);
					}
					else if (random.nextInt(50) == 0)
					{
						block = random.nextInt(4) == 0 ? weeping : crying;
					}
					else
					{
						block = crystalState(palettes, index, v[0], v[1], v[2]);
					}
					if (block != null && block != Blocks.AIR)
					{
						paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, block.getDefaultState(), 18);
					}
				}
			}
		}
	}

	private static Block cryingObsidian()
	{
		Block block = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("minecraft", "crying_obsidian"));
		if (block == null || block == Blocks.AIR)
		{
			block = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("retrofuturethewildupdate", "crying_obsidian"));
		}
		return block == null || block == Blocks.AIR ? Blocks.OBSIDIAN : block;
	}

	private static double[] rotateCrystal(double x, double y, double z, float angleX, float angleY, float angleZ)
	{
		double cosZ = Math.cos(angleZ);
		double sinZ = Math.sin(angleZ);
		double x1 = x * cosZ - y * sinZ;
		double y1 = x * sinZ + y * cosZ;
		double z1 = z;

		double cosX = Math.cos(angleX);
		double sinX = Math.sin(angleX);
		double y2 = y1 * cosX - z1 * sinX;
		double z2 = y1 * sinX + z1 * cosX;
		double x2 = x1;

		double cosY = Math.cos(angleY);
		double sinY = Math.sin(angleY);
		double x3 = x2 * cosY + z2 * sinY;
		double z3 = z2 * cosY - x2 * sinY;
		return new double[] { x3, y2, z3 };
	}

	private static double crystalDepth(double x, double y, double z, double size)
	{
		return crystalDodecahedronSDF(x / size, y / size * 0.3D, z / size);
	}

	private static boolean crystalInside(double x, double y, double z, double size)
	{
		return crystalDodecahedronSDF(x / size, y / size * 0.3D, z / size) <= 0.0D;
	}

	private static boolean crystalNotEdge(double x, double y, double z, double size)
	{
		return crystalInside(x + 1.0D, y, z, size)
				&& crystalInside(x - 1.0D, y, z, size)
				&& crystalInside(x, y + 1.0D, z, size)
				&& crystalInside(x, y - 1.0D, z, size)
				&& crystalInside(x, y, z + 1.0D, size)
				&& crystalInside(x, y, z - 1.0D, size);
	}

	private static double crystalDodecahedronSDF(double x, double y, double z)
	{
		x = Math.abs(x);
		y = Math.abs(y);
		z = Math.abs(z);
		return (Math.max(Math.max(x + y, y + z), z + x) - 1.0D) * CRYSTAL_SQRT05;
	}

	private static Block crystalState(Block[] palettes, int index, double x, double y, double z)
	{
		double noise = Math.abs(CRYSTAL_NOISE.eval(x * 0.2D, y * 0.2D, z * 0.2D));
		int subindex = noise > 0.2D ? 0 : 1;
		Block block = palettes[(index << 1) | subindex];
		return block == null ? palettes[0] : block;
	}

	/**
	 * 1.12.2 port of 26.3 Stalagnate AsPillar:
	 * minHeight 3, maxHeight 64, direction UP, TRIPLE_SHAPE_FILL with stalagnate_trunk.
	 * The pillar only places when it ends against a solid block within reach.
	 */
	private static boolean placeStalagnate(World world, BlockPos pos, Random random)
	{
		Block trunk = named("stalagnate_trunk");
		if (trunk == null || trunk == Blocks.AIR)
		{
			return false;
		}
		int minHeight = 3;
		int maxHeight = 64;
		int height = -1;
		for (int h = 1; h <= maxHeight; h++)
		{
			BlockPos check = pos.up(h);
			IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, check);
			if (state.getBlock().isAir(state, world, check))
			{
				continue;
			}
			if (!state.getMaterial().isSolid())
			{
				return false;
			}
			height = h;
			break;
		}
		if (height < minHeight)
		{
			return false;
		}
		for (int i = 0; i < height; i++)
		{
			if (!isAir(world, pos.up(i)))
			{
				return false;
			}
		}
		IBlockState base = trunk.getDefaultState();
		if (!base.getPropertyKeys().contains(paulevs.betternether.blocks.BlockBHGiantMold.SHAPE))
		{
			return false;
		}
		for (int i = 0; i < height; i++)
		{
			paulevs.betternether.blocks.BlockBHGiantMold.TripleShape shape =
					i == 0 ? paulevs.betternether.blocks.BlockBHGiantMold.TripleShape.BOTTOM
					: (i == height - 1 ? paulevs.betternether.blocks.BlockBHGiantMold.TripleShape.TOP
					: paulevs.betternether.blocks.BlockBHGiantMold.TripleShape.MIDDLE);
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos.up(i),
					base.withProperty(paulevs.betternether.blocks.BlockBHGiantMold.SHAPE, shape), 18);
		}
		return true;
	}

	private static boolean canGenerateLucis(World world, BlockPos pos)
	{
		Block anchor = named("anchor_tree_bark");
		Block anchorLog = named("anchor_tree_log");
		for (EnumFacing dir : EnumFacing.HORIZONTALS)
		{
			Block b = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.offset(dir)).getBlock();
			if (b == Blocks.NETHERRACK || b == anchor || b == anchorLog)
			{
				return true;
			}
		}
		return false;
	}

	private static boolean canReplaceLucis(World world, BlockPos pos)
	{
		IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
		Block block = state.getBlock();
		return block == BlocksRegister.BLOCK_LUCIS_SPORE
				|| block.isAir(state, world, pos)
				|| block.isReplaceable(world, pos);
	}

	private static paulevs.betternether.blocks.BlockLucisMushroom.EnumDir lucisDir(EnumFacing facing)
	{
		switch (facing)
		{
			case SOUTH:
				return paulevs.betternether.blocks.BlockLucisMushroom.EnumDir.SOUTH;
			case EAST:
				return paulevs.betternether.blocks.BlockLucisMushroom.EnumDir.EAST;
			case WEST:
				return paulevs.betternether.blocks.BlockLucisMushroom.EnumDir.WEST;
			default:
				return paulevs.betternether.blocks.BlockLucisMushroom.EnumDir.NORTH;
		}
	}

	private static void placeLucisBlock(World world, BlockPos pos, EnumFacing facing,
			paulevs.betternether.blocks.BlockLucisMushroom.EnumShape shape)
	{
		if (!canReplaceLucis(world, pos))
		{
			return;
		}
		Block block = BlocksRegister.BLOCK_LUCIS_MUSHROOM;
		if (block == null || block == Blocks.AIR)
		{
			return;
		}
		IBlockState state = block.getDefaultState()
				.withProperty(paulevs.betternether.blocks.BlockLucisMushroom.SHAPE, shape)
				.withProperty(paulevs.betternether.blocks.BlockLucisMushroom.FACING, lucisDir(facing));
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, state, 18);
	}

	/**
	 * 1.12.2 port of 26.3 LucisFeature.grow.
	 */
	public static boolean placeLucis(World world, BlockPos pos, Random random)
	{
		if (!canGenerateLucis(world, pos))
		{
			return false;
		}
		paulevs.betternether.blocks.BlockLucisMushroom.EnumShape center =
				paulevs.betternether.blocks.BlockLucisMushroom.EnumShape.CENTER;
		paulevs.betternether.blocks.BlockLucisMushroom.EnumShape side =
				paulevs.betternether.blocks.BlockLucisMushroom.EnumShape.SIDE;
		paulevs.betternether.blocks.BlockLucisMushroom.EnumShape corner =
				paulevs.betternether.blocks.BlockLucisMushroom.EnumShape.CORNER;

		if (random.nextInt(3) == 0)
		{
			placeLucisBlock(world, pos, EnumFacing.NORTH, center);
			for (EnumFacing facing : EnumFacing.HORIZONTALS)
			{
				placeLucisBlock(world, pos.offset(facing), facing, side);
			}
			placeLucisBlock(world, pos.north().east(), EnumFacing.SOUTH, corner);
			placeLucisBlock(world, pos.north().west(), EnumFacing.EAST, corner);
			placeLucisBlock(world, pos.south().east(), EnumFacing.WEST, corner);
			placeLucisBlock(world, pos.south().west(), EnumFacing.NORTH, corner);
		}
		else
		{
			BlockPos p = pos;
			IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, p);
			if (state.getBlock() == BlocksRegister.BLOCK_LUCIS_SPORE
					&& state.getPropertyKeys().contains(paulevs.betternether.blocks.BlockLucisSpore.FACING))
			{
				EnumFacing facing = state.getValue(paulevs.betternether.blocks.BlockLucisSpore.FACING);
				if (facing == EnumFacing.SOUTH)
				{
					p = p.north();
				}
				else if (facing == EnumFacing.WEST)
				{
					p = p.east();
				}
			}
			else
			{
				IBlockState north = paulevs.betternether.world.WorldUtils.getBlockState(world, p.north());
				if (!north.getBlock().isAir(north, world, p.north()))
				{
					p = p.north();
				}
				else
				{
					IBlockState east = paulevs.betternether.world.WorldUtils.getBlockState(world, p.east());
					if (!east.getBlock().isAir(east, world, p.east()))
					{
						p = p.east();
					}
				}
			}
			placeLucisBlock(world, p, EnumFacing.SOUTH, corner);
			placeLucisBlock(world, p.west(), EnumFacing.EAST, corner);
			placeLucisBlock(world, p.south(), EnumFacing.WEST, corner);
			placeLucisBlock(world, p.south().west(), EnumFacing.NORTH, corner);
		}
		return true;
	}

	private static void placeFacing(World world, BlockPos pos, Block block, EnumFacing facing)
	{
		if (block == null || block == Blocks.AIR || !isAir(world, pos))
		{
			return;
		}
		IBlockState state = block.getDefaultState();
		for (IProperty<?> property : state.getPropertyKeys())
		{
			if (property.getName().equals("facing") && property instanceof PropertyDirection)
			{
				state = state.withProperty((PropertyDirection) property, facing);
				break;
			}
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, state, 18);
	}

	// ------------------------------------------------------------------
	// Vegetation
	// ------------------------------------------------------------------

	private static void placeVegetation(String id, World world, BlockPos pos, Random random, Def def)
	{
		if ("vegetation_mushroom_forrest".equals(id) || "vegetation_mushroom_forrest_edge".equals(id)
				|| "vegetation_nether_poor_grassland".equals(id))
		{
			placeSelectorVegetation(id, world, pos, random);
			return;
		}
		Surface inner;
		if ("vegetation_crimson_glowing_woods".equals(id) || "vegetation_old_warped_woods".equals(id))
		{
			inner = Surface.NYLIUM;
		}
		else if ("vegetation_soul_plain".equals(id) || "vegetation_wart_forest".equals(id)
				|| "vegetation_wart_forest_edge".equals(id))
		{
			inner = Surface.SOUL;
		}
		else if ("vegetation_bone_reef".equals(id) || "vegetation_sulfuric_bone_reef".equals(id))
		{
			inner = Surface.NYLIUM;
		}
		else if ("vegetation_gloomwood_bleached".equals(id))
		{
			inner = Surface.SCULK_LIKE;
		}
		else if ("vegetation_gloomwood_sculk".equals(id))
		{
			inner = Surface.SCULK;
		}
		else
		{
			inner = Surface.TERRAIN;
		}

		for (int i = 0; i < def.tries; i++)
		{
			int dx = trapezoid(random, def.xz);
			int dy = trapezoid(random, def.y);
			int dz = trapezoid(random, def.xz);
			BlockPos p = pos.add(dx, dy, dz);
			if (!isAir(world, p))
			{
				continue;
			}
			BlockPos g = p.down();
			if (!matchesSurface(world, g, inner))
			{
				continue;
			}
			if ("vegetation_gloomwood_bleached".equals(id)
					&& paulevs.betternether.world.WorldUtils.getBlockState(world, g).getBlock() != FunctionalBlocksRegister.BLEACHED_GLOOMSCULK)
			{
				continue;
			}
			if ("vegetation_gloomwood_sculk".equals(id) && paulevs.betternether.world.WorldUtils.getBlockState(world, g).getBlock() != SCULK)
			{
				continue;
			}
			placeVegetationEntry(id, world, p, random);
		}
	}

	private static void placeVegetationEntry(String id, World world, BlockPos pos, Random random)
	{
		if ("vegetation_crimson_glowing_woods".equals(id))
		{
			int roll = random.nextInt(280);
			if (roll < 120)
			{
				setIfAir(world, pos, CRIMSON_ROOTS.getDefaultState());
			}
			else if (roll < 200)
			{
				setIfAir(world, pos, CRIMSON_FUNGUS.getDefaultState());
			}
			else
			{
				placeWartSeed(world, pos, random);
			}
		}
		else if ("vegetation_nether_grasslands".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { BlocksRegister.BLOCK_MAGMA_FLOWER, BlocksRegister.BLOCK_INK_BUSH, Blocks.NETHER_WART,
							BlocksRegister.BLOCK_NETHER_GRASS, BlocksRegister.BLOCK_BLACK_APPLE, BlocksRegister.BLOCK_WART_SEED },
					new int[] { 28, 80, 40, 200, 48, 60 });
		}
		else if ("vegetation_nether_jungle".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { BlocksRegister.BLOCK_EGG_PLANT, VinesPlantsBlocksRegister.JUNGLE_PLANT,
							BlocksRegister.BLOCK_MAGMA_FLOWER, PlantsBlocksRegister.FEATHER_FERN },
					new int[] { 80, 80, 28, 20 });
		}
		else if ("vegetation_nether_swampland".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { VinesPlantsBlocksRegister.SOUL_VEIN, PlantsBlocksRegister.SWAMP_GRASS, PlantsBlocksRegister.FEATHER_FERN },
					new int[] { 80, 200, 80 });
		}
		else if ("vegetation_old_swampland".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { VinesPlantsBlocksRegister.SOUL_VEIN, PlantsBlocksRegister.SWAMP_GRASS,
							SCULK_VEIN == Blocks.AIR ? VinesPlantsBlocksRegister.GLOOMSCULK_VINE : SCULK_VEIN, PlantsBlocksRegister.FEATHER_FERN },
					new int[] { 80, 100, 40, 80 });
		}
		else if ("vegetation_old_warped_woods".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { WARPED_FUNGUS, WARPED_ROOTS },
					new int[] { 50, 200 });
		}
		else if ("vegetation_magma_land".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { DecorBlocksRegister.GEYSER, BlocksRegister.BLOCK_MAGMA_FLOWER },
					new int[] { 40, 120 });
		}
		else if ("vegetation_soul_plain".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { VinesPlantsBlocksRegister.SOUL_VEIN, PlantsBlocksRegister.SOUL_GRASS },
					new int[] { 80, 200 });
		}
		else if ("vegetation_bone_reef".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { PlantsBlocksRegister.BONE_GRASS, PlantsBlocksRegister.FEATHER_FERN },
					new int[] { 180, 20 });
		}
		else if ("vegetation_sulfuric_bone_reef".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { PlantsBlocksRegister.SEPIA_BONE_GRASS },
					new int[] { 180 });
		}
		else if ("vegetation_nether_gravel_desert".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { BlocksRegister.BLOCK_AGAVE, BlocksRegister.BLOCK_BARREL_CACTUS },
					new int[] { 80, 20 });
		}
		else if ("vegetation_wart_forest".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { Blocks.NETHER_WART, BlocksRegister.BLOCK_WART_SEED },
					new int[] { 120, 60 });
		}
		else if ("vegetation_wart_forest_edge".equals(id))
		{
			placeWeighted(world, pos, random,
					new Block[] { Blocks.NETHER_WART, BlocksRegister.BLOCK_WART_SEED, PlantsBlocksRegister.SOUL_GRASS },
					new int[] { 120, 60, 200 });
		}
		else if ("vegetation_gloomwood_bleached".equals(id))
		{
			setIfAir(world, pos, PlantsBlocksRegister.PALE_GLOOMGRASS.getDefaultState());
		}
		else if ("vegetation_gloomwood_sculk".equals(id))
		{
			setIfAir(world, pos, PlantsBlocksRegister.GLOOMGRASS.getDefaultState());
		}
	}

	private static void placeWeighted(World world, BlockPos pos, Random random, Block[] blocks, int[] weights)
	{
		int total = 0;
		for (int w : weights)
		{
			total += w;
		}
		if (total <= 0)
		{
			return;
		}
		int roll = random.nextInt(total);
		Block selected = null;
		for (int i = 0; i < blocks.length; i++)
		{
			roll -= weights[i];
			if (roll < 0)
			{
				selected = blocks[i];
				break;
			}
		}
		if (selected == null || selected == Blocks.AIR)
		{
			return;
		}
		if (selected == BlocksRegister.BLOCK_WART_SEED)
		{
			placeWartSeed(world, pos, random);
		}
		else
		{
			// 26.3 vegetation features place a single block per patch attempt;
			// aged plants pick age 0..3 uniformly (old structure generators created clusters).
			setIfAir(world, pos, randomAgeState(selected, random));
		}
	}

	private static void placeSelectorVegetation(String id, World world, BlockPos pos, Random random)
	{
		if ("vegetation_mushroom_forrest".equals(id) || "vegetation_mushroom_forrest_edge".equals(id))
		{
			if (random.nextFloat() < 0.2739726F)
			{
				patchSpecies(world, pos, random, 140, 8, 3, Surface.MYCELIUM,
						new Block[] { BlocksRegister.BLOCK_GRAY_MOLD }, new int[] { 1 });
			}
			else if (random.nextFloat() < 0.24657534F)
			{
				patchSpecies(world, pos, random, 96, 7, 3, Surface.MYCELIUM,
						new Block[] { BlocksRegister.BLOCK_RED_MOLD }, new int[] { 1 });
			}
			else if (random.nextFloat() < 0.1369863F)
			{
				patchSpecies(world, pos, random, 96, 7, 3, Surface.MYCELIUM,
						new Block[] { BlocksRegister.BLOCK_ORANGE_MUSHROOM }, new int[] { 1 });
			}
			else if (random.nextFloat() < 0.08219178F)
			{
				patchSpecies(world, pos, random, 96, 7, 6, Surface.MYCELIUM,
						new Block[] { Blocks.RED_MUSHROOM, Blocks.BROWN_MUSHROOM }, new int[] { 1, 1 });
			}
			else if (random.nextFloat() < 0.10958904F)
			{
				patchSpecies(world, pos, random, 96, 7, 6, Surface.MYCELIUM,
						new Block[] { CRIMSON_FUNGUS }, new int[] { 1 });
			}
			else if (random.nextFloat() < 0.10958904F)
			{
				patchSpecies(world, pos, random, 96, 7, 6, Surface.MYCELIUM,
						new Block[] { WARPED_FUNGUS }, new int[] { 1 });
			}
			else
			{
				patchSpecies(world, pos, random, 96, 7, 6, Surface.MYCELIUM,
						new Block[] { PlantsBlocksRegister.SEPIA_BONE_GRASS, PlantsBlocksRegister.BONE_GRASS,
								VinesPlantsBlocksRegister.JUNGLE_PLANT },
						new int[] { 1, 1, 1 });
			}
		}
		else if ("vegetation_nether_poor_grassland".equals(id))
		{
			if (random.nextFloat() < 0.07017544F)
			{
				patchSpecies(world, pos, random, 96, 7, 3, Surface.TERRAIN,
						new Block[] { Blocks.NETHER_WART }, new int[] { 1 });
			}
			else if (random.nextFloat() < 0.21052632F)
			{
				patchSpecies(world, pos, random, 96, 7, 3, Surface.TERRAIN,
						new Block[] { BlocksRegister.BLOCK_MAGMA_FLOWER }, new int[] { 1 });
			}
			else if (random.nextFloat() < 0.3508772F)
			{
				patchSpecies(world, pos, random, 96, 7, 3, Surface.TERRAIN,
						new Block[] { BlocksRegister.BLOCK_NETHER_GRASS }, new int[] { 1 });
			}
			else if (random.nextFloat() < 0.14035088F)
			{
				patchSpecies(world, pos, random, 96, 7, 3, Surface.TERRAIN,
						new Block[] { BlocksRegister.BLOCK_INK_BUSH }, new int[] { 1 });
			}
			else if (random.nextFloat() < 0.0877193F)
			{
				patchSpecies(world, pos, random, 96, 7, 3, Surface.TERRAIN,
						new Block[] { BlocksRegister.BLOCK_BLACK_APPLE }, new int[] { 1 });
			}
			else
			{
				patchSpecies(world, pos, random, 96, 7, 3, Surface.TERRAIN,
						new Block[] { BlocksRegister.BLOCK_WART_SEED }, new int[] { 1 });
			}
		}
	}

	private static void patchSpecies(World world, BlockPos base, Random random, int tries, int xz, int y,
			Surface inner, Block[] blocks, int[] weights)
	{
		for (int i = 0; i < tries; i++)
		{
			int dx = trapezoid(random, xz);
			int dy = trapezoid(random, y);
			int dz = trapezoid(random, xz);
			BlockPos p = base.add(dx, dy, dz);
			if (!isAir(world, p))
			{
				continue;
			}
			BlockPos g = p.down();
			if (!matchesSurface(world, g, inner))
			{
				continue;
			}
			placeWeighted(world, p, random, blocks, weights);
		}
	}

	private static void placeWartSeed(World world, BlockPos pos, Random random)
	{
		Block seed = BlocksRegister.BLOCK_WART_SEED;
		if (seed == null || seed == Blocks.AIR)
		{
			return;
		}
		IBlockState state = seed.getDefaultState();
		if (state.getPropertyKeys().contains(BlockDirectional.FACING))
		{
			state = state.withProperty(BlockDirectional.FACING, EnumFacing.UP);
		}
		setIfAir(world, pos, state);
	}

	private static IBlockState randomAgeState(Block block, Random random)
	{
		IBlockState state = block.getDefaultState();
		for (IProperty<?> property : state.getPropertyKeys())
		{
			if (property.getName().equals("age") && property instanceof PropertyInteger)
			{
				PropertyInteger age = (PropertyInteger) property;
				int max = age.getAllowedValues().size() - 1;
				return state.withProperty(age, random.nextInt(Math.min(4, max + 1)));
			}
		}
		return state;
	}

	// ------------------------------------------------------------------
	// Ores
	// ------------------------------------------------------------------

	private static void placeOreVein(World world, BlockPos origin, Random random, String id)
	{
		int size;
		float discard;
		Block ore;
		Block target;
		if ("cincinnasite_ore".equals(id))
		{
			size = 8;
			discard = 0F;
			ore = BlocksRegister.BLOCK_CINCINNASITE_ORE;
			target = Blocks.NETHERRACK;
		}
		else if ("nether_ruby_ore".equals(id))
		{
			size = 8;
			discard = 0F;
			ore = BuildingBlocksRegister.NETHER_RUBY_ORE;
			target = Blocks.NETHERRACK;
		}
		else if ("nether_ruby_rare_ore".equals(id))
		{
			size = 12;
			discard = 0F;
			ore = BuildingBlocksRegister.NETHER_RUBY_ORE;
			target = Blocks.NETHERRACK;
		}
		else if ("nether_ruby_large_ore".equals(id))
		{
			size = 5;
			discard = 0.1F;
			ore = BuildingBlocksRegister.NETHER_RUBY_ORE;
			target = Blocks.NETHERRACK;
		}
		else if ("nether_ruby_soul_ore".equals(id))
		{
			size = 5;
			discard = 0.1F;
			ore = BuildingBlocksRegister.NETHER_RUBY_ORE;
			target = SOUL_SOIL == Blocks.AIR ? Blocks.SOUL_SAND : SOUL_SOIL;
		}
		else if ("nether_lapis_ore".equals(id))
		{
			size = 4;
			discard = 0F;
			ore = BuildingBlocksRegister.NETHER_LAPIS_ORE;
			target = Blocks.NETHERRACK;
		}
		else if ("nether_redstone_ore".equals(id))
		{
			size = 16;
			discard = 0.3F;
			ore = BuildingBlocksRegister.NETHER_REDSTONE_ORE;
			target = Blocks.NETHERRACK;
		}
		else
		{
			return;
		}
		if (ore == null || ore == Blocks.AIR)
		{
			return;
		}
		int x = origin.getX();
		int y = origin.getY();
		int z = origin.getZ();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int i = 0; i < size; i++)
		{
			cursor.setPos(x, y, z);
			Block current = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
			boolean matches = current == target;
			if (!matches && "nether_ruby_soul_ore".equals(id))
			{
				matches = current == Blocks.SOUL_SAND || current == SOUL_SOIL;
			}
			if (matches)
			{
				boolean skip = false;
				if (discard > 0F && random.nextFloat() < discard)
				{
					for (EnumFacing dir : EnumFacing.values())
					{
						if (isAir(world, cursor.offset(dir)))
						{
							skip = true;
							break;
						}
					}
				}
				if (!skip)
				{
					paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, ore.getDefaultState(), 18);
				}
			}
			x += random.nextInt(3) - 1;
			y += random.nextInt(3) - 1;
			z += random.nextInt(3) - 1;
			if (y < MIN_Y || y > MAX_Y)
			{
				break;
			}
		}
	}

	// ------------------------------------------------------------------
	// Surface predicates and helpers
	// ------------------------------------------------------------------

	private static boolean isTerrain(Block b)
	{
		return b == Blocks.NETHERRACK || b == Blocks.SOUL_SAND || b == SOUL_SOIL || b == Blocks.GRAVEL
				|| b == Blocks.SAND || b == Blocks.MAGMA
				|| b == BASALT || b == BLACKSTONE || b == DEEPSLATE
				|| b == CRIMSON_NYLIUM || b == WARPED_NYLIUM
				|| b == Blocks.MYCELIUM || b == BlocksRegister.BLOCK_NETHER_MYCELIUM
				|| b == BlocksRegister.BLOCK_NETHERRACK_MOSS
				|| b == PlantsBlocksRegister.CEILING_MUSHROOMS
				|| b == PlantsBlocksRegister.JUNGLE_GRASS || b == PlantsBlocksRegister.MUSHROOM_GRASS
				|| b == PlantsBlocksRegister.SEPIA_MUSHROOM_GRASS || b == PlantsBlocksRegister.SWAMPLAND_GRASS
				|| b == FunctionalBlocksRegister.BLEACHED_GLOOMSCULK || b == FunctionalBlocksRegister.VEINED_GLOOMSCULK
				|| b == FunctionalBlocksRegister.MOLTEN_GLOOMSCULK || b == SCULK
				|| b == BuildingBlocksRegister.SOUL_SANDSTONE || b == FunctionalBlocksRegister.VEINED_SAND;
	}

	private static boolean isSoulGround(Block b)
	{
		return b == Blocks.SOUL_SAND || b == SOUL_SOIL || b == FunctionalBlocksRegister.VEINED_SAND
				|| b == FunctionalBlocksRegister.FARMLAND;
	}

	private static boolean isMycelium(Block b)
	{
		return b == BlocksRegister.BLOCK_NETHER_MYCELIUM || b == Blocks.MYCELIUM;
	}

	private static boolean isNylium(Block b)
	{
		return b == CRIMSON_NYLIUM || b == WARPED_NYLIUM
				|| b == PlantsBlocksRegister.JUNGLE_GRASS || b == PlantsBlocksRegister.MUSHROOM_GRASS
				|| b == PlantsBlocksRegister.SEPIA_MUSHROOM_GRASS || b == PlantsBlocksRegister.SWAMPLAND_GRASS;
	}

	private static boolean isSculkLike(Block b)
	{
		return b == SCULK || b == FunctionalBlocksRegister.BLEACHED_GLOOMSCULK
				|| b == FunctionalBlocksRegister.VEINED_GLOOMSCULK || b == FunctionalBlocksRegister.MOLTEN_GLOOMSCULK
				|| b == FunctionalBlocksRegister.GLOOMSCULK_GEODE;
	}

	private static boolean matchesSurface(World world, BlockPos pos, Surface surface)
	{
		IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
		if (!state.getMaterial().isSolid())
		{
			return false;
		}
		Block b = state.getBlock();
		switch (surface)
		{
			case TERRAIN:
				return isTerrain(b);
			case SOUL:
				return isSoulGround(b);
			case MYCELIUM:
				return isMycelium(b);
			case NYLIUM:
				return isNylium(b);
			case SCULK_LIKE:
				return isSculkLike(b);
			case SCULK:
				return b == SCULK;
			default:
				return true;
		}
	}

	private static boolean isSolid(IBlockState state)
	{
		return state.getMaterial().isSolid();
	}

	private static boolean isAir(World world, BlockPos pos)
	{
		return paulevs.betternether.world.WorldUtils.isAirBlock(world, pos);
	}

	private static void setIfAir(World world, BlockPos pos, IBlockState state)
	{
		if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos))
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos, state, 18);
		}
	}

	private static boolean hasFeature(World world, BlockPos pos, String id)
	{
		NetherBiome biome = BNWorldGenerator.getBiome(world, pos);
		return biome != null && biome.hasExtraFeature(id);
	}

	private static boolean isNextToLava(World world, BlockPos pos)
	{
		for (EnumFacing dir : EnumFacing.values())
		{
			Block b = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.offset(dir)).getBlock();
			if (b == Blocks.LAVA || b == Blocks.FLOWING_LAVA)
			{
				return true;
			}
		}
		return false;
	}

	private static int biasedToBottom(Random random, int min, int max)
	{
		int range = max - min + 1;
		if (range <= 1)
		{
			return min;
		}
		int a = random.nextInt(range);
		int b = random.nextInt(range);
		return min + Math.min(a, b);
	}

	private static int clampedNormal(Random random, float mean, float dev, int min, int max)
	{
		int value = Math.round((float) (random.nextGaussian() * dev + mean));
		if (value < min)
		{
			value = min;
		}
		if (value > max)
		{
			value = max;
		}
		return value;
	}

	private static int trapezoid(Random random, int radius)
	{
		int range = radius * 2 + 1;
		return -radius + (random.nextInt(range) + random.nextInt(range)) / 2;
	}

	private static boolean noiseAbove(World world, BlockPos pos, float threshold, float scaleXZ, float scaleY)
	{
		// Same frequency layout as the vanilla gravel noise (first octave 1/256) with the
		// scale_xz / scale_y multipliers used by the placed feature noise_filter.
		double value = NOISE.get(
				pos.getX() * scaleXZ / 256.0D,
				pos.getY() * scaleY / 256.0D,
				pos.getZ() * scaleXZ / 256.0D);
		return value > threshold;
	}
}
