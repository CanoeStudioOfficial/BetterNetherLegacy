package paulevs.betternether.noise;

import java.util.Random;

/**
 * Local Simplex noise facade so world generation does not require RetroFutureCore.
 */
public final class SimplexNoise
{
	private final OpenSimplexNoise noise;

	public SimplexNoise(Random random)
	{
		this.noise = new OpenSimplexNoise(random.nextLong());
	}

	public float get(double x, double y)
	{
		return (float) noise.eval(x, y);
	}

	public float get(double x, double y, double z)
	{
		return (float) noise.eval(x, y, z);
	}
}
