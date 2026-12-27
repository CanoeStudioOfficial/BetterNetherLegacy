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
 * Hanging vines, glowing plants and giant mushrooms ported from BetterNether 26.3 (batch 9).
 */
public class VinesPlantsBlocksRegister
{
	public static Block ANCHOR_TREE_VINE;
	public static Block BLACK_VINE;
	public static Block BLOOMING_VINE;
	public static Block GLOOMSCULK_VINE;
	public static Block GLOOMWISP_VINE;
	public static Block GOLDEN_LUMABUS_VINE;
	public static Block GOLDEN_VINE;
	public static Block LUMABUS_VINE;
	public static Block SOUL_VEIN;
	public static Block WHISPERING_GOURD_VINE;

	public static Block GIANT_LUCIS;
	public static Block GIANT_MOLD;
	public static Block JELLYFISH_MUSHROOM;
	public static Block SOUL_LILY;
	public static Block WALL_MUSHROOM_BROWN;
	public static Block WALL_MUSHROOM_RED;
	public static Block WILLOW_BRANCH;
	public static Block WILLOW_TORCH;
	public static Block GLOOMSCULK_CRYSTAL;
	public static Block GLOOMSCULK_GEODE_CRYSTAL;
	public static Block JUNGLE_PLANT;

	private static final List<Block> RENDERS = new ArrayList<Block>();

	public static void register()
	{
		// bottom-property vines
		BLACK_VINE = registerBlock(new BlockBHVine("black_vine", MapColor.BLACK, 0.2F, 0, true));
		BLOOMING_VINE = registerBlock(new BlockBHVine("blooming_vine", MapColor.PINK, 0.2F, 4, true));
		GLOOMSCULK_VINE = registerBlock(new BlockBHVine("gloomsculk_vine", MapColor.CYAN, 0.2F, 7, true));
		GOLDEN_VINE = registerBlock(new BlockBHVine("golden_vine", MapColor.YELLOW, 0.2F, 8, true));

		// shape-based / simple vines
		ANCHOR_TREE_VINE = registerBlock(new BlockBHVine("anchor_tree_vine", MapColor.ADOBE, 0.2F, 0, false));
		GLOOMWISP_VINE = registerBlock(new BlockBHVine("gloomwisp_vine", MapColor.PURPLE, 0.2F, 8, false));
		GOLDEN_LUMABUS_VINE = registerBlock(new BlockBHVine("golden_lumabus_vine", MapColor.YELLOW, 0.2F, 10, false));
		LUMABUS_VINE = registerBlock(new BlockBHVine("lumabus_vine", MapColor.YELLOW, 0.2F, 10, false));
		SOUL_VEIN = registerBlock(new BlockBHVine("soul_vein", MapColor.BROWN, 0.2F, 0, false));
		WHISPERING_GOURD_VINE = registerBlock(new BlockBHVine("whispering_gourd_vine", MapColor.GREEN, 0.2F, 4, false));

		GIANT_LUCIS = registerBlock(new BlockBHGiantLucis("giant_lucis"));
		GIANT_MOLD = registerBlock(new BlockBHGiantMold("giant_mold"));
		JELLYFISH_MUSHROOM = registerBlock(new BlockBHJellyfishMushroom("jellyfish_mushroom"));
		SOUL_LILY = registerBlock(new BlockBHSoulLily("soul_lily"));
		WILLOW_BRANCH = registerGrass("willow_branch", MapColor.GREEN, 0);
		GLOOMSCULK_CRYSTAL = registerGrass("gloomsculk_crystal", MapColor.CYAN, 10);
		GLOOMSCULK_GEODE_CRYSTAL = registerGrass("gloomsculk_geode_crystal", MapColor.CYAN, 10);
		JUNGLE_PLANT = registerGrass("jungle_plant", MapColor.GREEN, 0);

		WALL_MUSHROOM_BROWN = registerBlock(new BlockBHHorizontal("wall_mushroom_brown", Material.PLANTS, MapColor.BROWN, SoundType.PLANT, 0.1F, 0.1F, 0));
		WALL_MUSHROOM_RED = registerBlock(new BlockBHHorizontal("wall_mushroom_red", Material.PLANTS, MapColor.RED, SoundType.PLANT, 0.1F, 0.1F, 0));
		WILLOW_TORCH = registerBlock(new BlockBHHorizontal("willow_torch", Material.WOOD, MapColor.WOOD, SoundType.WOOD, 0.1F, 0.1F, 14));
	}

	private static Block registerGrass(String name, MapColor color, int light)
	{
		Block block = new BlockBHGrass(name, color);
		if (light > 0)
		{
			block.setLightLevel(light / 15.0F);
		}
		return registerBlock(block);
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
