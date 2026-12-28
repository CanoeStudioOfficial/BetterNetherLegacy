package paulevs.betternether.tree.features.configs;

/**
 * The placement parameters shared by every naturally grown tree.
 *
 * <h2>26.3 shape, 1.12.2 body</h2>
 * 26.3 deleted the empty {@code FeatureConfiguration} marker, so this is a plain value object with the
 * same {@code natural} / {@code distance} fields and defaults as the high version. The high version
 * additionally serialises these fields through a Mojang {@code MapCodec}; 1.12.2 has no feature codecs,
 * so that part is dropped and the fields are simply constructed in code.
 */
public class NaturalTreeConfiguration {
    private static final NaturalTreeConfiguration NATURAL = new NaturalTreeConfiguration(true, 7);
    private static final NaturalTreeConfiguration USER = new NaturalTreeConfiguration(false, 7);
    private static final NaturalTreeConfiguration NATURAL_LARGE = new NaturalTreeConfiguration(true, 13);
    private static final NaturalTreeConfiguration USER_LARGE = new NaturalTreeConfiguration(false, 13);
    public final boolean natural;
    public final int distance;
    public final int manDist;

    public NaturalTreeConfiguration(boolean natural, int distance) {
        this.natural = natural;
        this.distance = distance;
        this.manDist = (int) Math.ceil(distance * 1.5);
    }

    public static NaturalTreeConfiguration natural() {
        return NATURAL;
    }

    public static NaturalTreeConfiguration userGrown() {
        return USER;
    }

    public static NaturalTreeConfiguration naturalLarge() {
        return NATURAL_LARGE;
    }

    public static NaturalTreeConfiguration userGrownLarge() {
        return USER_LARGE;
    }
}
