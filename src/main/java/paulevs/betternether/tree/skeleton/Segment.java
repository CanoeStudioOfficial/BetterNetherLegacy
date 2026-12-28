package paulevs.betternether.tree.skeleton;

import net.minecraft.util.EnumFacing;

import paulevs.betternether.tree.math.Vector3f;
import paulevs.betternether.tree.math.Volume;
import paulevs.betternether.tree.math.Volumes;

/**
 * One tapered run of wood, in tree-local coordinates (origin = the block the tree grows from).
 */
public final class Segment {
    private final Vector3f from;
    private final Vector3f to;
    private final float radiusFrom;
    private final float radiusTo;

    /**
     * @param from       start of the run
     * @param to         end of the run
     * @param radiusFrom radius at {@code from}, in blocks
     * @param radiusTo   radius at {@code to}
     */
    public Segment(Vector3f from, Vector3f to, float radiusFrom, float radiusTo) {
        this.from = from;
        this.to = to;
        this.radiusFrom = radiusFrom;
        this.radiusTo = radiusTo;
    }

    public Vector3f from() {
        return from;
    }

    public Vector3f to() {
        return to;
    }

    public float radiusFrom() {
        return radiusFrom;
    }

    public float radiusTo() {
        return radiusTo;
    }

    public Volume toVolume() {
        return Volumes.capsule(from, to, radiusFrom, radiusTo);
    }

    public float maxRadius() {
        return Math.max(radiusFrom, radiusTo);
    }

    /**
     * The axis a {@code RotatedPillarBlock} log should use for this run.
     * <p>
     * Picked from the dominant component of the direction rather than from the block's position, so a
     * near-horizontal branch gets horizontal logs along its whole length instead of flipping axis
     * wherever the rasterised cells happen to step sideways.
     */
    public EnumFacing.Axis axis() {
        final float dx = Math.abs(to.x - from.x);
        final float dy = Math.abs(to.y - from.y);
        final float dz = Math.abs(to.z - from.z);
        if (dy >= dx && dy >= dz) return EnumFacing.Axis.Y;
        return dx >= dz ? EnumFacing.Axis.X : EnumFacing.Axis.Z;
    }
}
