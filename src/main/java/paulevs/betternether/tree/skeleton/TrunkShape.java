package paulevs.betternether.tree.skeleton;

import paulevs.betternether.tree.TreeSpace;

import java.util.Random;

/**
 * Builds the woody skeleton of a tree.
 * <p>
 * The counterpart of vanilla's {@code TrunkPlacer}, with two differences that the shapes in this library
 * need and vanilla's cannot express: the result is geometry (tapered segments) rather than blocks, and
 * the shape is handed the {@link TreeSpace} so it can fit itself to the room available instead of being
 * clipped afterwards.
 */
@FunctionalInterface
public interface TrunkShape {
    Skeleton build(TreeSpace space, Random random);
}
