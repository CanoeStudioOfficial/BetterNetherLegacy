package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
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

public class BlockBHVine extends Block
{
	public static final PropertyBool BOTTOM = PropertyBool.create("bottom");
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.2D, 0.0D, 0.2D, 0.8D, 1.0D, 0.8D);
	private final boolean useBottom;

	public BlockBHVine(String name, MapColor color, float hardness, int light, boolean useBottom)
	{
		super(Material.VINE, color);
		this.useBottom = useBottom;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(hardness);
		this.setResistance(0.2F);
		this.setLightLevel(light / 15.0F);
		if (useBottom)
		{
			this.setDefaultState(this.blockState.getBaseState().withProperty(BOTTOM, Boolean.FALSE));
		}
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return this.useBottom ? new BlockStateContainer(this, BOTTOM) : new BlockStateContainer(this);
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
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT;
	}

	private boolean hasSupport(World world, BlockPos pos)
	{
		BlockPos up = pos.up();
		IBlockState above = world.getBlockState(up);
		if (above.getBlock() == this || above.isSideSolid(world, up, EnumFacing.DOWN))
		{
			return true;
		}
		for (EnumFacing facing : EnumFacing.HORIZONTALS)
		{
			BlockPos side = pos.offset(facing);
			if (world.getBlockState(side).getBlock() == this || world.getBlockState(side).isSideSolid(world, side, facing.getOpposite()))
			{
				return true;
			}
		}
		return false;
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
		}
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote || !worldIn.isAreaLoaded(pos, 2))
		{
			return;
		}
		BlockPos down = pos.down();
		IBlockState below = worldIn.getBlockState(down);
		boolean belowIsVine = below.getBlock() == this;
		if (this.useBottom)
		{
			boolean shouldBeBottom = !belowIsVine;
			if (state.getValue(BOTTOM) != shouldBeBottom)
			{
				worldIn.setBlockState(pos, state.withProperty(BOTTOM, shouldBeBottom), 2);
			}
		}
		if (belowIsVine || !below.getBlock().isAir(below, worldIn, down))
		{
			return;
		}
		if (rand.nextInt(4) == 0 && this.lengthAbove(worldIn, pos) < 16)
		{
			if (this.useBottom)
			{
				worldIn.setBlockState(pos, state.withProperty(BOTTOM, Boolean.FALSE), 2);
				worldIn.setBlockState(down, this.getDefaultState().withProperty(BOTTOM, Boolean.TRUE), 2);
			}
			else
			{
				worldIn.setBlockState(down, this.getDefaultState(), 2);
			}
		}
	}

	private int lengthAbove(World world, BlockPos pos)
	{
		int len = 0;
		BlockPos p = pos.up();
		while (len < 20 && world.getBlockState(p).getBlock() == this)
		{
			len++;
			p = p.up();
		}
		return len;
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

	@Override
	public void getDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}

	@Override
	public net.minecraft.item.Item getItemDropped(IBlockState state, java.util.Random rand, int fortune)
	{
		return net.minecraft.item.Item.getItemFromBlock(this);
	}
}
