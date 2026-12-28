package paulevs.betternether.blocks;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockVeinedSand.
 */
public class BlockVeinedSand extends Block
{
	public BlockVeinedSand(String name)
	{
		super(Material.SAND, MapColor.BROWN);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.SAND);
		this.setHardness(0.5F);
		this.setResistance(0.5F);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (worldIn.getBlockState(pos.up()).getBlock() != VinesPlantsBlocksRegister.SOUL_VEIN)
		{
			worldIn.setBlockState(pos, Blocks.SOUL_SAND.getDefaultState(), 3);
		}
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		drops.add(new ItemStack(Blocks.SOUL_SAND));
	}

	@Override
	@Nullable
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player)
	{
		return new ItemStack(Blocks.SOUL_SAND);
	}
}
