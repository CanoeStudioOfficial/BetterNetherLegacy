package paulevs.betternether.items;

import paulevs.betternether.compat.ModernCompat;

/**
 * Hooks BetterNether armor into the selected modern content provider's armor trim backport.
 */
public class ArmorTrimsRegister
{
	public static void register()
	{
		ModernCompat.registerArmorTrims();
	}
}
