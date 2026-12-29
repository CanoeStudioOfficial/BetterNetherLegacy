package paulevs.betternether.tree.features;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.BlockBHGrass;
import paulevs.betternether.blocks.PlantsBlocksRegister;

/**
 * 高版本 WillowBushFeature 的 1.12.2 移植：柳树灌木丛。
 */
public class WillowBushFeature
{
	/** 高版本 ContextFeature#place（MAX_HEIGHT 未使用）。 */
	public boolean place(World world, BlockPos pos, Random random, int maxHeight)
	{
		return place(world, pos, random);
	}

	/** 高版本 ContextFeature#place 主体。 */
	public boolean place(World world, BlockPos pos, Random random)
	{
		if (!paulevs.betternether.world.WorldUtils.isAirBlock(world, pos) || !paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up()) || !paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(15)))
			return false;

		final TreeGenContext context = new TreeGenContext();
		float r = random.nextFloat() * 2F + 0.5F;
		int count = (int) r;

		for (int i = 0; i < count; i++)
		{
			float fr = r - i;
			int ir = (int) Math.ceil(fr);
			float r2 = fr * fr;

			int x1 = pos.getX() - ir;
			int x2 = pos.getX() + ir;
			int z1 = pos.getZ() - ir;
			int z2 = pos.getZ() + ir;
			final int py = pos.getY() + i;

			for (int x = x1; x < x2; x++)
			{
				int sqx = x - pos.getX();
				sqx *= sqx;
				for (int z = z1; z < z2; z++)
				{
					int sqz = z - pos.getZ();
					sqz *= sqz;
					if (sqx + sqz < r2 + random.nextFloat() * r)
					{
						context.POS.setPos(x, py, z);
						int dx = context.POS.getX() - pos.getX();
						int dy = context.POS.getY() - pos.getY();
						int dz = context.POS.getZ() - pos.getZ();
						int ax = Math.abs(dx);
						int ay = Math.abs(dy);
						int az = Math.abs(dz);
						int max = Math.max(ax, Math.max(ay, az));
						// 高版本用该方向写入叶片 FACING；1.12 的 BlockBHLeaves 无 FACING 属性，方向仅保留计算。
						EnumFacing dir;
						if (max == ax)
							dir = dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
						else if (max == ay)
							dir = dy > 0 ? EnumFacing.UP : EnumFacing.DOWN;
						else
							dir = dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
						setIfAir(world, context.POS, leaves());
					}
				}
			}
		}

		TreeFeatureSupport.setWithoutUpdate(world, pos, TreeFeatureSupport.bark("willow"));
		setIfAir(world, pos.up(), leaves());
		setIfAir(world, pos.north(), leaves());
		setIfAir(world, pos.south(), leaves());
		setIfAir(world, pos.east(), leaves());
		setIfAir(world, pos.west(), leaves());

		return true;
	}

	/** 高版本 GrowableFeature 风格的兼容入口。 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		return place(world, pos, random);
	}

	/** 1.12 柳叶无 FACING 属性，按任务约定统一使用非持久状态。 */
	private static IBlockState leaves()
	{
		return TreeFeatureSupport.leavesState(PlantsBlocksRegister.WILLOW_LEAVES, false);
	}

	private void setIfAir(World world, BlockPos pos, IBlockState state)
	{
		if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos) || paulevs.betternether.world.WorldUtils.getBlockState(world, pos).getBlock() instanceof BlockBHGrass)
			TreeFeatureSupport.setWithoutUpdate(world, pos, state);
	}
}
