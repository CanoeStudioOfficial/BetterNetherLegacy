package paulevs.betternether.blocks;

import net.minecraft.block.BlockNetherrack;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import paulevs.betternether.BetterNether;

public class BlockNetherrackMoss extends BlockNetherrack
{
	public BlockNetherrackMoss()
	{
		this.setHardness(0.4F);
		this.setSoundType(SoundType.STONE);
		this.setRegistryName("netherrack_moss");
		this.setTranslationKey("netherrack_moss");
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	@Override
	protected boolean canSilkHarvest()
	{
		return true;
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		drops.add(new ItemStack(Blocks.NETHERRACK));
	}

	@Override
	public boolean canDropFromExplosion(Explosion explosionIn)
	{
		return false;
	}
}
