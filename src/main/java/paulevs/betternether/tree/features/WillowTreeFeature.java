package paulevs.betternether.tree.features;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.BlockGloomwispVine;
import paulevs.betternether.blocks.BlockWillowBranch;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;

/**
 * 高版本 WillowTreeFeature 的 1.12.2 移植：细长柳树干、四条主枝、递归枝叶与垂藤。
 */
public class WillowTreeFeature
{
	/** 高版本 HorizontalDirectionalBlock.FACING 的四个水平朝向。 */
	private static final EnumFacing[] HOR = TreeFeatureSupport.HORIZONTAL;

	/** 高版本 ContextFeature#place：只接受下界地面。 */
	public boolean place(World world, BlockPos pos, Random random, int maxHeight)
	{
		if (!TreeFeatureSupport.isNetherGround(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down())))
			return false;
		return grow(world, pos, random);
	}

	/** 高版本 GrowableFeature#grow。 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		int h2 = 5 + random.nextInt(3);

		int mh = TreeFeatureSupport.upRay(world, pos.up(), h2);
		if (mh < 5)
			return false;

		h2 = Math.min(h2, mh);

		final IBlockState trunkBottom = TreeFeatureSupport.willowTrunk(BlockGloomwispVine.TripleShape.BOTTOM);
		final IBlockState trunkMiddle = TreeFeatureSupport.willowTrunk(BlockGloomwispVine.TripleShape.MIDDLE);
		final IBlockState trunkTop = TreeFeatureSupport.willowTrunk(BlockGloomwispVine.TripleShape.TOP);
		TreeFeatureSupport.setWithUpdate(world, pos, trunkBottom);
		for (int h = 1; h < h2; h++)
			if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(h)))
				TreeFeatureSupport.setWithUpdate(world, pos.up(h), trunkMiddle);
		if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(h2)))
			TreeFeatureSupport.setWithUpdate(world, pos.up(h2), trunkTop);

		for (int i = 0; i < 4; i++)
			branch(world, pos.up(h2).offset(HOR[i]), 3 + random.nextInt(2), random, HOR[i], pos.up(h2), 0);

		TreeFeatureSupport.setWithUpdate(world, pos.up(h2 + 1), leaves());
		for (int i = 0; i < 4; i++)
			TreeFeatureSupport.setWithUpdate(world, pos.up(h2 + 1).offset(HOR[i]), leaves());

		return true;
	}

	/** 高版本带 PERSISTENT=true 的柳叶状态（1.12 叶片无 FACING 属性）。 */
	private static IBlockState leaves()
	{
		return TreeFeatureSupport.leavesState(PlantsBlocksRegister.WILLOW_LEAVES, true);
	}

	/** 高版本未显式设置 PERSISTENT 的柳叶状态（默认 false）。 */
	private static IBlockState leavesDefault()
	{
		return TreeFeatureSupport.leavesState(PlantsBlocksRegister.WILLOW_LEAVES, false);
	}

	private void branch(World world, BlockPos pos, int length, Random random, EnumFacing direction, BlockPos center, int level)
	{
		if (level > 5)
			return;
		BlockPos.MutableBlockPos bpos = new BlockPos.MutableBlockPos();
		bpos.setPos(pos.getX(), pos.getY(), pos.getZ());
		TreeFeatureSupport.setWithUpdate(world, bpos, leaves());
		vine(world, pos.down(), 1 + random.nextInt(1));
		EnumFacing preDir = direction;
		int l2 = length * length;
		for (int i = 0; i < l2; i++)
		{
			EnumFacing dir = random.nextInt(3) > 0
					? preDir
					: random.nextBoolean()
							? preDir.rotateY()
							: preDir.rotateYCCW();
			BlockPos p = bpos.offset(dir);
			if (paulevs.betternether.world.WorldUtils.isAirBlock(world, p))
			{
				bpos.setPos(p.getX(), p.getY(), p.getZ());
				if (distManhattan(bpos, center) > length)
					break;
				TreeFeatureSupport.setWithUpdate(world, bpos, leaves());

				if (random.nextBoolean())
				{
					TreeFeatureSupport.setWithUpdate(world, bpos.up(), leaves());
				}

				if (random.nextInt(3) == 0)
				{
					bpos.setY(bpos.getY() - 1);
					TreeFeatureSupport.setWithUpdate(world, bpos, leaves());
				}

				if (random.nextBoolean())
					vine(world, bpos.down(), 1 + random.nextInt(4));

				if (random.nextBoolean())
				{
					EnumFacing right = dir.rotateY();
					BlockPos p2 = bpos.offset(right);
					if (paulevs.betternether.world.WorldUtils.isAirBlock(world, p2))
						branch(world, p2, length, random, right, center, level + 1);
					right = right.getOpposite();
					p2 = bpos.offset(right);
					if (paulevs.betternether.world.WorldUtils.isAirBlock(world, p2))
						branch(world, p2, length, random, right, center, level + 1);
				}

				EnumFacing dir2 = HOR[random.nextInt(4)];
				BlockPos p2 = bpos.offset(dir2);
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, p2))
					TreeFeatureSupport.setWithUpdate(world, p2, leaves());

				preDir = dir;
			}
		}

		if (random.nextBoolean())
		{
			if (paulevs.betternether.world.WorldUtils.isAirBlock(world, bpos))
				TreeFeatureSupport.setWithUpdate(world, bpos, leavesDefault());
		}
	}

	private void vine(World world, BlockPos pos, int length)
	{
		if (!paulevs.betternether.world.WorldUtils.isAirBlock(world, pos))
			return;

		final Block branch = VinesPlantsBlocksRegister.WILLOW_BRANCH;
		for (int i = 0; i < length; i++)
		{
			BlockPos p = pos.down(i);
			if (paulevs.betternether.world.WorldUtils.isAirBlock(world, p.down()))
				TreeFeatureSupport.setWithUpdate(
						world,
						p,
						branch.getDefaultState().withProperty(BlockWillowBranch.SHAPE, BlockWillowBranch.WillowBranchShape.MIDDLE)
				);
			else
			{
				TreeFeatureSupport.setWithUpdate(
						world,
						p,
						branch.getDefaultState().withProperty(BlockWillowBranch.SHAPE, BlockWillowBranch.WillowBranchShape.END)
				);
				return;
			}
		}
		TreeFeatureSupport.setWithUpdate(
				world,
				pos.down(length),
				branch.getDefaultState().withProperty(BlockWillowBranch.SHAPE, BlockWillowBranch.WillowBranchShape.END)
		);
	}

	/** 1.12 的 BlockPos 没有 distManhattan，按高版本 Vec3i 语义计算曼哈顿距离。 */
	private static int distManhattan(BlockPos a, BlockPos b)
	{
		return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY()) + Math.abs(a.getZ() - b.getZ());
	}
}
