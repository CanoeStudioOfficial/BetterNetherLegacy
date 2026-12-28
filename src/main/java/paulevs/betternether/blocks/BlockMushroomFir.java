package paulevs.betternether.blocks;

import java.util.Random;

import javax.annotation.Nullable;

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
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockMushroomFir (registered as mushroom_fir_trunk):
 * 12 shape states, shape-specific boxes, attachment survival and chorus-like delayed collapse.
 */
public class BlockMushroomFir extends Block
{
	public static final PropertyEnum<MushroomFirShape> SHAPE = PropertyEnum.<MushroomFirShape>create("shape", MushroomFirShape.class);

	private static final AxisAlignedBB BOTTOM_SHAPE = new AxisAlignedBB(4.0D / 16.0D, 0.0D, 4.0D / 16.0D, 12.0D / 16.0D, 1.0D, 12.0D / 16.0D);
	private static final AxisAlignedBB MIDDLE_SHAPE = new AxisAlignedBB(5.0D / 16.0D, 0.0D, 5.0D / 16.0D, 11.0D / 16.0D, 1.0D, 11.0D / 16.0D);
	private static final AxisAlignedBB TOP_SHAPE = new AxisAlignedBB(6.0D / 16.0D, 0.0D, 6.0D / 16.0D, 10.0D / 16.0D, 1.0D, 10.0D / 16.0D);
	private static final AxisAlignedBB SIDE_BIG_SHAPE = new AxisAlignedBB(0.01D, 0.01D, 0.01D, 15.99D / 16.0D, 13.0D / 16.0D, 15.99D / 16.0D);
	private static final AxisAlignedBB SIDE_SMALL_N_SHAPE = new AxisAlignedBB(4.0D / 16.0D, 1.0D / 16.0D, 0.0D, 12.0D / 16.0D, 8.0D / 16.0D, 8.0D / 16.0D);
	private static final AxisAlignedBB SIDE_SMALL_S_SHAPE = new AxisAlignedBB(4.0D / 16.0D, 1.0D / 16.0D, 8.0D / 16.0D, 12.0D / 16.0D, 8.0D / 16.0D, 1.0D);
	private static final AxisAlignedBB SIDE_SMALL_E_SHAPE = new AxisAlignedBB(8.0D / 16.0D, 1.0D / 16.0D, 4.0D / 16.0D, 1.0D, 8.0D / 16.0D, 12.0D / 16.0D);
	private static final AxisAlignedBB SIDE_SMALL_W_SHAPE = new AxisAlignedBB(0.0D, 1.0D / 16.0D, 4.0D / 16.0D, 8.0D / 16.0D, 8.0D / 16.0D, 12.0D / 16.0D);
	private static final AxisAlignedBB END_SHAPE = new AxisAlignedBB(0.01D, 0.0D, 0.01D, 15.99D / 16.0D, 15.99D / 16.0D, 15.99D / 16.0D);

	public enum MushroomFirShape implements IStringSerializable
	{
		BOTTOM("bottom"),
		MIDDLE("middle"),
		TOP("top"),
		SIDE_BIG_N("side_big_n"),
		SIDE_BIG_S("side_big_s"),
		SIDE_BIG_E("side_big_e"),
		SIDE_BIG_W("side_big_w"),
		SIDE_SMALL_N("side_small_n"),
		SIDE_SMALL_S("side_small_s"),
		SIDE_SMALL_E("side_small_e"),
		SIDE_SMALL_W("side_small_w"),
		END("end");

		private final String name;

		MushroomFirShape(String name)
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

	public BlockMushroomFir()
	{
		super(Material.WOOD, MapColor.BROWN);
		this.setRegistryName("mushroom_fir_trunk");
		this.setTranslationKey("mushroom_fir_trunk");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.WOOD);
		this.setHardness(2.0F);
		this.setResistance(2.0F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, MushroomFirShape.BOTTOM));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { SHAPE });
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		MushroomFirShape[] values = MushroomFirShape.values();
		return this.getDefaultState().withProperty(SHAPE, values[Math.min(values.length - 1, Math.max(0, meta))]);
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
			case BOTTOM: return BOTTOM_SHAPE;
			case END: return END_SHAPE;
			case SIDE_BIG_E:
			case SIDE_BIG_N:
			case SIDE_BIG_S:
			case SIDE_BIG_W: return SIDE_BIG_SHAPE;
			case SIDE_SMALL_E: return SIDE_SMALL_E_SHAPE;
			case SIDE_SMALL_N: return SIDE_SMALL_N_SHAPE;
			case SIDE_SMALL_S: return SIDE_SMALL_S_SHAPE;
			case SIDE_SMALL_W: return SIDE_SMALL_W_SHAPE;
			case TOP: return TOP_SHAPE;
			case MIDDLE:
			default: return MIDDLE_SHAPE;
		}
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

	public boolean canSurvive(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		MushroomFirShape shape = state.getValue(SHAPE);
		switch (shape)
		{
			case SIDE_BIG_N:
			case SIDE_SMALL_N:
				return world.getBlockState(pos.north()).getBlock() == this;
			case SIDE_BIG_S:
			case SIDE_SMALL_S:
				return world.getBlockState(pos.south()).getBlock() == this;
			case SIDE_BIG_E:
			case SIDE_SMALL_E:
				return world.getBlockState(pos.east()).getBlock() == this;
			case SIDE_BIG_W:
			case SIDE_SMALL_W:
				return world.getBlockState(pos.west()).getBlock() == this;
			default:
				BlockPos downPos = pos.down();
				IBlockState down = world.getBlockState(downPos);
				return down.getBlock() == this || down.isSideSolid(world, downPos, EnumFacing.UP);
		}
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canSurvive(state, worldIn, pos))
		{
			worldIn.scheduleUpdate(pos, this, 1);
		}
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (!this.canSurvive(state, worldIn, pos))
		{
			worldIn.destroyBlock(pos, true);
		}
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player)
	{
		MushroomFirShape shape = state.getValue(SHAPE);
		String id = shape == MushroomFirShape.BOTTOM || shape == MushroomFirShape.MIDDLE ? "mushroom_fir_stem" : "mushroom_fir_sapling";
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
		Random rand = world instanceof World ? ((World) world).rand : RANDOM;
		Block stem = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "mushroom_fir_stem"));
		if (stem != null && stem != net.minecraft.init.Blocks.AIR)
		{
			drops.add(new ItemStack(Item.getItemFromBlock(stem)));
		}
		MushroomFirShape shape = state.getValue(SHAPE);
		if (shape != MushroomFirShape.BOTTOM && shape != MushroomFirShape.MIDDLE && shape != MushroomFirShape.TOP)
		{
			if (rand.nextFloat() < 0.2F)
			{
				drops.add(new ItemStack(Item.getItemFromBlock(PlantsBlocksRegister.MUSHROOM_FIR_SAPLING)));
			}
		}
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
