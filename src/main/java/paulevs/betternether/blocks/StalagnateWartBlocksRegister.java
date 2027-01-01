package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemSlab;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.items.ItemBHWoodSign;

/**
 * Completes the high-version stalagnate and wart wood sets (batch 17).
 * 不依赖 RetroFuture 的 WoodBlocks/WoodSign 类，FFD 环境下同样可用。
 */
public class StalagnateWartBlocksRegister
{
	private static final List<Block> RENDERS = new ArrayList<Block>();
	private static final List<Item> ITEM_RENDERS = new ArrayList<Item>();

	public static void register()
	{
		if (!RENDERS.isEmpty() || !ITEM_RENDERS.isEmpty())
		{
			return;
		}
		registerStalagnate();
		registerWart();
	}

	private static void registerStalagnate()
	{
		registerBlock(new BlockBHPillar("stalagnate_log", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("stalagnate_stripped_log", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("stalagnate_stripped_bark", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 2.0F, 3.0F, 0));
		Block planks = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", "stalagnate_planks"));
		if (planks == null)
		{
			planks = registerBlock(new BlockSimple("stalagnate_planks", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 2.0F, 3.0F));
		}
		registerBlock(nameBlock(new BlockBNStairs("stalagnate_stairs", planks, SoundType.WOOD, 2.0F, 3.0F), "stalagnate_stairs"));
		registerSlab("stalagnate_slab", "stalagnate_slab_double", MapColor.WOOD);
		registerBlock(nameBlock(new WoodenFence("stalagnate_fence", MapColor.WOOD), "stalagnate_fence"));
		registerBlock(nameBlock(new BlockWoodenGate("stalagnate_gate"), "stalagnate_gate"));
		registerDoor("stalagnate_door");
		registerBlock(new BlockBHTrapDoor("stalagnate_trapdoor", MapColor.WOOD, SoundType.WOOD));
		registerBlock(nameBlock(new BlockPlateWooden("stalagnate_plate"), "stalagnate_plate"));
		registerBlock(nameBlock(new BlockWoodenButton("stalagnate_button"), "stalagnate_button"));
		registerSign("stalagnate", "stalagnate_sign", "stalagnate_wall_sign", MapColor.WOOD);
		registerBlock(new BlockBHLadder("stalagnate_ladder"));
		registerBlock(new BlockSimple("stalagnate_bookshelf", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 1.5F, 5.0F));
		registerBlock(new BlockBHCraftingTable("stalagnate_crafting_table", MapColor.WOOD));
	}

	private static void registerWart()
	{
		registerBlock(new BlockBHPillar("wart_log", Material.WOOD, MapColor.RED, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("wart_bark", Material.WOOD, MapColor.RED, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("wart_stripped_log", Material.WOOD, MapColor.RED, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("wart_stripped_bark", Material.WOOD, MapColor.RED, SoundType.WOOD, 2.0F, 3.0F, 0));

		Block planks = registerBlock(new BlockSimple("wart_planks", Material.WOOD, MapColor.RED, SoundType.WOOD, 2.0F, 3.0F));
		registerBlock(nameBlock(new BlockBNStairs("wart_stairs", planks, SoundType.WOOD, 2.0F, 3.0F), "wart_stairs"));
		registerSlab("wart_slab", "wart_slab_double", MapColor.RED);
		registerBlock(nameBlock(new WoodenFence("wart_fence", MapColor.RED), "wart_fence"));
		registerBlock(nameBlock(new BlockWoodenGate("wart_gate"), "wart_gate"));
		registerDoor("wart_door");
		registerBlock(new BlockBHTrapDoor("wart_trapdoor", MapColor.RED, SoundType.WOOD));
		registerBlock(nameBlock(new BlockPlateWooden("wart_plate"), "wart_plate"));
		registerBlock(nameBlock(new BlockWoodenButton("wart_button"), "wart_button"));
		registerSign("wart", "wart_sign", "wart_wall_sign", MapColor.RED);
		registerBlock(new BlockBHLadder("wart_ladder"));
		registerBlock(new BlockSimple("wart_bookshelf", Material.WOOD, MapColor.RED, SoundType.WOOD, 1.5F, 5.0F));
		registerBlock(new BlockBHCraftingTable("wart_crafting_table", MapColor.RED));
	}

	private static <T extends Block> T nameBlock(T block, String name)
	{
		block.setRegistryName(name);
		block.setTranslationKey(name);
		block.setCreativeTab(BetterNether.BN_TAB);
		return block;
	}

	private static void registerSlab(String halfName, String doubleName, MapColor color)
	{
		BlockBHWoodSlab.Half half = new BlockBHWoodSlab.Half(halfName, Material.WOOD, color, SoundType.WOOD);
		BlockBHWoodSlab.Double dbl = new BlockBHWoodSlab.Double(doubleName, Material.WOOD, color, SoundType.WOOD, half);
		ForgeRegistries.BLOCKS.register(half);
		ForgeRegistries.BLOCKS.register(dbl);
		ForgeRegistries.ITEMS.register(new ItemSlab(half, (BlockSlab) half, (BlockSlab) dbl)
				.setRegistryName(half.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		RENDERS.add(half);
	}

	private static void registerDoor(String name)
	{
		BlockBNDoor door = new BlockBNDoor(name, Material.WOOD, SoundType.WOOD);
		ForgeRegistries.BLOCKS.register(door);
		Item doorItem = new ItemDoor(door).setRegistryName(name).setTranslationKey(name).setCreativeTab(BetterNether.BN_TAB);
		door.setItem(doorItem);
		ForgeRegistries.ITEMS.register(doorItem);
		ITEM_RENDERS.add(doorItem);
	}

	private static void registerSign(String wood, String name, String wallName, MapColor color)
	{
		paulevs.betternether.compat.CompatSignSet signs;
		if (paulevs.betternether.compat.RetroFutureCompat.hasCore())
		{
			signs = paulevs.betternether.compat.RetroFutureSignCompat.createWoodSigns(wood, name, wallName, color, color);
		}
		else if (paulevs.betternether.compat.ModernCompat.isFarmerFutureDelight())
		{
			signs = paulevs.betternether.compat.FarmerFutureSignCompat.createWoodSigns(wood, name, wallName);
		}
		else
		{
			BlockBHStandingSign standing = new BlockBHStandingSign(name, SoundType.WOOD);
			BlockBHWallSign wall = new BlockBHWallSign(wallName, SoundType.WOOD);
			ItemBHWoodSign signItem = new ItemBHWoodSign(standing, wall);
			signItem.setRegistryName(name);
			signItem.setTranslationKey(name);
			standing.setItem(signItem);
			wall.setItem(signItem);
			signs = new paulevs.betternether.compat.CompatSignSet(standing, wall, signItem);
		}
		ForgeRegistries.BLOCKS.register(signs.primary);
		ForgeRegistries.BLOCKS.register(signs.secondary);
		ForgeRegistries.ITEMS.register(signs.item);
		ITEM_RENDERS.add(signs.item);
	}

	private static Block registerBlock(Block block)
	{
		ForgeRegistries.BLOCKS.register(block);
		ForgeRegistries.ITEMS.register(new ItemBlock(block)
				.setRegistryName(block.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		RENDERS.add(block);
		return block;
	}

	@SideOnly(Side.CLIENT)
	public static void registerRender()
	{
		for (Block block : RENDERS)
		{
			Item item = Item.getItemFromBlock(block);
			if (item != null && item != Items.AIR)
			{
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0,
						new ModelResourceLocation(block.getRegistryName(), "inventory"));
			}
		}
		for (Item item : ITEM_RENDERS)
		{
			if (item != null && item != Items.AIR)
			{
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0,
						new ModelResourceLocation(item.getRegistryName(), "inventory"));
			}
		}
	}
}
