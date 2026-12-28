package paulevs.betternether.blocks;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

/**
 * 1.12.2 移植高版本 BlockWillowTorch：六向附着、对应碰撞箱、朝向放置与支撑破坏。
 */
public class BlockWillowTorch extends Block
{
	public static final PropertyDirection FACING = PropertyDirection.create("facing", Arrays.asList(EnumFacing.values()));

	private static final AxisAlignedBB SHAPE_NORTH = new AxisAlignedBB(5.0D / 16.0D, 0.0D, 8.0D / 16.0D, 11.0D / 16.0D, 1.0D, 1.0D);
	private static final AxisAlignedBB SHAPE_SOUTH = new AxisAlignedBB(5.0D / 16.0D, 0.0D, 0.0D, 11.0D / 16.0D, 1.0D, 8.0D / 16.0D);
	private static final AxisAlignedBB SHAPE_WEST = new AxisAlignedBB(8.0D / 16.0D, 0.0D, 5.0D / 16.0D, 1.0D, 1.0D, 11.0D / 16.0D);
	private static final AxisAlignedBB SHAPE_EAST = new AxisAlignedBB(0.0D, 0.0D, 5.0D / 16.0D, 8.0D / 16.0D, 1.0D, 11.0D / 16.0D);
	private static final AxisAlignedBB SHAPE_UP = new AxisAlignedBB(5.0D / 16.0D, 0.0D, 5.0D / 16.0D, 11.0D / 16.0D, 9.0D / 16.0D, 11.0D / 16.0D);
	private static final AxisAlignedBB SHAPE_DOWN = new AxisAlignedBB(5.0D / 16.0D, 3.0D / 16.0D, 5.0D / 16.0D, 11.0D / 16.0D, 1.0D, 11.0D / 16.0D);

	public BlockWillowTorch()
	{
		super(Material.WOOD, MapColor.WOOD);
		this.setRegistryName("willow_torch");
		this.setTranslationKey("willow_torch");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.WOOD);
		this.setHardness(0.1F);
		this.setResistance(0.1F);
		this.setLightLevel(14.0F / 15.0F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.DOWN));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, FACING);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(FACING, EnumFacing.byIndex(meta & 7));
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(FACING).getIndex();
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		switch (state.getValue(FACING))
		{
			case NORTH:
				return SHAPE_NORTH;
			case SOUTH:
				return SHAPE_SOUTH;
			case EAST:
				return SHAPE_EAST;
			case WEST:
				return SHAPE_WEST;
			case UP:
				return SHAPE_UP;
			case DOWN:
			default:
				return SHAPE_DOWN;
		}
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return NULL_AABB;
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
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		for (EnumFacing facing : EnumFacing.values())
		{
			if (canSurvive(worldIn, pos, this.getDefaultState().withProperty(FACING, facing)))
			{
				return true;
			}
		}
		return false;
	}

	public boolean canSurvive(World world, BlockPos pos, IBlockState state)
	{
		EnumFacing facing = state.getValue(FACING);
		BlockPos supportPos = pos.offset(facing.getOpposite());
		IBlockState support = world.getBlockState(supportPos);
		return support.isSideSolid(world, supportPos, facing);
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand)
	{
		Vec3d look = placer == null ? new Vec3d(0.0D, -1.0D, 0.0D) : placer.getLookVec();
		EnumFacing[] directions = EnumFacing.values().clone();
		Arrays.sort(directions, new Comparator<EnumFacing>()
		{
			@Override
			public int compare(EnumFacing a, EnumFacing b)
			{
				double da = look.x * a.getXOffset() + look.y * a.getYOffset() + look.z * a.getZOffset();
				double db = look.x * b.getXOffset() + look.y * b.getYOffset() + look.z * b.getZOffset();
				return Double.compare(db, da);
			}
		});
		for (EnumFacing direction : directions)
		{
			IBlockState state = this.getDefaultState().withProperty(FACING, direction.getOpposite());
			if (canSurvive(world, pos, state))
			{
				return state;
			}
		}
		return null;
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!worldIn.isRemote && !canSurvive(worldIn, pos, state))
		{
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public Item getItemDropped(IBlockState state, java.util.Random rand, int fortune)
	{
		return Item.getItemFromBlock(this);
	}

	@Override
	public int quantityDropped(java.util.Random random)
	{
		return 1;
	}

	@Override
	public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state)
	{
		return new ItemStack(this);
	}
}
