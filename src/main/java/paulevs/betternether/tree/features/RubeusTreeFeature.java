package paulevs.betternether.tree.features;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.tree.features.configs.NaturalTreeConfiguration;

/**
 * 26.3 红宝石树（Rubeus）特征的 1.12.2 移植。
 *
 * <h2>1.12.2 适配</h2>
 * 高版本的 {@code RubeusLog.SHAPE} 在移植版的通用原木/树皮方块上不存在，因此统一使用默认原木/树皮状态；
 * {@code BlockBHLeaves} 只有 DECAYABLE/CHECK_DECAY 而没有 DISTANCE 属性，所以高版本的 BFS 距离计算保持不变，
 * 但不再写入 DISTANCE，而是直接移除不可达（距离达到 7 或无法从木头到达）的树叶及其下方悬挂的锥体。
 * 高版本 {@code state.canSurvive} 对原木/树皮/树叶恒为真，对 Rubeus 锥体则检查上方树叶或实心顶面，这里按方块分别保留；
 * 高版本墙生丛林苔在移植版中退化为普通草丛，放置于木头侧面时不再执行墙面朝向支撑检查。
 */
public class RubeusTreeFeature {
    private static final float PI2 = (float) (Math.PI * 2);
    /** 高版本为 {@code LeavesBlock.DECAY_DISTANCE}（7），1.12.2 的 BlockLeaves 没有该常量。 */
    private static final int DECAY_DISTANCE = 7;
    /** 高版本为 BlockStalagnateSeed.MAX_SEARCH_LENGTH（25）；1.12.2 移植中没有对应常量，按高版本原值保留。 */
    private static final int MAX_SEARCH_LENGTH = 25;

    private static final float[] CURVE_X = new float[]{9F, 7F, 1.5F, 0.5F, 3F, 7F};
    private static final float[] CURVE_Y = new float[]{20F, 17F, 12F, 4F, 0F, -2F};
    private static final int MIDDLE_Y = 10;

    /** 高版本 NonOverlappingFeature 持有的配置字段。 */
    public final NaturalTreeConfiguration config;

    public RubeusTreeFeature(NaturalTreeConfiguration config) {
        this.config = config;
    }

    public RubeusTreeFeature() {
        this(NaturalTreeConfiguration.natural());
    }

    protected boolean isStructure(IBlockState state) {
        return state.getBlock() == TreeFeatureSupport.log("rubeus").getBlock();
    }

    protected boolean isGround(IBlockState state) {
        return TreeFeatureSupport.isNetherGround(state);
    }

    /**
     * 高版本 {@code RubeusTreeFeature.place}：先检查上方射线是否满足最大搜索长度，
     * 通过后再执行 {@code NonOverlappingFeature.place} 的地面与非重叠检查。
     */
    public boolean place(World world, BlockPos pos, Random random, int maxHeight) {
        return place(world, pos, random, maxHeight, config);
    }

    public boolean place(World world, BlockPos pos, Random random, int maxHeight, boolean natural) {
        return place(world, pos, random, maxHeight, new NaturalTreeConfiguration(natural, config.distance));
    }

