package paulevs.betternether.tree.features;

import java.util.Iterator;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlockAnchorTreeVine;
import paulevs.betternether.blocks.BlockGloomwispVine;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;

/**
 * 高层 BetterNether 26.3 AnchorTreeBranchFeature 的 1.12.2 忠实移植。
 * <p>
 * 从洞顶垂下的锚树枝条：先生成由 {@link #CURVE_X}/{@link #CURVE_Y} 描述的弯曲枝干，
 * 再在枝干顶端生成球形叶冠与垂挂的锚树藤。
 */
public class AnchorTreeBranchFeature
{
	private static final float[] CURVE_X = new float[] { 9F, 7F, 1.5F, 0.5F, 3F, 7F };
	private static final float[] CURVE_Y = new float[] { -20F, -17F, -12F, -4F, 0F, 2F };
	private static final int MIDDLE_Y = 10;
	/** 高层 MHelper.PI2（float）。 */
	private static final float PI2 = (float) (Math.PI * 2);
	/** 高层 LeavesBlock.DECAY_DISTANCE，1.12.2 无对应常量。 */
	private static final int DECAY_DISTANCE = 7;

	/**
	 * 自然生成入口（使用当前维度实际高度作为生成深度）。
	 */
	public static boolean place(World world, BlockPos pos, Random random)
	{
		return place(world, pos, random, world.getActualHeight(), new TreeGenContext());
	}

	/**
	 * 对应高层 {@code ContextFeature#place}：pos 为洞顶附近的锚点。
	 */
	public static boolean place(World world, BlockPos pos, Random random, int MAX_HEIGHT, TreeGenContext context)
	{
		final float scale_factor = MAX_HEIGHT / 128.0f;
		if (pos.getY() < 56 + random.nextInt((int) (20 * scale_factor))) return false;
		// 高层 WriteZone 裁剪在 1.12.2 中无界，直接使用完整到达半径做城市避让
		if (AnchorTreeFeature.cityWithin(world, pos, (int) Math.ceil((9 * scale_factor + 2) * 0.8f + 9 * 0.8f)))
			return false;
		return grow(world, pos, random, scale_factor, context, false);
	}

	/**
	 * 树苗/骨粉生长入口（airOnly=true），对应高层 {@code GrowableFeature#grow}。
	 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		return grow(world, pos, random, new TreeGenContext());
	}

	/**
	 * 供 {@link AnchorTreeFeature} 的树苗路径共享同一上下文调用。
	 */
	boolean grow(World world, BlockPos pos, Random random, TreeGenContext context)
	{
		return grow(world, pos, random, 1, context, true);
	}

	static boolean grow(
			World world,
			BlockPos pos,
			Random random,
			float scale_factor,
			TreeGenContext context,
			final boolean airOnly)
	{
		context.clear();
		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, net.minecraft.init.Blocks.AIR.getDefaultState());
		float scale = TreeFeatureSupport.randRange(0.5F, 1F, random);
		int minCount = scale < 0.75 ? 3 : 4;
		int maxCount = scale < 0.75 ? 5 : 7;
		int count = TreeFeatureSupport.randRange(minCount, maxCount, random);

		// 高层用 PERSISTENT=true 的锚树树叶；1.12.2 BlockBHLeaves 没有 PERSISTENT/DISTANCE 属性，
		// 用 DECAYABLE=false/CHECK_DECAY=false 表达“不随机腐烂”的同等效果
		final IBlockState leaves = TreeFeatureSupport.leavesState(PlantsBlocksRegister.ANCHOR_TREE_LEAVES, true);
		final EnumFacing[] directions = {
				EnumFacing.NORTH,
				EnumFacing.EAST,
				EnumFacing.SOUTH,
				EnumFacing.WEST,
				EnumFacing.DOWN,
				EnumFacing.UP
		};

