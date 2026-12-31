package paulevs.betternether.tree.features;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlockAnchorTreeVine;
import paulevs.betternether.blocks.BlockGloomwispVine;
import paulevs.betternether.blocks.BlockLucisMushroom;
import paulevs.betternether.blocks.BlockLucisSpore;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.blocks.WoodsBlocksRegister;

/**
 * 高层 BetterNether 26.3 AnchorTreeRootFeature 的 1.12.2 忠实移植。
 * <p>
 * 从洞顶向下弯曲的锚树根：抛物线形根须、巨型发光菇、垂藤、墙生植物，
 * 并在根须上随机长出小发光菇（高层 LucisFeature 的 grow 逻辑已内嵌到本类）。
 */
public class AnchorTreeRootFeature
{
	/**
	 * 自然生成入口（使用当前维度实际高度作为生成深度）。
	 */
	public static boolean place(World world, BlockPos pos, Random random)
	{
		return place(world, pos, random, world.getActualHeight(), new TreeGenContext());
	}

	/**
	 * 对应高层 {@code ContextFeature#place}：pos 为洞顶附近的锚点。
	 * 高层 decorationBounds 在 1.12.2 中无界，去掉 bounds 裁剪。
	 */
	public static boolean place(World world, BlockPos pos, Random random, int MAX_HEIGHT, TreeGenContext context)
	{
		if (pos.getY() < MAX_HEIGHT * 0.75) return false;
		// 高层用 CityStructure.buildingsWithin(world, pos, 15) 避让城市建筑
		if (AnchorTreeFeature.cityWithin(world, pos, 15)) return false;

		double angle = random.nextDouble() * Math.PI * 2;
		double dx = Math.sin(angle);
		double dz = Math.cos(angle);
		double size = TreeFeatureSupport.randRange(10, 25, random) * 0.5;
		int count = MathHelper.floor(size * 2);
		if (count < 3) count = 3;
		if ((count & 1) == 0) count++;
		context.POS.setPos(pos.getX() - dx * size, pos.getY() + 10, pos.getZ() - dz * size);
		BlockPos start = context.POS.up(TreeFeatureSupport.upRay(world, context.POS, (int) (MAX_HEIGHT * 0.75)));
		if (start.getY() < pos.getY()) start = context.POS.setPos(start).add(0, 10, 0).toImmutable();
		context.POS.setPos(pos.getX() + dx * size, pos.getY() + 10, pos.getZ() + dz * size);
		BlockPos end = context.POS.up(TreeFeatureSupport.upRay(world, context.POS, (int) (MAX_HEIGHT * 0.75)));
		if (end.getY() < pos.getY()) end = context.POS.setPos(end).add(0, 10, 0).toImmutable();
		List<BlockPos> blocks = lineParable(start, end, count, random, 0.2);

		context.BLOCKS.clear();
		buildLine(blocks, 1.3 + random.nextDouble(), context);

		IBlockState state;
		// 高层锚树藤默认状态为 TOP；1.12.2 移植端默认是 BOTTOM，这里显式指定 TOP
		IBlockState vine = VinesPlantsBlocksRegister.ANCHOR_TREE_VINE.getDefaultState()
				.withProperty(BlockAnchorTreeVine.SHAPE, BlockGloomwispVine.TripleShape.TOP);
		final int minBuildHeight = 1; // 高层 world.getMinY() + 1，下界为 1
		for (BlockPos bpos : context.BLOCKS)
		{
			// 高层 blockBox 在 1.12.2 中无界，原本被注释掉的 blockBox.contains 检查同样不启用
			if (bpos.getY() < minBuildHeight || bpos.getY() > MAX_HEIGHT - 2) continue;
			if (!TreeFeatureSupport.isNetherGround(state = paulevs.betternether.world.WorldUtils.getBlockState(world, bpos)) && !canReplace(world, bpos)) continue;
			boolean blockUp;
			boolean blockDown = true;
			if ((blockUp = context.BLOCKS.contains(bpos.up())) && (blockDown = context.BLOCKS.contains(bpos.down())))
				TreeFeatureSupport.setWithoutUpdate(world, bpos, TreeFeatureSupport.log("anchor_tree"));
			else
				TreeFeatureSupport.setWithoutUpdate(world, bpos, TreeFeatureSupport.bark("anchor_tree"));

			if (!blockUp && TreeFeatureSupport.isReplaceable(world, bpos.up()))
			{
				TreeFeatureSupport.setWithoutUpdate(world, bpos.up(), PlantsBlocksRegister.MOSS_COVER.getDefaultState());
			}

			if ((bpos.getY() & 3) == 0 && AnchorTreeFeature.NOISE.get(
					bpos.getX() * 0.1,
					bpos.getY() * 0.1,
					bpos.getZ() * 0.1) > 0)
			{
				if (random.nextInt(32) == 0 && !context.BLOCKS.contains(bpos.north()))
				{
					if (random.nextBoolean())
						AnchorTreeFeature.makeMushroom(world, bpos.north(), random.nextDouble() + 1.5, false);
					else
						lucisGrow(world, bpos, random, false);
				}
				if (random.nextInt(32) == 0 && !context.BLOCKS.contains(bpos.south()))
				{
					if (random.nextBoolean())
						AnchorTreeFeature.makeMushroom(world, bpos.south(), random.nextDouble() + 1.5, false);
					else
						lucisGrow(world, bpos, random, false);
				}
				if (random.nextInt(32) == 0 && !context.BLOCKS.contains(bpos.east()))
				{
					if (random.nextBoolean())
						AnchorTreeFeature.makeMushroom(world, bpos.east(), random.nextDouble() + 1.5, false);
					else
						lucisGrow(world, bpos, random, false);
				}
				if (random.nextInt(32) == 0 && !context.BLOCKS.contains(bpos.west()))
				{
					if (random.nextBoolean())
						AnchorTreeFeature.makeMushroom(world, bpos.west(), random.nextDouble() + 1.5, false);
					else
						lucisGrow(world, bpos, random, false);
				}
			}

			IBlockState wallState = AnchorTreeFeature.wallPlants[random.nextInt(AnchorTreeFeature.wallPlants.length)].getDefaultState();
			BlockPos _pos = bpos.north();
			if (random.nextInt(8) == 0 && !context.BLOCKS.contains(_pos) && paulevs.betternether.world.WorldUtils.isAirBlock(world, _pos))
				TreeFeatureSupport.setWithUpdate(world, _pos, AnchorTreeFeature.wallPlantState(wallState, EnumFacing.NORTH));

			_pos = bpos.south();
			if (random.nextInt(8) == 0 && !context.BLOCKS.contains(_pos) && paulevs.betternether.world.WorldUtils.isAirBlock(world, _pos))
				TreeFeatureSupport.setWithUpdate(world, _pos, AnchorTreeFeature.wallPlantState(wallState, EnumFacing.SOUTH));

			_pos = bpos.east();
			if (random.nextInt(8) == 0 && !context.BLOCKS.contains(_pos) && paulevs.betternether.world.WorldUtils.isAirBlock(world, _pos))
				TreeFeatureSupport.setWithUpdate(world, _pos, AnchorTreeFeature.wallPlantState(wallState, EnumFacing.EAST));

			_pos = bpos.west();
			if (random.nextInt(8) == 0 && !context.BLOCKS.contains(_pos) && paulevs.betternether.world.WorldUtils.isAirBlock(world, _pos))
				TreeFeatureSupport.setWithUpdate(world, _pos, AnchorTreeFeature.wallPlantState(wallState, EnumFacing.WEST));

			if (blockUp && !blockDown && random.nextInt(16) == 0)
			{
				bpos = bpos.down();
				int length = TreeFeatureSupport.downRay(world, bpos, 17);
				if (length > 4)
				{
					length = TreeFeatureSupport.randRange(3, length, random);
					for (int i = 0; i < length - 2; i++)
					{
						TreeFeatureSupport.setWithoutUpdate(world, bpos.down(i), vine);
					}
					TreeFeatureSupport.setWithoutUpdate(
							world,
							bpos.down(length - 2),
							vine.withProperty(BlockAnchorTreeVine.SHAPE, BlockGloomwispVine.TripleShape.MIDDLE));
					TreeFeatureSupport.setWithoutUpdate(
							world,
							bpos.down(length - 1),
							vine.withProperty(BlockAnchorTreeVine.SHAPE, BlockGloomwispVine.TripleShape.BOTTOM));
				}
			}
		}

		return true;
	}

