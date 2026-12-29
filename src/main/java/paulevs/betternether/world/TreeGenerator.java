package paulevs.betternether.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.blocks.BlockBHGiantLucis;
import paulevs.betternether.blocks.BlockBHGiantMold;
import paulevs.betternether.blocks.BlockBHJellyfishMushroom;
import paulevs.betternether.blocks.BlockBHSoulLily;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.blocks.WoodsBlocksRegister;
import paulevs.betternether.structures.StructureNBT;
import paulevs.betternether.tree.features.AnchorTreeBranchFeature;
import paulevs.betternether.tree.features.AnchorTreeFeature;
import paulevs.betternether.tree.features.AnchorTreeRootFeature;
import paulevs.betternether.tree.features.GiantMoldFeature;
import paulevs.betternether.tree.features.GloomwoodTreeFeature;
import paulevs.betternether.tree.features.JellyfishMushroomFeature;
import paulevs.betternether.tree.features.MushroomFirFeature;
import paulevs.betternether.tree.features.NetherSakuraBushFeature;
import paulevs.betternether.tree.features.NetherSakuraFeature;
import paulevs.betternether.tree.features.OldWillowTree;
import paulevs.betternether.tree.features.RubeusBushFeature;
import paulevs.betternether.tree.features.RubeusTreeFeature;
import paulevs.betternether.tree.features.SoulLilyFeature;
import paulevs.betternether.tree.features.WartTreeFeature;
import paulevs.betternether.tree.features.WillowBushFeature;
import paulevs.betternether.tree.features.WillowTreeFeature;
import paulevs.betternether.tree.features.configs.GloomwoodTreeConfiguration;

/**
 * High-version tree and giant plant generators ported to 1.12.2.
 * Legacy style trees use the converted 26.3 NBT templates, while the new
 * procedural trees (gloomwood, anchor tree + giant lucis, sakura, rubeus,
 * willow, mushroom fir) are generated with the registered wood/leaf blocks.
 */
public final class TreeGenerator
{
	private static final Map<String, StructureNBT> NBT_CACHE = new HashMap<String, StructureNBT>();
	private static final IBlockState AIR = Blocks.AIR.getDefaultState();
	private static final GloomwoodTreeFeature GLOOMWOOD_TREE = new GloomwoodTreeFeature(GloomwoodTreeConfiguration.natural());
	private static final GloomwoodTreeFeature GLOOMWOOD_TREE_SOLITARY = new GloomwoodTreeFeature(
			GloomwoodTreeConfiguration.bleachedSometimes(GloomwoodTreeConfiguration.SOLITARY_BLEACHED_CHANCE));
	private static final WillowTreeFeature WILLOW_TREE = new WillowTreeFeature();
	private static final OldWillowTree OLD_WILLOW_TREE = new OldWillowTree();
	private static final WillowBushFeature WILLOW_BUSH = new WillowBushFeature();
	private static final RubeusTreeFeature RUBEUS_TREE = new RubeusTreeFeature();
	private static final RubeusBushFeature RUBEUS_BUSH = new RubeusBushFeature();
	private static final NetherSakuraFeature SAKURA_TREE = new NetherSakuraFeature();
	private static final NetherSakuraBushFeature SAKURA_BUSH = new NetherSakuraBushFeature();
	private static final AnchorTreeFeature ANCHOR_TREE = new AnchorTreeFeature();
	private static final AnchorTreeBranchFeature ANCHOR_BRANCH = new AnchorTreeBranchFeature();
	private static final AnchorTreeRootFeature ANCHOR_ROOT = new AnchorTreeRootFeature();
	private static final MushroomFirFeature MUSHROOM_FIR = new MushroomFirFeature();
	private static final WartTreeFeature WART_TREE = new WartTreeFeature();
	private static final JellyfishMushroomFeature JELLYFISH = new JellyfishMushroomFeature();
	private static final SoulLilyFeature SOUL_LILY = new SoulLilyFeature();
	private static final GiantMoldFeature GIANT_MOLD = new GiantMoldFeature();

