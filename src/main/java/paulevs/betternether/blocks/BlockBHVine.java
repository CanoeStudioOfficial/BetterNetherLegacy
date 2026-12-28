package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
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
 * Full 1.12.2 port of high-version BaseSimpleVineBlock / BlockBlackVine / BlockGoldenVine.
 */
public class BlockBHVine extends Block implements IGrowable
{
	public static final PropertyBool BOTTOM = PropertyBool.create("bottom");
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.2D, 0.0D, 0.2D, 0.8D, 1.0D, 0.8D);
	private final boolean useBottom;
	private final int maxGrowLength;
	private final int spaceBeneath;

	public BlockBHVine(String name, MapColor color, float hardness, int light, boolean useBottom, int maxGrowLength, int spaceBeneath)
	{
		super(Material.VINE, color);
		this.useBottom = useBottom;
		this.maxGrowLength = maxGrowLength;
		this.spaceBeneath = spaceBeneath;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(hardness);
		this.setResistance(0.2F);
		this.setLightLevel(light / 15.0F);
		if (useBottom)
		{
			this.setDefaultState(this.blockState.getBaseState().withProperty(BOTTOM, Boolean.TRUE));
		}
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		// Called from Block's constructor before this.useBottom is assigned.
		return new BlockStateContainer(this, BOTTOM);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.useBottom ? this.getDefaultState().withProperty(BOTTOM, (meta & 1) > 0) : this.getDefaultState();
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return this.useBottom && state.getValue(BOTTOM) ? 1 : 0;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return AABB;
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

	private boolean hasSupport(World world, BlockPos pos)
	{
		BlockPos up = pos.up();
		IBlockState above = world.getBlockState(up);
		return above.getBlock() == this
				|| above.getBlock().isLeaves(above, world, up)
				|| above.isSideSolid(world, up, EnumFacing.DOWN);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return super.canPlaceBlockAt(worldIn, pos) && this.hasSupport(worldIn, pos);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.hasSupport(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
			return;
		}
		if (this.useBottom)
		{
			boolean shouldBeBottom = worldIn.getBlockState(pos.down()).getBlock() != this;
			if (state.getValue(BOTTOM) != shouldBeBottom)
			{
				worldIn.setBlockState(pos, state.withProperty(BOTTOM, shouldBeBottom), 2);
			}
		}
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote || !worldIn.isAreaLoaded(pos, 2))
		{
			return;
		}
		if (!this.hasSupport(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
			return;
		}
		if (this.useBottom)
		{
			boolean shouldBeBottom = worldIn.getBlockState(pos.down()).getBlock() != this;
			if (state.getValue(BOTTOM) != shouldBeBottom)
			{
				worldIn.setBlockState(pos, state.withProperty(BOTTOM, shouldBeBottom), 2);
			}
		}
	}

	private boolean canGrow(World world, BlockPos pos)
	{
		BlockPos bottom = pos;
		while (world.getBlockState(bottom).getBlock() == this)
		{
			bottom = bottom.down();
		}
		for (int i = 0; i <= this.spaceBeneath; i++)
		{
			BlockPos check = bottom.down(i);
			IBlockState state = world.getBlockState(check);
			if (!state.getBlock().isAir(state, world, check))
			{
				return false;
			}
		}
		BlockPos top = pos;
		while (world.getBlockState(top).getBlock() == this)
		{
			top = top.up();
		}
		return top.getY() - bottom.getY() <= this.maxGrowLength;
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return this.canGrow(worldIn, pos);
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return this.canGrow(worldIn, pos);
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		if (this.useBottom)
		{
			worldIn.setBlockState(pos, state.withProperty(BOTTOM, Boolean.FALSE), 2);
		}
		BlockPos next = pos;
		while (worldIn.getBlockState(next).getBlock() == this)
		{
			next = next.down();
		}
		worldIn.setBlockState(next, this.getDefaultState(), 3);
	}

	/**
	 * 高版本藤蔓掉落：剪刀、锄或精准采集掉落自身，其余情况无掉落。
	 */
	@Override
	public void harvestBlock(World worldIn, net.minecraft.entity.player.EntityPlayer player, BlockPos pos, IBlockState state, net.minecraft.tileentity.TileEntity te, net.minecraft.item.ItemStack stack)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		boolean validTool = false;
		if (stack != null && stack.getItem() != null)
		{
			validTool = stack.getItem() instanceof net.minecraft.item.ItemShears
					|| stack.getItem() == net.minecraft.init.Items.SHEARS
					|| stack.getItem() instanceof net.minecraft.item.ItemHoe
					|| stack.getItem().getToolClasses(stack).contains("hoe")
					|| net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.SILK_TOUCH, stack) > 0;
		}
		if (validTool)
		{
			spawnAsEntity(worldIn, pos, new net.minecraft.item.ItemStack(this));
		}
	}
}