	/**
	 * 高层 AnchorTreeRootFeature 未实现 GrowableFeature；这里按自然生成入口提供统一的 grow 方法。
	 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		return place(world, pos, random, world.getActualHeight(), new TreeGenContext());
	}

	private static boolean canReplace(World world, BlockPos pos)
	{
		IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
		Block block = state.getBlock();
		return TreeFeatureSupport.isReplaceable(world, pos)
				|| block == VinesPlantsBlocksRegister.GIANT_LUCIS
				|| block == BlocksRegister.BLOCK_LUCIS_MUSHROOM
				|| block == PlantsBlocksRegister.JUNGLE_MOSS
				|| block == VinesPlantsBlocksRegister.WALL_MUSHROOM_BROWN
				|| block == VinesPlantsBlocksRegister.WALL_MUSHROOM_RED;
	}

	private static void buildLine(List<BlockPos> blocks, double radius, TreeGenContext context)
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
			int count = (int) Math.ceil(Math.sqrt(b.distanceSq(a)));
			for (int j = 0; j < count; j++)
				sphere(lerpCos(a, b, (double) j / count), radius, context);
		}
	}

	private static BlockPos lerpCos(BlockPos start, BlockPos end, double mix)
	{
		double v = lcos(mix);
		double x = lerp(v, start.getX(), end.getX());
		double y = lerp(v, start.getY(), end.getY());
		double z = lerp(v, start.getZ(), end.getZ());
		return new BlockPos((int) x, (int) y, (int) z);
	}

	private static double lcos(double mix)
	{
		return MathHelper.clamp(0.5 - Math.cos(mix * Math.PI) * 0.5, 0, 1);
	}

	private static List<BlockPos> lineParable(BlockPos start, BlockPos end, int count, Random random, double range)
	{
		List<BlockPos> result = new ArrayList<BlockPos>(count);
		int max = count - 1;
		int middle = count / 2;
		result.add(start);
		double size = Math.sqrt(start.distanceSq(end)) * 0.8;
		for (int i = 1; i < max; i++)
		{
			double offset = (double) (i - middle) / middle;
			offset = 1 - offset * offset;
			double delta = (double) i / max;
			double x = lerp(delta, start.getX(), end.getX()) + random.nextGaussian() * range;
			double y = lerp(delta, start.getY(), end.getY()) - offset * size;
			double z = lerp(delta, start.getZ(), end.getZ()) + random.nextGaussian() * range;
			result.add(new BlockPos((int) x, (int) y, (int) z));
		}
		result.add(end);
		return result;
	}

	private static void sphere(BlockPos pos, double radius, TreeGenContext context)
	{
		int x1 = MathHelper.floor(pos.getX() - radius);
		int y1 = MathHelper.floor(pos.getY() - radius);
		int z1 = MathHelper.floor(pos.getZ() - radius);
		int x2 = MathHelper.floor(pos.getX() + radius + 1);
		int y2 = MathHelper.floor(pos.getY() + radius + 1);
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
				for (int y = y1; y <= y2; y++)
				{
					int py2 = y - pos.getY();
					py2 *= py2;
					if (px2 + pz2 + py2 <= radius) context.BLOCKS.add(new BlockPos(x, y, z));
				}
			}
		}
	}

	/**
	 * 高层 LucisFeature#grow 的 1.12.2 移植（本类只使用 force=false 路径）。
	 */
	private static boolean lucisGrow(World world, BlockPos pos, Random random, boolean force)
	{
		if (force || canLucisGenerate(world, pos))
		{
			IBlockState center = BlocksRegister.BLOCK_LUCIS_MUSHROOM.getDefaultState()
					.withProperty(BlockLucisMushroom.SHAPE, BlockLucisMushroom.EnumShape.CENTER);
			IBlockState side = BlocksRegister.BLOCK_LUCIS_MUSHROOM.getDefaultState()
					.withProperty(BlockLucisMushroom.SHAPE, BlockLucisMushroom.EnumShape.SIDE);
			IBlockState corner = BlocksRegister.BLOCK_LUCIS_MUSHROOM.getDefaultState()
					.withProperty(BlockLucisMushroom.SHAPE, BlockLucisMushroom.EnumShape.CORNER);

			if (random.nextInt(3) == 0)
			{
				if (canLucisReplace(world, pos))
					TreeFeatureSupport.setWithUpdate(world, pos, center);
				if (canLucisReplace(world, pos.north()))
					TreeFeatureSupport.setWithUpdate(world, pos.north(), side.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.NORTH));
				if (canLucisReplace(world, pos.south()))
					TreeFeatureSupport.setWithUpdate(world, pos.south(), side.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.SOUTH));
				if (canLucisReplace(world, pos.east()))
					TreeFeatureSupport.setWithUpdate(world, pos.east(), side.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.EAST));
				if (canLucisReplace(world, pos.west()))
					TreeFeatureSupport.setWithUpdate(world, pos.west(), side.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.WEST));

				if (canLucisReplace(world, pos.north().east()))
					TreeFeatureSupport.setWithUpdate(world, pos.north().east(), corner.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.SOUTH));
				if (canLucisReplace(world, pos.north().west()))
					TreeFeatureSupport.setWithUpdate(world, pos.north().west(), corner.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.EAST));
				if (canLucisReplace(world, pos.south().east()))
					TreeFeatureSupport.setWithUpdate(world, pos.south().east(), corner.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.WEST));
				if (canLucisReplace(world, pos.south().west()))
					TreeFeatureSupport.setWithUpdate(world, pos.south().west(), corner.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.NORTH));
			}
			else
			{
				IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
				if (state.getBlock() == BlocksRegister.BLOCK_LUCIS_SPORE)
				{
					EnumFacing facing = state.getValue(BlockLucisSpore.FACING);
					if (facing == EnumFacing.SOUTH) pos = pos.north();
					else if (facing == EnumFacing.WEST) pos = pos.east();
				}
				else
				{
					if (!paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.north()))
					{
						pos = pos.north();
					}
					else if (!paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.east()))
					{
						pos = pos.east();
					}
				}

				if (canLucisReplace(world, pos))
					TreeFeatureSupport.setWithUpdate(world, pos, corner.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.SOUTH));
				if (canLucisReplace(world, pos.west()))
					TreeFeatureSupport.setWithUpdate(world, pos.west(), corner.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.EAST));
				if (canLucisReplace(world, pos.south()))
					TreeFeatureSupport.setWithUpdate(world, pos.south(), corner.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.WEST));
				if (canLucisReplace(world, pos.south().west()))
					TreeFeatureSupport.setWithUpdate(world, pos.south().west(), corner.withProperty(BlockLucisMushroom.FACING, BlockLucisMushroom.EnumDir.NORTH));
			}
			return true;
		}
		return false;
	}

	private static boolean canLucisReplace(World world, BlockPos pos)
	{
		IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
		return state.getBlock() == BlocksRegister.BLOCK_LUCIS_SPORE || TreeFeatureSupport.isReplaceable(world, pos);
	}

	private static boolean canLucisGenerate(World world, BlockPos pos)
	{
		for (EnumFacing dir : TreeFeatureSupport.HORIZONTAL)
		{
			IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.offset(dir));
			if (isNetherrack(state) || isAnchorTreeLog(state.getBlock()))
			{
				return true;
			}
		}
		return false;
	}

	private static boolean isNetherrack(IBlockState state)
	{
		Block block = state.getBlock();
		if (block == Blocks.NETHERRACK) return true;
		String id = block.getRegistryName() == null ? "" : block.getRegistryName().toString();
		return id.equals("retrofuturenetherupdate:netherrack");
	}

	private static boolean isAnchorTreeLog(Block block)
	{
		Block log = TreeFeatureSupport.block("anchor_tree_log");
		Block bark = TreeFeatureSupport.block("anchor_tree_bark");
		return block != net.minecraft.init.Blocks.AIR && (block == log || block == bark);
	}

	private static double lerp(double delta, double start, double end)
	{
		return start + delta * (end - start);
	}
}
