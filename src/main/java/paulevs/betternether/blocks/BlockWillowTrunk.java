package paulevs.betternether.blocks;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import paulevs.betternether.BetterNether;
import paulevs.betternether.blocks.BlockGloomwispVine.TripleShape;

/**
 * 26.3 BlockWillowTrunk 的 1.12.2 移植：底部/中部/顶部三态非完整柱体。
 */
public class BlockWillowTrunk extends Block
{
	public static final PropertyEnum<TripleShape> SHAPE = PropertyEnum.<TripleShape>create("shape", TripleShape.class);
	private static final AxisAlignedBB SHAPE_BOTTOM = new AxisAlignedBB(4.0D / 16.0D, 0.0D, 4.0D / 16.0D, 12.0D / 16.0D, 1.0D, 12.0D / 16.0D);
	private static final AxisAlignedBB SHAPE_TOP = new AxisAlignedBB(4.0D / 16.0D, 0.0D, 4.0D / 16.0D, 12.0D / 16.0D, 12.0D / 16.0D, 12.0D / 16.0D);

	public BlockWillowTrunk()
	{
		super(Material.WOOD, MapColor.GREEN);
		this.setRegistryName("willow_trunk");
		this.setTranslationKey("willow_trunk");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.WOOD);
		this.setHardness(2.0F);
		this.setResistance(3.0F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, TripleShape.TOP));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, SHAPE);
	}

	@Override
	@SuppressWarnings("deprecation")
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SHAPE, TripleShape.values()[Math.min(2, Math.max(0, meta))]);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE).ordinal();
	}

	@Override
	@SuppressWarnings("deprecation")
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return state.getValue(SHAPE) == TripleShape.TOP ? SHAPE_TOP : SHAPE_BOTTOM;
	}

	@Override
	@Nullable
	@SuppressWarnings("deprecation")
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return FULL_BLOCK_AABB;
	}

	@Override
	@SuppressWarnings("deprecation")
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	@SuppressWarnings("deprecation")
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean canSustainLeaves(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		return true;
	}

	@Override
	public boolean isWood(IBlockAccess world, BlockPos pos)
	{
		return true;
	}

	@Override
	public Item getItemDropped(IBlockState state, java.util.Random rand, int fortune)
	{
		Block log = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(
				new net.minecraft.util.ResourceLocation("betternether", "willow_log"));
		return log != null && log != net.minecraft.init.Blocks.AIR ? Item.getItemFromBlock(log) : super.getItemDropped(state, rand, fortune);
	}
}
