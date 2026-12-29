package paulevs.betternether.tree.features;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.BlockBHHorizontal;
import paulevs.betternether.blocks.BlockWillowBranch;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.blocks.WoodsBlocksRegister;
import paulevs.betternether.tree.features.configs.NaturalTreeConfiguration;

/**
 * 高版本 OldWillowTree 的 1.12.2 移植：大型老柳树（弯曲主枝、球形树冠、垂藤与墙面植物）。
 * 高版本的 NonOverlappingFeature / GrowableFeature / WriteZone / BoundingBox 在 1.12.2 中不存在；
 * 这里保留全部随机调用顺序、曲线坐标与判定条件，仅去掉写入区域裁剪（1.12.2 无写入范围限制）。
 */
public class OldWillowTree
{
	/** 高版本 BlockStalagnateSeed.MAX_SEARCH_LENGTH（1.12 端口无此常量，按高版本数值保留）。 */
	private static final int MAX_SEARCH_LENGTH = 25;

	/** 树冠在水平方向被压扁的系数。 */
	private static final float CROWN_SQUASH = 0.70710678F;

	private static final float PI2 = (float) (Math.PI * 2);
	private static final float[] CURVE_X = new float[] { 9F, 7F, 1.5F, 0.5F, 3F, 7F };
	private static final float[] CURVE_Y = new float[] { 20F, 17F, 12F, 4F, 0F, -2F };

	public final NaturalTreeConfiguration config;

	public OldWillowTree()
	{
		this(NaturalTreeConfiguration.naturalLarge());
	}

	public OldWillowTree(NaturalTreeConfiguration config)
	{
		this.config = config;
	}

	/** 高版本 GrowableFeature#grow：玩家种植（natural=false，仅填充空气）。 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		return grow(world, pos, random, false);
	}

	/** 按配置调用的入口。 */
	public boolean grow(World world, BlockPos pos, Random random, NaturalTreeConfiguration config)
	{
		return grow(world, pos, random, config.natural);
	}

