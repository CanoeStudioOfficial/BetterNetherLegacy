package paulevs.betternether.compat;

import net.minecraftforge.fml.common.Loader;

/**
 * Mod-presence helper kept for source compatibility. The FFD branch does not
 * ship RetroFuture API adapters or require RetroFuture at compile/runtime.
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
