package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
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
