package paulevs.betternether.tree.features;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.PlantsBlocksRegister;

/**
 * 26.3 樱花灌木（Nether Sakura Bush）特征的 1.12.2 移植。
 * <p>
 * 高版本灌木主体使用持久化树叶，树干四周使用带 {@code DISTANCE = 1} 的非持久默认树叶；
 * 1.12.2 的 {@code BlockBHLeaves} 没有 DISTANCE/PERSISTENT 属性，分别用
 * {@code leavesState(..., true)} 和 {@code leavesState(..., false)} 表达。
 */
public class NetherSakuraBushFeature {
    public boolean grow(World world, BlockPos pos, Random random) {
        return place(world, pos, random, 128);
    }

    public boolean place(World world, BlockPos pos, Random random, int maxHeight) {
        return place(world, pos, random, maxHeight, new TreeGenContext());
    }

    private boolean place(World world, BlockPos pos, Random random, int maxHeight, TreeGenContext context) {
        if (!paulevs.betternether.world.WorldUtils.isAirBlock(world, pos) || !paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up()) || !paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(15)))
            return false;

        IBlockState leaves = TreeFeatureSupport.leavesState(PlantsBlocksRegister.NETHER_SAKURA_LEAVES, true);
        IBlockState leavesNear = TreeFeatureSupport.leavesState(PlantsBlocksRegister.NETHER_SAKURA_LEAVES, false);

        float r = random.nextFloat() * 1.5F + 0.5F;
        int count = (int) r;

        for (int i = 0; i < count; i++) {
            float fr = r - i;
            int ir = (int) Math.ceil(fr);
            float r2 = fr * fr;

            int x1 = pos.getX() - ir;
            int x2 = pos.getX() + ir;
            int z1 = pos.getZ() - ir;
            int z2 = pos.getZ() + ir;

            int y = pos.getY() + i;
            for (int x = x1; x < x2; x++) {
                int sqx = x - pos.getX();
                sqx *= sqx;
                for (int z = z1; z < z2; z++) {
                    int sqz = z - pos.getZ();
                    sqz *= sqz;
                    context.POS.setPos(x, y, z);
                    if (sqx + sqz < r2 + random.nextFloat() * r) {
                        setIfAir(world, context.POS, leaves);
                    }
                }
            }
        }

        TreeFeatureSupport.setWithoutUpdate(world, pos, TreeFeatureSupport.bark("nether_sakura"));
        setIfAir(world, pos.up(), leavesNear);
        setIfAir(world, pos.north(), leavesNear);
        setIfAir(world, pos.south(), leavesNear);
        setIfAir(world, pos.east(), leavesNear);
        setIfAir(world, pos.west(), leavesNear);

        return true;
    }

    private void setIfAir(World world, BlockPos pos, IBlockState state) {
        if (TreeFeatureSupport.isReplaceable(world, pos))
            TreeFeatureSupport.setWithoutUpdate(world, pos, state);
    }
}
