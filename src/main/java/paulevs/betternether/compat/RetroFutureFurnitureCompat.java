package paulevs.betternether.compat;

import java.util.Locale;

import com.canoestudio.retrofuturetrailsandtales.bookshelf.BlockChiseledBookshelf;
import com.canoestudio.retrofuturetrickytrials.shelf.BlockShelf;
import com.canoestudio.retrofuturetrickytrials.shelf.ShelfWood;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.init.SoundEvents;
import net.minecraftforge.common.util.EnumHelper;

/**
 * RetroFuture furniture block factories (chiseled bookshelf / shelf). Registration is done through
 * RetroFuture's public ModernContent and ShelfItem APIs in {@link RetroFutureProvider}.
 */
final class RetroFutureFurnitureCompat
{
	private RetroFutureFurnitureCompat() {}

	static BlockChiseledBookshelf createChiseledBookshelfBlock()
	{
		return new BlockChiseledBookshelf(SoundType.WOOD,
				SoundEvents.UI_BUTTON_CLICK, SoundEvents.UI_BUTTON_CLICK,
				SoundEvents.ENTITY_ITEM_PICKUP, SoundEvents.ENTITY_ITEM_PICKUP);
	}

	static BlockShelf createShelfBlock(String wood, MapColor color)
	{
		return new BlockShelf(getOrCreateShelfWood(wood, color), SoundType.WOOD);
	}

	private static ShelfWood getOrCreateShelfWood(String wood, MapColor color)
	{
		for (ShelfWood sw : ShelfWood.values())
		{
			if (sw.name.equals(wood))
			{
				return sw;
			}
		}
		String enumName = wood.toUpperCase(Locale.ENGLISH);
		try
		{
			// New RetroFuture ShelfWood(name, owner, planks, strippedLog, mapColor, flammable).
			// Keep owner as a non-installed sentinel: ShelfWood.exists() stays false, so RF's own
			// ShelfContent does not auto-register a duplicate retrofuturecore:<wood>_shelf; BN
			// registers its betternether:<wood>_shelf explicitly with this enum value.
			// BetterNether's Nether woods are non-flammable, as the fallback shelf is.
			ShelfWood sw = EnumHelper.addEnum(ShelfWood.class, enumName,
					new Class<?>[] { String.class, String.class, String.class, String.class, MapColor.class, boolean.class },
					wood, "betternether_off", wood + "_planks", "stripped_" + wood + "_log", color, Boolean.FALSE);
			if (sw != null)
			{
				return sw;
			}
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}
		return ShelfWood.OAK;
	}
}
