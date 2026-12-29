package paulevs.betternether.tree.features;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.BlockBHSoulLily;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;

/**
 * 高版本 SoulLilyFeature 的 1.12.2 移植：
 * 在灵魂沙上方搜索位置并生成小型、中型或大型灵魂百合。
 */
public class SoulLilyFeature
{
	/** 高版本 ContextFeature#place：在原点下方范围内向下搜索灵魂沙上的空气位置。 */
	public boolean place(World world, BlockPos pos, Random random, int maxHeight)
	{
		final float scale_factor = maxHeight / 128.0f;
		final int RANDOM_BOUND = (int) (6 * scale_factor);

		if (paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down()).getBlock() == Blocks.SOUL_SAND)
		{
			int x = pos.getX();
			int z = pos.getZ();
			int y = pos.getY() + random.nextInt(RANDOM_BOUND);
			TreeGenContext context = new TreeGenContext();
			for (int j = 0; j < RANDOM_BOUND; j++)
			{
				context.POS.setPos(x, y - j, z);
				if (context.POS.getY() > 31)
				{
					Block under = paulevs.betternether.world.WorldUtils.getBlockState(world, context.POS.down()).getBlock();
					if (under == Blocks.SOUL_SAND && paulevs.betternether.world.WorldUtils.isAirBlock(world, context.POS))
					{
						growTree(world, context.POS, random);
					}
				}
				else
				{
					break;
				}
			}
			return true;
		}
		return false;
	}

	/** 树苗生长入口：在给定位置（灵魂沙上方一格）直接生长。 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		return growTree(world, pos, random);
	}

	private boolean growTree(World world, BlockPos pos, Random random)
	{
		if (paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down()).getBlock() == Blocks.SOUL_SAND)
		{
			if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up()))
			{
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(2)) && isAirSides(world, pos.up(2)))
				{
					growBig(world, pos);
				}
				else
				{
					growMedium(world, pos);
				}
			}
			else
			{
				growSmall(world, pos);
			}
			return true;
		}
		return false;
	}

	public void growSmall(World world, BlockPos pos)
	{
		TreeFeatureSupport.setWithUpdate(world, pos, VinesPlantsBlocksRegister.SOUL_LILY.getDefaultState());
	}

	public void growMedium(World world, BlockPos pos)
	{
		TreeFeatureSupport.setWithUpdate(world, pos,
				soulLilyState(BlockBHSoulLily.SoulLilyShape.MEDIUM_BOTTOM));
		TreeFeatureSupport.setWithUpdate(world, pos.up(),
				soulLilyState(BlockBHSoulLily.SoulLilyShape.MEDIUM_TOP));
	}

	public void growBig(World world, BlockPos pos)
	{
		TreeFeatureSupport.setWithUpdate(world, pos, soulLilyState(BlockBHSoulLily.SoulLilyShape.BIG_BOTTOM));
		TreeFeatureSupport.setWithUpdate(world, pos.up(), soulLilyState(BlockBHSoulLily.SoulLilyShape.BIG_MIDDLE));
		BlockPos up = pos.up(2);
		TreeFeatureSupport.setWithUpdate(world, up, soulLilyState(BlockBHSoulLily.SoulLilyShape.BIG_TOP_CENTER));
		TreeFeatureSupport.setWithUpdate(world, up.north(), soulLilyState(BlockBHSoulLily.SoulLilyShape.BIG_TOP_SIDE_S));
		TreeFeatureSupport.setWithUpdate(world, up.south(), soulLilyState(BlockBHSoulLily.SoulLilyShape.BIG_TOP_SIDE_N));
		TreeFeatureSupport.setWithUpdate(world, up.east(), soulLilyState(BlockBHSoulLily.SoulLilyShape.BIG_TOP_SIDE_W));
		TreeFeatureSupport.setWithUpdate(world, up.west(), soulLilyState(BlockBHSoulLily.SoulLilyShape.BIG_TOP_SIDE_E));
	}

	private static IBlockState soulLilyState(BlockBHSoulLily.SoulLilyShape shape)
	{
		return VinesPlantsBlocksRegister.SOUL_LILY.getDefaultState().withProperty(BlockBHSoulLily.SHAPE, shape);
	}

	private boolean isAirSides(World world, BlockPos pos)
	{
		return paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.north()) && paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.south())
				&& paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.east()) && paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.west());
	}
}
