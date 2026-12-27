package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.List;

import com.canoestudio.retrofuturetrailsandtales.bookshelf.BlockChiseledBookshelf;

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
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.tileentities.TileEntityBHShelf;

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
			"barrel", "chest", "composter", "shelf", "chiseled_bookshelf", "hanging_sign", "chair", "bar_stool", "taburet"
	};
	private static final String[] VANILLA_WOODS = {
			"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "cherry", "mangrove", "bamboo", "crimson", "warped"
	};
	private static final String[] VANILLA_TYPES = { "chair", "bar_stool", "taburet" };
	private static final String[] CRIMSON_TYPES = { "barrel", "chest", "composter", "bookshelf", "crafting_table", "ladder" };

	private static final List<Block> RENDERS = new ArrayList<Block>();

	public static void register()
	{
		GameRegistry.registerTileEntity(TileEntityBHShelf.class, new ResourceLocation("betternether", "shelf"));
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
			registerHangingWallSign(wood + "_hanging_wall_sign");
		}
	}

	private static void registerHangingWallSign(String name)
	{
		BlockBHHangingSign block = new BlockBHHangingSign(name, SoundType.WOOD);
		ForgeRegistries.BLOCKS.register(block);
		ItemBlock item = new ItemBlock(block);
		item.setRegistryName(block.getRegistryName());
		item.setCreativeTab(BetterNether.BN_TAB);
		ForgeRegistries.ITEMS.register(item);
		block.setItem(item);
		RENDERS.add(block);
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
			Item item = Item.getItemFromBlock(block);
			if (item != null && item != Items.AIR)
			{
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0, new ModelResourceLocation(block.getRegistryName(), "inventory"));
			}
		}
	}
}
