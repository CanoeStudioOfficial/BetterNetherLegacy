package paulevs.betternether.tree.features;

import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.PlantsBlocksRegister;

/**
 * 26.3 樱花树（Nether Sakura）特征的 1.12.2 移植。
 * <p>
 * 高版本使用 {@code context.LOGS_DIST} 记录原木周围的曼哈顿距离（SDF），并在 {@code updateDistances} 中把距离大于 7
 * 的树叶移除、把距离不超过 7 的树叶写入 {@code DISTANCE}。1.12.2 的 {@code BlockBHLeaves} 没有 DISTANCE 属性，
 * 因此保留 SDF 更新与阈值判断：只移除距离大于 7 的树叶，距离不超过 7 的树叶保持原状。
 */
public class NetherSakuraFeature {
    public boolean grow(World world, BlockPos pos, Random random) {
        return grow(world, pos, random, 128, new TreeGenContext());
    }

    public boolean grow(World world, BlockPos pos, Random random, boolean natural) {
        return grow(world, pos, random);
    }

    public boolean place(World world, BlockPos pos, Random random, int maxHeight) {
        if (pos.getY() < maxHeight * 0.75) return false;
        return grow(world, pos, random, maxHeight, new TreeGenContext());
    }

    public boolean place(World world, BlockPos pos, Random random, int maxHeight, boolean natural) {
        return place(world, pos, random, maxHeight);
    }

    protected boolean grow(World world, BlockPos pos, Random random, int maxHeight, TreeGenContext context) {
        final float scale_factor = maxHeight / 128.0f;

        context.LOGS_DIST.clear();
        int l = TreeFeatureSupport.randRange((int) (15 * scale_factor), (int) (24 * scale_factor), random);
        double height = TreeFeatureSupport.randRange((int) (10 * scale_factor), (int) (15 * scale_factor), random);
        double radius = height * (0.2 + random.nextDouble() * 0.1);

        if ((l + height) - TreeFeatureSupport.downRay(world, pos, (int) (l + height)) > 10) {
            return false;
        }

        l = TreeFeatureSupport.downRay(world, pos, l + 1);
        int l2 = l * 2 / 3;
        for (int x = -3; x <= 3; x++) {
            int x2 = x * x;
            for (int z = -3; z <= 3; z++) {
                int z2 = z * z;
                double d = x2 + z2 + 1.4;
                if (d < 10) {
                    if (d < 2.8 || random.nextBoolean()) {
                        double length = TreeFeatureSupport.randRange(l2, l, random) / (d > 2 ? d : 1);
                        if (length < 1) length = 1;
                        int start = TreeFeatureSupport.randRange(-2, 0, random);
                        for (int y = start; y < length; y++) {
                            context.POS.setPos(pos.getX() + x, pos.getY() - y, pos.getZ() + z);
                            if (canReplace(world, context.POS)) {
                                TreeFeatureSupport.setWithUpdate(
                                        world,
                                        context.POS,
                                        TreeFeatureSupport.log("nether_sakura")
                                );
                                updateSDFFrom(context.POS, context);
                            }
                        }
                        if (isTreeLog(paulevs.betternether.world.WorldUtils.getBlockState(world, context.POS).getBlock())) {
                            TreeFeatureSupport.setWithUpdate(
                                    world,
                                    context.POS,
                                    TreeFeatureSupport.bark("nether_sakura")
                            );
                            updateSDFFrom(context.POS, context);
                        }
                    }

                    if (d < 2) {
                        crown(world, context.POS, radius, height, context);
                    }
                }
            }
        }

        updateDistances(world, context);
        context.LOGS_DIST.clear();
        return true;
    }

    private void updateSDFFrom(BlockPos bpos, TreeGenContext context) {
        for (int x = -7; x <= 7; x++) {
            for (int y = -7; y <= 7; y++) {
                for (int z = -7; z <= 7; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    final int dist = Math.abs(x) + Math.abs(y) + Math.abs(z);
                    final BlockPos blPos = bpos.add(x, y, z);
                    context.LOGS_DIST.merge(
                            blPos,
                            (byte) dist,
                            (oldDist, newDist) -> (byte) Math.min(oldDist, dist)
                    );
                }
            }
        }
    }

    private void updateDistances(World world, TreeGenContext context) {
        for (Map.Entry<BlockPos, Byte> entry : context.LOGS_DIST.entrySet()) {
            int dist = entry.getValue();
            final BlockPos logPos = entry.getKey();

            IBlockState currentState = paulevs.betternether.world.WorldUtils.getBlockState(world, logPos);
            // 1.12.2 的树叶没有 DISTANCE 属性，只保留高版本的阈值逻辑：移除距离大于 7 的树叶。
            if (currentState.getBlock() instanceof BlockLeaves) {
                if (dist > 7) {
                    TreeFeatureSupport.setWithoutUpdate(world, logPos, Blocks.AIR.getDefaultState());
                }
            }
        }
    }

    private void crown(
            World world,
            BlockPos pos,
            double radius,
            double height,
            TreeGenContext context
    ) {
        IBlockState leaves = TreeFeatureSupport.leavesState(PlantsBlocksRegister.NETHER_SAKURA_LEAVES, true);
        double r2 = radius * radius;
        int start = (int) Math.floor(-radius);
        for (int cy = 0; cy <= radius; cy++) {
            int cy2 = cy * cy;
            for (int cx = start; cx <= radius; cx++) {
                int cx2 = cx * cx;
                for (int cz = start; cz <= radius; cz++) {
                    int cz2 = cz * cz;
                    if (cx2 + cy2 + cz2 < r2) {
                        context.POS2.setPos(pos.getX() + cx, pos.getY() + cy, pos.getZ() + cz);
                        if (TreeFeatureSupport.isReplaceable(world, context.POS2))
                            TreeFeatureSupport.setWithUpdate(world, context.POS2, leaves);
                    }
                }
            }
        }

        for (int cy = 0; cy <= height; cy++) {
            r2 = radius * (1 - (double) cy / height);
            r2 *= r2;
            context.POS2.setPos(pos.getX(), pos.getY() - cy, pos.getZ());
            if (!TreeFeatureSupport.isReplaceable(world, context.POS2)
                    && !isTreeLog(paulevs.betternether.world.WorldUtils.getBlockState(world, context.POS2).getBlock())) return;
            for (int cx = start; cx <= radius; cx++) {
                int cx2 = cx * cx;
                for (int cz = start; cz <= radius; cz++) {
                    int cz2 = cz * cz;
                    if (cx2 + cz2 < r2) {
                        context.POS2.setPos(pos.getX() + cx, pos.getY() - cy, pos.getZ() + cz);
                        if (TreeFeatureSupport.isReplaceable(world, context.POS2))
                            TreeFeatureSupport.setWithUpdate(world, context.POS2, leaves);
                    }
                }
            }
        }
    }

    private boolean canReplace(World world, BlockPos pos) {
        IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
        return TreeFeatureSupport.isNetherGround(state) || TreeFeatureSupport.isReplaceable(world, pos);
    }

    private boolean isTreeLog(Block block) {
        return block == TreeFeatureSupport.log("nether_sakura").getBlock()
                || block == TreeFeatureSupport.bark("nether_sakura").getBlock();
    }
}
