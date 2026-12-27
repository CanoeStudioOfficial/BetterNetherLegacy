package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

public class BlockBHFireBowl extends Block
{
	public static final PropertyBool FIRE = PropertyBool.create("fire");
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.1875D, 0.0D, 0.1875D, 0.8125D, 0.625D, 0.8125D);
	private final boolean soul;

	public BlockBHFireBowl(String name, MapColor color, SoundType sound, float hardness, float resistance, boolean soul)
	{
		super(Material.ROCK, color);
		this.soul = soul;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
		this.setDefaultState(this.blockState.getBaseState().withProperty(FIRE, Boolean.FALSE));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, FIRE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(FIRE, meta > 0);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(FIRE) ? 1 : 0;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return AABB;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	public int getLightValue(IBlockState state)
	{
		return state.getValue(FIRE) ? 15 : 0;
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		if (!state.getValue(FIRE))
		{
			ItemStack stack = playerIn.getHeldItem(hand);
			if (stack.getItem() == Items.FLINT_AND_STEEL || stack.getItem() == Items.FIRE_CHARGE)
			{
				if (!worldIn.isRemote)
				{
					worldIn.setBlockState(pos, state.withProperty(FIRE, Boolean.TRUE), 3);
					worldIn.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, worldIn.rand.nextFloat() * 0.4F + 0.8F);
				}
				if (stack.getItem() == Items.FLINT_AND_STEEL)
				{
					stack.damageItem(1, playerIn);
				}
				else if (!playerIn.isCreative())
				{
					stack.shrink(1);
				}
				return true;
			}
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand)
	{
		if (!stateIn.getValue(FIRE))
		{
			return;
		}
		double x = pos.getX() + 0.5D;
		double y = pos.getY() + 0.65D;
		double z = pos.getZ() + 0.5D;
		if (rand.nextInt(4) == 0)
		{
			worldIn.spawnParticle(this.soul ? EnumParticleTypes.SMOKE_NORMAL : EnumParticleTypes.FLAME, x + (rand.nextDouble() - 0.5D) * 0.4D, y, z + (rand.nextDouble() - 0.5D) * 0.4D, 0.0D, 0.03D, 0.0D);
		}
		if (rand.nextInt(12) == 0)
		{
			worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, x, y + 0.2D, z, 0.0D, 0.02D, 0.0D);
		}
		if (rand.nextInt(30) == 0)
		{
			worldIn.playSound(x, y, z, SoundEvents.BLOCK_FIRE_AMBIENT, SoundCategory.BLOCKS, 0.4F, 1.0F, false);
		}
	}
}
