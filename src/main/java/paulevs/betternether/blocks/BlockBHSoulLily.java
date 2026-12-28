package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BlockBHSoulLily extends Block
{
	public enum SoulLilyShape implements IStringSerializable
	{
		SMALL("small"), MEDIUM_BOTTOM("medium_bottom"), MEDIUM_TOP("medium_top"),
		BIG_BOTTOM("big_bottom"), BIG_MIDDLE("big_middle"), BIG_TOP_CENTER("big_top_center"),
		BIG_TOP_SIDE_N("big_top_side_n"), BIG_TOP_SIDE_S("big_top_side_s"),
		BIG_TOP_SIDE_E("big_top_side_e"), BIG_TOP_SIDE_W("big_top_side_w");
		private final String name;
		SoulLilyShape(String name) { this.name = name; }
		@Override public String getName() { return this.name; }
	}

	public static final PropertyEnum<SoulLilyShape> SHAPE = PropertyEnum.create("shape", SoulLilyShape.class);
	private static final AxisAlignedBB SMALL_BOX = new AxisAlignedBB(6/16.0, 0, 6/16.0, 10/16.0, 1, 10/16.0);
	private static final AxisAlignedBB MEDIUM_BOTTOM_BOX = new AxisAlignedBB(5/16.0, 0, 5/16.0, 11/16.0, 1, 11/16.0);
	private static final AxisAlignedBB MEDIUM_TOP_BOX = new AxisAlignedBB(0, 0, 0, 1, 3/16.0, 1);
	private static final AxisAlignedBB BIG_BOTTOM_BOX = new AxisAlignedBB(3/16.0, 0, 3/16.0, 13/16.0, 1, 13/16.0);
	private static final AxisAlignedBB BIG_MIDDLE_BOX = new AxisAlignedBB(6/16.0, 0, 6/16.0, 10/16.0, 1, 10/16.0);
	private static final AxisAlignedBB BIG_TOP_CENTER_BOX = new AxisAlignedBB(0, 0, 0, 1, 4/16.0, 1);
	private static final AxisAlignedBB BIG_TOP_SIDE_BOX = new AxisAlignedBB(0, 4/16.0, 0, 1, 6/16.0, 8/16.0);

	public BlockBHSoulLily(String name)
	{
		super(Material.PLANTS, MapColor.CYAN);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.1F);
		this.setLightLevel(10.0F / 15.0F);
		this.setTickRandomly(true);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, SoulLilyShape.SMALL));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, SHAPE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SHAPE, SoulLilyShape.values()[Math.min(SoulLilyShape.values().length - 1, Math.max(0, meta))]);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE).ordinal();
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		switch (state.getValue(SHAPE))
		{
			case MEDIUM_BOTTOM: return MEDIUM_BOTTOM_BOX;
			case MEDIUM_TOP: return MEDIUM_TOP_BOX;
			case BIG_BOTTOM: return BIG_BOTTOM_BOX;
			case BIG_MIDDLE: return BIG_MIDDLE_BOX;
			case BIG_TOP_CENTER: return BIG_TOP_CENTER_BOX;
			case BIG_TOP_SIDE_N: case BIG_TOP_SIDE_S: case BIG_TOP_SIDE_E: case BIG_TOP_SIDE_W: return BIG_TOP_SIDE_BOX;
			default: return SMALL_BOX;
		}
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess worldIn, BlockPos pos)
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

	private boolean canStay(World world, BlockPos pos, IBlockState state)
	{
		SoulLilyShape shape = state.getValue(SHAPE);
		IBlockState below = world.getBlockState(pos.down());
		switch (shape)
		{
			case SMALL:
			case MEDIUM_BOTTOM:
			case BIG_BOTTOM:
				return below.getBlock() == Blocks.SOUL_SAND || below.getBlock() == Blocks.NETHERRACK || below.getBlock() == this || below.isSideSolid(world, pos.down(), EnumFacing.UP);
			case MEDIUM_TOP:
				return below.getBlock() == this && below.getValue(SHAPE) == SoulLilyShape.MEDIUM_BOTTOM;
			case BIG_MIDDLE:
				return below.getBlock() == this && below.getValue(SHAPE) == SoulLilyShape.BIG_BOTTOM;
			case BIG_TOP_CENTER:
				return below.getBlock() == this && below.getValue(SHAPE) == SoulLilyShape.BIG_MIDDLE;
			default:
				BlockPos center = pos.up();
				return world.getBlockState(center).getBlock() == this && world.getBlockState(center).getValue(SHAPE) == SoulLilyShape.BIG_TOP_CENTER;
		}
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canStay(worldIn, pos, state))
		{
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		SoulLilyShape shape = state.getValue(SHAPE);
		if (shape == SoulLilyShape.SMALL || shape == SoulLilyShape.MEDIUM_BOTTOM)
		{
			int chance = worldIn.getBlockState(pos.down()).getBlock() instanceof BlockFarmland ? 8 : 16;
			if (rand.nextInt(chance) == 0)
			{
				this.grow(worldIn, shape == SoulLilyShape.SMALL ? pos : pos.up(), false);
			}
		}
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		ItemStack stack = playerIn.getHeldItem(hand);
		if (stack.getItem() == Items.DYE && stack.getMetadata() == 15)
		{
			if (!worldIn.isRemote && this.grow(worldIn, pos, true))
			{
				if (!playerIn.isCreative()) stack.shrink(1);
			}
			return true;
		}
		return false;
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		Random rand = world instanceof World ? ((World) world).rand : RANDOM;
		Block stem = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "nether_mushroom_stem"));
		if (stem != null && stem != Blocks.AIR)
		{
			drops.add(new ItemStack(net.minecraft.item.Item.getItemFromBlock(stem)));
		}
		SoulLilyShape shape = state.getValue(SHAPE);
		ItemStack sapling = new ItemStack(net.minecraft.item.Item.getItemFromBlock(PlantsBlocksRegister.SOUL_LILY_SAPLING));
		switch (shape)
		{
			case SMALL:
			case MEDIUM_TOP:
			case BIG_TOP_CENTER:
				drops.add(sapling);
				break;
			case BIG_TOP_SIDE_N:
			case BIG_TOP_SIDE_S:
			case BIG_TOP_SIDE_E:
			case BIG_TOP_SIDE_W:
				if (rand.nextBoolean())
				{
					drops.add(sapling);
				}
				break;
			default:
				break;
		}
	}

	private boolean grow(World world, BlockPos pos, boolean force)
	{
		IBlockState state = world.getBlockState(pos);
		SoulLilyShape shape = state.getValue(SHAPE);
		if (shape == SoulLilyShape.SMALL)
		{
			if (world.isAirBlock(pos.up()))
			{
				world.setBlockState(pos, this.getDefaultState().withProperty(SHAPE, SoulLilyShape.MEDIUM_BOTTOM), 3);
				world.setBlockState(pos.up(), this.getDefaultState().withProperty(SHAPE, SoulLilyShape.MEDIUM_TOP), 3);
				return true;
			}
		}
		else if (shape == SoulLilyShape.MEDIUM_TOP)
		{
			BlockPos base = pos.down();
			if (world.getBlockState(base).getBlock() == this && world.getBlockState(base).getValue(SHAPE) == SoulLilyShape.MEDIUM_BOTTOM
					&& world.isAirBlock(base.up(2)))
			{
				world.setBlockState(base, this.getDefaultState().withProperty(SHAPE, SoulLilyShape.BIG_BOTTOM), 3);
				world.setBlockState(base.up(), this.getDefaultState().withProperty(SHAPE, SoulLilyShape.BIG_MIDDLE), 3);
				BlockPos top = base.up(2);
				world.setBlockState(top, this.getDefaultState().withProperty(SHAPE, SoulLilyShape.BIG_TOP_CENTER), 3);
				world.setBlockState(top.north(), this.getDefaultState().withProperty(SHAPE, SoulLilyShape.BIG_TOP_SIDE_N), 3);
				world.setBlockState(top.south(), this.getDefaultState().withProperty(SHAPE, SoulLilyShape.BIG_TOP_SIDE_S), 3);
				world.setBlockState(top.east(), this.getDefaultState().withProperty(SHAPE, SoulLilyShape.BIG_TOP_SIDE_E), 3);
				world.setBlockState(top.west(), this.getDefaultState().withProperty(SHAPE, SoulLilyShape.BIG_TOP_SIDE_W), 3);
				return true;
			}
		}
		return false;
	}
}
