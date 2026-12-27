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
 * Remaining structural and functional blocks from BetterNether 26.3 (batch 10):
 * wood walls, stems/trunks, transition logs, chain, brewing stand, statue, potted plant and wall moss.
 */
public class StructuresBlocksRegister
{
	private static final String[] WALL_WOODS = {
			"anchor_tree", "gloomwood", "gloomwood_dark", "mushroom_fir", "nether_mushroom",
			"nether_reed", "nether_sakura", "rubeus", "willow", "stalagnate", "wart"
	};

	public static Block CINCINNASITE_CHAIN;
	public static Block NETHER_BREWING_STAND;
	public static Block PIG_STATUE_RESPAWNER;
	public static Block POTTED_PLANT;
	public static Block WALL_MOSS;

	private static final List<Block> RENDERS = new ArrayList<Block>();

	public static void register()
	{
		for (String wood : WALL_WOODS)
		{
			BNWall wall = new BNWall(wood + "_wall", Material.WOOD, MapColor.WOOD, SoundType.WOOD);
			wall.setHardness(2.0F);
			wall.setResistance(3.0F);
			registerBlock(wall);
		}

		registerBlock(new BlockBHPillar("gloomwood_transition_log", Material.WOOD, MapColor.PURPLE, SoundType.WOOD, 2.0F, 2.0F, 0));
		registerBlock(new BlockSimple("gloomwood_transition_planks", Material.WOOD, MapColor.PURPLE, SoundType.WOOD, 2.0F, 3.0F));
		registerBlock(new BlockBHPillar("gloomwood_transition_stripped_log", Material.WOOD, MapColor.PURPLE, SoundType.WOOD, 2.0F, 2.0F, 0));
		registerBlock(new BlockBHPillar("gloomwood_dark_molten_log", Material.WOOD, MapColor.BLACK, SoundType.WOOD, 2.0F, 2.0F, 8));
		registerBlock(new BlockBHPillar("mushroom_fir_stem", Material.WOOD, MapColor.BROWN, SoundType.WOOD, 2.0F, 2.0F, 0));
		registerBlock(new BlockBHPillar("nether_mushroom_stem", Material.WOOD, MapColor.BROWN, SoundType.WOOD, 2.0F, 2.0F, 0));
		registerBlock(new BlockSimple("mushroom_fir_trunk", Material.WOOD, MapColor.BROWN, SoundType.WOOD, 2.0F, 2.0F));
		registerBlock(new BlockSimple("willow_trunk", Material.WOOD, MapColor.GREEN, SoundType.WOOD, 2.0F, 2.0F));
		registerBlock(new BlockSimple("nether_reed_stem", Material.WOOD, MapColor.GREEN, SoundType.WOOD, 2.0F, 2.0F));

		CINCINNASITE_CHAIN = registerBlock(new BlockBHPillar("cincinnasite_chain", Material.IRON, MapColor.YELLOW, SoundType.METAL, 1.0F, 2.0F, 0));
		NETHER_BREWING_STAND = registerBlock(new BlockBHNetherBrewingStand("nether_brewing_stand"));
		PIG_STATUE_RESPAWNER = registerBlock(new BlockBHStatueRespawner("pig_statue_respawner"));
		POTTED_PLANT = registerBlock(new BlockBHGrass("potted_plant", MapColor.BROWN));
		WALL_MOSS = registerBlock(new BlockBHHorizontal("wall_moss", Material.PLANTS, MapColor.GREEN, SoundType.PLANT, 0.1F, 0.1F, 0));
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