	/** 自然生成（natural=true）与玩家种植（natural=false）的统一实现。 */
	public boolean grow(World world, BlockPos pos, Random random, boolean natural)
	{
		final TreeGenContext context = new TreeGenContext();
		context.BLOCKS.clear();

		// natural=false 时只允许替换空气，natural=true 时允许替换地面与可替换方块。
		final boolean airOnly = !natural;

		paulevs.betternether.world.WorldUtils.setBlockState(world, pos, net.minecraft.init.Blocks.AIR.getDefaultState());
		float scale = TreeFeatureSupport.randRange(0.7F, 1.3F, random);
		int minCount = scale < 1 ? 3 : 4;
		int maxCount = scale < 1 ? 5 : 7;
		int count = TreeFeatureSupport.randRange(minCount, maxCount, random);
		for (int n = 0; n < count; n++)
		{
			float branchSize = TreeFeatureSupport.randRange(0.5F, 1F, random) * scale;
			float angle = n * PI2 / count;
			float radius = CURVE_X[0] * branchSize;
			int x1 = Math.round(pos.getX() + radius * (float) Math.cos(angle)
					+ TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);
			int y1 = Math.round(pos.getY() + CURVE_Y[0] * branchSize
					+ TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);
			int z1 = Math.round(pos.getZ() + radius * (float) Math.sin(angle)
					+ TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);
			float crownR = 10 * branchSize;
			if (crownR < 1.5F) crownR = 1.5F;
			// 高版本 WriteZone 在 1.12.2 中恒为无界：fitRadius 原样返回请求半径，树冠不会被缩小。
			final float fittedR = crownR * CROWN_SQUASH;
			if (fittedR >= 0)
			{
				crownR = Math.min(crownR, fittedR / CROWN_SQUASH);
				crown(world, new BlockPos(x1, y1 + 1, z1), crownR, random, airOnly);
			}

			boolean generate = true;
			for (int i = 1; i < CURVE_X.length && generate; i++)
			{
				radius = CURVE_X[i] * branchSize;
				int x2 = Math.round(pos.getX() + radius * (float) Math.cos(angle)
						+ TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);
				int y2 = Math.round(pos.getY() + CURVE_Y[i] * branchSize + (CURVE_Y[i] > 0
						? TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize
						: 0));
				int z2 = Math.round(pos.getZ() + radius * (float) Math.sin(angle)
						+ TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);

				if (CURVE_Y[i] <= 0)
				{
					if (!isGround(paulevs.betternether.world.WorldUtils.getBlockState(world, context.POS.setPos(x2, y2, z2))))
					{
						boolean noGround = true;
						for (int d = 1; d < 3; d++)
						{
							if (isGround(paulevs.betternether.world.WorldUtils.getBlockState(world, context.POS.setPos(x2, y2 - d, z2))))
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

				line(world, x1, y1, z1, x2, y2, z2, pos.getY(), context);
				x1 = x2;
				y1 = y2;
				z1 = z2;
			}
		}

		final Block[] wallPlants = wallPlants();
		IBlockState state;

		for (BlockPos bpos : context.BLOCKS)
		{
			state = paulevs.betternether.world.WorldUtils.getBlockState(world, bpos);
			if (airOnly ? paulevs.betternether.world.WorldUtils.isAirBlock(world, bpos) : (TreeFeatureSupport.isNetherGround(state) || TreeFeatureSupport.isReplaceable(world, bpos)))
			{
				if (!context.BLOCKS.contains(bpos.up()) || !context.BLOCKS.contains(bpos.down()))
					TreeFeatureSupport.setWithUpdate(world, bpos, TreeFeatureSupport.bark("willow"));
				else
					TreeFeatureSupport.setWithUpdate(world, bpos, TreeFeatureSupport.log("willow"));

				if (random.nextInt(8) == 0)
				{
					state = wallPlants[random.nextInt(wallPlants.length)].getDefaultState();
					for (EnumFacing side : TreeFeatureSupport.HORIZONTAL)
					{
						// 每个方向都消耗一次随机数，保持随机序列与高版本一致。
						if (random.nextInt(8) != 0) continue;
						final BlockPos sidePos = bpos.offset(side);
						if (context.BLOCKS.contains(sidePos) || !paulevs.betternether.world.WorldUtils.isAirBlock(world, sidePos)) continue;
						IBlockState placed = state.getBlock() instanceof BlockBHHorizontal
								? state.withProperty(BlockBHHorizontal.FACING, side)
								: state;
						TreeFeatureSupport.setWithUpdate(world, sidePos, placed);
					}
				}
			}
		}

		context.BLOCKS.clear();

		return true;
	}

	/** 高版本 NonOverlappingFeature#place：向上射线达到 25 格才尝试生成，并检查周围没有鲁贝斯树。 */
	public boolean place(World world, BlockPos pos, Random random, int maxHeight)
	{
		int length = TreeFeatureSupport.upRay(world, pos, MAX_SEARCH_LENGTH + 2);
		if (length >= MAX_SEARCH_LENGTH)
		{
			if (isGround(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down())) && noObjNear(world, pos, config))
				return grow(world, pos, random, config.natural);
		}
		return false;
	}

	protected boolean isStructure(IBlockState state)
	{
		WoodsBlocksRegister.WoodBundle bundle = TreeFeatureSupport.wood("rubeus");
		return bundle != null && bundle.log != null && state.getBlock() == bundle.log;
	}

	protected boolean isGround(IBlockState state)
	{
		return TreeFeatureSupport.isNetherGround(state);
	}

	private boolean noObjNear(World world, BlockPos pos, NaturalTreeConfiguration config)
	{
		final BlockPos.MutableBlockPos POS = new BlockPos.MutableBlockPos();

		int x1 = pos.getX() - config.distance;
		int z1 = pos.getZ() - config.distance;
		int x2 = pos.getX() + config.distance;
		int z2 = pos.getZ() + config.distance;
		for (int x = x1; x <= x2; x++)
		{
			for (int z = z1; z <= z2; z++)
			{
				POS.setPos(x, pos.getY(), z);
				if (isInside(x - pos.getX(), z - pos.getZ(), config) && isStructure(paulevs.betternether.world.WorldUtils.getBlockState(world, POS)))
					return false;
			}
		}
		return true;
	}

	private boolean isInside(int x, int z, NaturalTreeConfiguration config)
	{
		return (Math.abs(x) + Math.abs(z)) <= config.manDist;
	}

	/** 高版本 wallPlants：wall_moss、wall_moss、wall_mushroom_brown、wall_mushroom_red。 */
	private static Block[] wallPlants()
	{
		final Block moss = TreeFeatureSupport.block("wall_moss");
		return new Block[] {
				moss,
				moss,
				TreeFeatureSupport.block("wall_mushroom_brown"),
				TreeFeatureSupport.block("wall_mushroom_red")
		};
	}

	private void line(World world, int x1, int y1, int z1, int x2, int y2, int z2, int startY, TreeGenContext context)
	{
		final BlockPos.MutableBlockPos POS = new BlockPos.MutableBlockPos();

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

		BlockPos pos = new BlockPos(x1, y1, z1);
		context.BLOCKS.add(pos);

		pos = new BlockPos(x2, y2, z2);
		context.BLOCKS.add(pos);

		for (int i = 0; i < mx; i++)
		{
			px += fdx;
			py += fdy;
			pz += fdz;

			POS.setPos(Math.round(px), Math.round(py), Math.round(pz));
			double delta = POS.getY() - startY;
			sphere(POS, clamp(2.3 - Math.abs(delta) * (delta > 0 ? 0.1 : 0.3), 0.5, 2.3), context);
		}
	}

	private void sphere(BlockPos pos, double radius, TreeGenContext context)
	{
		int x1 = floor(pos.getX() - radius);
		int y1 = floor(pos.getY() - radius);
		int z1 = floor(pos.getZ() - radius);
		int x2 = floor(pos.getX() + radius + 1);
		int y2 = floor(pos.getY() + radius + 1);
		int z2 = floor(pos.getZ() + radius + 1);
		radius *= radius;

		for (int x = x1; x <= x2; x++)
		{
			int px2 = x - pos.getX();
			px2 *= px2;
			for (int z = z1; z <= z2; z++)
			{
				int pz2 = z - pos.getZ();
				pz2 *= pz2;
				for (int y = y1; y <= y2; y++)
				{
					int py2 = y - pos.getY();
					py2 *= py2;
					if (px2 + pz2 + py2 <= radius) context.BLOCKS.add(new BlockPos(x, y, z));
				}
			}
		}
	}

	/** 高版本 MHelper.floor(double)：负数直接截断到更小整数，整数边界上与 Math.floor 不同。 */
	private static int floor(double x)
	{
		return x < 0 ? (int) (x - 1) : (int) x;
	}

	/** 高版本 Mth.clamp(double, double, double)；1.12.2 的 MathHelper 没有 double 重载。 */
	private static double clamp(double num, double min, double max)
	{
		return num < min ? min : (num > max ? max : num);
	}

	private void crown(World world, BlockPos pos, float radius, Random random, boolean airOnly)
	{
		final BlockPos.MutableBlockPos POS = new BlockPos.MutableBlockPos();

		IBlockState leaves = TreeFeatureSupport.leavesState(PlantsBlocksRegister.WILLOW_LEAVES, false);
		IBlockState vine = VinesPlantsBlocksRegister.WILLOW_BRANCH.getDefaultState();
		float halfR = radius * 0.5F;
		float r2 = radius * radius;
		int start = (int) Math.floor(-radius);
		for (int cy = start; cy <= radius; cy++)
		{
			int cy2_out = cy * cy;
			float cy2_in = cy + halfR;
			cy2_in *= cy2_in;
			final int py = (int) (pos.getY() + cy - halfR);
			for (int cx = start; cx <= radius; cx++)
			{
				int cx2 = cx * cx * 2;
				for (int cz = start; cz <= radius; cz++)
				{
					int cz2 = cz * cz * 2;
					if (cx2 + cy2_out + cz2 < r2 && cx2 + cy2_in + cz2 > r2)
					{
						POS.setPos(pos.getX() + cx, py, pos.getZ() + cz);
						if (airOnly ? paulevs.betternether.world.WorldUtils.isAirBlock(world, POS) : TreeFeatureSupport.isReplaceable(world, POS))
						{
							if (airOnly) TreeFeatureSupport.setWithUpdate(world, POS, leaves);
							if (random.nextBoolean())
							{
								int length = TreeFeatureSupport.downRay(world, POS, 12);
								if (length >= 3)
								{
									length = TreeFeatureSupport.randRange(3, length, random);
									for (int i = 1; i < length - 1; i++)
									{
										TreeFeatureSupport.setWithUpdate(world, POS.down(i), vine);
									}
									TreeFeatureSupport.setWithUpdate(
											world,
											POS.down(length - 1),
											vine.withProperty(BlockWillowBranch.SHAPE, BlockWillowBranch.WillowBranchShape.END)
									);
								}
							}
							else if (random.nextBoolean() && (airOnly
									? paulevs.betternether.world.WorldUtils.isAirBlock(world, POS.down())
									: TreeFeatureSupport.isReplaceable(world, POS.down())))
							{
								TreeFeatureSupport.setWithUpdate(world, POS.down(), leaves);
							}
							if (!airOnly) TreeFeatureSupport.setWithUpdate(world, POS, leaves);
						}
					}
				}
			}
		}
	}
}
