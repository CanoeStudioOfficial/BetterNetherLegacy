package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;
import paulevs.betternether.tileentities.TileEntityBHSign;

public class BlockBHStandingSign extends BlockStandingSign
{
	private Item item;

	public BlockBHStandingSign(String name, SoundType sound)
	{
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setSoundType(sound == null ? SoundType.WOOD : sound);
		this.setHardness(1.0F);
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	public void setItem(Item item)
	{
		this.item = item;
	}

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state)
	{
		return EnumBlockRenderType.MODEL;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta)
	{
		return new TileEntityBHSign();
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		return this.item != null ? this.item : super.getItemDropped(state, rand, fortune);
	}

	@Override
	public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state)
	{
		return this.item != null ? new ItemStack(this.item) : super.getItem(worldIn, pos, state);
	}
}
