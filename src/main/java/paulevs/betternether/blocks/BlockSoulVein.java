package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockSoulVein:
 * flat soul-sand/veined-sand overlay, bonemeal duplicates itself, placing on soul sand turns it into veined sand.
 */
public class BlockSoulVein extends Block implements IGrowable
{
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D / 16.0D, 1.0D);

	public BlockSoulVein()
	{
		super(Material.PLANTS, MapColor.BROWN);
		this.setRegistryKey();
		this.setHardness(0.2F);
		this.setResistance(0.2F);
	}

	private void setRegistryKey()
	{
		this.setRegistryName("soul_vein");
		this.setTranslationKey("soul_vein");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPE;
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

	private boolean canSurvive(IBlockAccess world, BlockPos pos)
	{
		IBlockState belowState = world.getBlockState(pos.down());
		Block below = belowState.getBlock();
		return com.canoestudio.retrofuturecore.tag.Tags.block("betternether:nether_sand").contains(belowState)
				|| below == Blocks.SOUL_SAND || below == FunctionalBlocksRegister.VEINED_SAND || below == FunctionalBlocksRegister.BLEACHED_GLOOMSCULK;
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return super.canPlaceBlockAt(worldIn, pos) && this.canSurvive(worldIn, pos);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canSurvive(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return true;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return true;
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		spawnAsEntity(worldIn, pos, new ItemStack(this));
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack)
	{
		if (worldIn.getBlockState(pos.down()).getBlock() == Blocks.SOUL_SAND)
		{
			worldIn.setBlockState(pos.down(), FunctionalBlocksRegister.VEINED_SAND.getDefaultState(), 3);
		}
	}
}