	private TreeGenerator() {}

	private static Block block(String name)
	{
		return ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", name));
	}

	private static IBlockState log(String wood)
	{
		WoodsBlocksRegister.WoodBundle bundle = WoodsBlocksRegister.WOODS.get(wood);
		return bundle != null && bundle.log != null ? bundle.log.getDefaultState() : Blocks.NETHER_BRICK.getDefaultState();
	}

	private static IBlockState bark(String wood)
	{
		WoodsBlocksRegister.WoodBundle bundle = WoodsBlocksRegister.WOODS.get(wood);
		return bundle != null && bundle.bark != null ? bundle.bark.getDefaultState() : log(wood);
	}

	private static IBlockState leaves(Block block)
	{
		if (block == null)
		{
			return Blocks.LEAVES.getDefaultState();
		}
		return block.getDefaultState().withProperty(BlockLeaves.DECAYABLE, Boolean.FALSE)
				.withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);
	}

	private static boolean isReplaceable(World world, BlockPos pos)
	{
		IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
		Block block = state.getBlock();
		return block == Blocks.AIR || block == Blocks.NETHER_WART || state.getMaterial().isReplaceable()
				|| state.getMaterial() == net.minecraft.block.material.Material.PLANTS
				|| state.getMaterial() == net.minecraft.block.material.Material.VINE;
	}

	private static void setIfAir(World world, BlockPos pos, IBlockState state)
	{
		if (isReplaceable(world, pos))
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos, state, 18);
		}
	}

	private static void setLeaf(World world, BlockPos pos, IBlockState state)
	{
		if (isReplaceable(world, pos))
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos, state, 18);
		}
	}

	private static void setLog(World world, BlockPos pos, IBlockState state)
	{
		IBlockState current = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
		if (current.getBlock() == Blocks.AIR || current.getMaterial() == net.minecraft.block.material.Material.PLANTS
				|| current.getMaterial() == net.minecraft.block.material.Material.VINE
				|| current.getBlock() instanceof BlockLeaves)
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos, state, 18);
		}
	}

	private static StructureNBT getNBT(String name)
	{
		StructureNBT nbt = NBT_CACHE.get(name);
		if (nbt == null)
		{
			nbt = new StructureNBT(name);
			NBT_CACHE.put(name, nbt);
		}
		return nbt;
	}

	public static boolean placeNBT(World world, BlockPos ground, Random random, String... names)
	{
		if (names.length == 0)
		{
			return false;
		}
		String name = names[random.nextInt(names.length)];
		StructureNBT nbt = getNBT(name);
		return nbt.generateCentered(world, ground.up(), random);
	}

	/**
	 * Entry point used by FeatureGenerator. ground is the solid block the tree stands on.
	 */
	public static boolean generateTree(String id, World world, BlockPos ground, Random random)
	{
		if (ground.getY() < 6 || ground.getY() > 118)
		{
			return false;
		}
		if (paulevs.betternether.world.WorldUtils.getBlockState(world, ground.up()).getBlock() != Blocks.AIR)
		{
			return false;
		}
		if ("tree_crimson_glowing".equals(id))
		{
			return placeNBT(world, ground, random, "tree_crimson_glow_tree_01", "tree_crimson_glow_tree_02",
					"tree_crimson_glow_tree_03", "tree_crimson_glow_tree_04");
		}
		if ("tree_crimson_pine".equals(id))
		{
			return placeNBT(world, ground, random, "tree_crimson_pine_01", "tree_crimson_pine_02",
					"tree_crimson_pine_03", "tree_crimson_pine_04", "tree_crimson_pine_05");
		}
		if ("big_warped_tree".equals(id))
		{
			return placeNBT(world, ground, random, "tree_warped_tree_01", "tree_warped_tree_02",
					"tree_warped_tree_03", "tree_warped_tree_04", "tree_warped_tree_05");
		}
		if ("old_red_mushroom".equals(id))
		{
			return placeNBT(world, ground, random, "tree_red_mushroom_01", "tree_red_mushroom_02",
					"tree_red_mushroom_03", "tree_red_mushroom_04", "tree_red_mushroom_05",
					"tree_red_mushroom_06", "tree_red_mushroom_07");
		}
		if ("old_brown_mushroom".equals(id))
		{
			return placeNBT(world, ground, random, "tree_brown_mushroom_01", "tree_brown_mushroom_02",
					"tree_brown_mushroom_03", "tree_brown_mushroom_04");
		}
		if ("tree_wart".equals(id))
		{
			return WART_TREE.grow(world, ground.up(), random);
		}
		if ("tree_gloomwood".equals(id))
		{
			generateGloomwood(world, ground, random, 7 + random.nextInt(6), 3);
			return true;
		}
		if ("tree_gloomwood_edge".equals(id))
		{
			generateGloomwood(world, ground, random, 5 + random.nextInt(4), 2);
			return true;
		}
		if ("tree_gloomwood_solitary".equals(id))
		{
			generateGloomwood(world, ground, random, 10 + random.nextInt(5), 4);
			return true;
		}
		if ("tree_mushroom_fir".equals(id))
		{
			return MUSHROOM_FIR.place(world, ground.up(), random, 128);
		}
		if ("tree_sakura".equals(id))
		{
			return SAKURA_TREE.grow(world, ground.up(), random);
		}
		if ("tree_rubeus".equals(id))
		{
			return RUBEUS_TREE.grow(world, ground.up(), random);
		}
		if ("tree_willow".equals(id))
		{
			return WILLOW_TREE.grow(world, ground.up(), random);
		}
		if ("tree_old_willow".equals(id))
		{
			return OLD_WILLOW_TREE.grow(world, ground.up(), random);
		}
		if ("anchor_tree".equals(id) || "anchor_tree_sparse".equals(id))
		{
			return ANCHOR_TREE.grow(world, ground.up(), random);
		}
		if ("anchor_tree_branch".equals(id))
		{
			return ANCHOR_BRANCH.grow(world, ground.up(), random);
		}
		if ("anchor_tree_root".equals(id))
		{
			return ANCHOR_ROOT.grow(world, ground.up(), random);
		}
		return false;
	}

	// ------------------------------------------------------------------
	// Procedural trees
	// ------------------------------------------------------------------

	private static void generateGloomwood(World world, BlockPos ground, Random random, int height, int radius)
	{
		// 精确移植 26.3 GloomwoodTreeFeature：ForkingTrunk + GhostCanopy + LogBands seam + LeafMarks eyes
		// + DecayRepair.CARVE_BRANCH，含 bleached 变体、ancient debris 与 molten root。
		// 树高与半径由 feature 依据 headroom 与 Size 枚举自行决定，height/radius 仅为保留原方法签名与调用点；
		// 三个调用点中只有 solitary 传入 radius = 4，对应高版本带 bleached 概率的 solitary 配置。
		final GloomwoodTreeFeature feature = radius >= 4 ? GLOOMWOOD_TREE_SOLITARY : GLOOMWOOD_TREE;
		feature.grow(world, ground.up(), random);
	}

	private static void generateMushroomFir(World world, BlockPos ground, Random random)
	{
		MUSHROOM_FIR.grow(world, ground.up(), random);
	}

	private static paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape bigShape(EnumFacing facing)
	{
		switch (facing)
		{
			case EAST: return paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.SIDE_BIG_E;
			case SOUTH: return paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.SIDE_BIG_S;
			case WEST: return paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.SIDE_BIG_W;
			default: return paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.SIDE_BIG_N;
		}
	}

	private static paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape smallShape(EnumFacing facing)
	{
		switch (facing)
		{
			case EAST: return paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.SIDE_SMALL_E;
			case SOUTH: return paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.SIDE_SMALL_S;
			case WEST: return paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.SIDE_SMALL_W;
			default: return paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.SIDE_SMALL_N;
		}
	}

	private static void generateSakura(World world, BlockPos ground, Random random)
	{
		SAKURA_TREE.grow(world, ground.up(), random);
	}

	private static void generateRubeus(World world, BlockPos ground, Random random)
	{
		RUBEUS_TREE.grow(world, ground.up(), random);
	}

	private static void generateWillow(World world, BlockPos ground, Random random, int height)
	{
		WILLOW_TREE.grow(world, ground.up(), random);
	}

	private static void generateAnchorTree(World world, BlockPos ground, Random random, int height, boolean branches, int lucisCaps)
	{
		ANCHOR_TREE.grow(world, ground.up(), random);
	}

	private static void generateAnchorBranch(World world, BlockPos ground, Random random)
	{
		ANCHOR_BRANCH.grow(world, ground.up(), random);
	}

	private static void generateAnchorRoots(World world, BlockPos ground, Random random)
	{
		ANCHOR_ROOT.grow(world, ground.up(), random);
	}

	/**
	 * Complete giant lucis mushroom cap placement (AnchorTreeFeature makeMushroom / GiantLucis).
	 * Places a dome of connected GIANT_LUCIS blocks.
	 */
	public static void placeGiantLucis(World world, BlockPos center, Random random, int radius)
	{
		Block block = VinesPlantsBlocksRegister.GIANT_LUCIS;
		if (block == null || block == Blocks.AIR)
		{
			return;
		}
		List<BlockPos> placed = new ArrayList<BlockPos>();
		for (int dy = 0; dy <= 1; dy++)
		{
			int r = radius - dy;
			for (int dx = -r; dx <= r; dx++)
			{
				for (int dz = -r; dz <= r; dz++)
				{
					if (dx * dx + dz * dz > r * r)
					{
						continue;
					}
					BlockPos pos = center.add(dx, dy, dz);
					if (pos.getY() > 123 || pos.getY() < 2)
					{
						continue;
					}
					if (isReplaceable(world, pos))
					{
						paulevs.betternether.world.WorldUtils.setBlockState(world, pos, block.getDefaultState(), 18);
						placed.add(pos);
					}
				}
			}
		}
		for (BlockPos pos : placed)
		{
			IBlockState state = block.getDefaultState()
					.withProperty(BlockBHGiantLucis.NORTH, isLucis(world, pos.north()))
					.withProperty(BlockBHGiantLucis.SOUTH, isLucis(world, pos.south()))
					.withProperty(BlockBHGiantLucis.EAST, isLucis(world, pos.east()))
					.withProperty(BlockBHGiantLucis.WEST, isLucis(world, pos.west()))
					.withProperty(BlockBHGiantLucis.UP, isLucis(world, pos.up()))
					.withProperty(BlockBHGiantLucis.DOWN, isLucis(world, pos.down()) || !paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down()).getMaterial().isReplaceable());
			paulevs.betternether.world.WorldUtils.setBlockState(world, pos, state, 18);
		}
	}

	private static boolean isLucis(World world, BlockPos pos)
	{
		return paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() == VinesPlantsBlocksRegister.GIANT_LUCIS;
	}

	public static boolean generateWillowBush(World world, BlockPos pos, Random random)
	{
		return WILLOW_BUSH.place(world, pos, random, 128);
	}

	public static boolean generateRubeusBush(World world, BlockPos pos, Random random)
	{
		return RUBEUS_BUSH.place(world, pos, random, 128);
	}

	public static boolean generateSakuraBush(World world, BlockPos pos, Random random)
	{
		return SAKURA_BUSH.place(world, pos, random, 128);
	}

	public static void generateGiantMold(World world, BlockPos ground, Random random)
	{
		GIANT_MOLD.grow(world, ground.up(), random);
	}

	public static void generateJellyfishMushroom(World world, BlockPos ground, Random random)
	{
		JELLYFISH.grow(world, ground.up(), random);
	}

	public static void generateSoulLily(World world, BlockPos ground, Random random)
	{
		SOUL_LILY.grow(world, ground.up(), random);
	}
}
