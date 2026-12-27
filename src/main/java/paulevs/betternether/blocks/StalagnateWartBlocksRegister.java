package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.List;

import com.canoestudio.retrofuturecore.wood.WoodBlocks;
import com.canoestudio.retrofuturecore.wood.WoodKind;
import com.canoestudio.retrofuturecore.wood.WoodSign;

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
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.tileentities.TileEntityBHSign;

/**
 * Completes the high-version stalagnate and wart wood sets (batch 17).
 */
public class StalagnateWartBlocksRegister
{
	private static final List<Block> RENDERS = new ArrayList<Block>();
	private static final List<Item> ITEM_RENDERS = new ArrayList<Item>();

	public static void register()
	{
		registerStalagnate();
		registerWart();
	}

	private static void registerStalagnate()
	{
		WoodKind kind = new WoodKind("betternether", "stalagnate", MapColor.WOOD, MapColor.BROWN);
		registerBlock(new BlockBHPillar("stalagnate_log", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("stalagnate_stripped_log", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("stalagnate_stripped_bark", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHStalagnateTrunk("stalagnate_trunk"));

		Block planks = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", "stalagnate_planks"));
		if (planks == null)
		{
			planks = registerBlock(new WoodBlocks.Planks(kind));
		}
		registerBlock(nameBlock(new WoodBlocks.Stairs(kind, planks.getDefaultState()), "stalagnate_stairs"));
		registerSlab(kind, "stalagnate_slab", "stalagnate_slab_double");
		registerBlock(nameBlock(new WoodBlocks.Fence(kind), "stalagnate_fence"));
		registerBlock(nameBlock(new WoodBlocks.FenceGate(kind), "stalagnate_gate"));
		registerDoor(kind, "stalagnate_door");
		registerBlock(nameBlock(new WoodBlocks.TrapDoor(kind), "stalagnate_trapdoor"));
		registerBlock(nameBlock(new WoodBlocks.PressurePlate(kind), "stalagnate_plate"));
		registerBlock(nameBlock(new WoodBlocks.Button(kind), "stalagnate_button"));
		registerSign(kind, "stalagnate_sign");
		registerBlock(new BlockBHLadder("stalagnate_ladder"));
		registerBlock(new BlockSimple("stalagnate_bookshelf", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 1.5F, 5.0F));
		registerBlock(new BlockBHCraftingTable("stalagnate_crafting_table", MapColor.WOOD));
		registerBlock(new BlockSimple("stalagnate_bowl", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 0.5F, 2.5F));
	}

	private static void registerWart()
	{
		WoodKind kind = new WoodKind("betternether", "wart", MapColor.RED, MapColor.RED);
		registerBlock(new BlockBHPillar("wart_log", Material.WOOD, MapColor.RED, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("wart_bark", Material.WOOD, MapColor.RED, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("wart_stripped_log", Material.WOOD, MapColor.RED, SoundType.WOOD, 2.0F, 3.0F, 0));
		registerBlock(new BlockBHPillar("wart_stripped_bark", Material.WOOD, MapColor.RED, SoundType.WOOD, 2.0F, 3.0F, 0));

		Block planks = registerBlock(nameBlock(new WoodBlocks.Planks(kind), "wart_planks"));
		registerBlock(nameBlock(new WoodBlocks.Stairs(kind, planks.getDefaultState()), "wart_stairs"));
		registerSlab(kind, "wart_slab", "wart_slab_double");
		registerBlock(nameBlock(new WoodBlocks.Fence(kind), "wart_fence"));
		registerBlock(nameBlock(new WoodBlocks.FenceGate(kind), "wart_gate"));
		registerDoor(kind, "wart_door");
		registerBlock(nameBlock(new WoodBlocks.TrapDoor(kind), "wart_trapdoor"));
		registerBlock(nameBlock(new WoodBlocks.PressurePlate(kind), "wart_plate"));
		registerBlock(nameBlock(new WoodBlocks.Button(kind), "wart_button"));
		registerSign(kind, "wart_sign");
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

	private static void registerSlab(WoodKind kind, String halfName, String doubleName)
	{
		WoodBlocks.Slab.Half half = nameBlock(new WoodBlocks.Slab.Half(kind), halfName);
		WoodBlocks.Slab.Double dbl = nameBlock(new WoodBlocks.Slab.Double(kind, half), doubleName);
		ForgeRegistries.BLOCKS.register(half);
		ForgeRegistries.BLOCKS.register(dbl);
		ForgeRegistries.ITEMS.register(new ItemSlab(half, (BlockSlab) half, (BlockSlab) dbl)
				.setRegistryName(half.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		RENDERS.add(half);
	}

	private static void registerDoor(WoodKind kind, String name)
	{
		WoodBlocks.Door door = nameBlock(new WoodBlocks.Door(kind), name);
		ForgeRegistries.BLOCKS.register(door);
		Item doorItem = new ItemDoor(door).setRegistryName(name).setTranslationKey(name).setCreativeTab(BetterNether.BN_TAB);
		door.setItem(doorItem);
		ForgeRegistries.ITEMS.register(doorItem);
		ITEM_RENDERS.add(doorItem);
	}

	private static void registerSign(WoodKind kind, String name)
	{
		WoodSign.Standing standing = nameBlock(new WoodSign.Standing(kind, TileEntityBHSign::new), name);
		WoodSign.Wall wall = nameBlock(new WoodSign.Wall(kind, TileEntityBHSign::new), name.replace("_sign", "_wall_sign"));
		ForgeRegistries.BLOCKS.register(standing);
		ForgeRegistries.BLOCKS.register(wall);
		Item signItem = new WoodSign.SignItem(standing, wall, 200).setRegistryName(name).setTranslationKey(name).setCreativeTab(BetterNether.BN_TAB);
		ForgeRegistries.ITEMS.register(signItem);
		ITEM_RENDERS.add(signItem);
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
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0, new ModelResourceLocation(block.getRegistryName(), "inventory"));
			}
		}
		for (Item item : ITEM_RENDERS)
		{
			if (item != null && item != Items.AIR)
			{
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
			}
		}
	}
}
