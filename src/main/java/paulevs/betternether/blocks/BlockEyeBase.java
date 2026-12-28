package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BlockEyeBase extends Block
{
	public BlockEyeBase()
	{
		super(Material.WOOD, MapColor.BROWN);
        this.setSoundType(SoundType.SLIME);
        this.setHardness(0.5F);
        this.setResistance(0.5F);
        this.setCreativeTab(BetterNether.BN_TAB);
	}
	
	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
    {
		Block up = worldIn.getBlockState(pos.up()).getBlock();
		if (up != BlocksRegister.BLOCK_EYE_VINE)
		{
			worldIn.setBlockToAir(pos);
		}
    }

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
