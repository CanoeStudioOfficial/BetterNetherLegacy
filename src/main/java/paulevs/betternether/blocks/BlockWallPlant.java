package paulevs.betternether.blocks;

import java.util.EnumMap;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BaseWallPlantBlock (2px border, 6px wall thickness).
 */
public class BlockWallPlant extends Block
{
	public static final PropertyDirection FACING = BlockHorizontal.FACING;
	private static final Map<EnumFacing, AxisAlignedBB> SHAPES = new EnumMap<EnumFacing, AxisAlignedBB>(EnumFacing.class);

	static
	{
		double min = 2.0D / 16.0D;
		double max = 14.0D / 16.0D;
		double depth = 6.0D / 16.0D;
		SHAPES.put(EnumFacing.NORTH, new AxisAlignedBB(min, min, 1.0D - depth, max, max, 1.0D));
		SHAPES.put(EnumFacing.SOUTH, new AxisAlignedBB(min, min, 0.0D, max, max, depth));
		SHAPES.put(EnumFacing.WEST, new AxisAlignedBB(1.0D - depth, min, min, 1.0D, max, max));
		SHAPES.put(EnumFacing.EAST, new AxisAlignedBB(0.0D, min, min, depth, max, max));
	}

	public BlockWallPlant(String name, MapColor color, SoundType sound, float hardness, float resistance)
	{
		super(Material.PLANTS, color);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
		this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, FACING);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		EnumFacing facing;
		switch (meta & 3)
		{
			case 0:
				facing = EnumFacing.SOUTH;
				break;
			case 1:
				facing = EnumFacing.WEST;
				break;
			case 2:
				facing = EnumFacing.NORTH;
				break;
			default:
				facing = EnumFacing.EAST;
				break;
		}
		return this.getDefaultState().withProperty(FACING, facing);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(FACING).getHorizontalIndex();
	}

	@Override
	public IBlockState withRotation(IBlockState state, Rotation rot)
	{
		return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
	}

	@Override
	public IBlockState withMirror(IBlockState state, Mirror mirrorIn)
	{
		return state.withProperty(FACING, mirrorIn.mirror(state.getValue(FACING)));
	}

	@Override
	public boolean rotateBlock(World world, BlockPos pos, EnumFacing axis)
	{
		if (axis.getAxis() == EnumFacing.Axis.Y)
		{
			IBlockState state = world.getBlockState(pos);
			world.setBlockState(pos, state.withProperty(FACING, state.getValue(FACING).rotateY()), 3);
			return true;
		}
		return false;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		AxisAlignedBB box = SHAPES.get(state.getValue(FACING));
		return box != null ? box : FULL_BLOCK_AABB;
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

	private boolean isSupport(World world, BlockPos supportPos, EnumFacing face)
	{
		IBlockState support = world.getBlockState(supportPos);
		if (support.isSideSolid(world, supportPos, face))
		{
			return true;
		}
		return support.getBlock().isLeaves(support, world, supportPos) && support.isFullCube();
	}

	public boolean canSurvive(World world, BlockPos pos, IBlockState state)
	{
		EnumFacing facing = state.getValue(FACING);
		return this.isSupport(world, pos.offset(facing.getOpposite()), facing);
	}

	private boolean hasAnySupport(World world, BlockPos pos)
	{
		for (EnumFacing facing : EnumFacing.HORIZONTALS)
		{
			if (this.isSupport(world, pos.offset(facing.getOpposite()), facing))
			{
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return super.canPlaceBlockAt(worldIn, pos) && this.hasAnySupport(worldIn, pos);
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand)
	{
		if (facing.getAxis().isHorizontal() && this.isSupport(world, pos.offset(facing.getOpposite()), facing))
		{
			return this.getDefaultState().withProperty(FACING, facing);
		}
		if (placer != null)
		{
			EnumFacing look = placer.getHorizontalFacing();
			if (this.isSupport(world, pos.offset(look.getOpposite()), look))
			{
				return this.getDefaultState().withProperty(FACING, look);
			}
			EnumFacing opposite = look.getOpposite();
			if (this.isSupport(world, pos.offset(opposite.getOpposite()), opposite))
			{
				return this.getDefaultState().withProperty(FACING, opposite);
			}
		}
		for (EnumFacing horizontal : EnumFacing.HORIZONTALS)
		{
			if (this.isSupport(world, pos.offset(horizontal.getOpposite()), horizontal))
			{
				return this.getDefaultState().withProperty(FACING, horizontal);
			}
		}
		return this.getDefaultState();
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canSurvive(worldIn, pos, state))
		{
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
