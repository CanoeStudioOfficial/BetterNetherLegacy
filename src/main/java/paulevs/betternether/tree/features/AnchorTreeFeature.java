package paulevs.betternether.tree.features;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.canoestudio.retrofuturecore.worldgen.pack.noise.Simplex;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlockBHGiantLucis;
import paulevs.betternether.blocks.BlockBHHorizontal;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.world.BNWorldGenerator;

/**
 * 高层 BetterNether 26.3 AnchorTreeFeature 的 1.12.2 忠实移植。
 * <p>
 * 锚树本身不放置树叶，树冠是树干上的巨型发光菇；世界自然生成时由
 * {@link AnchorTreeBranchFeature} 与 {@link AnchorTreeRootFeature} 作为独立特征配合。
 * 树苗生长（airOnly=true）时会在本类内部调用 {@link AnchorTreeBranchFeature} 生成垂枝树叶。
 */
public class AnchorTreeFeature
{
	/** 高层 OpenSimplexNoise(2145)，移植端使用 RetroFuture 的 Simplex。 */
	protected static final Simplex NOISE = new Simplex(new Random(2145L));
	public static final Block[] wallPlants = new Block[] {
			PlantsBlocksRegister.JUNGLE_MOSS,
			PlantsBlocksRegister.JUNGLE_MOSS,
			VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN,
			VinesPlantsBlocksRegister.WALL_MUSHROOM_RED
	};
	private static final AnchorTreeBranchFeature FOLIAGE = new AnchorTreeBranchFeature();
	/** 锚树几何按 128 格生成深度设计，只用于缩放，不限制实际高度。 */
	private static final int SHAPED_FOR_DEPTH = 128;
	/** 自然生成的树距城市建筑的最大水平影响范围：枝条端点 16 + 圆柱半径 7。 */
	private static final int CITY_CLEARANCE = 16 + 7;

	private static int toMiddle(int val)
	{
		return val + (7 - (val & 0xF));
	}

	/**
	 * 自然生成入口（使用当前维度的实际高度作为生成深度）。
	 */
	public static boolean place(World world, BlockPos pos, Random random)
	{
		return place(world, pos, random, world.getActualHeight(), new TreeGenContext());
	}

	/**
	 * 对应高层 {@code ContextFeature#place}：{@code pos} 是靠近洞顶的锚点，向下寻找地面。
	 * 高层 WriteZone/decorationBounds 在 1.12.2 中视为无界，因此不做写入范围裁剪。
	 */
	public static boolean place(World world, BlockPos pos, Random random, int MAX_HEIGHT, TreeGenContext context)
	{
		pos = new BlockPos(toMiddle(pos.getX()), pos.getY(), toMiddle(pos.getZ()));

		BlockPos down = pos.down(TreeFeatureSupport.downRay(world, pos, MAX_HEIGHT));
		if (canGenerate(pos) && !cityWithin(world, pos, CITY_CLEARANCE))
		{
			// 高层此处刻意丢弃 grow 的返回值，自然生成始终返回 true
			grow(world, pos, down, random, MAX_HEIGHT, context, false);
			return true;
		}
		return false;
	}

	/**
	 * 树苗生长入口：{@code pos} 是玩家种植的地面位置，向上生长到下一个洞顶（或该维度最高可建高度）。
	 * 对应高层 {@code GrowableFeature#grow}，不应用 {@link #toMiddle} 吸附。
	 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		// 高层 generator.getGenDepth() 在下界为 128；1.12.2 中 World#getActualHeight() 下界为 128、主世界为 256
		final int maxHeight = world.getActualHeight();
		// 对应高层 level.getMaxY()（下界 127），一直向上找到下一个洞顶，不设固定上限
		final BlockPos up = pos.up(TreeFeatureSupport.upRay(world, pos, (world.getActualHeight() - 1) - pos.getY()));
		return grow(world, up, pos, random, maxHeight, new TreeGenContext(), true);
	}

	/**
	 * 统一入口：natural=true 走自然生成（从洞顶锚点向下），natural=false 走树苗生长（从地面向上）。
	 */
	public boolean grow(World world, BlockPos pos, Random random, boolean natural)
	{
		if (natural)
		{
			return place(world, pos, random, world.getActualHeight(), new TreeGenContext());
		}
		return grow(world, pos, random);
	}

