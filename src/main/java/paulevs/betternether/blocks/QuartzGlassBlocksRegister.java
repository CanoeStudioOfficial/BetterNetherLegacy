package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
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
 * Coloured quartz glass family from BetterNether 26.3 (batch 5):
 * 16 colours x (glass, framed glass, pane, framed pane).
 */
public class QuartzGlassBlocksRegister
{
	private static final String[] COLORS = {
			"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
			"light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
	};

	private static final List<Block> RENDERS = new ArrayList<Block>();

	public static void register()
	{
		for (String color : COLORS)
		{
			registerBlock(new BlockSimpleGlass("quartz_glass_" + color, Material.GLASS, SoundType.GLASS, 0.3F, 0.3F));
			registerBlock(new BlockSimpleGlass("quartz_glass_framed_" + color, Material.GLASS, SoundType.GLASS, 0.3F, 0.3F));
			registerBlock(new BlockSimplePane("quartz_glass_pane_" + color, Material.GLASS, SoundType.GLASS, 0.3F, 0.3F, false));
			registerBlock(new BlockSimplePane("quartz_glass_framed_pane_" + color, Material.GLASS, SoundType.GLASS, 0.3F, 0.3F, true));
		}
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
