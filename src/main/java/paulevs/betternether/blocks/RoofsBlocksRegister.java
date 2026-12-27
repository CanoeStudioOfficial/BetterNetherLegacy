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

/**
 * Roof tile block/stairs/slab families from BetterNether 26.3 (batch 6).
 */
public class RoofsBlocksRegister
{
	private static final List<Block> RENDERS = new ArrayList<Block>();

	public static void register()
	{
		registerRoof("roof_tile_cincinnasite", Material.ROCK, MapColor.BLACK, SoundType.STONE);
		registerRoof("roof_tile_nether_bricks", Material.ROCK, MapColor.NETHERRACK, SoundType.STONE);
		registerRoof("nether_reed_roof", Material.WOOD, MapColor.GREEN, SoundType.WOOD);
		registerRoof("stalagnate_roof", Material.WOOD, MapColor.WOOD, SoundType.WOOD);
		registerRoof("wart_roof", Material.WOOD, MapColor.RED, SoundType.WOOD);
		registerRoof("willow_roof", Material.WOOD, MapColor.GREEN, SoundType.WOOD);
	}

	private static void registerRoof(String baseName, Material material, MapColor color, SoundType sound)
	{
		Block base = registerBlock(new BlockSimple(baseName, material, color, sound, 2.0F, 3.0F));
		Block stairs = registerBlock(new BlockBNStairs(baseName + "_stairs", base, sound, 2.0F, 3.0F));

		BlockBNSlabHalf half = new BlockBNSlabHalf(baseName + "_slab", material, color, sound);
		BlockBNSlabDouble dbl = new BlockBNSlabDouble(baseName + "_slab", material, color, sound);
		half.setDoubleSlab(dbl);
		dbl.setDrop(half);
		half.setHardness(2.0F);
		half.setResistance(3.0F);
		dbl.setHardness(2.0F);
		dbl.setResistance(3.0F);

		ForgeRegistries.BLOCKS.register(half);
		ForgeRegistries.BLOCKS.register(dbl);
		ForgeRegistries.ITEMS.register(new ItemSlab(half, (BlockSlab) half, (BlockSlab) dbl)
				.setRegistryName(half.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		RENDERS.add(half);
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
