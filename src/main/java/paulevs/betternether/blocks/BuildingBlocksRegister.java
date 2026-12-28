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
import net.minecraft.item.ItemSlab;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.items.ItemsRegister;

/**
 * Blocks ported from BetterNether 26.3 (batch 1: building blocks, ores, obsidian family).
 */
public class BuildingBlocksRegister
{
	public static Block SOUL_SANDSTONE;
	public static Block SOUL_SANDSTONE_CUT;
	public static Block SOUL_SANDSTONE_SMOOTH;
	public static Block SOUL_SANDSTONE_CHISELED;
	public static Block SOUL_SANDSTONE_STAIRS;
	public static Block SOUL_SANDSTONE_CUT_STAIRS;
	public static Block SOUL_SANDSTONE_SMOOTH_STAIRS;
	public static Block SOUL_SANDSTONE_SLAB_HALF;
	public static Block SOUL_SANDSTONE_SLAB_DOUBLE;
	public static Block SOUL_SANDSTONE_CUT_SLAB_HALF;
	public static Block SOUL_SANDSTONE_CUT_SLAB_DOUBLE;
	public static Block SOUL_SANDSTONE_SMOOTH_SLAB_HALF;
	public static Block SOUL_SANDSTONE_SMOOTH_SLAB_DOUBLE;
	public static Block SOUL_SANDSTONE_WALL;

	public static Block BASALT_BRICKS;
	public static Block BASALT_BRICKS_STAIRS;
	public static Block BASALT_BRICKS_SLAB_HALF;
	public static Block BASALT_BRICKS_SLAB_DOUBLE;
	public static Block BASALT_BRICKS_WALL;
	public static Block BASALT_SLAB_HALF;
	public static Block BASALT_SLAB_DOUBLE;

	public static Block NETHERRACK_STAIRS;
	public static Block NETHERRACK_SLAB_HALF;
	public static Block NETHERRACK_SLAB_DOUBLE;
	public static Block NETHERRACK_WALL;

	public static Block OBSIDIAN_BRICKS;
	public static Block OBSIDIAN_BRICKS_STAIRS;
	public static Block OBSIDIAN_BRICKS_SLAB_HALF;
	public static Block OBSIDIAN_BRICKS_SLAB_DOUBLE;
	public static Block OBSIDIAN_TILE;
	public static Block OBSIDIAN_TILE_SMALL;
	public static Block OBSIDIAN_TILE_STAIRS;
	public static Block OBSIDIAN_TILE_SLAB_HALF;
	public static Block OBSIDIAN_TILE_SLAB_DOUBLE;
	public static Block OBSIDIAN_ROD_TILES;
	public static Block OBSIDIAN_GLASS;
	public static Block OBSIDIAN_GLASS_PANE;
	public static Block BLUE_OBSIDIAN;
	public static Block BLUE_OBSIDIAN_BRICKS;
	public static Block BLUE_OBSIDIAN_BRICKS_STAIRS;
	public static Block BLUE_OBSIDIAN_BRICKS_SLAB_HALF;
	public static Block BLUE_OBSIDIAN_BRICKS_SLAB_DOUBLE;
	public static Block BLUE_OBSIDIAN_TILE;
	public static Block BLUE_OBSIDIAN_TILE_SMALL;
	public static Block BLUE_OBSIDIAN_TILE_STAIRS;
	public static Block BLUE_OBSIDIAN_TILE_SLAB_HALF;
	public static Block BLUE_OBSIDIAN_TILE_SLAB_DOUBLE;
	public static Block BLUE_OBSIDIAN_ROD_TILES;
	public static Block BLUE_OBSIDIAN_GLASS;
	public static Block BLUE_OBSIDIAN_GLASS_PANE;
	public static Block BLUE_CRYING_OBSIDIAN;
	public static Block BLUE_WEEPING_OBSIDIAN;
	public static Block WEEPING_OBSIDIAN;

	public static Block NETHER_RUBY_ORE;
	public static Block NETHER_LAPIS_ORE;
	public static Block NETHER_REDSTONE_ORE;
	public static Block NETHER_RUBY_BLOCK;
	public static Block NETHER_RUBY_STAIRS;
	public static Block NETHER_RUBY_SLAB_HALF;
	public static Block NETHER_RUBY_SLAB_DOUBLE;

