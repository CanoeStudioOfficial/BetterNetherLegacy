package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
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
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.75D, 1.0D);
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
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face)
	{
		return BlockFaceShape.UNDEFINED;
	}

	@Override
	public int getLightValue(IBlockState state)
	{
		return state.getValue(FIRE) ? 15 : 0;
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		if (facing != EnumFacing.UP)
		{
			return false;
		}
		ItemStack stack = playerIn.getHeldItem(hand);
		if (!state.getValue(FIRE))
		{
			if (stack.getItem() == Items.FLINT_AND_STEEL)
			{
				if (!worldIn.isRemote)
				{
					worldIn.setBlockState(pos, state.withProperty(FIRE, Boolean.TRUE), 3);
					worldIn.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, worldIn.rand.nextFloat() * 0.4F + 0.8F);
					stack.damageItem(1, playerIn);
				}
				return true;
			}
		}
		else if (stack.isEmpty())
		{
			if (!worldIn.isRemote)
			{
				worldIn.setBlockState(pos, state.withProperty(FIRE, Boolean.FALSE), 3);
				worldIn.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1.0F, worldIn.rand.nextFloat() * 0.4F + 0.8F);
			}
			return true;
		}
		return false;
	}

	@Override
	public void onEntityWalk(World worldIn, BlockPos pos, Entity entityIn)
	{
		IBlockState state = worldIn.getBlockState(pos);
		if (state.getValue(FIRE) && entityIn instanceof EntityLivingBase && !entityIn.isImmuneToFire())
		{
			entityIn.attackEntityFrom(DamageSource.HOT_FLOOR, 1.0F);
		}
		super.onEntityWalk(worldIn, pos, entityIn);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand)
	{
		if (!stateIn.getValue(FIRE))
		{
			return;
		}
		if (rand.nextInt(24) == 0)
		{
			worldIn.playSound(
					pos.getX() + 0.5D,
					pos.getY() + 0.5D,
					pos.getZ() + 0.5D,
					SoundEvents.BLOCK_FIRE_AMBIENT,
					SoundCategory.BLOCKS,
					1.0F + rand.nextFloat(),
					rand.nextFloat() * 0.7F + 0.3F,
					false);
		}
		if (rand.nextInt(4) == 0)
		{
			worldIn.spawnParticle(
					EnumParticleTypes.SMOKE_LARGE,
					pos.getX() + rand.nextDouble(),
					pos.getY() + 0.75D,
					pos.getZ() + rand.nextDouble(),
					0.0D,
					0.0D,
					0.0D);
		}
	}
}
