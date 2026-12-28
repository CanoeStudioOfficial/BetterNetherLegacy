package paulevs.betternether.tree;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.tree.math.Vector3f;

/**
 * Where a tree is being grown and how much room it has.
 *
 * <h2>Why the room matters</h2>
 * During world generation a feature may only touch the chunks its {@code ChunkStep} declares - the 3x3
 * around the one being decorated. A canopy that ignores that gets sliced off on a flat plane at the
 * boundary. {@link WriteZone} already knows how to <em>fit</em> geometry to the available room rather
 * than clip it; this object is the handle every shape in the library receives so it can do the fitting
 * before it commits to a size. Outside world generation (sapling growth, tests) the zone is
 * {@link WriteZone#UNBOUNDED} and every fit is a no-op.
 */
public final class TreeSpace {
    private final BlockPos origin;
    private final WriteZone zone;

    /**
     * @param origin the block the tree grows from - tree-local {@code (0, 0, 0)}
     * @param zone   the horizontal box that may be touched
     */
    public TreeSpace(BlockPos origin, WriteZone zone) {
        this.origin = origin;
        this.zone = zone;
    }

    public static TreeSpace of(World level, BlockPos origin) {
        return new TreeSpace(origin, WriteZone.of(level));
    }

    /**
     * An unbounded space, for tests and for growth in a live level.
     */
    public static TreeSpace unbounded(BlockPos origin) {
        return new TreeSpace(origin, WriteZone.UNBOUNDED);
    }

    public BlockPos origin() {
        return origin;
    }

    public WriteZone zone() {
        return zone;
    }

    /**
     * {@code radius} shrunk to what fits around a tree-local point, or a negative number when not even
     * {@code minRadius} fits.
     */
    public float fitRadius(Vector3f localCentre, float radius, float minRadius) {
        return zone.fitRadius(
                origin.getX() + Math.round(localCentre.x),
                origin.getZ() + Math.round(localCentre.z),
                radius, minRadius
        );
    }

    /**
     * {@code end} pulled back along the segment until a branch of the given radius fits. Direction is
     * preserved, so a radial fan of branches keeps its angles.
     */
    public Vector3f fitSegment(Vector3f start, Vector3f end, float radius) {
        return zone.fitSegment(start, end, origin, radius);
    }

    public boolean canWrite(int localX, int localZ) {
        return zone.contains(origin.getX() + localX, origin.getZ() + localZ);
    }
}
