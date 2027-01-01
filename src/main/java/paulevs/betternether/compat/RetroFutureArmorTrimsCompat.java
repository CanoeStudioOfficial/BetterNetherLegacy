package paulevs.betternether.compat;

import com.canoestudio.retrofuturecore.smithing.ArmorTrims;

import paulevs.betternether.items.BNItemArmor;

/**
 * RetroFutureCore 护甲纹饰兼容入口（仅 RF 路径加载）。
 */
public final class RetroFutureArmorTrimsCompat
{
	private RetroFutureArmorTrimsCompat() {}

	public static void register()
	{
		ArmorTrims.drawOnIcon(item -> item instanceof BNItemArmor);
		ArmorTrims.moddedArmorSetting(() -> ArmorTrims.ModdedArmor.ALL);
	}
}
