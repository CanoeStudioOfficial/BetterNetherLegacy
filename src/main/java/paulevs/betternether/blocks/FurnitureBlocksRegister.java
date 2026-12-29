package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.canoestudio.retrofuturetrailsandtales.bookshelf.BlockChiseledBookshelf;
import com.canoestudio.retrofuturetrailsandtales.hangingsign.BlockHangingSign;
import com.canoestudio.retrofuturetrailsandtales.hangingsign.HangingWood;
import com.canoestudio.retrofuturetrailsandtales.hangingsign.ItemHangingSign;
import com.canoestudio.retrofuturetrickytrials.shelf.BlockShelf;
import com.canoestudio.retrofuturetrickytrials.shelf.ShelfContent;
import com.canoestudio.retrofuturetrickytrials.shelf.ShelfWood;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Wooden storage and furniture ported from BetterNether 26.3 (batch 8).
 */
public class FurnitureBlocksRegister
{
	private static final String[] FULL_WOODS = {
			"anchor_tree", "gloomwood", "gloomwood_dark", "mushroom_fir", "nether_mushroom",
			"nether_reed", "nether_sakura", "rubeus", "stalagnate", "wart", "willow"
	};
	private static final String[] FULL_TYPES = {
			"barrel", "chest", "composter", "chiseled_bookshelf", "chair", "bar_stool", "taburet"
	};
	private static final String[] VANILLA_WOODS = {
			"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "cherry", "mangrove", "bamboo", "crimson", "warped"
	};
	private static final String[] VANILLA_TYPES = { "chair", "bar_stool", "taburet" };
	private static final String[] CRIMSON_TYPES = { "barrel", "chest", "composter", "bookshelf", "crafting_table", "ladder" };

	private static final List<Block> RENDERS = new ArrayList<Block>();
	private static final Map<Block, Item> RENDER_ITEMS = new HashMap<Block, Item>();

	public static void register()
	{
		for (String wood : FULL_WOODS)
		{
			for (String type : FULL_TYPES)
			{
				registerFurniture(wood + "_" + type, false);
			}
		}
		registerFurniture("mushroom_fir_trimmed_chest", false);

		for (String wood : VANILLA_WOODS)
		{
			for (String type : VANILLA_TYPES)
			{
				registerFurniture(wood + "_" + type, false);
			}
		}
		for (String wood : new String[] { "crimson", "warped" })
		{
			for (String type : CRIMSON_TYPES)
			{
				registerFurniture(wood + "_" + type, false);
			}
		}

		registerFurniture("chair_cincinnasite", true);
		registerFurniture("bar_stool_cincinnasite", true);
		registerFurniture("taburet_cincinnasite", true);

		for (String wood : FULL_WOODS)
		{
			registerShelf(wood);
			registerHangingSigns(wood);
		}
	}

	private static MapColor shelfColor(String wood)
	{
		if (wood.equals("rubeus") || wood.equals("wart"))
			return MapColor.RED;
		if (wood.equals("anchor_tree") || wood.equals("stalagnate") || wood.equals("willow"))
			return MapColor.GREEN;
		if (wood.equals("gloomwood") || wood.equals("gloomwood_dark") || wood.equals("nether_reed"))
			return MapColor.CYAN;
		if (wood.equals("nether_sakura"))
			return MapColor.PINK;
		if (wood.equals("mushroom_fir"))
			return MapColor.BLUE;
		return MapColor.WOOD;
	}

	private static ShelfWood getOrCreateShelfWood(String wood)
	{
		for (ShelfWood sw : ShelfWood.values())
		{
			if (sw.name.equals(wood))
				return sw;
		}
		String enumName = wood.toUpperCase(Locale.ENGLISH);
		try
		{
			ShelfWood sw = EnumHelper.addEnum(ShelfWood.class, enumName,
					new Class<?>[] { String.class, String.class, String.class, String.class, MapColor.class, boolean.class },
					wood, "betternether_off", wood + "_planks", "stripped_" + wood + "_log", shelfColor(wood), Boolean.TRUE);
			if (sw != null)
				return sw;
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}
		return ShelfWood.OAK;
	}

	private static HangingWood getOrCreateHangingWood(String wood)
	{
		for (HangingWood hw : HangingWood.values())
		{
			if (hw.name.equals(wood))
				return hw;
		}
		String enumName = wood.toUpperCase(Locale.ENGLISH);
		try
		{
			HangingWood hw = EnumHelper.addEnum(HangingWood.class, enumName,
					new Class<?>[] { String.class, String.class, String.class, int.class },
					wood, "hanging_sign", "betternether_off", Integer.valueOf(-1));
			if (hw != null)
				return hw;
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}
		return HangingWood.OAK;
	}

	private static void registerShelf(String wood)
	{
		String name = wood + "_shelf";
		BlockShelf shelf = new BlockShelf(getOrCreateShelfWood(wood), SoundType.WOOD);
		shelf.setRegistryName(name);
		shelf.setTranslationKey(name);
		shelf.setCreativeTab(BetterNether.BN_TAB);
		ForgeRegistries.BLOCKS.register(shelf);
		Item item = new ShelfContent.ItemShelf(shelf);
		item.setRegistryName(name);
		item.setTranslationKey(name);
		item.setCreativeTab(BetterNether.BN_TAB);
		ForgeRegistries.ITEMS.register(item);
		RENDER_ITEMS.put(shelf, item);
		RENDERS.add(shelf);
	}

