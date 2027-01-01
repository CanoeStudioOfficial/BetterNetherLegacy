package paulevs.betternether.compat;

import net.minecraftforge.fml.common.Loader;

/**
 * Optional RetroFuture detection. RetroFuture 2.0 ships all modules as the single
 * {@code retrofuturecore} mod; actual API calls live in the RetroFuture-only adapters
 * ({@link RetroFutureProvider} and the client compatibility helper), which are loaded
 * only after {@link #hasCore()} is true.
 */
public final class RetroFutureCompat
{
	public static final String MODID = "retrofuturecore";

	private RetroFutureCompat() {}

	public static boolean isModLoaded(String modid)
	{
		try
		{
			return Loader.isModLoaded(modid);
		}
		catch (Throwable ignored)
		{
			return false;
		}
	}

	public static boolean hasCore()
	{
		return isModLoaded(MODID);
	}

	/** Kept for source compatibility: unified RetroFuture ships all modules in one mod. */
	public static boolean hasNetherUpdate()
	{
		return hasCore();
	}

	public static boolean hasTrailsAndTales()
	{
		return hasCore();
	}

	public static boolean hasTrickyTrials()
	{
		return hasCore();
	}

	public static boolean hasLushCave()
	{
		return hasCore();
	}
}
