package paulevs.betternether.tree.skeleton;

import paulevs.betternether.tree.math.Vector3f;

/**
 * A point where foliage attaches to the skeleton, in tree-local coordinates.
 * <p>
 * The equivalent of vanilla's {@code FoliagePlacer.FoliageAttachment}, with one addition: {@code scale}
 * lets a {@link paulevs.betternether.tree.canopy.CanopyShape} size itself relative to the branch it hangs
 * on, so a fan of unequal branches does not get identical canopies stapled to it.
 */
public final class Anchor {
    private final Vector3f position;
    private final float scale;

    /**
     * @param position where the canopy is centred
     * @param scale    multiplier on the canopy's nominal size, normally around 1
     */
    public Anchor(Vector3f position, float scale) {
        this.position = position;
        this.scale = scale;
    }

    public Anchor(Vector3f position) {
        this(position, 1.0F);
    }

    public Vector3f position() {
        return position;
    }

    public float scale() {
        return scale;
    }
}