	/**
	 * 高层 {@code CityStructure#buildingsWithin} 的 1.12.2 近似实现。
	 * <p>
	 * 移植端 {@code BNWorldGenerator} 只公开了 {@link BNWorldGenerator#isInsideCity(World, BlockPos)}，
	 * 没有可直接查询建筑包围盒的接口。这里在 reach 形成的方形范围内逐方块查询，判断是否有城市建筑
	 * 与特征可能写入的范围相交（无城市管理器时该方法返回 false）。
	 */
	static boolean cityWithin(World world, BlockPos pos, int reach)
	{
		for (int x = -reach; x <= reach; x++)
		{
			for (int z = -reach; z <= reach; z++)
			{
				if (BNWorldGenerator.isInsideCity(world, pos.add(x, 0, z)))
				{
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * 树苗生长路径的树冠：在已生成的上半段树干周围挂出垂枝树叶簇。
	 * 与高层一致，先对 context.BLOCKS 做快照，因为 FOLIAGE.grow 会清空共享上下文。
	 */
	private static void growFoliage(World world, BlockPos up, BlockPos down, Random random, TreeGenContext context)
	{
		final int span = up.getY() - down.getY();
		final int minY = up.getY() - Math.max(6, span * 2 / 3);
		final List<BlockPos> canopy = new ArrayList<BlockPos>();
		for (BlockPos b : context.BLOCKS)
		{
			if (b.getY() >= minY && b.getY() <= up.getY()) canopy.add(b);
		}
		if (canopy.isEmpty()) return;
		canopy.sort((a, b) -> Integer.compare(b.getY(), a.getY()));

		final int count = clamp(span / 8, 4, 48);
		for (int i = 0; i < count; i++)
		{
			final int from = canopy.size() * i / count;
			final int to = Math.max(from + 1, canopy.size() * (i + 1) / count);
			final BlockPos on = canopy.get(from + random.nextInt(to - from));

			// 从树干方块向外走，取第一个空气位置，使叶簇贴着树干表面
			for (int attempt = 0; attempt < 4; attempt++)
			{
				final double angle = random.nextDouble() * Math.PI * 2;
				final double dx = Math.cos(angle);
				final double dz = Math.sin(angle);
				BlockPos at = null;
				for (int step = 1; step <= 10; step++)
				{
					final BlockPos probe = new BlockPos(
							on.getX() + (int) Math.round(dx * step),
							on.getY(),
							on.getZ() + (int) Math.round(dz * step));
					if (paulevs.betternether.world.WorldUtils.isAirBlock(world, probe))
					{
						at = probe;
						break;
					}
				}
				if (at == null) continue;
				FOLIAGE.grow(world, at, random, context);
				break;
			}
		}
	}

	private static boolean canGenerate(BlockPos pos)
	{
		return true;
	}

	private static boolean grow(
			World world,
			BlockPos up,
			BlockPos down,
			Random random,
			final int MAX_HEIGHT,
			TreeGenContext context,
			final boolean airOnly)
	{
		// 自然生成按维度生成深度缩放；树苗生长固定按锚树设计的比例
		final float scale_factor = airOnly ? 1.0f : MAX_HEIGHT / (float) SHAPED_FOR_DEPTH;
		int HEIGHT_64;
		int HEIGHT_45;
		int HEIGHT_90;
		final int SEGMENT_LENGTH;

		HEIGHT_64 = (int) (MAX_HEIGHT / 4.0 + nextFloat(random, 32));
		HEIGHT_45 = (int) (20 + nextFloat(random, 20 * scale_factor));
		HEIGHT_90 = (int) (MAX_HEIGHT / 2.0 + nextFloat(random, 15 * scale_factor));
		SEGMENT_LENGTH = (int) ((15 + nextFloat(random, 5 * scale_factor)) * scale_factor);

		if (up.getY() - down.getY() < 30) return false;

		// 树苗生长时把三个高度带按树干自身跨度重映射，避免矮树没有树冠
		if (airOnly)
		{
			final int base = down.getY();
			final float span = (up.getY() - base) / (float) MAX_HEIGHT;
			HEIGHT_45 = base + (int) (HEIGHT_45 * span);
			HEIGHT_64 = base + (int) (HEIGHT_64 * span);
			HEIGHT_90 = base + (int) (HEIGHT_90 * span);
		}

		int pd = TreeFeatureSupport.downRay(world, down, MAX_HEIGHT) + 1;
		for (int i = 0; i < 5; i++)
		{
			Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, down.down(pd + i)).getBlock();
			if (block == Blocks.NETHER_BRICK || block == BlocksRegister.BLOCK_NETHER_BRICK_TILE_LARGE || block == BlocksRegister.BLOCK_NETHER_BRICK_TILE_SMALL)
				return false;
		}

		final BlockPos trunkTop = lerp(down, up, 0.6);
		final BlockPos trunkBottom = lerp(down, up, 0.3);

		int count = (trunkTop.getY() - trunkBottom.getY()) / 7;
		if (count < 2) count = 2;
		List<BlockPos> blocks = line(trunkBottom, trunkTop, count, random, 2.5);

		context.BLOCKS.clear();

		count = Math.min(7, Math.max(3, (up.getY() - down.getY()) / (int) (10 * scale_factor) - 1));
		double radius = Math.min(7, Math.max(3.5, (up.getY() - down.getY()) / 15));

		drawLine(world, blocks, radius + (0.5 * scale_factor), MAX_HEIGHT, context);

		buildBigCircle(
				world,
				up,
				trunkTop,
				SEGMENT_LENGTH,
				count,
				2,
				random.nextDouble() * Math.PI * 2,
				radius,
				random,
				MAX_HEIGHT,
				context);
		buildBigCircle(
				world,
				up,
				trunkBottom,
				-SEGMENT_LENGTH,
				count,
				2,
				random.nextDouble() * Math.PI * 2,
				radius,
				random,
				MAX_HEIGHT,
				context);

		IBlockState state;
		int offset = random.nextInt(4);
		// 高层使用 decorationBounds/WriteZone 裁剪；1.12.2 无写入区域限制，去掉所有 bounds 判断
		final int mushroomChance = airOnly
				? Math.max(2, (int) (32 * scale_factor * (up.getY() - down.getY()) / (float) MAX_HEIGHT))
				: (int) (32 * scale_factor);

		for (BlockPos bpos : context.BLOCKS)
		{
			state = paulevs.betternether.world.WorldUtils.getBlockState(world, bpos);
			// 树苗生长只写空气，避免破坏玩家周围建筑；自然生成只写地狱地面或可替换方块
			if (airOnly ? !paulevs.betternether.world.WorldUtils.isAirBlock(world, bpos) : (!TreeFeatureSupport.isNetherGround(state) && !TreeFeatureSupport.isReplaceable(world, bpos)))
				continue;
			boolean blockUp = true;
			if ((blockUp = context.BLOCKS.contains(bpos.up())) && context.BLOCKS.contains(bpos.down()))
				TreeFeatureSupport.setWithoutUpdate(world, bpos, TreeFeatureSupport.log("anchor_tree"));
			else
				TreeFeatureSupport.setWithoutUpdate(world, bpos, TreeFeatureSupport.bark("anchor_tree"));

			if (bpos.getY() > HEIGHT_45 && bpos.getY() < HEIGHT_90 && (bpos.getY() & 3) == offset
					&& NOISE.get(bpos.getX() * 0.1, bpos.getY() * 0.1, bpos.getZ() * 0.1) > 0)
			{
				if (random.nextInt(mushroomChance) == 0 && !context.BLOCKS.contains(bpos.north()))
					makeMushroom(world, bpos.north(), random.nextDouble() * 3 + 1.5, airOnly);
				if (random.nextInt(mushroomChance) == 0 && !context.BLOCKS.contains(bpos.south()))
					makeMushroom(world, bpos.south(), random.nextDouble() * 3 + 1.5, airOnly);
				if (random.nextInt(mushroomChance) == 0 && !context.BLOCKS.contains(bpos.east()))
					makeMushroom(world, bpos.east(), random.nextDouble() * 3 + 1.5, airOnly);
				if (random.nextInt(mushroomChance) == 0 && !context.BLOCKS.contains(bpos.west()))
					makeMushroom(world, bpos.west(), random.nextDouble() * 3 + 1.5, airOnly);
			}

			if (bpos.getY() > HEIGHT_64)
			{
				if (!blockUp && (airOnly ? paulevs.betternether.world.WorldUtils.isAirBlock(world, bpos.up()) : TreeFeatureSupport.isReplaceable(world, bpos.up())))
				{
					TreeFeatureSupport.setWithoutUpdate(world, bpos.up(), PlantsBlocksRegister.MOSS_COVER.getDefaultState());
				}

				if (NOISE.get(bpos.getX() * 0.05, bpos.getY() * 0.05, bpos.getZ() * 0.05) > 0)
				{
					IBlockState wallState = wallPlants[random.nextInt(wallPlants.length)].getDefaultState();
					BlockPos _pos = bpos.north();
					if (random.nextInt(8) == 0 && !context.BLOCKS.contains(_pos) && paulevs.betternether.world.WorldUtils.isAirBlock(world, _pos))
						TreeFeatureSupport.setWithoutUpdate(world, _pos, wallPlantState(wallState, EnumFacing.NORTH));

					_pos = bpos.south();
					if (random.nextInt(8) == 0 && !context.BLOCKS.contains(_pos) && paulevs.betternether.world.WorldUtils.isAirBlock(world, _pos))
						TreeFeatureSupport.setWithoutUpdate(world, _pos, wallPlantState(wallState, EnumFacing.SOUTH));

					_pos = bpos.east();
					if (random.nextInt(8) == 0 && !context.BLOCKS.contains(_pos) && paulevs.betternether.world.WorldUtils.isAirBlock(world, _pos))
						TreeFeatureSupport.setWithoutUpdate(world, _pos, wallPlantState(wallState, EnumFacing.EAST));

					_pos = bpos.west();
					if (random.nextInt(8) == 0 && !context.BLOCKS.contains(_pos) && paulevs.betternether.world.WorldUtils.isAirBlock(world, _pos))
						TreeFeatureSupport.setWithoutUpdate(world, _pos, wallPlantState(wallState, EnumFacing.WEST));
				}
			}
		}

		// 只有树苗生长路径在这里补树叶簇；自然生成由生物群系中独立的 ANCHOR_TREE_BRANCH 特征负责
		if (airOnly) growFoliage(world, up, down, random, context);

		return true;
	}

	private static void buildBigCircle(
			World world,
			BlockPos seedPos,
			BlockPos pos,
			int length,
			int count,
			int iteration,
			double angle,
			double size,
			Random random,
			final int MAX_HEIGHT,
			TreeGenContext context)
	{
		if (iteration < 0) return;
		List<List<BlockPos>> lines = circleLinesEnds(
				world,
				seedPos,
				pos,
				angle,
				count,
				length,
				Math.abs(length) * 0.7,
				random,
				iteration == 0,
				MAX_HEIGHT);
		double sizeSmall = size * 0.8;
		length *= 0.8;
		angle += Math.PI * 4 / count;
		angle += random.nextDouble() * angle * 0.75;
		for (List<BlockPos> line : lines)
		{
			drawLine(world, line, size, MAX_HEIGHT, context);
			buildBigCircle(
					world,
					seedPos,
					line.get(1),
					length,
					count,
					iteration - 1,
					angle,
					sizeSmall,
					random,
					MAX_HEIGHT,
					context);
		}
	}

	private static void drawLine(
			World world,
			List<BlockPos> blocks,
			double radius,
			final int MAX_HEIGHT,
			TreeGenContext context)
	{
		for (int i = 0; i < blocks.size() - 1; i++)
		{
			BlockPos a = blocks.get(i);
			BlockPos b = blocks.get(i + 1);
			if (b.getY() < a.getY())
			{
				BlockPos c = b;
				b = a;
				a = c;
			}
			double max = b.getY() - a.getY();
			if (max < 1) max = 1;
			for (int y = a.getY(); y <= b.getY(); y++)
				cylinder(lerpCos(a, b, y, (y - a.getY()) / max), radius, 0, MAX_HEIGHT, context);
		}
	}

	private static BlockPos lerp(BlockPos start, BlockPos end, double mix)
	{
		double x = lerp(mix, start.getX(), end.getX());
		double y = lerp(mix, start.getY(), end.getY());
		double z = lerp(mix, start.getZ(), end.getZ());
		return new BlockPos((int) x, (int) y, (int) z);
	}

	private static BlockPos lerpCos(BlockPos start, BlockPos end, int y, double mix)
	{
		double v = lcos(mix);
		double x = lerp(v, start.getX(), end.getX());
		double z = lerp(v, start.getZ(), end.getZ());
		return new BlockPos((int) x, (int) y, (int) z);
	}

	private static double lcos(double mix)
	{
		return MathHelper.clamp(0.5 - Math.cos(mix * Math.PI) * 0.5, 0, 1);
	}

	private static List<BlockPos> line(BlockPos start, BlockPos end, int count, Random random, double range)
	{
		List<BlockPos> result = new ArrayList<BlockPos>(count);
		int max = count - 1;
		result.add(start);
		for (int i = 1; i < max; i++)
		{
			double delta = (double) i / max;
			double x = lerp(delta, start.getX(), end.getX()) + random.nextGaussian() * range;
			double y = lerp(delta, start.getY(), end.getY());
			double z = lerp(delta, start.getZ(), end.getZ()) + random.nextGaussian() * range;
			result.add(new BlockPos((int) x, (int) y, (int) z));
		}
		result.add(end);
		return result;
	}

	/**
	 * 收集一层水平圆盘树干方块到 {@code context.BLOCKS}。
	 * 1.12.2 无写入范围裁剪；Y 下限为 0（对应高层 level.getMinY()）。
	 */
	private static void cylinder(
			BlockPos pos,
			double radius,
			final int minY,
			final int MAX_HEIGHT,
			TreeGenContext context)
	{
		int x1 = MathHelper.floor(pos.getX() - radius);
		int z1 = MathHelper.floor(pos.getZ() - radius);
		int x2 = MathHelper.floor(pos.getX() + radius + 1);
		int z2 = MathHelper.floor(pos.getZ() + radius + 1);
		radius *= radius;

		for (int x = x1; x <= x2; x++)
		{
			int px2 = x - pos.getX();
			px2 *= px2;
			for (int z = z1; z <= z2; z++)
			{
				int pz2 = z - pos.getZ();
				pz2 *= pz2;
				if (px2 + pz2 <= radius * (NOISE.get(x * 0.5, pos.getY() * 0.5, z * 0.5) * 0.25 + 0.75) && pos.getY() > minY + 2 && pos.getY() < MAX_HEIGHT - 2)
					context.BLOCKS.add(new BlockPos(x, pos.getY(), z));
			}
		}
	}

	private static List<List<BlockPos>> circleLinesEnds(
			World world,
			BlockPos seedPos,
			BlockPos pos,
			double startAngle,
			int count,
			int length,
			double inRadius,
			Random random,
			boolean findSurface,
			final int MAX_HEIGHT)
	{
		final int MAX_DIST = 16;
		List<List<BlockPos>> result = new ArrayList<List<BlockPos>>(count);
		double angle = Math.PI * 2 / count;
		for (int i = 0; i < count; i++)
		{
			double radius = inRadius * (nextDouble(random, 0.25) + 0.8);

			double x = pos.getX() + Math.sin(startAngle) * radius;
			if (x - seedPos.getX() > MAX_DIST) x = seedPos.getX() + MAX_DIST - random.nextInt(10);
			if (x - seedPos.getX() < -MAX_DIST) x = seedPos.getX() - MAX_DIST + random.nextInt(10);

			double z = pos.getZ() + Math.cos(startAngle) * radius;
			if (z - seedPos.getZ() > MAX_DIST) z = seedPos.getZ() + MAX_DIST - random.nextInt(10);
			if (z - seedPos.getZ() < -MAX_DIST) z = seedPos.getZ() - MAX_DIST + random.nextInt(10);

			BlockPos end = new BlockPos(
					(int) x,
					(int) (pos.getY() + length + length * random.nextDouble() * 0.5),
					(int) z);
			List<BlockPos> elem = new ArrayList<BlockPos>(2);
			elem.add(pos);
			elem.add(end);
			result.add(elem);

			if (findSurface && end.getY() > 2 && end.getY() < MAX_HEIGHT - 2)
			{
				int dist = length < 0
						? -TreeFeatureSupport.downRay(world, end, Math.abs(length * 2))
						: TreeFeatureSupport.upRay(world, end, Math.abs(length * 2));
				if (dist > 0)
				{
					if (Math.abs(seedPos.getX() - x) > MAX_DIST || Math.abs(seedPos.getZ() - z) > MAX_DIST) radius = 2;
					result.addAll(circleLinesEnds(
							world,
							seedPos,
							end,
							nextFloat(random, 360),
							radius < 5 ? 1 : (count % 2 + 1),
							dist,
							radius / 2,
							random,
							findSurface,
							MAX_HEIGHT));
				}
			}

			startAngle += angle;
		}
		return result;
	}

	/**
	 * 放置一个圆形巨型发光菇（GIANT_LUCIS）。
	 * 高层 BoundingBox 在 1.12.2 中无界，因此去掉 bounds 参数与检查。
	 */
	protected static void makeMushroom(World world, BlockPos pos, double radius, boolean airOnly)
	{
		if (airOnly ? !paulevs.betternether.world.WorldUtils.isAirBlock(world, pos) : !TreeFeatureSupport.isReplaceable(world, pos)) return;

		int x1 = MathHelper.floor(pos.getX() - radius);
		int z1 = MathHelper.floor(pos.getZ() - radius);
		int x2 = MathHelper.floor(pos.getX() + radius + 1);
		int z2 = MathHelper.floor(pos.getZ() + radius + 1);
		radius *= radius;

		List<BlockPos> placed = new ArrayList<BlockPos>((int) (radius * 4));
		for (int x = x1; x <= x2; x++)
		{
			int px2 = x - pos.getX();
			px2 *= px2;
			for (int z = z1; z <= z2; z++)
			{
				int pz2 = z - pos.getZ();
				pz2 *= pz2;
				if (px2 + pz2 <= radius)
				{
					BlockPos p = new BlockPos(x, pos.getY(), z);
					if (airOnly ? paulevs.betternether.world.WorldUtils.isAirBlock(world, p) : TreeFeatureSupport.isReplaceable(world, p))
					{
						placed.add(p);
					}
				}
			}
		}

		for (BlockPos p : placed)
		{
			boolean north = paulevs.betternether.world.WorldUtils.getBlockState(world, p.north()).getBlock() != VinesPlantsBlocksRegister.GIANT_LUCIS;
			boolean south = paulevs.betternether.world.WorldUtils.getBlockState(world, p.south()).getBlock() != VinesPlantsBlocksRegister.GIANT_LUCIS;
			boolean east = paulevs.betternether.world.WorldUtils.getBlockState(world, p.east()).getBlock() != VinesPlantsBlocksRegister.GIANT_LUCIS;
			boolean west = paulevs.betternether.world.WorldUtils.getBlockState(world, p.west()).getBlock() != VinesPlantsBlocksRegister.GIANT_LUCIS;
			IBlockState state = VinesPlantsBlocksRegister.GIANT_LUCIS.getDefaultState();
			// 高层 HugeMushroomBlock 只写四个水平连接属性，UP/DOWN 保持默认 true
			TreeFeatureSupport.setWithoutUpdate(world, p, state
					.withProperty(BlockBHGiantLucis.NORTH, north)
					.withProperty(BlockBHGiantLucis.SOUTH, south)
					.withProperty(BlockBHGiantLucis.EAST, east)
					.withProperty(BlockBHGiantLucis.WEST, west));
		}
	}

	/**
	 * 写入墙生植物朝向。高层 JUNGLE_MOSS 与墙菇都有 FACING；
	 * 1.12.2 移植端 JUNGLE_MOSS 是无朝向草丛，只在方块确实拥有 FACING 时写入。
	 */
	static IBlockState wallPlantState(IBlockState state, EnumFacing facing)
	{
		if (state.getPropertyKeys().contains(BlockBHHorizontal.FACING))
		{
			return state.withProperty(BlockBHHorizontal.FACING, facing);
		}
		return state;
	}

	private static int clamp(int value, int min, int max)
	{
		return value < min ? min : (value > max ? max : value);
	}

	private static double lerp(double delta, double start, double end)
	{
		return start + delta * (end - start);
	}

	private static float nextFloat(Random random, float d)
	{
		return random.nextFloat() * d;
	}

	private static double nextDouble(Random random, double d)
	{
		return random.nextDouble() * d;
	}
}
