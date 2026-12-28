package paulevs.betternether.tree.palette;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import paulevs.betternether.tree.math.Vector3f;

import java.util.Random;

/**
 * Everything about <em>which blocks</em> a tree is made of, kept apart from everything about what shape
 * it is.
 *
 * <h2>Why this is not just two {@code BlockState}s</h2>
 * Vanilla's {@code TreeConfiguration} takes a {@code BlockStateProvider} for the trunk, and that
 * provider is handed only the absolute world position - it has no idea it is being asked about block 4
 * of 12 of a particular trunk. Any tree whose wood changes along its own height (gloomwood's dark base,
 * transition band and pale crown; rubeus's bottom/middle/top blend) is therefore inexpressible there.
 * {@link LogQuery} carries the trunk-relative height, which is the whole reason this interface exists.
 * <p>
 * The same applies to leaves: {@link LeafQuery} knows where the leaf sits inside its own canopy, which
 * is what lets a palette paint a marked region - glowing eyes, frosted tips, a flowering crown - without
 * the shape layer knowing anything about it.
 */
public interface TreePalette {
    /**
     * The log to place, or {@code null} to leave the cell empty.
     */
    IBlockState log(LogQuery query);

    /**
     * The leaf to place, or {@code null} to leave the cell empty.
     */
    IBlockState leaf(LeafQuery query);

    /**
     * The last word on a log that ended up with nothing above it. See
     * {@link LogSource#topOfColumn(IBlockState)}.
     */
    default IBlockState topOfColumn(IBlockState state) {
        return state;
    }

    static TreePalette of(LogSource logs, LeafSource leaves) {
        return new TreePalette() {
            @Override
            public IBlockState log(LogQuery query) {
                return logs.at(query);
            }

            @Override
            public IBlockState leaf(LeafQuery query) {
                return leaves.at(query);
            }

            @Override
            public IBlockState topOfColumn(IBlockState state) {
                return logs.topOfColumn(state);
            }
        };
    }

    @FunctionalInterface
    interface LogSource {
        IBlockState at(LogQuery query);

        /**
         * Asked once per log that turned out to be the top of its column - the cell above it is
         * foliage, or air, or outside the tree.
         * <p>
         * This cannot be decided in {@link #at(LogQuery)}: a palette is asked about a cell while the
         * tree is still being drawn, and whether anything ends up on top of it depends on every later
         * segment, on the loose-wood prune and on the branches the decay solver carves. It is only
         * knowable once the wood is final, which is why it is a second question rather than an
         * argument to the first.
         * <p>
         * Wood that means "the place where two other woods meet" needs it: with nothing above, there
         * is no upper wood, and the block is left under the sky as a transition to something that is
         * not there.
         */
        default IBlockState topOfColumn(IBlockState state) {
            return state;
        }
    }

    @FunctionalInterface
    interface LeafSource {
        IBlockState at(LeafQuery query);
    }

    /**
     * The query handed to {@link TreePalette#log(LogQuery)} for one cell.
     */
    final class LogQuery {
        private final BlockPos world;
        private final Vector3f local;
        private final float heightAbove;
        private final EnumFacing.Axis axis;
        private final boolean carved;
        private final Random random;

        /**
         * @param world       the block being written
         * @param local       the same position in tree-local coordinates
         * @param heightAbove how far above the tree's base this block sits, in blocks - the number vanilla's
         *                    {@code BlockStateProvider} cannot see
         * @param axis        the dominant direction of the skeleton segment that produced this block
         * @param carved      {@code true} when this log was added by the leaf-decay solver as a support
         *                    branch rather than by the trunk shape, so a palette can use twiggier wood for it
         * @param random      the tree's random source
         */
        public LogQuery(
                BlockPos world,
                Vector3f local,
                float heightAbove,
                EnumFacing.Axis axis,
                boolean carved,
                Random random
        ) {
            this.world = world;
            this.local = local;
            this.heightAbove = heightAbove;
            this.axis = axis;
            this.carved = carved;
            this.random = random;
        }

        public BlockPos world() {
            return world;
        }

        public Vector3f local() {
            return local;
        }

        public float heightAbove() {
            return heightAbove;
        }

        public EnumFacing.Axis axis() {
            return axis;
        }

        public boolean carved() {
            return carved;
        }

        public Random random() {
            return random;
        }
    }

    /**
     * The query handed to {@link TreePalette#leaf(LeafQuery)} for one cell.
     */
    final class LeafQuery {
        private final BlockPos world;
        private final Vector3f local;
        private final Vector3f anchor;
        private final float toAnchor;
        private final boolean primary;
        private final Random random;

        /**
         * @param world    the block being written
         * @param local    the same position in tree-local coordinates
         * @param anchor   the canopy anchor this leaf belongs to, in tree-local coordinates
         * @param toAnchor distance from {@code local} to {@code anchor}, in blocks
         * @param primary  {@code true} for the one anchor that dominates the tree's silhouette - the
         *                 highest, breaking ties on size. Lets a palette put a feature on the tree once
         *                 (a face, a crown, a single fruiting cluster) instead of once per canopy lobe,
         *                 which a purely anchor-relative mark cannot express
         * @param random   the tree's random source
         */
        public LeafQuery(
                BlockPos world,
                Vector3f local,
                Vector3f anchor,
                float toAnchor,
                boolean primary,
                Random random
        ) {
            this.world = world;
            this.local = local;
            this.anchor = anchor;
            this.toAnchor = toAnchor;
            this.primary = primary;
            this.random = random;
        }

        public BlockPos world() {
            return world;
        }

        public Vector3f local() {
            return local;
        }

        public Vector3f anchor() {
            return anchor;
        }

        public float toAnchor() {
            return toAnchor;
        }

        public boolean primary() {
            return primary;
        }

        public Random random() {
            return random;
        }
    }
}