		for (int n = 0; n < count; n++)
		{
			float branchSize = TreeFeatureSupport.randRange(0.5F, 0.8F, random) * scale;
			float angle = n * PI2 / count;
			float radius = CURVE_X[0] * branchSize * scale_factor;
			int x1 = Math.round(pos.getX() + radius * (float) Math.cos(angle) + TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);
			int y1 = Math.round(pos.getY() + CURVE_Y[0] * branchSize + TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);
			int z1 = Math.round(pos.getZ() + radius * (float) Math.sin(angle) + TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);
			float crownR = 9 * branchSize;
			if (crownR < 1.5F)
				crownR = 1.5F;
			// 高层 WriteZone.fitRadius 在无写入区域限制的 1.12.2 中恒等于 crownR，直接使用原半径生成叶冠
			crown(world, new BlockPos(x1, y1 + 1, z1), crownR, random, scale_factor, context, airOnly);

			int middle = Math.round(pos.getY() + (MIDDLE_Y + TreeFeatureSupport.randRange(-2, 2, random)) * branchSize);
			boolean generate = true;
			for (int i = 1; i < CURVE_X.length && generate; i++)
			{
				radius = CURVE_X[i] * branchSize;
				int x2 = Math.round(pos.getX() + radius * (float) Math.cos(angle) + TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);
				int y2 = Math.round(pos.getY() + CURVE_Y[i] * branchSize + (CURVE_Y[i] > 0
						? TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize
						: 0));
				int z2 = Math.round(pos.getZ() + radius * (float) Math.sin(angle) + TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);

				if (CURVE_Y[i] >= 0)
				{
					if (canReplace(world, context.POS.setPos(x2, y2, z2)))
					{
						boolean noGround = true;
						for (int d = 1; d < 3; d++)
						{
							if (!canReplace(world, context.POS.setPos(x2, y2 - d, z2)))
							{
								y2 -= d;
								noGround = false;
								break;
							}
						}
						if (noGround)
						{
							x2 = pos.getX();
							y2 = pos.getY();
							generate = false;
						}
					}
				}

				line(world, x1, y1, z1, x2, y2, z2, middle, context);
				x1 = x2;
				y1 = y2;
				z1 = z2;
			}
		}

		IBlockState state;
		Iterator<BlockPos> iterator = context.TOP.iterator();
		while (iterator.hasNext())
		{
			BlockPos bpos = iterator.next();
			if (bpos != null)
			{
				if (context.POINTS.contains(bpos.up()) && !context.TOP.contains(bpos.up()))
					iterator.remove();
			}
		}

		iterator = context.MIDDLE.iterator();
		while (iterator.hasNext())
		{
			BlockPos bpos = iterator.next();
			if (bpos != null)
			{
				BlockPos up = bpos.up();
				if (context.MIDDLE.contains(up) || (!context.TOP.contains(up) && context.POINTS.contains(up)))
					iterator.remove();
			}
			else
				iterator.remove();
		}

		for (BlockPos bpos : context.POINTS)
		{
			if (context.POINTS.contains(bpos.up()) && context.POINTS.contains(bpos.down()))
				state = TreeFeatureSupport.log("anchor_tree");
			else
				state = TreeFeatureSupport.bark("anchor_tree");

			// 树苗路径只写空气，避免枝干穿过玩家周围的建筑
			if (!airOnly || paulevs.betternether.world.WorldUtils.isAirBlock(world, bpos)) TreeFeatureSupport.setWithUpdate(world, bpos, state);

			boolean hasLeavesOnLevel = false;
			for (EnumFacing d : directions)
			{
				// 树干不向下填充
				if (!hasLeavesOnLevel && d == EnumFacing.DOWN) continue;
				int max = 0;

				// 找到该方向可达范围内最远的树叶
				for (int i = 1; i <= DECAY_DISTANCE; i++)
				{
					context.POS.setPos(bpos.getX() + d.getXOffset() * i, bpos.getY() + d.getYOffset() * i, bpos.getZ() + d.getZOffset() * i);
					IBlockState currentState = paulevs.betternether.world.WorldUtils.getBlockState(world, context.POS);
					// 高层用 BlockStateProperties.DISTANCE 判断树叶；1.12.2 的 BlockBHLeaves 无该属性，改用锚树树叶方块判断
					if (currentState.getBlock() == PlantsBlocksRegister.ANCHOR_TREE_LEAVES)
					{
						max = i;
					}
				}

				// 检查当前 y 层是否存在树叶
				if (d != EnumFacing.DOWN && d != EnumFacing.UP)
				{
					hasLeavesOnLevel |= max > 0;
				}

				// 用树叶填充空气空隙与藤蔓
				for (int i = 1; i < max; i++)
				{
					context.POS.setPos(bpos.getX() + d.getXOffset() * i, bpos.getY() + d.getYOffset() * i, bpos.getZ() + d.getZOffset() * i);
					IBlockState currentState = paulevs.betternether.world.WorldUtils.getBlockState(world, context.POS);
					if (currentState.getBlock() == VinesPlantsBlocksRegister.ANCHOR_TREE_VINE || currentState.getBlock() == Blocks.AIR)
					{
						TreeFeatureSupport.setWithUpdate(world, context.POS, leaves);

						// 把向上的藤蔓替换成树叶
						BlockPos vpos = context.POS.up();
						currentState = paulevs.betternether.world.WorldUtils.getBlockState(world, vpos);

						while (currentState.getBlock() == VinesPlantsBlocksRegister.ANCHOR_TREE_VINE)
						{
							safeSet(world, vpos, leaves);
							vpos = vpos.up();
							currentState = paulevs.betternether.world.WorldUtils.getBlockState(world, vpos);
						}
					}
				}
			}
			updateSDFFrom(bpos, context);
		}

