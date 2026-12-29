package paulevs.betternether.tree;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.tree.math.Vector3f;

/**
 * Local replacement for {@code de.ambertation.wover.feature.api.WriteZone}.
 *
 * <h2>Why this is trivial in 1.12.2</h2>
 * In 1.21 a feature decorating a chunk runs inside a {@code WorldGenRegion} that only lets it write the
 * 3x3 chunks around the one being decorated, so {@code WriteZone} describes that horizontal box and
 * {@link #fitRadius}/{@link #fitSegment} shrink a shape to what fits instead of letting it be clipped.
 * 1.12.2 has no such region: writes made while a chunk is being populated go straight to the
 * {@link World}, so there is no box to fit against and every tree is grown at its full size, exactly
 * like the high version's unbounded zone (sapling growth, tests).
 * <p>
 * The interface is kept so the tree library's call sites ({@link TreeSpace}) stay identical to the high
 * version, and it also owns the {@link World}/{@link BlockPos}/{@link IBlockState} write helper.
 */
public interface WriteZone {
    /**
     * A zone with no horizontal limit: every fit is a no-op and every position may be written.
     */
    WriteZone UNBOUNDED = new WriteZone() {
        @Override
        public boolean contains(int x, int z) {
            return true;
        }

        @Override
        public float fitRadius(int x, int z, float radius, float minRadius) {
            return radius;
        }

        @Override
        public Vector3f fitSegment(Vector3f start, Vector3f end, BlockPos origin, float radius) {
            return end;
        }

        @Override
        public boolean setBlock(World level, BlockPos pos, IBlockState state, int flags) {
            return paulevs.betternether.world.WorldUtils.setBlockState(level, pos, state, flags);
        }
    };

    /**
     * The horizontal zone a feature decorating {@code level} may touch.
     * <p>
     * 1.12.2 writes to the world directly during chunk population, so there is no write restriction and
     * the unbounded zone is returned.
     */
    static WriteZone of(World level) {
        return UNBOUNDED;
    }

    /**
     * Whether the column at world {@code (x, z)} lies inside this zone.
     */
    boolean contains(int x, int z);

    /**
     * {@code radius} shrunk to what fits around a point, or a negative number when not even
     * {@code minRadius} fits.
     */
    float fitRadius(int x, int z, float radius, float minRadius);

    /**
     * {@code end} pulled back along the segment until a branch of the given radius fits. Direction is
     * preserved, so a radial fan of branches keeps its angles.
     */
    Vector3f fitSegment(Vector3f start, Vector3f end, BlockPos origin, float radius);

    /**
     * Writes {@code state} at {@code pos} if the position is inside this zone.
     */
    default boolean setBlock(World level, BlockPos pos, IBlockState state, int flags) {
        if (!contains(pos.getX(), pos.getZ())) return false;
        return paulevs.betternether.world.WorldUtils.setBlockState(level, pos, state, flags);
    }
}
