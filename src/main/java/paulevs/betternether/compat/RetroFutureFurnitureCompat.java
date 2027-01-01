package paulevs.betternether.compat;

import java.util.Locale;

import com.canoestudio.retrofuturetrailsandtales.bookshelf.BlockChiseledBookshelf;
import com.canoestudio.retrofuturetrickytrials.shelf.BlockShelf;
import com.canoestudio.retrofuturetrickytrials.shelf.ShelfContent;
import com.canoestudio.retrofuturetrickytrials.shelf.ShelfWood;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraftforge.common.util.EnumHelper;
import paulevs.betternether.BetterNether;

/**
 * RetroFuture 路径的家具实现（雕纹书架 / 完整架子），只在 RF 存在时加载。
 */
public final class RetroFutureFurnitureCompat
{
	private RetroFutureFurnitureCompat() {}

	public static Block createChiseledBookshelf(String name)
	{
		BlockChiseledBookshelf bookshelf = new BlockChiseledBookshelf(SoundType.WOOD,
				SoundEvents.UI_BUTTON_CLICK, SoundEvents.UI_BUTTON_CLICK,
				SoundEvents.ENTITY_ITEM_PICKUP, SoundEvents.ENTITY_ITEM_PICKUP);
		bookshelf.setRegistryName(name);
		bookshelf.setTranslationKey(name);
		bookshelf.setCreativeTab(BetterNether.BN_TAB);
		return bookshelf;
	}

	public static CompatBlockItem createShelf(String name, String wood, MapColor color)
	{
		ShelfWood shelfWood = getOrCreateShelfWood(wood, color);
		BlockShelf shelf = new BlockShelf(shelfWood, SoundType.WOOD);
		shelf.setRegistryName(name);
		shelf.setTranslationKey(name);
		shelf.setCreativeTab(BetterNether.BN_TAB);
		Item item = new ShelfContent.ItemShelf(shelf);
		item.setRegistryName(name);
		item.setTranslationKey(name);
		item.setCreativeTab(BetterNether.BN_TAB);
		return new CompatBlockItem(shelf, item);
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
			ShelfWood sw = EnumHelper.addEnum(ShelfWood.class, enumName,
					new Class<?>[] { String.class, String.class, String.class, String.class, MapColor.class, boolean.class },
					wood, "betternether_off", wood + "_planks", "stripped_" + wood + "_log", color, Boolean.TRUE);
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
