package paulevs.betternether.blocks;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version gloomsculk crystal / geode crystal directional clusters.
 */
public class BlockGloomsculkCrystal extends Block
{
	public static final PropertyDirection FACING = PropertyDirection.create("facing");

	private static final AxisAlignedBB UP = new AxisAlignedBB(5.0D / 16.0D, 0.0D, 5.0D / 16.0D, 11.0D / 16.0D, 12.0D / 16.0D, 11.0D / 16.0D);
	private static final AxisAlignedBB DOWN = new AxisAlignedBB(5.0D / 16.0D, 4.0D / 16.0D, 5.0D / 16.0D, 11.0D / 16.0D, 1.0D, 11.0D / 16.0D);
	private static final AxisAlignedBB NORTH = new AxisAlignedBB(5.0D / 16.0D, 5.0D / 16.0D, 4.0D / 16.0D, 11.0D / 16.0D, 11.0D / 16.0D, 1.0D);
	private static final AxisAlignedBB SOUTH = new AxisAlignedBB(5.0D / 16.0D, 5.0D / 16.0D, 0.0D, 11.0D / 16.0D, 11.0D / 16.0D, 12.0D / 16.0D);
	private static final AxisAlignedBB WEST = new AxisAlignedBB(4.0D / 16.0D, 5.0D / 16.0D, 5.0D / 16.0D, 1.0D, 11.0D / 16.0D, 11.0D / 16.0D);
	private static final AxisAlignedBB EAST = new AxisAlignedBB(0.0D, 5.0D / 16.0D, 5.0D / 16.0D, 12.0D / 16.0D, 11.0D / 16.0D, 11.0D / 16.0D);

	private final int light;
	private final boolean silkOnly;

	public BlockGloomsculkCrystal(String name, int light, boolean silkOnly)
	{
		super(Material.ROCK, MapColor.CYAN);
		this.light = light;
		this.silkOnly = silkOnly;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.STONE);
		this.setHardness(0.6F);
		this.setResistance(0.6F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { FACING });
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
	public IBlockState getStateForPlacement(World worldIn, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand)
	{
		return this.getDefaultState().withProperty(FACING, facing);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		switch (state.getValue(FACING))
		{
			case DOWN: return DOWN;
			case NORTH: return NORTH;
			case SOUTH: return SOUTH;
			case WEST: return WEST;
			case EAST: return EAST;
			default: return UP;
		}
	}

	@Override
	@Nullable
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
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face)
	{
		return BlockFaceShape.UNDEFINED;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT;
	}

	@Override
	public int getLightValue(IBlockState state)
	{
		return this.light;
	}

	public boolean canSurvive(World world, BlockPos pos, IBlockState state)
	{
		EnumFacing facing = state.getValue(FACING);
		BlockPos anchor = pos.offset(facing.getOpposite());
		IBlockState anchorState = world.getBlockState(anchor);
		return anchorState.isSideSolid(world, anchor, facing);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		for (EnumFacing facing : EnumFacing.values())
		{
			BlockPos anchor = pos.offset(facing.getOpposite());
			if (worldIn.getBlockState(anchor).isSideSolid(worldIn, anchor, facing))
			{
				return true;
			}
		}
		return false;
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canSurvive(worldIn, pos, state))
		{
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	protected boolean canSilkHarvest()
	{
		return true;
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		if (!this.silkOnly)
		{
			super.getDrops(drops, world, pos, state, fortune);
		}
	}

	@Override
	public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state)
	{
		return new ItemStack(this);
	}
}
