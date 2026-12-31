package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.List;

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

/**
 * Plants, leaves and saplings ported from BetterNether 26.3 (batch 4).
 */
public class PlantsBlocksRegister
{
	public static Block ANCHOR_TREE_LEAVES;
	public static Block GLOOMWOOD_LEAVES;
	public static Block GLOOMWOOD_BLEACHED_LEAVES;
	public static Block NETHER_SAKURA_LEAVES;
	public static Block RUBEUS_LEAVES;
	public static Block WILLOW_LEAVES;

	public static Block ANCHOR_TREE_SAPLING;
	public static Block GLOOMWOOD_SAPLING;
	public static Block MUSHROOM_FIR_SAPLING;
	public static Block NETHER_SAKURA_SAPLING;
	public static Block RUBEUS_SAPLING;
	public static Block WILLOW_SAPLING;
	public static Block GIANT_MOLD_SAPLING;
	public static Block JELLYFISH_MUSHROOM_SAPLING;
	public static Block SOUL_LILY_SAPLING;

	public static Block BONE_GRASS;
	public static Block GLOOMGRASS;
	public static Block PALE_GLOOMGRASS;
	public static Block JUNGLE_GRASS;
	public static Block JUNGLE_MOSS;
	public static Block MOSS_COVER;
	public static Block MUSHROOM_GRASS;
	public static Block SEPIA_BONE_GRASS;
	public static Block SEPIA_MUSHROOM_GRASS;
	public static Block SOUL_GRASS;
	public static Block SWAMP_GRASS;
	public static Block SWAMPLAND_GRASS;
	public static Block FEATHER_FERN;
	public static Block NEON_EQUISETUM;
	public static Block WART_ROOTS;
	public static Block HOOK_MUSHROOM;
	public static Block LUMABUS_SEED;
	public static Block GOLDEN_LUMABUS_SEED;

	public static Block CEILING_MUSHROOMS;
	public static Block RUBEUS_CONE;

	private static final List<Block> RENDERS = new ArrayList<Block>();

	public static void register()
	{
		registerLeavesAndSaplings();
		registerGrasses();
		registerCubes();
	}

	private static void registerLeavesAndSaplings()
	{
		ANCHOR_TREE_LEAVES = registerLeaves("anchor_tree_leaves", MapColor.ADOBE);
		GLOOMWOOD_LEAVES = registerLeaves("gloomwood_leaves", MapColor.PURPLE);
		GLOOMWOOD_BLEACHED_LEAVES = registerLeaves("gloomwood_bleached_leaves", MapColor.QUARTZ);
		NETHER_SAKURA_LEAVES = registerLeaves("nether_sakura_leaves", MapColor.PINK);
		RUBEUS_LEAVES = registerLeaves("rubeus_leaves", MapColor.RED);
		WILLOW_LEAVES = registerLeaves("willow_leaves", MapColor.GREEN);

		ANCHOR_TREE_SAPLING = registerSapling("anchor_tree_sapling", MapColor.ADOBE, "anchor_tree", ANCHOR_TREE_LEAVES, 6, 9, ANCHOR_TREE_LEAVES);
		GLOOMWOOD_SAPLING = registerSapling("gloomwood_sapling", MapColor.PURPLE, "gloomwood", GLOOMWOOD_LEAVES, 6, 9, GLOOMWOOD_LEAVES);
		MUSHROOM_FIR_SAPLING = registerSapling("mushroom_fir_sapling", MapColor.BROWN, "mushroom_fir", null, 6, 10, null);
		NETHER_SAKURA_SAPLING = registerSapling("nether_sakura_sapling", MapColor.PINK, "nether_sakura", NETHER_SAKURA_LEAVES, 5, 8, NETHER_SAKURA_LEAVES);
		RUBEUS_SAPLING = registerSapling("rubeus_sapling", MapColor.RED, "rubeus", RUBEUS_LEAVES, 5, 8, RUBEUS_LEAVES);
		WILLOW_SAPLING = registerSapling("willow_sapling", MapColor.GREEN, "willow", WILLOW_LEAVES, 6, 10, WILLOW_LEAVES);

		GIANT_MOLD_SAPLING = registerBlock(new BlockBHSapling("giant_mold_sapling", MapColor.RED, null, null, 0, 0));
		JELLYFISH_MUSHROOM_SAPLING = registerBlock(new BlockBHSapling("jellyfish_mushroom_sapling", MapColor.CYAN, null, null, 0, 0));
		SOUL_LILY_SAPLING = registerBlock(new BlockBHSapling("soul_lily_sapling", MapColor.CYAN, null, null, 0, 0));
	}

