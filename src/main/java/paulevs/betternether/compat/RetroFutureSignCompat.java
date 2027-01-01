package paulevs.betternether.compat;

import com.canoestudio.retrofuturecore.api.SignItem;
import com.canoestudio.retrofuturecore.wood.WoodKind;
import com.canoestudio.retrofuturecore.wood.WoodSign;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.BetterNether;
import paulevs.betternether.tileentities.TileEntityBHRFSign;

/**
 * RetroFuture path for standard signs, registered through the public SignItem API with a
 * custom WoodKind and BN's own sign tile.
 */
public final class RetroFutureSignCompat
{
	private RetroFutureSignCompat() {}

	public static CompatSignSet registerWoodSigns(String wood, String name, String wallName,
			MapColor planksColor, MapColor barkColor)
	{
		WoodKind kind = new WoodKind(BetterNether.MODID, wood, planksColor, barkColor);
		RegistryEvent.Register<Block> blockEvent = ModernCompat.registerEvent(ForgeRegistries.BLOCKS);
		RegistryEvent.Register<Item> itemEvent = ModernCompat.registerEvent(ForgeRegistries.ITEMS);
		ResourceLocation signId = new ResourceLocation(BetterNether.MODID, name);
		ResourceLocation wallId = new ResourceLocation(BetterNether.MODID, wallName);

		WoodSign.Standing standing = SignItem.registerBlock(blockEvent, signId,
				SignItem.standing(kind, TileEntityBHRFSign::new, false));
		WoodSign.Wall wall = SignItem.registerBlock(blockEvent, wallId,
				SignItem.wall(kind, TileEntityBHRFSign::new, false));
		WoodSign.registerTile(TileEntityBHRFSign.class, BetterNether.MODID);
		WoodSign.SignItem item = SignItem.register(itemEvent, signId, standing, wall, 200);

		// Keep BN's legacy translation keys and creative tab after RF's public registration.
		standing.setTranslationKey(name);
		wall.setTranslationKey(wallName);
		standing.setCreativeTab(BetterNether.BN_TAB);
		wall.setCreativeTab(BetterNether.BN_TAB);
		item.setTranslationKey(name);
		item.setCreativeTab(BetterNether.BN_TAB);
		return new CompatSignSet(standing, wall, item);
	}
}