		// 与高层一致：TreeGenContext.clear() 同时清空 LOGS_DIST，因此随后 updateDistances 不会产生写入
		context.clear();

		updateDistances(world, context);

		context.LOGS_DIST.clear();

		return true;
	}

	/**
	 * {@link #safeSet} 的 airOnly 版本：树苗路径只允许覆盖空气。
	 */
	private static void safeSetIfAir(World world, BlockPos pos, IBlockState state, boolean airOnly)
	{
		if (!airOnly || paulevs.betternether.world.WorldUtils.isAirBlock(world, pos)) safeSet(world, pos, state);
	}

	public static void safeSet(World world, BlockPos pos, IBlockState state)
	{
		if (state.getBlock() != Blocks.BEDROCK)
		{
			TreeFeatureSupport.setWithoutUpdate(world, pos, state);
		}
	}

	/**
	 * 高层树叶距离衰减逻辑的 1.12.2 移植。
	 * 高层使用原版树叶的 DISTANCE 属性；1.12.2 BlockBHLeaves 没有该属性，
	 * 因此以“是否为锚树树叶”代替属性判断，并在距离 >= 7 时移除树叶及其下方的锚树藤。
	 */
	private static void updateDistances(World world, TreeGenContext context)
	{
		for (Map.Entry<BlockPos, Byte> entry : context.LOGS_DIST.entrySet())
		{
			final int dist = entry.getValue().byteValue();
			final BlockPos logPos = entry.getKey();

			IBlockState currentState = paulevs.betternether.world.WorldUtils.getBlockState(world, logPos);
			if (currentState.getBlock() == PlantsBlocksRegister.ANCHOR_TREE_LEAVES)
			{
				// 高层放置的树叶默认 DISTANCE = 7
				int cDist = 7;
				if (dist < cDist)
				{
					// 1.12.2 无法写入 DISTANCE 属性，距离小于 7 时保持树叶存在即可
					cDist = dist;
				}

				if (cDist >= 7)
				{
					safeSet(world, logPos, Blocks.AIR.getDefaultState());

					BlockPos pos = logPos.down();
					currentState = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);

					while (currentState.getBlock() == VinesPlantsBlocksRegister.ANCHOR_TREE_VINE)
					{
						safeSet(world, pos, Blocks.AIR.getDefaultState());
						pos = pos.down();
						currentState = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
					}
				}
			}
		}
	}

	private static void updateSDFFrom(BlockPos bpos, TreeGenContext context)
	{
		for (int x = -7; x <= 7; x++)
		{
			for (int y = -7; y <= 7; y++)
			{
				for (int z = -7; z <= 7; z++)
				{
					if (x == 0 && y == 0 && z == 0) continue;
					final int dist = Math.abs(x) + Math.abs(y) + Math.abs(z);
					if (dist <= 7)
					{
						final BlockPos blPos = bpos.add(x, y, z);
						Byte oldDist = context.LOGS_DIST.get(blPos);
						if (oldDist == null || dist < oldDist.byteValue())
						{
							context.LOGS_DIST.put(blPos, (byte) dist);
						}
					}
				}
			}
		}
	}

	private static void line(
			World world,
			int x1,
			int y1,
			int z1,
			int x2,
			int y2,
			int z2,
			int middleY,
			TreeGenContext context)
	{
		int dx = x2 - x1;
		int dy = y2 - y1;
		int dz = z2 - z1;
		int mx = Math.max(Math.max(Math.abs(dx), Math.abs(dy)), Math.abs(dz));
		float fdx = (float) dx / mx;
		float fdy = (float) dy / mx;
		float fdz = (float) dz / mx;
		float px = x1;
		float py = y1;
		float pz = z1;

		BlockPos pos = context.POS.setPos(x1, y1, z1).toImmutable();
		context.POINTS.add(pos);
		if (pos.getY() == middleY)
			context.MIDDLE.add(pos);
		else if (pos.getY() > middleY)
			context.TOP.add(pos);

		pos = context.POS.setPos(x2, y2, z2).toImmutable();
		context.POINTS.add(pos);
		if (pos.getY() == middleY)
			context.MIDDLE.add(pos);
		else if (pos.getY() > middleY)
			context.TOP.add(pos);

		for (int i = 0; i < mx; i++)
		{
			px += fdx;
			py += fdy;
			pz += fdz;

			context.POS.setPos(Math.round(px), Math.round(py), Math.round(pz));
			pos = context.POS.toImmutable();
			context.POINTS.add(pos);
			if (context.POS.getY() == middleY)
				context.MIDDLE.add(pos);
			else if (context.POS.getY() > middleY)
				context.TOP.add(pos);
		}
	}

	private static void crown(
			World world,
			BlockPos pos,
			float radius,
			Random random,
			float scale_factor,
			TreeGenContext context,
			final boolean airOnly)
	{
		scale_factor = (scale_factor - 1) * 0.25f + 1;

		final int HEIGHT_10;
		final int HEIGHT_15;
		final int HEIGHT_17;

		float rnd = nextFloat(random, 5 * scale_factor);
		HEIGHT_10 = (int) (10 * scale_factor + rnd);
		HEIGHT_15 = (int) (15 * scale_factor + rnd);
		HEIGHT_17 = (int) (17 * scale_factor + rnd);

		// 高层 BNLeaves 不随机腐烂；1.12.2 用 persistent=true 得到不腐烂的锚树树叶
		IBlockState leaves = TreeFeatureSupport.leavesState(PlantsBlocksRegister.ANCHOR_TREE_LEAVES, true);
		// 高层锚树藤默认状态为 TOP（TripleShape 枚举首项）；1.12.2 移植端默认是 BOTTOM，这里显式指定 TOP
		IBlockState vine = VinesPlantsBlocksRegister.ANCHOR_TREE_VINE.getDefaultState()
				.withProperty(BlockAnchorTreeVine.SHAPE, BlockGloomwispVine.TripleShape.TOP);

		final float halfR = radius * 0.5F;
		final float r2 = radius * radius;
		final int start = (int) Math.floor(-radius);

		for (int cy = (int) Math.floor(radius); cy >= start; cy--)
		{
			int cy2_out = cy * cy;
			float cy2_in = cy + halfR;
			cy2_in *= cy2_in;
			int py = (int) (pos.getY() + cy - halfR);
			for (int cx = start; cx <= radius; cx++)
			{
				int cx2 = cx * cx;
				int px = pos.getX() + cx;
				for (int cz = start; cz <= radius; cz++)
				{
					int cz2 = cz * cz;
					if (cx2 + cy2_out + cz2 < r2 && cx2 + cy2_in + cz2 > r2)
					{
						int pz = pos.getZ() + cz;
						context.POS.setPos(px, py, pz);
						if (airOnly ? paulevs.betternether.world.WorldUtils.isAirBlock(world, context.POS) : TreeFeatureSupport.isReplaceable(world, context.POS))
						{
							int length = TreeFeatureSupport.downRay(world, context.POS, HEIGHT_17);
							if (length < 5)
							{
								safeSet(world, context.POS, leaves);
								continue;
							}
							if (length > HEIGHT_15) length = TreeFeatureSupport.randRange(HEIGHT_10, HEIGHT_15, random);
							else if (length > HEIGHT_10) length = TreeFeatureSupport.randRange(HEIGHT_10, length, random);

							if (cz % 2 == cx % 2)
							{
								length /= 3;
							}

							if (length > 4)
							{
								for (int i = 1; i < length - 2; i++)
								{
									safeSetIfAir(world, context.POS.down(i), vine, airOnly);
								}
								safeSetIfAir(
										world,
										context.POS.down(length - 2),
										vine.withProperty(BlockAnchorTreeVine.SHAPE, BlockGloomwispVine.TripleShape.MIDDLE),
										airOnly);
								safeSetIfAir(
										world,
										context.POS.down(length - 1),
										vine.withProperty(BlockAnchorTreeVine.SHAPE, BlockGloomwispVine.TripleShape.BOTTOM),
										airOnly);
							}
							safeSet(world, context.POS, leaves);
						}
					}
				}
			}
		}
	}

	private static boolean canReplace(World world, BlockPos pos)
	{
		return TreeFeatureSupport.isNetherGround(paulevs.betternether.world.WorldUtils.getBlockState(world, pos)) || TreeFeatureSupport.isReplaceable(world, pos);
	}

	private static float nextFloat(Random random, float d)
	{
		return random.nextFloat() * d;
	}
}
