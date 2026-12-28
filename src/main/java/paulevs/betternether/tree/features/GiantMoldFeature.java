package paulevs.betternether.tree.features;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import paulevs.betternether.blocks.BlockBHGiantMold;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;

/**
 * 高版本通过 AsBlockColumn + addTripleShape(GIANT_MOLD, ClampedNormalInt.of(5, 1.3f, 3, 8))
 * 生成的巨型霉菌的 1.12.2 移植：底部 1 格 BOTTOM、中间 N 格 MIDDLE、顶部 1 格 TOP。
 */
public class GiantMoldFeature
{
	private static final float MEAN = 5.0F;
	private static final float DEVIATION = 1.3F;
	private static final int MIN_HEIGHT = 3;
	private static final int MAX_HEIGHT = 8;

	/** 高版本 BlockColumnFeature 的列生成（方向向上，默认不启用 prioritizeTip）。 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		final int middleHeight = sampleMiddleHeight(random);

		if (!TreeFeatureSupport.isReplaceable(world, pos))
			return true;
		TreeFeatureSupport.setWithUpdate(world, pos, moldState(BlockBHGiantMold.TripleShape.BOTTOM));

		int placed = 1;
		for (int i = 0; i < middleHeight; i++)
		{
			BlockPos target = pos.up(placed);
			if (!TreeFeatureSupport.isReplaceable(world, target))
				return true;
			TreeFeatureSupport.setWithUpdate(world, target, moldState(BlockBHGiantMold.TripleShape.MIDDLE));
			placed++;
		}

		BlockPos top = pos.up(placed);
		if (!TreeFeatureSupport.isReplaceable(world, top))
			return true;
		TreeFeatureSupport.setWithUpdate(world, top, moldState(BlockBHGiantMold.TripleShape.TOP));
		return true;
	}

	/** 高版本 ClampedNormalInt.sample：mean + nextGaussian * deviation 后钳制到 [min, max] 并取整。 */
	private static int sampleMiddleHeight(Random random)
	{
		final float value = MEAN + (float) random.nextGaussian() * DEVIATION;
		return (int) MathHelper.clamp(value, (float) MIN_HEIGHT, (float) MAX_HEIGHT);
	}

	private static IBlockState moldState(BlockBHGiantMold.TripleShape shape)
	{
		return VinesPlantsBlocksRegister.GIANT_MOLD.getDefaultState().withProperty(BlockBHGiantMold.SHAPE, shape);
	}
}
