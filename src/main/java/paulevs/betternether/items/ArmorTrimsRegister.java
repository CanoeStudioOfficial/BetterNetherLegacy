package paulevs.betternether.items;

import paulevs.betternether.compat.FarmerFutureArmorTrimsCompat;
import paulevs.betternether.compat.ModernCompat;
import paulevs.betternether.compat.RetroFutureCompat;
import paulevs.betternether.compat.RetroFutureArmorTrimsCompat;

/**
 * Hooks BetterNether armor into RetroFutureCore or Farmer's Future Delight armor trim backports.
 */
public class ArmorTrimsRegister
{
	public static void register()
	{
		if (RetroFutureCompat.hasCore())
		{
			RetroFutureArmorTrimsCompat.register();
		}
		else if (ModernCompat.isFarmerFutureDelight())
		{
			FarmerFutureArmorTrimsCompat.register();
		}
	}
}