	private static Block registerLeaves(String name, MapColor color)
	{
		return registerBlock(new BlockBHLeaves(name, color, SoundType.PLANT, 0.2F, 0.2F));
	}

	private static Block registerSapling(String name, MapColor color, String wood, Block leavesBlock, int minHeight, int maxHeight, Block leavesForDrop)
	{
		Block log = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(
				new net.minecraft.util.ResourceLocation("betternether", wood + "_log"));
		if (log == net.minecraft.init.Blocks.AIR || log == null)
		{
			log = null;
		}
		Block sapling;
		if (name.equals("anchor_tree_sapling"))
		{
			sapling = registerBlock(new BlockAnchorTreeSapling(name, log, leavesBlock));
		}
		else
		{
			sapling = registerBlock(new BlockBHSapling(name, color, log, leavesBlock, minHeight, maxHeight));
		}
		if (leavesForDrop instanceof BlockBHLeaves)
		{
			((BlockBHLeaves) leavesForDrop).setSapling(Item.getItemFromBlock(sapling));
		}
		return sapling;
	}

	private static void registerGrasses()
	{
		BONE_GRASS = registerGrass("bone_grass", MapColor.QUARTZ);
		GLOOMGRASS = registerGrass("gloomgrass", MapColor.PURPLE);
		PALE_GLOOMGRASS = registerGrass("pale_gloomgrass", MapColor.QUARTZ);
		JUNGLE_GRASS = registerBlock(new BlockTerrain("jungle_grass", MapColor.GREEN, TerrainBonemeal.Feature.JUNGLE_GRASS));
		JUNGLE_MOSS = registerBlock(new BlockWallPlant("jungle_moss", MapColor.GREEN, SoundType.PLANT, 0.1F, 0.1F));
		MOSS_COVER = registerBlock(new BlockMossCover("moss_cover"));
		MUSHROOM_GRASS = registerBlock(new BlockTerrain("mushroom_grass", MapColor.BROWN, TerrainBonemeal.Feature.MUSHROOM_GRASS));
		SEPIA_BONE_GRASS = registerGrass("sepia_bone_grass", MapColor.BROWN);
		SEPIA_MUSHROOM_GRASS = registerBlock(new BlockTerrain("sepia_mushroom_grass", MapColor.BROWN, TerrainBonemeal.Feature.SEPIA_MUSHROOM_GRASS));
		SOUL_GRASS = registerBlock(new BlockSoulGrass("soul_grass", MapColor.BROWN));
		SWAMP_GRASS = registerGrass("swamp_grass", MapColor.GREEN);
		SWAMPLAND_GRASS = registerBlock(new BlockTerrain("swampland_grass", MapColor.GREEN, TerrainBonemeal.Feature.SWAMPLAND_GRASS));
		FEATHER_FERN = registerBlock(new BlockFeatherFern());
		NEON_EQUISETUM = registerBlock(new BlockNeonEquisetum());
		WART_ROOTS = registerBlock(new BlockWartRoots("wart_roots"));
		HOOK_MUSHROOM = registerBlock(new BlockHookMushroom());
		LUMABUS_SEED = registerBlock(new BlockLumabusSeed("lumabus_seed", VinesPlantsBlocksRegister.LUMABUS_VINE));
		GOLDEN_LUMABUS_SEED = registerBlock(new BlockLumabusSeed("golden_lumabus_seed", VinesPlantsBlocksRegister.GOLDEN_LUMABUS_VINE));
	}

	private static Block registerGrass(String name, MapColor color)
	{
		return registerBlock(new BlockBHGrass(name, color));
	}

	private static void registerCubes()
	{
		CEILING_MUSHROOMS = registerBlock(new BlockTerrain("ceiling_mushrooms", MapColor.NETHERRACK, TerrainBonemeal.Feature.CEILING_MUSHROOMS));
		RUBEUS_CONE = registerBlock(new BlockRubeusCone());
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
