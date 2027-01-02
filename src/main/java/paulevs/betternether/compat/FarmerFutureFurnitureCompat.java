package paulevs.betternether.compat;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import xy177.farmersfuturedelight.common.block.BlockChiseledBookshelf;
import xy177.farmersfuturedelight.common.block.BlockDisplayShelf;
import paulevs.betternether.BetterNether;

/**
 * Farmer's Future Delight 路径的家具实现（雕纹书架 / 完整展示架）。
 */
public final class FarmerFutureFurnitureCompat
{
	private FarmerFutureFurnitureCompat() {}

	public static Block createChiseledBookshelf(String name)
	{
		BlockChiseledBookshelf bookshelf = new BlockChiseledBookshelf();
		bookshelf.setRegistryName(BetterNether.MODID, name);
		bookshelf.setTranslationKey(name);
		bookshelf.setCreativeTab(BetterNether.BN_TAB);
		return bookshelf;
	}

	public static CompatBlockItem createShelf(String name, String wood, MapColor color)
	{
		// BetterNether's Nether wood shelves are non-flammable, matching the fallback shelf.
		BlockDisplayShelf shelf = new BlockDisplayShelf(name, color, false);
		shelf.setRegistryName(BetterNether.MODID, name);
		shelf.setTranslationKey(name);
		shelf.setCreativeTab(BetterNether.BN_TAB);
		Item item = new ItemBlock(shelf);
		item.setRegistryName(BetterNether.MODID, name);
		item.setTranslationKey(name);
		item.setCreativeTab(BetterNether.BN_TAB);
		return new CompatBlockItem(shelf, item);
	}
}
