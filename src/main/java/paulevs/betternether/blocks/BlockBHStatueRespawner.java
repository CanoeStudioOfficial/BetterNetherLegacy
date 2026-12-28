package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

/**
 * Two-block respawn statue: use 4 glowstone to set the player's respawn point.
 */
public class BlockBHStatueRespawner extends Block
{
	public static final PropertyDirection FACING = BlockHorizontal.FACING;
	public static final PropertyBool TOP = PropertyBool.create("top");
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(1 / 16.0, 0.0, 1 / 16.0, 15 / 16.0, 1.0, 15 / 16.0);

	public BlockBHStatueRespawner(String name)
	{
		super(Material.ROCK, MapColor.PINK);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.STONE);
		this.setHardness(3.0F);
		this.setResistance(6.0F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(TOP, false));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, FACING, TOP);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3)).withProperty(TOP, (meta & 4) != 0);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		int meta = state.getValue(FACING).getHorizontalIndex();
		if (state.getValue(TOP)) meta |= 4;
		return meta;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPE;
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack)
	{
		if (!worldIn.isRemote && !state.getValue(TOP))
		{
			worldIn.setBlockState(pos.up(), state.withProperty(TOP, true), 2);
		}
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return worldIn.isAirBlock(pos.up());
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (worldIn.isRemote) return;
		boolean top = state.getValue(TOP);
		BlockPos other = top ? pos.down() : pos.up();
		if (worldIn.getBlockState(other).getBlock() != this)
		{
			if (!top)
			{
				dropBlockAsItem(worldIn, pos, state, 0);
			}
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}

	@Override
	public java.util.List<ItemStack> getDrops(IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		java.util.List<ItemStack> drops = new java.util.ArrayList<ItemStack>();
		if (!state.getValue(TOP))
		{
			drops.add(new ItemStack(this));
		}
		return drops;
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		ItemStack stack = playerIn.getHeldItem(hand);
		if (stack.getItem() == Item.getItemFromBlock(Blocks.GLOWSTONE) && stack.getCount() >= 4)
		{
			if (!playerIn.capabilities.isCreativeMode)
			{
				stack.shrink(4);
			}
			double y = pos.getY() + (state.getValue(TOP) ? 0.4D : 1.4D);
			for (int i = 0; i < 50; i++)
			{
				worldIn.spawnParticle(EnumParticleTypes.REDSTONE,
						pos.getX() + worldIn.rand.nextFloat(), y + worldIn.rand.nextFloat() * 0.2D, pos.getZ() + worldIn.rand.nextFloat(),
						1.0D, 0.0D, 0.0D);
			}
			if (!worldIn.isRemote)
			{
				playerIn.setSpawnPoint(pos, true);
				playerIn.sendStatusMessage(new TextComponentTranslation("message.spawn_set"), true);
			}
			playerIn.playSound(SoundEvents.ITEM_TOTEM_USE, 0.7F, 1.0F);
			return true;
		}
		else if (!worldIn.isRemote)
		{
			playerIn.sendStatusMessage(new TextComponentTranslation("message.spawn_help", 4, new ItemStack(Blocks.GLOWSTONE).getDisplayName()), true);
		}
		return true;
	}
}