	private static final List<Block> RENDERS = new ArrayList<Block>();

	public static void register()
	{
		registerSoulSandstone();
		registerBasalt();
		registerNetherrack();
		registerObsidian();
		registerOresAndRuby();
	}

	private static void registerSoulSandstone()
	{
		Material mat = Material.ROCK;
		MapColor color = MapColor.ADOBE;
		SoundType sound = SoundType.STONE;

		SOUL_SANDSTONE = registerSpecialCube("soul_sandstone", mat, color, sound, 0.8F, 0.8F);
		SOUL_SANDSTONE_CUT = registerSpecialCube("soul_sandstone_cut", mat, color, sound, 0.8F, 0.8F);
		SOUL_SANDSTONE_SMOOTH = registerCube("soul_sandstone_smooth", mat, color, sound, 0.8F, 0.8F);
		SOUL_SANDSTONE_CHISELED = registerCube("soul_sandstone_chiseled", mat, color, sound, 0.8F, 0.8F);

		SOUL_SANDSTONE_STAIRS = registerStairs("soul_sandstone_stairs", SOUL_SANDSTONE, sound, 0.8F, 0.8F);
		SOUL_SANDSTONE_CUT_STAIRS = registerStairs("soul_sandstone_cut_stairs", SOUL_SANDSTONE_CUT, sound, 0.8F, 0.8F);
		SOUL_SANDSTONE_SMOOTH_STAIRS = registerStairs("soul_sandstone_smooth_stairs", SOUL_SANDSTONE_SMOOTH, sound, 0.8F, 0.8F);

		Block[] slab = registerSlab("soul_sandstone_slab", mat, color, sound, 0.8F, 0.8F);
		SOUL_SANDSTONE_SLAB_HALF = slab[0];
		SOUL_SANDSTONE_SLAB_DOUBLE = slab[1];
		slab = registerSlab("soul_sandstone_cut_slab", mat, color, sound, 0.8F, 0.8F);
		SOUL_SANDSTONE_CUT_SLAB_HALF = slab[0];
		SOUL_SANDSTONE_CUT_SLAB_DOUBLE = slab[1];
		slab = registerSlab("soul_sandstone_smooth_slab", mat, color, sound, 0.8F, 0.8F);
		SOUL_SANDSTONE_SMOOTH_SLAB_HALF = slab[0];
		SOUL_SANDSTONE_SMOOTH_SLAB_DOUBLE = slab[1];

		SOUL_SANDSTONE_WALL = registerWall("soul_sandstone_wall", mat, color, sound, 0.8F, 0.8F);
	}

	private static void registerBasalt()
	{
		Material mat = Material.ROCK;
		MapColor color = MapColor.BLACK;
		SoundType sound = SoundType.STONE;

		BASALT_BRICKS = registerCube("basalt_bricks", mat, color, sound, 1.5F, 6.0F);
		BASALT_BRICKS_STAIRS = registerStairs("basalt_bricks_stairs", BASALT_BRICKS, sound, 1.5F, 6.0F);
		Block[] slab = registerSlab("basalt_bricks_slab", mat, color, sound, 1.5F, 6.0F);
		BASALT_BRICKS_SLAB_HALF = slab[0];
		BASALT_BRICKS_SLAB_DOUBLE = slab[1];
		BASALT_BRICKS_WALL = registerWall("basalt_bricks_wall", mat, color, sound, 1.5F, 6.0F);

		slab = registerSlab("basalt_slab", mat, color, sound, 1.25F, 4.2F);
		BASALT_SLAB_HALF = slab[0];
		BASALT_SLAB_DOUBLE = slab[1];
	}

	private static void registerNetherrack()
	{
		Material mat = Material.ROCK;
		MapColor color = MapColor.NETHERRACK;
		SoundType sound = SoundType.STONE;

		NETHERRACK_STAIRS = registerStairs("netherrack_stairs", net.minecraft.init.Blocks.NETHERRACK, sound, 0.4F, 0.4F);
		Block[] slab = registerSlab("netherrack_slab", mat, color, sound, 0.4F, 0.4F);
		NETHERRACK_SLAB_HALF = slab[0];
		NETHERRACK_SLAB_DOUBLE = slab[1];
		NETHERRACK_WALL = registerWall("netherrack_wall", mat, color, sound, 0.4F, 0.4F);
	}

