package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.BlockCauldron;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlockEyeball extends BlockEyeBase
{
	public BlockEyeball()
	{
		super();
		this.setRegistryName("block_eyeball");
        this.setTranslationKey("block_eyeball");
		this.setTickRandomly(true);
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote || rand.nextInt(64) != 0)
		{
			return;
		}
		BlockPos down = pos.down();
		int distance = 0;
		while (distance < 64 && worldIn.getBlockState(down).getBlock() == Blocks.AIR)
		{
			down = down.down();
			distance++;
		}
		IBlockState below = worldIn.getBlockState(down);
		if (below.getBlock() == Blocks.CAULDRON)
		{
			int level = below.getValue(BlockCauldron.LEVEL);
			if (level < 3)
			{
				worldIn.setBlockState(down, below.withProperty(BlockCauldron.LEVEL, level + 1), 2);
			}
		}
	}
	
	@Override
	public void getDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, net.minecraft.world.IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		Random rand = world instanceof World ? ((World) world).rand : RANDOM;
		drops.add(new net.minecraft.item.ItemStack(net.minecraft.init.Items.SLIME_BALL, 2 + rand.nextInt(3)));
		drops.add(new net.minecraft.item.ItemStack(net.minecraft.item.Item.getItemFromBlock(BlocksRegister.BLOCK_EYE_SEED), 1 + rand.nextInt(2)));
	}
	
	@SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand)
    {
        super.randomDisplayTick(stateIn, worldIn, pos, rand);

        if (rand.nextInt(5) == 0)
        {
            worldIn.spawnParticle(EnumParticleTypes.DRIP_WATER, pos.getX() + rand.nextDouble(), pos.getY(), pos.getZ() + rand.nextFloat(), 0.0D, 0.0D, 0.0D);
        }
    }
}
