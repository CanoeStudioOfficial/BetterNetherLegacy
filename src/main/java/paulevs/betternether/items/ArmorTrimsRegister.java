package paulevs.betternether.items;

import com.canoestudio.retrofuturecore.smithing.ArmorTrims;

/**
 * Hooks BetterNether armor into RetroFutureCore's armor trim backport.
 */
public class ArmorTrimsRegister
{
	public static void register()
	{
		ArmorTrims.drawOnIcon(item -> item instanceof BNItemArmor);
		ArmorTrims.moddedArmorSetting(() -> ArmorTrims.ModdedArmor.ALL);
	}
}