	private static void registerObsidian()
	{
		Material mat = Material.ROCK;
		MapColor color = MapColor.BLACK;
		SoundType sound = SoundType.STONE;
		float hardness = 50.0F;
		float resistance = 1200.0F;

		BLUE_WEEPING_OBSIDIAN = registerBlock(new BlockBNObsidian("blue_weeping_obsidian", null, true, BlockBNObsidian.PARTICLES_WEEPING, 14));
		WEEPING_OBSIDIAN = registerBlock(new BlockBNObsidian("weeping_obsidian", null, false, BlockBNObsidian.PARTICLES_WEEPING, 14));
		BLUE_CRYING_OBSIDIAN = registerBlock(new BlockBNObsidian("blue_crying_obsidian", BLUE_WEEPING_OBSIDIAN, true, BlockBNObsidian.PARTICLES_CRYING, 10));

		OBSIDIAN_BRICKS = registerCube("obsidian_bricks", mat, color, sound, hardness, resistance);
		OBSIDIAN_BRICKS_STAIRS = registerStairs("obsidian_bricks_stairs", OBSIDIAN_BRICKS, sound, hardness, resistance);
		Block[] slab = registerSlab("obsidian_bricks_slab", mat, color, sound, hardness, resistance);
		OBSIDIAN_BRICKS_SLAB_HALF = slab[0];
		OBSIDIAN_BRICKS_SLAB_DOUBLE = slab[1];

		OBSIDIAN_TILE = registerCube("obsidian_tile", mat, color, sound, hardness, resistance);
		OBSIDIAN_TILE_SMALL = registerCube("obsidian_tile_small", mat, color, sound, hardness, resistance);
		OBSIDIAN_TILE_STAIRS = registerStairs("obsidian_tile_stairs", OBSIDIAN_TILE, sound, hardness, resistance);
		slab = registerSlab("obsidian_tile_slab", mat, color, sound, hardness, resistance);
		OBSIDIAN_TILE_SLAB_HALF = slab[0];
		OBSIDIAN_TILE_SLAB_DOUBLE = slab[1];
		OBSIDIAN_ROD_TILES = registerCube("obsidian_rod_tiles", mat, color, sound, hardness, resistance);
		OBSIDIAN_GLASS = registerGlass("obsidian_glass", 0.5F, 1.5F);
		OBSIDIAN_GLASS_PANE = registerPane("obsidian_glass_pane", 0.5F, 1.5F);

		BLUE_OBSIDIAN = registerBlock(new BlockBNObsidian("blue_obsidian", BLUE_CRYING_OBSIDIAN, true, BlockBNObsidian.PARTICLES_NONE, 0));
		BLUE_OBSIDIAN_BRICKS = registerCube("blue_obsidian_bricks", mat, color, sound, hardness, resistance);
		BLUE_OBSIDIAN_BRICKS_STAIRS = registerStairs("blue_obsidian_bricks_stairs", BLUE_OBSIDIAN_BRICKS, sound, hardness, resistance);
		slab = registerSlab("blue_obsidian_bricks_slab", mat, color, sound, hardness, resistance);
		BLUE_OBSIDIAN_BRICKS_SLAB_HALF = slab[0];
		BLUE_OBSIDIAN_BRICKS_SLAB_DOUBLE = slab[1];
		BLUE_OBSIDIAN_TILE = registerCube("blue_obsidian_tile", mat, color, sound, hardness, resistance);
		BLUE_OBSIDIAN_TILE_SMALL = registerCube("blue_obsidian_tile_small", mat, color, sound, hardness, resistance);
		BLUE_OBSIDIAN_TILE_STAIRS = registerStairs("blue_obsidian_tile_stairs", BLUE_OBSIDIAN_TILE, sound, hardness, resistance);
		slab = registerSlab("blue_obsidian_tile_slab", mat, color, sound, hardness, resistance);
		BLUE_OBSIDIAN_TILE_SLAB_HALF = slab[0];
		BLUE_OBSIDIAN_TILE_SLAB_DOUBLE = slab[1];
		BLUE_OBSIDIAN_ROD_TILES = registerCube("blue_obsidian_rod_tiles", mat, color, sound, hardness, resistance);
		BLUE_OBSIDIAN_GLASS = registerGlass("blue_obsidian_glass", 0.5F, 1.5F);
		BLUE_OBSIDIAN_GLASS_PANE = registerPane("blue_obsidian_glass_pane", 0.5F, 1.5F);
	}

