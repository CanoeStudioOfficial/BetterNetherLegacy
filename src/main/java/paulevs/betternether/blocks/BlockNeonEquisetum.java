package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * 1.12.2 移植高版本 BlockNeonEquisetum（BCLib BaseVineBlock.Growing）：
 * bottom/middle/top 三态、最大 32 格、底部保留 2 格空间、128 随机刻生长概率、骨粉生长、
 * 仅剪刀/锄/精准采集掉落，以及 15 级光照。
 */
public class BlockNeonEquisetum extends Block implements IGrowable
{
	public enum TripleShape implements IStringSerializable
	{
		BOTTOM("bottom"),
		MIDDLE("middle"),
		TOP("top");

		private final String name;

		TripleShape(String name)
		{
			this.name = name;
		}

		@Override
		public String getName()
		{
			return this.name;
		}
	}

	public static final PropertyEnum<TripleShape> SHAPE = PropertyEnum.create("shape", TripleShape.class);
	private static final AxisAlignedBB VOXEL_SHAPE = new AxisAlignedBB(2.0D / 16.0D, 0.0D, 2.0D / 16.0D, 14.0D / 16.0D, 1.0D, 14.0D / 16.0D);
	private static final int MAX_GROW_LENGTH = 32;
	private static final int SPACE_BENEATH = 2;
	private static final int GROW_CHANCE = 128;

	public BlockNeonEquisetum()
	{
		super(Material.VINE, MapColor.CYAN);
		this.setRegistryName("neon_equisetum");
		this.setTranslationKey("neon_equisetum");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.0F);
		this.setResistance(0.0F);
		this.setLightLevel(1.0F);
		this.setTickRandomly(true);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, TripleShape.BOTTOM));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, SHAPE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		TripleShape shape = meta == 1 ? TripleShape.MIDDLE : (meta == 2 ? TripleShape.TOP : TripleShape.BOTTOM);
		return this.getDefaultState().withProperty(SHAPE, shape);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		switch (state.getValue(SHAPE))
		{
			case MIDDLE:
				return 1;
			case TOP:
				return 2;
			case BOTTOM:
			default:
				return 0;
		}
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		Vec3d offset = state.getOffset(source, pos);
		return VOXEL_SHAPE.offset(offset.x, offset.y, offset.z);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return NULL_AABB;
	}

	@Override
	public Vec3d getOffset(IBlockState state, IBlockAccess worldIn, BlockPos pos)
	{
		long i = MathHelper.getCoordinateRandom(pos.getX(), 0, pos.getZ());
		return new Vec3d(
				((double) ((float) (i & 15L) / 15.0F) - 0.5D) * 0.5D,
				0.0D,
				((double) ((float) (i >> 8 & 15L) / 15.0F) - 0.5D) * 0.5D);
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
		if (above.getBlock() == this
				|| above.isSideSolid(world, up, EnumFacing.DOWN)
				|| above.getMaterial() == Material.LEAVES
				|| above.getBlock() instanceof net.minecraft.block.BlockLeaves)
		{
			return true;
		}
		return false;
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return super.canPlaceBlockAt(worldIn, pos) && this.hasSupport(worldIn, pos);
	}

	@Override
	public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state)
	{
		super.onBlockAdded(worldIn, pos, state);
		this.updateShapeState(worldIn, pos, state);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		this.updateShapeState(worldIn, pos, state);
	}

	private void updateShapeState(World world, BlockPos pos, IBlockState state)
	{
		if (world.isRemote)
		{
			return;
		}
		if (!this.hasSupport(world, pos))
		{
			world.setBlockToAir(pos);
			return;
		}
		IBlockState newState;
		if (world.getBlockState(pos.down()).getBlock() != this)
		{
			newState = state.withProperty(SHAPE, TripleShape.BOTTOM);
		}
		else if (world.getBlockState(pos.up()).getBlock() != this)
		{
			newState = state.withProperty(SHAPE, TripleShape.TOP);
		}
		else
		{
			newState = state.withProperty(SHAPE, TripleShape.MIDDLE);
		}
		if (newState != state)
		{
			world.setBlockState(pos, newState, 2);
		}
	}

	private boolean canGrow(World world, BlockPos pos, BlockPos bottomOrNull)
	{
		BlockPos bottom = bottomOrNull == null ? pos : bottomOrNull;
		while (bottomOrNull == null && world.getBlockState(bottom).getBlock() == this)
		{
			bottom = bottom.down();
		}
		for (int i = 0; i <= SPACE_BENEATH; i++)
		{
			if (!world.getBlockState(bottom.down(i)).getBlock().isAir(world.getBlockState(bottom.down(i)), world, bottom.down(i)))
			{
				return false;
			}
		}
		BlockPos top = pos;
		while (world.getBlockState(top).getBlock() == this)
		{
			top = top.up();
		}
		return top.getY() - bottom.getY() <= MAX_GROW_LENGTH;
	}

	private void grow(World world, BlockPos pos)
	{
		IBlockState state = world.getBlockState(pos);
		if (world.getBlockState(pos.up()).getBlock() != this)
		{
			world.setBlockState(pos, state.withProperty(SHAPE, TripleShape.TOP), 2);
		}
		else
		{
			world.setBlockState(pos, state.withProperty(SHAPE, TripleShape.MIDDLE), 2);
		}
		while (world.getBlockState(pos).getBlock() == this)
		{
			pos = pos.down();
		}
		world.setBlockState(pos, this.getDefaultState(), 3);
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote || !worldIn.isAreaLoaded(pos, 2))
		{
			return;
		}
		this.updateShapeState(worldIn, pos, state);
		if (state.getValue(SHAPE) == TripleShape.BOTTOM && rand.nextInt(GROW_CHANCE) == 0)
		{
			if (this.canGrow(worldIn, pos, pos.down()))
			{
				this.grow(worldIn, pos);
			}
		}
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return this.canGrow(worldIn, pos, null);
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return this.canGrow(worldIn, pos, null);
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		this.grow(worldIn, pos);
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		return Item.getItemFromBlock(this);
	}

	@Override
	public int quantityDropped(Random random)
	{
		return 1;
	}

	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, TileEntity te, ItemStack stack)
	{
		boolean validTool = false;
		if (stack != null)
		{
			Item item = stack.getItem();
			validTool = item instanceof ItemHoe || item instanceof ItemShears || item == Items.SHEARS
					|| item.getToolClasses(stack).contains("hoe")
					|| EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 0;
		}
		if (validTool)
		{
			spawnAsEntity(worldIn, pos, new ItemStack(this));
		}
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