	private static void registerHangingSigns(String wood)
	{
		HangingWood hw = getOrCreateHangingWood(wood);
		BlockHangingSign.Ceiling ceiling = new BlockHangingSign.Ceiling(hw, SoundType.WOOD);
		ceiling.setRegistryName(wood + "_hanging_sign");
		ceiling.setTranslationKey(wood + "_hanging_sign");
		ceiling.setCreativeTab(BetterNether.BN_TAB);
		BlockHangingSign.Wall wall = new BlockHangingSign.Wall(hw, SoundType.WOOD);
		wall.setRegistryName(wood + "_hanging_wall_sign");
		wall.setTranslationKey(wood + "_hanging_wall_sign");
		wall.setCreativeTab(BetterNether.BN_TAB);
		ForgeRegistries.BLOCKS.register(ceiling);
		ForgeRegistries.BLOCKS.register(wall);
		ItemHangingSign item = new ItemHangingSign(ceiling, wall);
		item.setRegistryName(wood + "_hanging_sign");
		item.setTranslationKey(wood + "_hanging_sign");
		item.setCreativeTab(BetterNether.BN_TAB);
		ForgeRegistries.ITEMS.register(item);
		RENDER_ITEMS.put(ceiling, item);
		RENDERS.add(ceiling);
	}

	private static void registerFurniture(String name, boolean cincinnasite)
	{
		Material material = cincinnasite ? Material.IRON : Material.WOOD;
		MapColor color = cincinnasite ? MapColor.RED : (name.startsWith("crimson_") ? MapColor.RED : (name.startsWith("warped_") ? MapColor.CYAN : MapColor.WOOD));
		SoundType sound = cincinnasite ? SoundType.METAL : SoundType.WOOD;
		Block block;
		if (name.endsWith("_chest"))
		{
			block = new BlockBHChest(name, color, sound, 2.5F, 2.5F);
		}
		else if (name.endsWith("_barrel"))
		{
			block = new BlockBHBarrel(name, color, sound, 2.5F, 2.5F);
		}
		else if (name.endsWith("_composter"))
		{
			block = new BlockBHComposter(name, color, sound, 0.6F, 0.6F);
		}
		else if (name.endsWith("_chiseled_bookshelf"))
		{
			BlockChiseledBookshelf bookshelf = new BlockChiseledBookshelf(SoundType.WOOD,
					SoundEvents.UI_BUTTON_CLICK, SoundEvents.UI_BUTTON_CLICK,
					SoundEvents.ENTITY_ITEM_PICKUP, SoundEvents.ENTITY_ITEM_PICKUP);
			bookshelf.setRegistryName(name);
			bookshelf.setTranslationKey(name);
			bookshelf.setCreativeTab(BetterNether.BN_TAB);
			block = bookshelf;
		}
		else if (name.endsWith("_shelf"))
		{
			block = new BlockBHShelf(name, material, color, sound, cincinnasite ? 3.0F : 2.0F, cincinnasite ? 6.0F : 3.0F, 0);
		}
		else if (name.endsWith("_chair") || name.endsWith("_bar_stool") || name.endsWith("_taburet"))
		{
			float hardness = cincinnasite ? 3.0F : 2.0F;
			float resistance = cincinnasite ? 6.0F : 3.0F;
			block = new BlockBHSeat(name, material, color, sound, hardness, resistance, 0);
		}
		else if (name.endsWith("_hanging_sign"))
		{
			BlockBHCeilingHangingSign hangingSign = new BlockBHCeilingHangingSign(name, sound);
			ForgeRegistries.BLOCKS.register(hangingSign);
			ItemBlock signItem = new ItemBlock(hangingSign);
			signItem.setRegistryName(hangingSign.getRegistryName());
			signItem.setCreativeTab(BetterNether.BN_TAB);
			ForgeRegistries.ITEMS.register(signItem);
			hangingSign.setItem(signItem);
			RENDERS.add(hangingSign);
			return;
		}
		else
		{
			float hardness = cincinnasite ? 3.0F : 2.0F;
			float resistance = cincinnasite ? 6.0F : 3.0F;
			block = new BlockBHHorizontal(name, material, color, sound, hardness, resistance, 0);
		}
		ForgeRegistries.BLOCKS.register(block);
		ForgeRegistries.ITEMS.register(new ItemBlock(block)
				.setRegistryName(block.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		RENDERS.add(block);
	}

	@SideOnly(Side.CLIENT)
	public static void registerRender()
	{
		for (Block block : RENDERS)
		{
			Item item = RENDER_ITEMS.containsKey(block) ? RENDER_ITEMS.get(block) : Item.getItemFromBlock(block);
			if (item != null && item != Items.AIR)
			{
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0, new ModelResourceLocation(block.getRegistryName(), "inventory"));
			}
		}
	}
}
