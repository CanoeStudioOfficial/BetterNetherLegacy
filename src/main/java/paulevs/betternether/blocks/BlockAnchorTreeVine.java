package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockAnchorTreeVine:
 * TripleShape, XZ offset, bottom tip luminance 15, hangs from anchor vine/leaves/solid ceiling,
 * pick block returns anchor tree leaves.
 */
public class BlockAnchorTreeVine extends Block
{
	public static final PropertyEnum<BlockGloomwispVine.TripleShape> SHAPE = PropertyEnum.<BlockGloomwispVine.TripleShape>create("shape", BlockGloomwispVine.TripleShape.class);
	private static final AxisAlignedBB SHAPE_BOX = new AxisAlignedBB(4.0D / 16.0D, 0.0D, 4.0D / 16.0D, 12.0D / 16.0D, 1.0D, 12.0D / 16.0D);

	public BlockAnchorTreeVine()
	{
		super(Material.VINE, MapColor.ADOBE);
		this.setRegistryName("anchor_tree_vine");
		this.setTranslationKey("anchor_tree_vine");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.2F);
		this.setResistance(0.2F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, BlockGloomwispVine.TripleShape.BOTTOM));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { SHAPE });
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SHAPE, BlockGloomwispVine.TripleShape.values()[Math.min(2, Math.max(0, meta & 3))]);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE).ordinal();
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		Vec3d offset = state.getOffset(source, pos);
		return SHAPE_BOX.offset(offset.x, offset.y, offset.z);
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
	public EnumOffsetType getOffsetType()
	{
		return EnumOffsetType.XZ;
	}

	@Override
	public int getLightValue(IBlockState state)
	{
		return state.getValue(SHAPE) == BlockGloomwispVine.TripleShape.BOTTOM ? 15 : 0;
	}

	private boolean isSupport(IBlockAccess world, BlockPos pos)
	{
		BlockPos upPos = pos.up();
		IBlockState up = world.getBlockState(upPos);
		return up.getBlock() == this || up.isSideSolid(world, upPos, EnumFacing.DOWN) || up.getBlock().isLeaves(up, world, upPos);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return super.canPlaceBlockAt(worldIn, pos) && this.isSupport(worldIn, pos);
	}

	private BlockGloomwispVine.TripleShape shapeAt(IBlockAccess world, BlockPos pos)
	{
		if (world.getBlockState(pos.down()).getBlock() != this)
		{
			return BlockGloomwispVine.TripleShape.BOTTOM;
		}
		if (world.getBlockState(pos.up()).getBlock() != this)
		{
			return BlockGloomwispVine.TripleShape.TOP;
		}
		return BlockGloomwispVine.TripleShape.MIDDLE;
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.isSupport(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
			return;
		}
		BlockGloomwispVine.TripleShape shape = this.shapeAt(worldIn, pos);
		if (shape != state.getValue(SHAPE))
		{
			worldIn.setBlockState(pos, state.withProperty(SHAPE, shape), 2);
		}
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		// High-version BlockAnchorTreeVine has no loot table and no item.
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player)
	{
		Block leaves = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "anchor_tree_leaves"));
		if (leaves != null && leaves != net.minecraft.init.Blocks.AIR)
		{
			return new ItemStack(Item.getItemFromBlock(leaves));
		}
		return new ItemStack(this);
	}
}
