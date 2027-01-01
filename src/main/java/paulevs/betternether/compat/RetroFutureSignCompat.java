package paulevs.betternether.compat;

import com.canoestudio.retrofuturecore.wood.WoodKind;
import com.canoestudio.retrofuturecore.wood.WoodSign;

import net.minecraft.block.material.MapColor;
import net.minecraft.item.Item;
import paulevs.betternether.BetterNether;
import paulevs.betternether.tileentities.TileEntityBHRFSign;

/**
 * RetroFuture 路径的普通告示牌实现（站立/墙挂 + SignItem + WoodSign.Tile）。
 */
public final class RetroFutureSignCompat
{
	private static boolean tileRegistered;

	private RetroFutureSignCompat() {}

	public static CompatSignSet createWoodSigns(String wood, String name, String wallName,
			MapColor planksColor, MapColor barkColor)
	{
		registerTile();
		WoodKind kind = new WoodKind("betternether", wood, planksColor, barkColor);
		WoodSign.Standing standing = new WoodSign.Standing(kind, TileEntityBHRFSign::new);
		WoodSign.Wall wall = new WoodSign.Wall(kind, TileEntityBHRFSign::new);
		standing.setRegistryName(name);
		standing.setTranslationKey(name);
		standing.setCreativeTab(BetterNether.BN_TAB);
		wall.setRegistryName(wallName);
		wall.setTranslationKey(wallName);
		wall.setCreativeTab(BetterNether.BN_TAB);
		Item item = new WoodSign.SignItem(standing, wall, 200)
				.setRegistryName(name)
				.setTranslationKey(name)
				.setCreativeTab(BetterNether.BN_TAB);
		return new CompatSignSet(standing, wall, item);
	}

	private static synchronized void registerTile()
	{
		if (!tileRegistered)
		{
			tileRegistered = true;
			WoodSign.registerTile(TileEntityBHRFSign.class, "betternether");
		}
	}
}
