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
 * Decorative / functional blocks ported from BetterNether 26.3 (batch 3: stalactites, furnaces, gourd, geyser).
 */
public class DecorBlocksRegister
{
	public static Block BASALT_STALACTITE;
	public static Block BLACKSTONE_STALACTITE;
	public static Block BONE_STALACTITE;
	public static Block GLOWSTONE_STALACTITE;
	public static Block NETHERRACK_STALACTITE;

	public static Block BASALT_FURNACE;
	public static Block BLACKSTONE_FURNACE;

	public static Block WHISPERING_GOURD;
	public static Block WHISPERING_GOURD_LANTERN;
	public static Block GEYSER;

	private static final List<Block> RENDERS = new ArrayList<Block>();

	public static void register()
	{
		BASALT_STALACTITE = registerBlock(new BlockStalactite("basalt_stalactite", MapColor.BLACK, SoundType.STONE, 1.5F, 6.0F));
		BLACKSTONE_STALACTITE = registerBlock(new BlockStalactite("blackstone_stalactite", MapColor.BLACK, SoundType.STONE, 1.5F, 6.0F));
		BONE_STALACTITE = registerBlock(new BlockStalactite("bone_stalactite", MapColor.QUARTZ, SoundType.STONE, 2.0F, 2.0F));
		GLOWSTONE_STALACTITE = registerBlock(new BlockStalactite("glowstone_stalactite", MapColor.GOLD, SoundType.GLASS, 0.3F, 0.3F));
		NETHERRACK_STALACTITE = registerBlock(new BlockStalactite("netherrack_stalactite", MapColor.NETHERRACK, SoundType.STONE, 0.4F, 0.4F));

		BASALT_FURNACE = registerBlock(new BlockBHFurnace("basalt_furnace"));
		BLACKSTONE_FURNACE = registerBlock(new BlockBHFurnace("blackstone_furnace"));

		WHISPERING_GOURD = registerBlock(new BlockSimple("whispering_gourd", Material.WOOD, MapColor.YELLOW, SoundType.WOOD, 2.0F, 2.0F));
		WHISPERING_GOURD_LANTERN = registerBlock(new BlockBHHorizontal("whispering_gourd_lantern", Material.WOOD, MapColor.YELLOW, SoundType.WOOD, 2.0F, 2.0F, 15));
		GEYSER = registerBlock(new BlockGeyser("geyser"));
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
