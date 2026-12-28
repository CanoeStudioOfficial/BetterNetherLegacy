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
import paulevs.betternether.tree.features.GloomwoodTreeFeature;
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
		IBlockState state = world.getBlockState(pos);
		Block block = state.getBlock();
		return block == Blocks.AIR || block == Blocks.NETHER_WART || state.getMaterial().isReplaceable()
				|| state.getMaterial() == net.minecraft.block.material.Material.PLANTS
				|| state.getMaterial() == net.minecraft.block.material.Material.VINE;
	}

	private static void setIfAir(World world, BlockPos pos, IBlockState state)
	{
		if (isReplaceable(world, pos))
		{
			world.setBlockState(pos, state, 2);
		}
	}

	private static void setLeaf(World world, BlockPos pos, IBlockState state)
	{
		if (isReplaceable(world, pos))
		{
			world.setBlockState(pos, state, 2);
		}
	}

	private static void setLog(World world, BlockPos pos, IBlockState state)
	{
		IBlockState current = world.getBlockState(pos);
		if (current.getBlock() == Blocks.AIR || current.getMaterial() == net.minecraft.block.material.Material.PLANTS
				|| current.getMaterial() == net.minecraft.block.material.Material.VINE
				|| current.getBlock() instanceof BlockLeaves)
		{
			world.setBlockState(pos, state, 2);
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
		if (world.getBlockState(ground.up()).getBlock() != Blocks.AIR)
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
			if (random.nextInt(4) == 0)
			{
				return placeNBT(world, ground, random, "tree_wart_fallen_log");
			}
			BNWorldGenerator.wartTreeGen.generate(world, ground.up(), random);
			return true;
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
			generateMushroomFir(world, ground, random);
			return true;
		}
		if ("tree_sakura".equals(id))
		{
			generateSakura(world, ground, random);
			return true;
		}
		if ("tree_rubeus".equals(id))
		{
			generateRubeus(world, ground, random);
			return true;
		}
		if ("tree_willow".equals(id) || "tree_old_willow".equals(id))
		{
			generateWillow(world, ground, random, "tree_old_willow".equals(id) ? 9 + random.nextInt(5) : 6 + random.nextInt(5));
			return true;
		}
		if ("anchor_tree".equals(id))
		{
			generateAnchorTree(world, ground, random, 14 + random.nextInt(8), true, 3);
			return true;
		}
		if ("anchor_tree_sparse".equals(id))
		{
			generateAnchorTree(world, ground, random, 10 + random.nextInt(5), false, 1);
			return true;
		}
		if ("anchor_tree_branch".equals(id))
		{
			generateAnchorBranch(world, ground, random);
			return true;
		}
		if ("anchor_tree_root".equals(id))
		{
			generateAnchorRoots(world, ground, random);
			return true;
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
		BlockPos base = ground.up();
		int height = 8 + random.nextInt(6);
		Block trunkBlock = block("mushroom_fir_trunk");
		if (trunkBlock instanceof paulevs.betternether.blocks.BlockMushroomFir)
		{
			paulevs.betternether.blocks.BlockMushroomFir fir = (paulevs.betternether.blocks.BlockMushroomFir) trunkBlock;
			for (int y = 0; y < height; y++)
			{
				paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape shape = y == 0
						? paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.BOTTOM
						: (y == height - 1 ? paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.TOP
								: paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.MIDDLE);
				setLog(world, base.up(y), fir.getDefaultState().withProperty(paulevs.betternether.blocks.BlockMushroomFir.SHAPE, shape));
			}
			// Big branches
			int bigBranches = 2 + random.nextInt(2);
			for (int i = 0; i < bigBranches; i++)
			{
				EnumFacing facing = EnumFacing.HORIZONTALS[random.nextInt(4)];
				int by = height - 2 - random.nextInt(Math.max(1, Math.min(4, height - 3)));
				if (by < 2)
				{
					continue;
				}
				BlockPos branchBase = base.up(by).offset(facing);
				paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape side = bigShape(facing);
				setIfAir(world, branchBase, fir.getDefaultState().withProperty(paulevs.betternether.blocks.BlockMushroomFir.SHAPE, side));
				setIfAir(world, branchBase.offset(facing), fir.getDefaultState()
						.withProperty(paulevs.betternether.blocks.BlockMushroomFir.SHAPE, paulevs.betternether.blocks.BlockMushroomFir.MushroomFirShape.END));
			}
			// Small branches
			for (int i = 0; i < 3; i++)
			{
				EnumFacing facing = EnumFacing.HORIZONTALS[random.nextInt(4)];
				int by = 2 + random.nextInt(Math.max(1, height - 4));
				BlockPos branchBase = base.up(by).offset(facing);
				setIfAir(world, branchBase, fir.getDefaultState().withProperty(paulevs.betternether.blocks.BlockMushroomFir.SHAPE, smallShape(facing)));
			}
			return;
		}
		IBlockState trunk = log("mushroom_fir");
		IBlockState cap = trunkBlock != null ? trunkBlock.getDefaultState() : trunk;
		for (int y = 0; y < height; y++)
		{
			setLog(world, base.up(y), trunk);
		}
		BlockPos top = base.up(height - 1);
		for (int dy = 0; dy <= 2; dy++)
		{
			int r = 3 - dy;
			for (int dx = -r; dx <= r; dx++)
			{
				for (int dz = -r; dz <= r; dz++)
				{
					if (dx * dx + dz * dz > r * r)
					{
						continue;
					}
					BlockPos pos = top.add(dx, dy, dz);
					if (dy == 0 && dx == 0 && dz == 0)
					{
						continue;
					}
					setIfAir(world, pos, cap);
				}
			}
		}
		setIfAir(world, top.up(3), cap);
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
		BlockPos base = ground.up();
		int height = 5 + random.nextInt(4);
		BlockPos top = base;
		for (int y = 0; y < height; y++)
		{
			BlockPos pos = base.up(y);
			setLog(world, pos, y > height - 3 && random.nextInt(3) == 0 ? bark("nether_sakura") : log("nether_sakura"));
			top = pos;
		}
		IBlockState leaf = leaves(PlantsBlocksRegister.NETHER_SAKURA_LEAVES);
		int radius = 2 + random.nextInt(2);
		for (int dy = -1; dy <= 2; dy++)
		{
			int r = radius - Math.max(0, dy - 1);
			for (int dx = -r; dx <= r; dx++)
			{
				for (int dz = -r; dz <= r; dz++)
				{
					if (dx * dx + dz * dz > r * r + 1)
					{
						continue;
					}
					BlockPos pos = top.add(dx, dy, dz);
					setLeaf(world, pos, leaf);
				}
			}
		}
		// Hanging gourd vines
		for (int i = 0; i < 3; i++)
		{
			BlockPos start = top.add(random.nextInt(radius * 2 + 1) - radius, -1, random.nextInt(radius * 2 + 1) - radius);
			int length = 1 + random.nextInt(2);
			for (int j = 0; j < length; j++)
			{
				BlockPos pos = start.down(j);
				if (!isReplaceable(world, pos))
				{
					break;
				}
				world.setBlockState(pos, VinesPlantsBlocksRegister.WHISPERING_GOURD_VINE.getDefaultState(), 2);
			}
		}
	}

	private static void generateRubeus(World world, BlockPos ground, Random random)
	{
		BlockPos base = ground.up();
		int height = 5 + random.nextInt(4);
		BlockPos top = base;
		for (int y = 0; y < height; y++)
		{
			BlockPos pos = base.up(y);
			setLog(world, pos, log("rubeus"));
			top = pos;
			if (random.nextInt(4) == 0)
			{
				EnumFacing facing = EnumFacing.HORIZONTALS[random.nextInt(4)];
				BlockPos mossPos = pos.offset(facing);
				if (isReplaceable(world, mossPos))
				{
					world.setBlockState(mossPos, PlantsBlocksRegister.JUNGLE_MOSS.getDefaultState(), 2);
				}
			}
		}
		IBlockState leaf = leaves(PlantsBlocksRegister.RUBEUS_LEAVES);
		int radius = 2 + random.nextInt(2);
		for (int dy = -1; dy <= 2; dy++)
		{
			int r = radius - Math.max(0, dy - 1);
			for (int dx = -r; dx <= r; dx++)
			{
				for (int dz = -r; dz <= r; dz++)
				{
					if (dx * dx + dz * dz > r * r)
					{
						continue;
					}
					BlockPos pos = top.add(dx, dy, dz);
					setLeaf(world, pos, leaf);
				}
			}
		}
		// Rubeus cones on the canopy
		for (int i = 0; i < 4; i++)
		{
			BlockPos pos = top.add(random.nextInt(5) - 2, 1 + random.nextInt(2), random.nextInt(5) - 2);
			setIfAir(world, pos, PlantsBlocksRegister.RUBEUS_CONE.getDefaultState());
		}
	}

	private static void generateWillow(World world, BlockPos ground, Random random, int height)
	{
		BlockPos base = ground.up();
		BlockPos top = base;
		for (int y = 0; y < height; y++)
		{
			BlockPos pos = base.up(y);
			setLog(world, pos, log("willow"));
			top = pos;
		}
		IBlockState leaf = leaves(PlantsBlocksRegister.WILLOW_LEAVES);
		int radius = 3 + random.nextInt(2);
		for (int dy = -1; dy <= 1; dy++)
		{
			int r = radius - Math.abs(dy);
			for (int dx = -r; dx <= r; dx++)
			{
				for (int dz = -r; dz <= r; dz++)
				{
					if (dx * dx + dz * dz > r * r)
					{
						continue;
					}
					BlockPos pos = top.add(dx, dy + 1, dz);
					setLeaf(world, pos, leaf);
				}
			}
		}
		// Drooping leaves
		Block branch = VinesPlantsBlocksRegister.WILLOW_BRANCH;
		for (int i = 0; i < 12; i++)
		{
			int dx = random.nextInt(radius * 2 + 1) - radius;
			int dz = random.nextInt(radius * 2 + 1) - radius;
			if (dx * dx + dz * dz > radius * radius)
			{
				continue;
			}
			int length = 2 + random.nextInt(4);
			BlockPos start = top.add(dx, 1, dz);
			for (int j = 0; j < length; j++)
			{
				BlockPos pos = start.down(j);
				if (!isReplaceable(world, pos))
				{
					break;
				}
				world.setBlockState(pos, random.nextInt(4) == 0 ? branch.getDefaultState() : leaf, 2);
			}
		}
		if (random.nextInt(3) == 0)
		{
			EnumFacing facing = EnumFacing.HORIZONTALS[random.nextInt(4)];
			BlockPos torchPos = base.up(2 + random.nextInt(Math.max(1, height - 2))).offset(facing);
			setIfAir(world, torchPos, VinesPlantsBlocksRegister.WILLOW_TORCH.getDefaultState());
		}
	}

	private static void generateAnchorTree(World world, BlockPos ground, Random random, int height, boolean branches, int lucisCaps)
	{
		height = Math.min(height, 118 - ground.getY());
		if (height < 4)
		{
			return;
		}
		BlockPos base = ground.up();
		IBlockState trunk = log("anchor_tree");
		IBlockState bark = bark("anchor_tree");
		// Root flare
		for (int i = 0; i < 4; i++)
		{
			EnumFacing facing = EnumFacing.HORIZONTALS[i];
			BlockPos root = base.offset(facing);
			if (isReplaceable(world, root))
			{
				world.setBlockState(root, trunk, 2);
			}
			BlockPos root2 = root.offset(facing);
			if (isReplaceable(world, root2) && random.nextBoolean())
			{
				world.setBlockState(root2, trunk, 2);
			}
		}
		for (int y = 0; y < height; y++)
		{
			BlockPos pos = base.up(y);
			setLog(world, pos, y % 3 == 2 ? bark : trunk);
		}
		BlockPos top = base.up(height);
		IBlockState leaf = leaves(PlantsBlocksRegister.ANCHOR_TREE_LEAVES);
		int radius = 4 + random.nextInt(2);
		for (int dy = -2; dy <= 2; dy++)
		{
			int r = radius - Math.abs(dy);
			for (int dx = -r; dx <= r; dx++)
			{
				for (int dz = -r; dz <= r; dz++)
				{
					if (dx * dx + dz * dz > r * r)
					{
						continue;
					}
					if (random.nextInt(5) == 0)
					{
						continue;
					}
					setLeaf(world, top.add(dx, dy, dz), leaf);
				}
			}
		}

		// Giant Lucis caps on the trunk, as in LegacyStructureAnchorTree / AnchorTreeFeature
		int caps = lucisCaps;
		for (int i = 0; i < caps; i++)
		{
			int capY = height - 3 - i * 4;
			if (capY < 3)
			{
				capY = 3;
			}
			EnumFacing facing = EnumFacing.HORIZONTALS[random.nextInt(4)];
			BlockPos capCenter = base.up(capY).offset(facing, 2);
			placeGiantLucis(world, capCenter, random, 2 + random.nextInt(2));
		}
		if (caps > 0)
		{
			placeGiantLucis(world, top.up(1), random, 2 + random.nextInt(2));
		}

		if (branches)
		{
			for (int i = 0; i < 4; i++)
			{
				int by = height - 4 - random.nextInt(5);
				if (by < 3)
				{
					continue;
				}
				EnumFacing facing = EnumFacing.HORIZONTALS[random.nextInt(4)];
				BlockPos branch = base.up(by);
				int length = 2 + random.nextInt(3);
				for (int j = 0; j < length; j++)
				{
					branch = branch.offset(facing);
					setLog(world, branch, bark);
				}
				for (int dx = -2; dx <= 2; dx++)
				{
					for (int dz = -2; dz <= 2; dz++)
					{
						if (dx * dx + dz * dz > 4)
						{
							continue;
						}
						setLeaf(world, branch.add(dx, 1, dz), leaf);
						if (random.nextInt(3) == 0)
						{
							setLeaf(world, branch.add(dx, 0, dz), leaf);
						}
					}
				}
			}
		}
	}

	private static void generateAnchorBranch(World world, BlockPos ground, Random random)
	{
		BlockPos base = ground.up();
		IBlockState trunk = log("anchor_tree");
		IBlockState leaf = leaves(PlantsBlocksRegister.ANCHOR_TREE_LEAVES);
		EnumFacing facing = EnumFacing.HORIZONTALS[random.nextInt(4)];
		int length = 4 + random.nextInt(4);
		BlockPos pos = base;
		for (int i = 0; i < length; i++)
		{
			pos = pos.offset(facing);
			if (i % 2 == 0)
			{
				pos = pos.up();
			}
			setLog(world, pos, trunk);
		}
		for (int dx = -2; dx <= 2; dx++)
		{
			for (int dy = -1; dy <= 2; dy++)
			{
				for (int dz = -2; dz <= 2; dz++)
				{
					if (dx * dx + dz * dz > 4)
					{
						continue;
					}
					setLeaf(world, pos.add(dx, dy, dz), leaf);
				}
			}
		}
		placeGiantLucis(world, pos.up(1), random, 2);
	}

	private static void generateAnchorRoots(World world, BlockPos ground, Random random)
	{
		BlockPos base = ground.up();
		IBlockState trunk = log("anchor_tree");
		for (int i = 0; i < 4; i++)
		{
			EnumFacing facing = EnumFacing.HORIZONTALS[i];
			BlockPos pos = base.offset(facing);
			int length = 2 + random.nextInt(3);
			for (int j = 0; j < length; j++)
			{
				setIfAir(world, pos, trunk);
				if (j == 1)
				{
					pos = pos.up();
				}
				pos = pos.offset(facing);
			}
		}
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
						world.setBlockState(pos, block.getDefaultState(), 2);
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
					.withProperty(BlockBHGiantLucis.DOWN, isLucis(world, pos.down()) || !world.getBlockState(pos.down()).getMaterial().isReplaceable());
			world.setBlockState(pos, state, 2);
		}
	}

	private static boolean isLucis(World world, BlockPos pos)
	{
		return world.getBlockState(pos).getBlock() == VinesPlantsBlocksRegister.GIANT_LUCIS;
	}

	public static void generateGiantMold(World world, BlockPos ground, Random random)
	{
		Block block = VinesPlantsBlocksRegister.GIANT_MOLD;
		if (block == null || block == Blocks.AIR)
		{
			return;
		}
		BlockPos base = ground.up();
		if (!world.getBlockState(base).getMaterial().isReplaceable())
		{
			return;
		}
		world.setBlockState(base, block.getDefaultState().withProperty(BlockBHGiantMold.SHAPE, BlockBHGiantMold.TripleShape.BOTTOM), 2);
		world.setBlockState(base.up(), block.getDefaultState().withProperty(BlockBHGiantMold.SHAPE, BlockBHGiantMold.TripleShape.MIDDLE), 2);
		world.setBlockState(base.up(2), block.getDefaultState().withProperty(BlockBHGiantMold.SHAPE, BlockBHGiantMold.TripleShape.TOP), 2);
		if (random.nextInt(3) == 0)
		{
			EnumFacing facing = EnumFacing.HORIZONTALS[random.nextInt(4)];
			BlockPos extra = base.offset(facing, 2);
			BlockPos floor = extra.down();
			if (world.getBlockState(extra).getMaterial().isReplaceable()
					&& world.getBlockState(floor).getMaterial().isSolid())
			{
				world.setBlockState(extra, block.getDefaultState().withProperty(BlockBHGiantMold.SHAPE, BlockBHGiantMold.TripleShape.BOTTOM), 2);
				world.setBlockState(extra.up(), block.getDefaultState().withProperty(BlockBHGiantMold.SHAPE, BlockBHGiantMold.TripleShape.MIDDLE), 2);
				world.setBlockState(extra.up(2), block.getDefaultState().withProperty(BlockBHGiantMold.SHAPE, BlockBHGiantMold.TripleShape.TOP), 2);
			}
		}
	}

	public static void generateJellyfishMushroom(World world, BlockPos ground, Random random)
	{
		Block block = VinesPlantsBlocksRegister.JELLYFISH_MUSHROOM;
		if (block == null || block == Blocks.AIR)
		{
			return;
		}
		BlockPos base = ground.up();
		if (!world.getBlockState(base).getMaterial().isReplaceable())
		{
			return;
		}
		BlockBHJellyfishMushroom.JellyShape visual = BlockBHJellyfishMushroom.JellyShape.values()[random.nextInt(BlockBHJellyfishMushroom.JellyShape.values().length)];
		world.setBlockState(base, block.getDefaultState().withProperty(BlockBHJellyfishMushroom.SHAPE, BlockBHJellyfishMushroom.TripleShape.BOTTOM).withProperty(BlockBHJellyfishMushroom.VISUAL, visual), 2);
		world.setBlockState(base.up(), block.getDefaultState().withProperty(BlockBHJellyfishMushroom.SHAPE, BlockBHJellyfishMushroom.TripleShape.MIDDLE).withProperty(BlockBHJellyfishMushroom.VISUAL, visual), 2);
		world.setBlockState(base.up(2), block.getDefaultState().withProperty(BlockBHJellyfishMushroom.SHAPE, BlockBHJellyfishMushroom.TripleShape.TOP).withProperty(BlockBHJellyfishMushroom.VISUAL, visual), 2);
	}

	public static void generateSoulLily(World world, BlockPos ground, Random random)
	{
		Block block = VinesPlantsBlocksRegister.SOUL_LILY;
		if (block == null || block == Blocks.AIR)
		{
			return;
		}
		BlockPos base = ground.up();
		if (!world.getBlockState(base).getMaterial().isReplaceable())
		{
			return;
		}
		int size = random.nextInt(3);
		if (size == 0 || !world.getBlockState(base.up()).getMaterial().isReplaceable())
		{
			world.setBlockState(base, block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.SMALL), 2);
		}
		else if (size == 1 || !world.getBlockState(base.up(2)).getMaterial().isReplaceable())
		{
			world.setBlockState(base, block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.MEDIUM_BOTTOM), 2);
			world.setBlockState(base.up(), block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.MEDIUM_TOP), 2);
		}
		else
		{
			world.setBlockState(base, block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.BIG_BOTTOM), 2);
			world.setBlockState(base.up(), block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.BIG_MIDDLE), 2);
			BlockPos top = base.up(2);
			world.setBlockState(top, block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.BIG_TOP_CENTER), 2);
			world.setBlockState(top.north(), block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.BIG_TOP_SIDE_N), 2);
			world.setBlockState(top.south(), block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.BIG_TOP_SIDE_S), 2);
			world.setBlockState(top.east(), block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.BIG_TOP_SIDE_E), 2);
			world.setBlockState(top.west(), block.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, BlockBHSoulLily.SoulLilyShape.BIG_TOP_SIDE_W), 2);
		}
	}
}