    private boolean place(World world, BlockPos pos, Random random, int maxHeight, NaturalTreeConfiguration config) {
        int length = TreeFeatureSupport.upRay(world, pos, MAX_SEARCH_LENGTH + 2);
        if (length >= MAX_SEARCH_LENGTH) {
            if (isGround(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down())) && noObjNear(world, pos, config)) {
                return grow(world, pos, random, config, new TreeGenContext());
            }
        }
        return false;
    }

    private boolean noObjNear(World world, BlockPos pos, NaturalTreeConfiguration config) {
        final BlockPos.MutableBlockPos POS = new BlockPos.MutableBlockPos();

        int x1 = pos.getX() - config.distance;
        int z1 = pos.getZ() - config.distance;
        int x2 = pos.getX() + config.distance;
        int z2 = pos.getZ() + config.distance;
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                if (isInside(x - pos.getX(), z - pos.getZ(), config)
                        && isStructure(paulevs.betternether.world.WorldUtils.getBlockState(world, POS.setPos(x, pos.getY(), z))))
                    return false;
            }
        }
        return true;
    }

    private boolean isInside(int x, int z, NaturalTreeConfiguration config) {
        return (Math.abs(x) + Math.abs(z)) <= config.manDist;
    }

    private boolean isTreeLog(Block block) {
        return block == TreeFeatureSupport.log("rubeus").getBlock()
                || block == TreeFeatureSupport.bark("rubeus").getBlock();
    }

    /**
     * 为树冠的每片树叶计算到最近木头的真实路径距离，并修剪超出预算的树叶。
     * <p>
     * 高版本中 {@code LeavesBlock} 会从最近的木头开始通过相邻树叶逐格放宽 {@code distance}，
     * 距离达到 {@code DECAY_DISTANCE}（7）的非持久树叶会腐烂。因此这里从树的木头出发、
     * 穿过已放置的树叶做广度优先搜索——计算的是路径长度而非直线距离。
     * 无法在预算内到达的树叶会立即被移除，并同时移除悬挂在它们下方的锥体；
     * 1.12.2 无法保存 DISTANCE 属性，因此可达树叶保持原状，不做属性写入。
     */
    private void updateDistances(World world, Set<BlockPos> leaves, TreeGenContext context) {
        final Map<BlockPos, Integer> distance = new HashMap<BlockPos, Integer>();
        final ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        for (BlockPos log : context.POINTS) {
            if (isTreeLog(paulevs.betternether.world.WorldUtils.getBlockState(world, log).getBlock())) {
                distance.put(log, 0);
                queue.add(log);
            }
        }

        while (!queue.isEmpty()) {
            final BlockPos current = queue.poll();
            final int next = distance.get(current) + 1;
            if (next >= DECAY_DISTANCE) continue;
            for (EnumFacing dir : EnumFacing.values()) {
                final BlockPos neighbour = current.offset(dir);
                if (!leaves.contains(neighbour) || distance.containsKey(neighbour)) continue;
                if (paulevs.betternether.world.WorldUtils.getBlockState(world, neighbour).getBlock() != PlantsBlocksRegister.RUBEUS_LEAVES) continue;
                distance.put(neighbour, next);
                queue.add(neighbour);
            }
        }

        final IBlockState cone = PlantsBlocksRegister.RUBEUS_CONE.getDefaultState();
        for (BlockPos leaf : leaves) {
            final IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, leaf);
            if (state.getBlock() != PlantsBlocksRegister.RUBEUS_LEAVES) continue;
            final Integer dist = distance.get(leaf);
            if (dist == null) {
                TreeFeatureSupport.setWithoutUpdate(world, leaf, Blocks.AIR.getDefaultState());
                final BlockPos below = leaf.down();
                if (paulevs.betternether.world.WorldUtils.getBlockState(world, below).getBlock() == cone.getBlock()) {
                    TreeFeatureSupport.setWithoutUpdate(world, below, Blocks.AIR.getDefaultState());
                }
            }
            // dist != null：1.12.2 的 BlockBHLeaves 没有 DISTANCE 属性，可达树叶保持原状。
        }
    }

    public boolean grow(World world, BlockPos pos, Random random) {
        return grow(world, pos, random, new NaturalTreeConfiguration(false, config.distance), new TreeGenContext());
    }

    public boolean grow(World world, BlockPos pos, Random random, boolean natural) {
        return grow(world, pos, random, new NaturalTreeConfiguration(natural, config.distance), new TreeGenContext());
    }

    public boolean grow(World world, BlockPos pos, Random random, NaturalTreeConfiguration config) {
        return grow(world, pos, random, config, new TreeGenContext());
    }

    public boolean grow(
            World world,
            BlockPos pos,
            Random random,
            NaturalTreeConfiguration config,
            TreeGenContext context
    ) {
        final boolean natural = config.natural;
        context.clear();
        final Set<BlockPos> leaves = new HashSet<BlockPos>();
        paulevs.betternether.world.WorldUtils.setBlockState(world, pos, Blocks.AIR.getDefaultState(), 0);
        float scale = TreeFeatureSupport.randRange(0.5F, 1F, random);
        int minCount = scale < 0.75 ? 3 : 4;
        int maxCount = scale < 0.75 ? 5 : 7;
        int count = TreeFeatureSupport.randRange(minCount, maxCount, random);
        for (int n = 0; n < count; n++) {
            float branchSize = TreeFeatureSupport.randRange(0.5F, 0.8F, random) * scale;
            float angle = n * PI2 / count;
            float radius = CURVE_X[0] * branchSize;
            int x1 = Math.round(pos.getX() + radius * (float) Math.cos(angle) + TreeFeatureSupport.randRange(
                    -2F,
                    2F,
                    random
            ) * branchSize);
            int y1 = Math.round(pos.getY() + CURVE_Y[0] * branchSize + TreeFeatureSupport.randRange(-2F, 2F, random) * branchSize);
            int z1 = Math.round(pos.getZ() + radius * (float) Math.sin(angle) + TreeFeatureSupport.randRange(
                    -2F,
                    2F,
                    random
            ) * branchSize);
            float crownR = 5 * branchSize;
            if (crownR < 1.5F)
                crownR = 1.5F;
            crown(world, x1, y1 + 1, z1, crownR, random, leaves);

            int middle = Math.round(pos.getY() + (MIDDLE_Y + TreeFeatureSupport.randRange(-2, 2, random)) * branchSize);
            boolean generate = true;
            for (int i = 1; i < CURVE_X.length && generate; i++) {
                radius = CURVE_X[i] * branchSize;
                int x2 = Math.round(pos.getX() + radius * (float) Math.cos(angle) + TreeFeatureSupport.randRange(
                        -2F,
                        2F,
                        random
                ) * branchSize);
                int y2 = Math.round(pos.getY() + CURVE_Y[i] * branchSize + (CURVE_Y[i] > 0
                        ? TreeFeatureSupport.randRange(
                        -2F,
                        2F,
                        random
                ) * branchSize
                        : 0));
                int z2 = Math.round(pos.getZ() + radius * (float) Math.sin(angle) + TreeFeatureSupport.randRange(
                        -2F,
                        2F,
                        random
                ) * branchSize);

                if (CURVE_Y[i] <= 0) {
                    if (!isGround(paulevs.betternether.world.WorldUtils.getBlockState(world, context.POS.setPos(x2, y2, z2)))) {
                        boolean noGround = true;
                        for (int d = 1; d < 3; d++) {
                            if (isGround(paulevs.betternether.world.WorldUtils.getBlockState(world, context.POS.setPos(x2, y2 - d, z2)))) {
                                y2 -= d;
                                noGround = false;
                                break;
                            }
                        }
                        if (noGround) {
                            x2 = pos.getX();
                            y2 = pos.getY();
                            generate = false;
                        }
                    }
                }

                line(world, x1, y1, z1, x2, y2, z2, middle, context);
                x1 = x2;
                y1 = y2;
                z1 = z2;
            }
        }

        IBlockState state;
        Iterator<BlockPos> iterator = context.TOP.iterator();
        while (iterator.hasNext()) {
            BlockPos bpos = iterator.next();
            if (bpos != null) {
                if (context.POINTS.contains(bpos.up()) && !context.TOP.contains(bpos.up()))
                    iterator.remove();
            }
        }

        iterator = context.MIDDLE.iterator();
        while (iterator.hasNext()) {
            BlockPos bpos = iterator.next();
            if (bpos != null) {
                BlockPos up = bpos.up();
                if (context.MIDDLE.contains(up) || (!context.TOP.contains(up) && context.POINTS.contains(up)))
                    iterator.remove();
            } else
                iterator.remove();
        }

        for (BlockPos bpos : context.POINTS) {
            boolean trunk = context.POINTS.contains(bpos.up()) && context.POINTS.contains(bpos.down());
            if (context.MIDDLE.contains(bpos)) {
                state = trunk
                        ? TreeFeatureSupport.rubeusLog(paulevs.betternether.blocks.BlockGloomwispVine.TripleShape.MIDDLE)
                        : TreeFeatureSupport.rubeusBark(paulevs.betternether.blocks.BlockGloomwispVine.TripleShape.MIDDLE);
                setCondition(world, bpos, pos.getY(), state, false, random);
            } else if (context.TOP.contains(bpos)) {
                state = trunk
                        ? TreeFeatureSupport.rubeusLog(paulevs.betternether.blocks.BlockGloomwispVine.TripleShape.TOP)
                        : TreeFeatureSupport.rubeusBark(paulevs.betternether.blocks.BlockGloomwispVine.TripleShape.TOP);
                setCondition(world, bpos, pos.getY(), state, false, random);
            } else {
                state = trunk
                        ? TreeFeatureSupport.rubeusLog(paulevs.betternether.blocks.BlockGloomwispVine.TripleShape.BOTTOM)
                        : TreeFeatureSupport.rubeusBark(paulevs.betternether.blocks.BlockGloomwispVine.TripleShape.BOTTOM);
                setCondition(world, bpos, pos.getY(), state, natural, random);
            }
        }

        updateDistances(world, leaves, context);

        context.POINTS.clear();
        context.MIDDLE.clear();
        context.TOP.clear();

        return true;
    }

    private void line(
            World world,
            int x1,
            int y1,
            int z1,
            int x2,
            int y2,
            int z2,
            int middleY,
            TreeGenContext context
    ) {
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

        BlockPos pos = new BlockPos(context.POS.setPos(x1, y1, z1));
        context.POINTS.add(pos);
        if (pos.getY() == middleY)
            context.MIDDLE.add(pos);
        else if (pos.getY() > middleY)
            context.TOP.add(pos);

        pos = new BlockPos(context.POS.setPos(x2, y2, z2));
        context.POINTS.add(pos);
        if (pos.getY() == middleY)
            context.MIDDLE.add(pos);
        else if (pos.getY() > middleY)
            context.TOP.add(pos);

        for (int i = 0; i < mx; i++) {
            px += fdx;
            py += fdy;
            pz += fdz;

            context.POS.setPos(Math.round(px), Math.round(py), Math.round(pz));
            pos = new BlockPos(context.POS);
            context.POINTS.add(pos);
            if (context.POS.getY() == middleY)
                context.MIDDLE.add(pos);
            else if (context.POS.getY() > middleY)
                context.TOP.add(pos);
        }
    }

    private void crown(
            World world,
            int x,
            int y,
            int z,
            float radius,
            Random random,
            Set<BlockPos> placed
    ) {
        final BlockPos.MutableBlockPos POS = new BlockPos.MutableBlockPos();

        // 非持久树叶：树被砍倒后会腐烂（#97）。1.12.2 无法写入 DISTANCE，updateDistances() 会直接移除不可达的树叶。
        IBlockState leaves = TreeFeatureSupport.leavesState(PlantsBlocksRegister.RUBEUS_LEAVES, false);
        IBlockState cone = PlantsBlocksRegister.RUBEUS_CONE.getDefaultState();
        float halfR = radius * 0.5F;
        float r2 = radius * radius;
        int start = (int) Math.floor(-radius);
        for (int cy = start; cy <= radius; cy++) {
            int cy2_out = cy * cy;
            float cy2_in = cy + halfR;
            cy2_in *= cy2_in;
            // 使用 MathHelper.floor 而不是强制转换为 int：强制转换向零取整，会让位于 y=0 以下的树冠整体抬高一层。
            int cyPos = MathHelper.floor(y + cy - halfR);
            for (int cx = start; cx <= radius; cx++) {
                int cx2 = cx * cx;
                int cxPos = x + cx;
                for (int cz = start; cz <= radius; cz++) {
                    int cz2 = cz * cz;
                    if (cx2 + cy2_out + cz2 < r2 && cx2 + cy2_in + cz2 > r2) {
                        int czPos = z + cz;
                        POS.setPos(cxPos, cyPos, czPos);
                        if (setIfAirLeaves(world, POS, leaves)) placed.add(new BlockPos(POS));
                        if (((POS.getX() + POS.getZ()) & 1) == 0 && random.nextInt(6) == 0)
                            setIfAir(world, POS.down(), cone);
                    }
                }
            }
        }
    }

    private void setCondition(
            World world,
            BlockPos pos,
            int y,
            IBlockState state,
            boolean moss,
            Random random
    ) {
        if (pos.getY() > y)
            setIfAir(world, pos, state);
        else
            setIfGroundOrAir(world, pos, state);
        if (moss && Math.abs(pos.getY() - y) < 4) {
            for (EnumFacing dir : TreeFeatureSupport.HORIZONTAL) {
                if (random.nextInt(3) > 0)
                    // 高版本墙生丛林苔带 FACING 属性；1.12.2 的 JUNGLE_MOSS 是普通草丛，没有 FACING，使用默认状态。
                    setIfAir(world, pos.offset(dir), PlantsBlocksRegister.JUNGLE_MOSS.getDefaultState());
            }
        }
    }

    // 锥体在这里和 setIfGroundOrAir 中都被视为可占用空间：树冠会先挂上锥体，
    // 随后树枝再画进树冠，木头必须覆盖锥体，否则树枝会出现缺口。
    private void setIfAir(World world, BlockPos pos, IBlockState state) {
        IBlockState bState = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
        if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos)
                || TreeFeatureSupport.isReplaceable(world, pos)
                || bState.getBlock() == PlantsBlocksRegister.RUBEUS_LEAVES
                || bState.getBlock() == PlantsBlocksRegister.RUBEUS_CONE
        ) {
            if (canSurvive(world, pos, state)) {
                TreeFeatureSupport.setWithoutUpdate(world, pos, state);
            }
        }
    }

    private void setIfGroundOrAir(World world, BlockPos pos, IBlockState state) {
        IBlockState bState = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
        if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos)
                || bState.getBlock() == PlantsBlocksRegister.RUBEUS_LEAVES
                || bState.getBlock() == PlantsBlocksRegister.RUBEUS_CONE
                || TreeFeatureSupport.isReplaceable(world, pos)
                || TreeFeatureSupport.isNetherGround(bState)) {
            if (canSurvive(world, pos, state)) {
                TreeFeatureSupport.setWithoutUpdate(world, pos, state);
            }
        }
    }

    private boolean setIfAirLeaves(World world, BlockPos pos, IBlockState state) {
        if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos) || TreeFeatureSupport.isReplaceable(world, pos)) {
            TreeFeatureSupport.setWithoutUpdate(world, pos, state);
            return true;
        }
        return false;
    }

    /**
     * 1.12.2 的原木/树皮/树叶没有 canSurvive 约束；Rubeus 锥体仍需上方为树叶或实心顶面。
     * 丛林苔在移植版中是普通草丛，放置于木头侧面，不执行原版墙面植物的支撑检查。
     */
    private boolean canSurvive(World world, BlockPos pos, IBlockState state) {
        if (state.getBlock() == PlantsBlocksRegister.RUBEUS_CONE) {
            BlockPos abovePos = pos.up();
            IBlockState above = paulevs.betternether.world.WorldUtils.getBlockState(world, abovePos);
            return above.getBlock().isLeaves(above, world, abovePos)
                    || above.isSideSolid(world, abovePos, EnumFacing.DOWN);
        }
        return true;
    }
}
