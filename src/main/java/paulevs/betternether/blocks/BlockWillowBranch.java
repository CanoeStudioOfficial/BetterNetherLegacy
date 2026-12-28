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
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockWillowBranch:
 * middle/end shapes, end luminance 15, hangs from branch/leaves/solid ceiling,
 * pick block returns willow torch for end segments and willow leaves for middle segments.
 */
public class BlockWillowBranch extends Block
{
	public enum WillowBranchShape implements IStringSerializable
	{
		MIDDLE("middle"),
		END("end");

		private final String name;

		WillowBranchShape(String name)
		{
			this.name = name;
		}

		@Override
		public String getName()
		{
			return this.name;
		}

		@Override
		public String toString()
		{
			return this.name;
		}
	}

	public static final PropertyEnum<WillowBranchShape> SHAPE = PropertyEnum.<WillowBranchShape>create("shape", WillowBranchShape.class);
	private static final AxisAlignedBB V_SHAPE = new AxisAlignedBB(4.0D / 16.0D, 0.0D, 4.0D / 16.0D, 12.0D / 16.0D, 1.0D, 12.0D / 16.0D);

	public BlockWillowBranch()
	{
		super(Material.WOOD, MapColor.GREEN);
		this.setRegistryName("willow_branch");
		this.setTranslationKey("willow_branch");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.WOOD);
		this.setHardness(0.4F);
		this.setResistance(0.4F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, WillowBranchShape.MIDDLE));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { SHAPE });
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SHAPE, meta == 1 ? WillowBranchShape.END : WillowBranchShape.MIDDLE);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE) == WillowBranchShape.END ? 1 : 0;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return V_SHAPE;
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
	public int getLightValue(IBlockState state)
	{
		return state.getValue(SHAPE) == WillowBranchShape.END ? 15 : 0;
	}

	private boolean canSurvive(IBlockAccess world, BlockPos pos)
	{
		BlockPos abovePos = pos.up();
		IBlockState above = world.getBlockState(abovePos);
		return above.getBlock() == this || above.isSideSolid(world, abovePos, EnumFacing.DOWN) || above.getBlock().isLeaves(above, world, abovePos);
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
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player)
	{
		String id = state.getValue(SHAPE) == WillowBranchShape.END ? "willow_torch" : "willow_leaves";
		Block block = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", id));
		if (block != null && block != net.minecraft.init.Blocks.AIR)
		{
			return new ItemStack(Item.getItemFromBlock(block));
		}
		return new ItemStack(this);
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		if (state.getValue(SHAPE) == WillowBranchShape.END)
		{
			Block torch = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "willow_torch"));
			if (torch != null && torch != net.minecraft.init.Blocks.AIR)
			{
				drops.add(new ItemStack(Item.getItemFromBlock(torch)));
			}
		}
	}
}
