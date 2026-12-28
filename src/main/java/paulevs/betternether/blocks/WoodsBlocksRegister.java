package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.tileentities.TileEntityBHSign;

/**
 * Wood sets ported from BetterNether 26.3 (batch 2: core wood construction blocks).
 */
public class WoodsBlocksRegister
{
	public static class WoodBundle
	{
		public final String name;
		public Block log;
		public Block bark;
		public Block strippedLog;
		public Block strippedBark;
		public Block planks;
		public Block stairs;
		public Block slab;
		public Block doubleSlab;
		public Block fence;
		public Block gate;
		public Block door;
		public Block trapdoor;
		public Block plate;
		public Block button;
		public Block sign;
		public Block wallSign;
		public Block ladder;
		public Block bookshelf;
		public Block craftingTable;

		WoodBundle(String name)
		{
			this.name = name;
		}
	}

	public static final Map<String, WoodBundle> WOODS = new LinkedHashMap<String, WoodBundle>();
	private static final List<Block> RENDERS = new ArrayList<Block>();
	private static final List<Item> ITEM_RENDERS = new ArrayList<Item>();

	public static void register()
	{
		WoodSign.registerTile(TileEntityBHSign.class, "betternether");

		registerWood("anchor_tree", true, MapColor.ADOBE, MapColor.BROWN);
		registerWood("gloomwood", true, MapColor.PURPLE, MapColor.BLACK);
		registerWood("gloomwood_dark", true, MapColor.PURPLE, MapColor.BLACK);
		registerWood("mushroom_fir", true, MapColor.BROWN, MapColor.PURPLE);
		registerWood("nether_sakura", true, MapColor.PINK, MapColor.WOOD);
		registerWood("rubeus", true, MapColor.RED, MapColor.RED);
		registerWood("willow", true, MapColor.WOOD, MapColor.BROWN);
		registerWood("nether_mushroom", false, MapColor.BROWN, MapColor.BROWN);
		registerWood("nether_reed", false, MapColor.GREEN, MapColor.BROWN);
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
			Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
		}
	}

	private static void registerWood(String name, boolean tree, MapColor planksColor, MapColor barkColor)
	{
		WoodKind kind = new WoodKind("betternether", name, planksColor, barkColor);
		WoodBundle bundle = new WoodBundle(name);

		if (tree)
		{
			if ("rubeus".equals(name))
			{
				bundle.log = registerBlock(nameBlock(new BlockRubeusLog(kind, planksColor, barkColor, kind.sound), name + "_log"));
				bundle.bark = registerBlock(nameBlock(new BlockRubeusLog(kind, barkColor, barkColor, kind.sound), name + "_bark"));
			}
			else
			{
				bundle.log = registerBlock(nameBlock(new WoodBlocks.Log(kind, planksColor, barkColor, kind.sound), name + "_log"));
				bundle.bark = registerBlock(nameBlock(new WoodBlocks.Log(kind, barkColor, barkColor, kind.sound), name + "_bark"));
			}
			bundle.strippedLog = registerBlock(nameBlock(new WoodBlocks.Log(kind, planksColor, planksColor, kind.sound), name + "_stripped_log"));
			bundle.strippedBark = registerBlock(nameBlock(new WoodBlocks.Log(kind, planksColor, planksColor, kind.sound), name + "_stripped_bark"));
		}

		bundle.planks = registerBlock(nameBlock(new WoodBlocks.Planks(kind), name + "_planks"));
		bundle.stairs = registerBlock(nameBlock(new WoodBlocks.Stairs(kind, bundle.planks.getDefaultState()), name + "_stairs"));

		WoodBlocks.Slab.Half half = nameBlock(new WoodBlocks.Slab.Half(kind), name + "_slab");
		WoodBlocks.Slab.Double dbl = nameBlock(new WoodBlocks.Slab.Double(kind, half), name + "_double_slab");
		ForgeRegistries.BLOCKS.register(half);
		ForgeRegistries.BLOCKS.register(dbl);
		ForgeRegistries.ITEMS.register(new ItemSlab(half, (BlockSlab) half, (BlockSlab) dbl)
				.setRegistryName(half.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		bundle.slab = half;
		bundle.doubleSlab = dbl;
		RENDERS.add(half);

		bundle.fence = registerBlock(nameBlock(new WoodBlocks.Fence(kind), name + "_fence"));
		bundle.gate = registerBlock(nameBlock(new WoodBlocks.FenceGate(kind), name + "_gate"));

		WoodBlocks.Door door = nameBlock(new WoodBlocks.Door(kind), name + "_door");
		ForgeRegistries.BLOCKS.register(door);
		Item doorItem = new ItemDoor(door).setRegistryName(name + "_door").setTranslationKey(name + "_door").setCreativeTab(BetterNether.BN_TAB);
		door.setItem(doorItem);
		ForgeRegistries.ITEMS.register(doorItem);
		bundle.door = door;
		ITEM_RENDERS.add(doorItem);

		bundle.trapdoor = registerBlock(nameBlock(new WoodBlocks.TrapDoor(kind), name + "_trapdoor"));
		bundle.plate = registerBlock(nameBlock(new WoodBlocks.PressurePlate(kind), name + "_plate"));
		bundle.button = registerBlock(nameBlock(new WoodBlocks.Button(kind), name + "_button"));

		WoodSign.Standing standing = nameBlock(new WoodSign.Standing(kind, TileEntityBHSign::new), name + "_sign");
		WoodSign.Wall wall = nameBlock(new WoodSign.Wall(kind, TileEntityBHSign::new), name + "_wall_sign");
		ForgeRegistries.BLOCKS.register(standing);
		ForgeRegistries.BLOCKS.register(wall);
		Item signItem = new WoodSign.SignItem(standing, wall, 200).setRegistryName(name + "_sign").setTranslationKey(name + "_sign").setCreativeTab(BetterNether.BN_TAB);
		ForgeRegistries.ITEMS.register(signItem);
		bundle.sign = standing;
		bundle.wallSign = wall;
		ITEM_RENDERS.add(signItem);

		bundle.ladder = registerBlock(new BlockBHLadder(name + "_ladder"));
		bundle.bookshelf = registerBlock(new BlockSimple(name + "_bookshelf", Material.WOOD, planksColor, SoundType.WOOD, 1.5F, 5.0F));
		bundle.craftingTable = registerBlock(new BlockBHCraftingTable(name + "_crafting_table", planksColor));

		WOODS.put(name, bundle);
	}

	private static <T extends Block> T nameBlock(T block, String name)
	{
		block.setRegistryName(name);
		block.setTranslationKey(name);
		block.setCreativeTab(BetterNether.BN_TAB);
		return block;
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
}
