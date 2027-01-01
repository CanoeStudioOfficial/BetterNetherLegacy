package paulevs.betternether.compat;

import com.canoestudio.retrofuturecore.api.CoreApi;
import com.canoestudio.retrofuturecore.smithing.ArmorTrims;

import paulevs.betternether.items.BNItemArmor;

/**
 * RetroFutureCore armor trim compatibility entry (loaded only on the RetroFuture path).
 */
public final class RetroFutureArmorTrimsCompat
{
	private RetroFutureArmorTrimsCompat() {}

	public static void register()
	{
		CoreApi.moddedArmorSetting(() -> ArmorTrims.ModdedArmor.ALL);
		CoreApi.drawTrimOnIcon(item -> item instanceof BNItemArmor);
	}
}