	private static void registerOresAndRuby()
	{
		Material mat = Material.ROCK;
		SoundType sound = SoundType.STONE;

		NETHER_RUBY_ORE = registerBlock(new BlockNetherOre("nether_ruby_ore", MapColor.RED, ItemsRegister.NETHER_RUBY, 0, 1, 2, 2, 5));
		NETHER_LAPIS_ORE = registerBlock(new BlockNetherOre("nether_lapis_ore", MapColor.LAPIS, "betternether:lapis_pile", 0, 3, 6, 2, 5));
		NETHER_REDSTONE_ORE = registerBlock(new BlockNetherOre("nether_redstone_ore", MapColor.RED, Items.REDSTONE, 0, 1, 3, 1, 5));

		NETHER_RUBY_BLOCK = registerCube("nether_ruby_block", Material.IRON, MapColor.RED, SoundType.METAL, 5.0F, 10.0F);
		NETHER_RUBY_STAIRS = registerStairs("nether_ruby_stairs", NETHER_RUBY_BLOCK, SoundType.METAL, 5.0F, 10.0F);
		Block[] slab = registerSlab("nether_ruby_slab", Material.IRON, MapColor.RED, SoundType.METAL, 5.0F, 10.0F);
		NETHER_RUBY_SLAB_HALF = slab[0];
		NETHER_RUBY_SLAB_DOUBLE = slab[1];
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

	private static Block registerSpecialCube(String name, Material mat, MapColor color, SoundType sound, float hardness, float resistance)
	{
		return registerBlock(new BlockSoulSandstone(name, mat, color, sound, hardness, resistance));
	}

	private static Block registerCube(String name, Material mat, MapColor color, SoundType sound, float hardness, float resistance)
	{
		return registerBlock(new BlockSimple(name, mat, color, sound, hardness, resistance));
	}

	private static Block registerCube(String name, Material mat, MapColor color, SoundType sound, float hardness, float resistance, int light)
	{
		return registerBlock(new BlockSimple(name, mat, color, sound, hardness, resistance, light));
	}

	private static Block registerGlass(String name, float hardness, float resistance)
	{
		return registerBlock(new BlockSimpleGlass(name, Material.GLASS, SoundType.GLASS, hardness, resistance));
	}

	private static Block registerPane(String name, float hardness, float resistance)
	{
		return registerBlock(new BlockSimplePane(name, Material.GLASS, SoundType.GLASS, hardness, resistance));
	}

	private static Block registerStairs(String name, Block base, SoundType sound, float hardness, float resistance)
	{
		Block stairs = new BlockBNStairs(name, base, sound, hardness, resistance);
		return registerBlock(stairs);
	}

	private static Block[] registerSlab(String name, Material mat, MapColor color, SoundType sound, float hardness, float resistance)
	{
		String base = name.endsWith("_slab") ? name.substring(0, name.length() - "_slab".length()) : name;
		BlockBNSlabHalf half = new BlockBNSlabHalf(base, mat, color, sound);
		BlockBNSlabDouble dbl = new BlockBNSlabDouble(base, mat, color, sound);
		half.setDoubleSlab(dbl);
		dbl.setDrop(half);
		half.setHardness(hardness);
		half.setResistance(resistance);
		dbl.setHardness(hardness);
		dbl.setResistance(resistance);

		ForgeRegistries.BLOCKS.register(half);
		ForgeRegistries.BLOCKS.register(dbl);
		ForgeRegistries.ITEMS.register(new ItemSlab(half, (BlockSlab) half, (BlockSlab) dbl)
				.setRegistryName(half.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		RENDERS.add(half);
		return new Block[] { half, dbl };
	}

	private static Block registerWall(String name, Material mat, MapColor color, SoundType sound, float hardness, float resistance)
	{
		BNWall wall = new BNWall(name, mat, color, sound);
		wall.setHardness(hardness);
		wall.setResistance(resistance);
		return registerBlock(wall);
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
