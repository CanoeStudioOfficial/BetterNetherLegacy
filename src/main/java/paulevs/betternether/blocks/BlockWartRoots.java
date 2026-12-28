package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.BetterNether;

/**
 * Full block wart roots, copied from nether wart block properties like the high version.
 */
public class BlockWartRoots extends Block
{
	public BlockWartRoots(String name)
	{
		super(Material.GRASS, MapColor.RED);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.WOOD);
		this.setHardness(1.0F);
		this.setResistance(1.0F);
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		Block log = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", "wart_log"));
		if (log != null && log != Blocks.AIR)
		{
			Item item = Item.getItemFromBlock(log);
			if (item != null && item != Items.AIR)
			{
				drops.add(new ItemStack(item));
			}
		}
	}
}
