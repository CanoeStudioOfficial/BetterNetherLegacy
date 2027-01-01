package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSign;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;
import paulevs.betternether.tileentities.TileEntityBHSign;

public class BlockBHCeilingHangingSign extends BlockSign implements ITileEntityProvider
{
	public static final PropertyInteger ROTATION = PropertyInteger.create("rotation", 0, 15);
	public static final PropertyBool ATTACHED = PropertyBool.create("attached");
	private static final AxisAlignedBB ANY = new AxisAlignedBB(3/16.0, 0, 3/16.0, 13/16.0, 1, 13/16.0);
	private static final AxisAlignedBB ALONG_X = new AxisAlignedBB(1/16.0, 0, 7/16.0, 15/16.0, 10/16.0, 9/16.0);
	private static final AxisAlignedBB ALONG_Z = new AxisAlignedBB(7/16.0, 0, 1/16.0, 9/16.0, 10/16.0, 15/16.0);
	private Item item;

	public BlockBHCeilingHangingSign(String name, SoundType sound)
	{
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(1.0F);
		this.disableStats();
		this.setDefaultState(this.blockState.getBaseState().withProperty(ROTATION, 0).withProperty(ATTACHED, false));
	}

	public void setItem(Item item)
	{
		this.item = item;
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, ROTATION, ATTACHED);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(ROTATION, meta & 15);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(ROTATION);
	}

	@Override
	public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		return state.withProperty(ATTACHED, !fullBelow(world, pos.up()));
	}

	@Override
	public IBlockState withRotation(IBlockState state, Rotation rotation)
	{
		return state.withProperty(ROTATION, rotation.rotate(state.getValue(ROTATION), 16));
	}

	@Override
	public IBlockState withMirror(IBlockState state, Mirror mirror)
	{
		return state.withProperty(ROTATION, mirror.mirrorRotation(state.getValue(ROTATION), 16));
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		int r = state.getValue(ROTATION);
		if (r == 0 || r == 8) return ALONG_X;
		if (r == 4 || r == 12) return ALONG_Z;
		return ANY;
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
	public EnumBlockRenderType getRenderType(IBlockState state)
	{
		return EnumBlockRenderType.MODEL;
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta)
	{
		return new TileEntityBHSign();
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		return this.item;
	}

	@Override
	public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state)
	{
		return new ItemStack(this.item);
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack)
	{
		int rotation = MathHelper.floor((placer.rotationYaw * 16.0F / 360.0F) + 0.5D) & 15;
		worldIn.setBlockState(pos, state.withProperty(ROTATION, rotation), 2);
	}

	private static boolean holdsCenter(World world, BlockPos above)
	{
		IBlockState s = world.getBlockState(above);
		if (s.isSideSolid(world, above, EnumFacing.DOWN))
		{
			return true;
		}
		if (s.getBlock() instanceof BlockBHCeilingHangingSign)
		{
			return false;
		}
		AxisAlignedBB box = s.getCollisionBoundingBox(world, above);
		if (box == null || box == Block.NULL_AABB)
		{
			return false;
		}
		return box.minY <= 0.0D && box.minX <= 7 / 16.0 && box.maxX >= 9 / 16.0
				&& box.minZ <= 7 / 16.0 && box.maxZ >= 9 / 16.0;
	}

	private static boolean fullBelow(IBlockAccess world, BlockPos above)
	{
		return world.getBlockState(above).isSideSolid(world, above, EnumFacing.DOWN);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!holdsCenter(worldIn, pos.up()))
		{
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return holdsCenter(worldIn, pos.up()) && worldIn.getBlockState(pos).getBlock().isReplaceable(worldIn, pos);
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, net.minecraft.util.EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		return super.onBlockActivated(worldIn, pos, state, playerIn, hand, facing, hitX, hitY, hitZ);
	}
}
