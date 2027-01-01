package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
import paulevs.betternether.items.ItemBHWoodSign;

/**
 * Wood sets ported from BetterNether 26.3 (batch 2: core wood construction blocks).
 * 使用自有实现，兼容 RetroFuture 或 Farmer's Future Delight（二选一）提供的高版本环境。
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
		if (!WOODS.isEmpty())
		{
			return;
		}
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
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0,
						new ModelResourceLocation(block.getRegistryName(), "inventory"));
			}
		}
		for (Item item : ITEM_RENDERS)
		{
			Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0,
					new ModelResourceLocation(item.getRegistryName(), "inventory"));
		}
	}

	private static void registerWood(String name, boolean tree, MapColor planksColor, MapColor barkColor)
	{
		WoodBundle bundle = new WoodBundle(name);

		if (tree)
		{
			if ("rubeus".equals(name))
			{
				bundle.log = registerBlock(nameBlock(new BlockRubeusLog(barkColor, SoundType.WOOD), name + "_log"));
				bundle.bark = registerBlock(nameBlock(new BlockRubeusLog(barkColor, SoundType.WOOD), name + "_bark"));
				bundle.strippedLog = registerBlock(new BlockBHPillar(name + "_stripped_log", Material.WOOD, planksColor, SoundType.WOOD, 2.0F, 3.0F, 0));
				bundle.strippedBark = registerBlock(new BlockBHPillar(name + "_stripped_bark", Material.WOOD, planksColor, SoundType.WOOD, 2.0F, 3.0F, 0));
			}
			else
			{
				bundle.log = registerBlock(new BlockBHPillar(name + "_log", Material.WOOD, barkColor, SoundType.WOOD, 2.0F, 3.0F, 0));
				bundle.bark = registerBlock(new BlockBHPillar(name + "_bark", Material.WOOD, barkColor, SoundType.WOOD, 2.0F, 3.0F, 0));
				bundle.strippedLog = registerBlock(new BlockBHPillar(name + "_stripped_log", Material.WOOD, planksColor, SoundType.WOOD, 2.0F, 3.0F, 0));
				bundle.strippedBark = registerBlock(new BlockBHPillar(name + "_stripped_bark", Material.WOOD, planksColor, SoundType.WOOD, 2.0F, 3.0F, 0));
			}
		}

		bundle.planks = registerBlock(new BlockSimple(name + "_planks", Material.WOOD, planksColor, SoundType.WOOD, 2.0F, 3.0F));
		bundle.stairs = registerBlock(new BlockBNStairs(name + "_stairs", bundle.planks, SoundType.WOOD, 2.0F, 3.0F));

		BlockBHWoodSlab.Half half = new BlockBHWoodSlab.Half(name + "_slab", Material.WOOD, planksColor, SoundType.WOOD);
		BlockBHWoodSlab.Double dbl = new BlockBHWoodSlab.Double(name + "_double_slab", Material.WOOD, planksColor, SoundType.WOOD, half);
		ForgeRegistries.BLOCKS.register(half);
		ForgeRegistries.BLOCKS.register(dbl);
		ForgeRegistries.ITEMS.register(new ItemSlab(half, (BlockSlab) half, (BlockSlab) dbl)
				.setRegistryName(half.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		bundle.slab = half;
		bundle.doubleSlab = dbl;
		RENDERS.add(half);

		bundle.fence = registerBlock(nameBlock(new WoodenFence(name + "_fence", planksColor), name + "_fence"));
		bundle.gate = registerBlock(nameBlock(new BlockWoodenGate(name + "_gate"), name + "_gate"));

		BlockBNDoor door = new BlockBNDoor(name + "_door", Material.WOOD, SoundType.WOOD);
		ForgeRegistries.BLOCKS.register(door);
		Item doorItem = new ItemDoor(door)
				.setRegistryName(name + "_door")
				.setTranslationKey(name + "_door")
				.setCreativeTab(BetterNether.BN_TAB);
		door.setItem(doorItem);
		ForgeRegistries.ITEMS.register(doorItem);
		bundle.door = door;
		ITEM_RENDERS.add(doorItem);

		bundle.trapdoor = registerBlock(new BlockBHTrapDoor(name + "_trapdoor", planksColor, SoundType.WOOD));
		bundle.plate = registerBlock(nameBlock(new BlockPlateWooden(name + "_plate"), name + "_plate"));
		bundle.button = registerBlock(nameBlock(new BlockWoodenButton(name + "_button"), name + "_button"));

		paulevs.betternether.compat.CompatSignSet signs;
		String signName = name + "_sign";
		String wallSignName = name + "_wall_sign";
		if (paulevs.betternether.compat.RetroFutureCompat.hasCore())
		{
			signs = paulevs.betternether.compat.RetroFutureSignCompat.createWoodSigns(name, signName, wallSignName, planksColor, barkColor);
		}
		else if (paulevs.betternether.compat.ModernCompat.isFarmerFutureDelight())
		{
			signs = paulevs.betternether.compat.FarmerFutureSignCompat.createWoodSigns(name, signName, wallSignName);
		}
		else
		{
			BlockBHStandingSign standing = new BlockBHStandingSign(signName, SoundType.WOOD);
			BlockBHWallSign wall = new BlockBHWallSign(wallSignName, SoundType.WOOD);
			ItemBHWoodSign signItem = new ItemBHWoodSign(standing, wall);
			signItem.setRegistryName(signName);
			signItem.setTranslationKey(signName);
			standing.setItem(signItem);
			wall.setItem(signItem);
			signs = new paulevs.betternether.compat.CompatSignSet(standing, wall, signItem);
		}
		ForgeRegistries.BLOCKS.register(signs.primary);
		ForgeRegistries.BLOCKS.register(signs.secondary);
		ForgeRegistries.ITEMS.register(signs.item);
		bundle.sign = signs.primary;
		bundle.wallSign = signs.secondary;
		ITEM_RENDERS.add(signs.item);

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
