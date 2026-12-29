package paulevs.betternether.tree.features;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.BlockMushroomFir;
import paulevs.betternether.blocks.BlockNetherMycelium;
import paulevs.betternether.blocks.BlocksRegister;

/**
 * 高版本 MushroomFirFeature 的 1.12.2 移植：
 * 使用 mushroom_fir_trunk 的 SHAPE 属性生成主干与侧枝，并在根部覆盖蓝色菌丝。
 */
public class MushroomFirFeature
{
	/** 高版本 ContextFeature#place：原点位于菌丝上方一格，按世界高度缩放。 */
	public boolean place(World world, BlockPos pos, Random random, int maxHeight)
	{
		IBlockState below = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down());
		if (!TreeFeatureSupport.isMycelium(below))
			return false;

		final float scale_factor = maxHeight / 128.0f;

		if (below.getBlock() == BlocksRegister.BLOCK_NETHER_MYCELIUM)
		{
			return grow(world, pos, random, scale_factor, new TreeGenContext());
		}
		return false;
	}

	/** 高版本 GrowableFeature#grow：树苗生长时缩放系数固定为 1。 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		return grow(world, pos, random, 1.0f, new TreeGenContext());
	}

	protected boolean grow(World world, BlockPos pos, Random random, float scale_factor, TreeGenContext context)
	{
		final int RANDOM_BOUND = (int) (5 * scale_factor);
		int h = 3 + random.nextInt(RANDOM_BOUND);
		for (int y = 1; y < h; y++)
			if (!paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(y)))
			{
				h = y;
				break;
			}
		if (h < 3)
			return false;

		TreeFeatureSupport.setWithUpdate(world, pos, firState(BlockMushroomFir.MushroomFirShape.BOTTOM));
		int h2 = (h + 1) >> 1;
		h += pos.getY();
		h2 += pos.getY();
		context.POS.setPos(pos);
		for (int y = pos.getY() + 1; y < h2; y++)
		{
			context.POS.setY(y);
			TreeFeatureSupport.setWithUpdate(world, context.POS, firState(BlockMushroomFir.MushroomFirShape.MIDDLE));
		}
		for (int y = h2; y < h; y++)
		{
			context.POS.setY(y);
			TreeFeatureSupport.setWithUpdate(world, context.POS, firState(BlockMushroomFir.MushroomFirShape.TOP));
		}
		int h3 = (h2 + h) >> 1;
		for (int y = h2 - 1; y < h3; y++)
		{
			context.POS.setY(y);
			BlockPos branch;
			if (random.nextBoolean())
			{
				branch = context.POS.north();
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, branch))
					TreeFeatureSupport.setWithUpdate(world, branch, firState(BlockMushroomFir.MushroomFirShape.SIDE_BIG_S));
			}
			if (random.nextBoolean())
			{
				branch = context.POS.south();
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, branch))
					TreeFeatureSupport.setWithUpdate(world, branch, firState(BlockMushroomFir.MushroomFirShape.SIDE_BIG_N));
			}
			if (random.nextBoolean())
			{
				branch = context.POS.east();
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, branch))
					TreeFeatureSupport.setWithUpdate(world, branch, firState(BlockMushroomFir.MushroomFirShape.SIDE_BIG_W));
			}
			if (random.nextBoolean())
			{
				branch = context.POS.west();
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, branch))
					TreeFeatureSupport.setWithUpdate(world, branch, firState(BlockMushroomFir.MushroomFirShape.SIDE_BIG_E));
			}
		}
		for (int y = h3; y < h; y++)
		{
			context.POS.setY(y);
			BlockPos branch;
			if (random.nextBoolean())
			{
				branch = context.POS.north();
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, branch))
					TreeFeatureSupport.setWithUpdate(world, branch, firState(BlockMushroomFir.MushroomFirShape.SIDE_SMALL_S));
			}
			if (random.nextBoolean())
			{
				branch = context.POS.south();
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, branch))
					TreeFeatureSupport.setWithUpdate(world, branch, firState(BlockMushroomFir.MushroomFirShape.SIDE_SMALL_N));
			}
			if (random.nextBoolean())
			{
				branch = context.POS.east();
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, branch))
					TreeFeatureSupport.setWithUpdate(world, branch, firState(BlockMushroomFir.MushroomFirShape.SIDE_SMALL_W));
			}
			if (random.nextBoolean())
			{
				branch = context.POS.west();
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, branch))
					TreeFeatureSupport.setWithUpdate(world, branch, firState(BlockMushroomFir.MushroomFirShape.SIDE_SMALL_E));
			}
		}
		context.POS.setY(h);
		if (paulevs.betternether.world.WorldUtils.isAirBlock(world, context.POS))
			TreeFeatureSupport.setWithUpdate(world, context.POS, firState(BlockMushroomFir.MushroomFirShape.END));

		TreeFeatureSupport.cover(
				world,
				pos.down(),
				BlocksRegister.BLOCK_NETHER_MYCELIUM,
				blueMycelium(),
				5,
				random
		);
		return true;
	}

	private static IBlockState firState(BlockMushroomFir.MushroomFirShape shape)
	{
		return TreeFeatureSupport.block("mushroom_fir_trunk").getDefaultState()
				.withProperty(BlockMushroomFir.SHAPE, shape);
	}

	private static IBlockState blueMycelium()
	{
		return BlocksRegister.BLOCK_NETHER_MYCELIUM.getDefaultState()
				.withProperty(BlockNetherMycelium.IS_BLUE, Boolean.TRUE);
	}
}
