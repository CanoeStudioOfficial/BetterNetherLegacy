package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BlockSmallLantern extends Block
{
	public static final PropertyDirection FACING = PropertyDirection.create("facing");

	private static final AxisAlignedBB SHAPE_NORTH = new AxisAlignedBB(5 / 16.0D, 0.0D, 8 / 16.0D, 11 / 16.0D, 1.0D, 1.0D);
	private static final AxisAlignedBB SHAPE_SOUTH = new AxisAlignedBB(5 / 16.0D, 0.0D, 0.0D, 11 / 16.0D, 1.0D, 8 / 16.0D);
	private static final AxisAlignedBB SHAPE_WEST = new AxisAlignedBB(8 / 16.0D, 0.0D, 5 / 16.0D, 1.0D, 1.0D, 11 / 16.0D);
	private static final AxisAlignedBB SHAPE_EAST = new AxisAlignedBB(0.0D, 0.0D, 5 / 16.0D, 8 / 16.0D, 1.0D, 11 / 16.0D);
	private static final AxisAlignedBB SHAPE_UP = new AxisAlignedBB(5 / 16.0D, 0.0D, 5 / 16.0D, 11 / 16.0D, 9 / 16.0D, 11 / 16.0D);
	private static final AxisAlignedBB SHAPE_DOWN = new AxisAlignedBB(5 / 16.0D, 3 / 16.0D, 5 / 16.0D, 11 / 16.0D, 1.0D, 11 / 16.0D);

	public BlockSmallLantern(String name)
	{
		super(Material.IRON, MapColor.YELLOW);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.METAL);
		this.setHardness(0.3F);
		this.setResistance(0.3F);
		this.setLightLevel(14 / 15.0F);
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
		EnumFacing facing = EnumFacing.byIndex(meta & 7);
		if (facing == null)
		{
			facing = EnumFacing.DOWN;
		}
		return this.getDefaultState().withProperty(FACING, facing);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(FACING).getIndex();
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand)
	{
		if (canSurviveAt(world, pos, facing))
		{
			return this.getDefaultState().withProperty(FACING, facing);
		}
		for (EnumFacing direction : EnumFacing.values())
		{
			if (canSurviveAt(world, pos, direction))
			{
				return this.getDefaultState().withProperty(FACING, direction);
			}
		}
		return null;
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack)
	{
		super.onBlockPlacedBy(worldIn, pos, state, placer, stack);
	}

	private boolean canSurviveAt(World world, BlockPos pos, EnumFacing facing)
	{
		EnumFacing supportDirection = facing.getOpposite();
		BlockPos supportPos = pos.offset(supportDirection);
		return world.getBlockState(supportPos).isSideSolid(world, supportPos, facing);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!worldIn.isRemote && !canSurviveAt(worldIn, pos, state.getValue(FACING)))
		{
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockToAir(pos);
		}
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
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}
}
