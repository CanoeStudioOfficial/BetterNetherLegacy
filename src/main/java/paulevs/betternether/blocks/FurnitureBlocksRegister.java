package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.compat.FarmerFutureFurnitureCompat;
import paulevs.betternether.compat.ModernCompat;
import paulevs.betternether.compat.RetroFutureCompat;
import paulevs.betternether.compat.RetroFutureFurnitureCompat;
import paulevs.betternether.items.ItemBHHangingSign;

/**
 * Wooden storage and furniture ported from BetterNether 26.3 (batch 8).
 * 书架/吊牌使用自有实现，雕纹书架按 RetroFuture / FFD 提供方二选一生成。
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
		if (!RENDERS.isEmpty())
		{
			return;
		}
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

	private static void registerShelf(String wood)
	{
		String name = wood + "_shelf";
		paulevs.betternether.compat.CompatBlockItem entry;
		if (RetroFutureCompat.hasTrickyTrials())
		{
			entry = RetroFutureFurnitureCompat.createShelf(name, wood, shelfColor(wood));
		}
		else if (ModernCompat.isFarmerFutureDelight())
		{
			entry = FarmerFutureFurnitureCompat.createShelf(name, wood, shelfColor(wood));
		}
		else
		{
			BlockBHShelf shelf = new BlockBHShelf(name, Material.WOOD, shelfColor(wood), SoundType.WOOD, 2.0F, 3.0F, 0);
			Item item = new ItemBlock(shelf);
			item.setRegistryName(name);
			item.setTranslationKey(name);
			item.setCreativeTab(BetterNether.BN_TAB);
			entry = new paulevs.betternether.compat.CompatBlockItem(shelf, item);
		}
		ForgeRegistries.BLOCKS.register(entry.block);
		ForgeRegistries.ITEMS.register(entry.item);
		RENDER_ITEMS.put(entry.block, entry.item);
		RENDERS.add(entry.block);
	}

	private static void registerHangingSigns(String wood)
	{
		String name = wood + "_hanging_sign";
		String wallName = wood + "_hanging_wall_sign";
		if (ModernCompat.isFarmerFutureDelight() && !RetroFutureCompat.hasCore())
		{
			paulevs.betternether.compat.CompatSignSet signs = paulevs.betternether.compat.FarmerFutureSignCompat.createHangingSigns(wood, name, wallName);
			ForgeRegistries.BLOCKS.register(signs.primary);
			ForgeRegistries.BLOCKS.register(signs.secondary);
			ForgeRegistries.ITEMS.register(signs.item);
			RENDER_ITEMS.put(signs.primary, signs.item);
			RENDERS.add(signs.primary);
			return;
		}
		BlockBHCeilingHangingSign ceiling = new BlockBHCeilingHangingSign(name, SoundType.WOOD);
		BlockBHHangingSign wall = new BlockBHHangingSign(wallName, SoundType.WOOD);
		ForgeRegistries.BLOCKS.register(ceiling);
		ForgeRegistries.BLOCKS.register(wall);
		ItemBHHangingSign item = new ItemBHHangingSign(ceiling, wall);
		item.setRegistryName(name);
		item.setTranslationKey(name);
		ceiling.setItem(item);
		wall.setItem(item);
		ForgeRegistries.ITEMS.register(item);
		RENDER_ITEMS.put(ceiling, item);
		RENDERS.add(ceiling);
	}

	private static Block createChiseledBookshelf(String name)
	{
		if (RetroFutureCompat.hasTrailsAndTales())
		{
			return RetroFutureFurnitureCompat.createChiseledBookshelf(name);
		}
		if (ModernCompat.isFarmerFutureDelight())
		{
			return FarmerFutureFurnitureCompat.createChiseledBookshelf(name);
		}
		BlockSimple fallback = new BlockSimple(name, Material.WOOD, MapColor.WOOD, SoundType.WOOD, 1.5F, 5.0F);
		return fallback;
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
			block = createChiseledBookshelf(name);
		}
		else if (name.endsWith("_chair") || name.endsWith("_bar_stool") || name.endsWith("_taburet"))
		{
			float hardness = cincinnasite ? 3.0F : 2.0F;
			float resistance = cincinnasite ? 6.0F : 3.0F;
			block = new BlockBHSeat(name, material, color, sound, hardness, resistance, 0);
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
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0,
						new ModelResourceLocation(block.getRegistryName(), "inventory"));
			}
		}
	}
}
