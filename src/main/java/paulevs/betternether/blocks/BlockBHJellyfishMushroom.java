package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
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

public class BlockBHJellyfishMushroom extends Block
{
	public enum TripleShape implements IStringSerializable
	{
		TOP("top"), MIDDLE("middle"), BOTTOM("bottom");
		private final String name;
		TripleShape(String name) { this.name = name; }
		@Override public String getName() { return this.name; }
	}

	public enum JellyShape implements IStringSerializable
	{
		NORMAL("normal"), SEPIA("sepia"), POOR("poor");
		private final String name;
		JellyShape(String name) { this.name = name; }
		@Override public String getName() { return this.name; }
	}

	public static final PropertyEnum<TripleShape> SHAPE = PropertyEnum.create("shape", TripleShape.class);
	public static final PropertyEnum<JellyShape> VISUAL = PropertyEnum.create("visual", JellyShape.class);
	private static final AxisAlignedBB TOP_BOX = new AxisAlignedBB(1/16.0, 0, 1/16.0, 15/16.0, 1, 15/16.0);
	private static final AxisAlignedBB MIDDLE_BOX = new AxisAlignedBB(5/16.0, 0, 5/16.0, 11/16.0, 1, 11/16.0);

	public BlockBHJellyfishMushroom(String name)
	{
		super(Material.WOOD, MapColor.CYAN);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.SLIME);
		this.setHardness(0.5F);
		this.setLightLevel(10.0F / 15.0F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, TripleShape.BOTTOM).withProperty(VISUAL, JellyShape.NORMAL));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, SHAPE, VISUAL);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		int shape = meta & 3;
		int visual = (meta >> 2) & 3;
		return this.getDefaultState()
				.withProperty(SHAPE, TripleShape.values()[Math.min(2, shape)])
				.withProperty(VISUAL, JellyShape.values()[Math.min(2, visual)]);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE).ordinal() | (state.getValue(VISUAL).ordinal() << 2);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return state.getValue(SHAPE) == TripleShape.TOP ? TOP_BOX : MIDDLE_BOX;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess worldIn, BlockPos pos)
	{
		return this.getBoundingBox(state, worldIn, pos);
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
	public void onFallenUpon(World worldIn, BlockPos pos, Entity entityIn, float fallDistance)
	{
		IBlockState state = worldIn.getBlockState(pos);
		if (state.getBlock() == this && state.getValue(SHAPE) == TripleShape.TOP)
		{
			if (entityIn.isSneaking())
			{
				super.onFallenUpon(worldIn, pos, entityIn, fallDistance);
			}
			else
			{
				entityIn.fallDistance = 0.0F;
				entityIn.motionY = Math.min(1.2D, fallDistance * 0.12D + 0.2D);
			}
		}
		else
		{
			super.onFallenUpon(worldIn, pos, entityIn, fallDistance);
		}
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		TripleShape shape = state.getValue(SHAPE);
		boolean valid;
		if (shape == TripleShape.BOTTOM)
		{
			valid = worldIn.getBlockState(pos.down()).isSideSolid(worldIn, pos.down(), EnumFacing.UP);
		}
		else if (shape == TripleShape.MIDDLE)
		{
			valid = worldIn.getBlockState(pos.up()).getBlock() == this && worldIn.getBlockState(pos.down()).isSideSolid(worldIn, pos.down(), EnumFacing.UP);
		}
		else
		{
			valid = worldIn.getBlockState(pos.down()).getBlock() == this;
		}
		if (!valid)
		{
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		java.util.Random rand = world instanceof World ? ((World) world).rand : RANDOM;
		TripleShape shape = state.getValue(SHAPE);
		if (shape == TripleShape.TOP || shape == TripleShape.BOTTOM)
		{
			drops.add(new ItemStack(net.minecraft.item.Item.getItemFromBlock(PlantsBlocksRegister.JELLYFISH_MUSHROOM_SAPLING), 1 + rand.nextInt(2)));
		}
		if (shape == TripleShape.TOP)
		{
			net.minecraft.item.Item pile = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("betternether", "glowstone_pile"));
			if (pile != null && pile != Items.AIR)
			{
				int count = rand.nextInt(3);
				if (count > 0)
				{
					drops.add(new ItemStack(pile, count));
				}
			}
			int slime = rand.nextInt(2);
			if (slime > 0)
			{
				drops.add(new ItemStack(Items.SLIME_BALL, slime));
			}
		}
		if (shape == TripleShape.MIDDLE)
		{
			Block stem = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "nether_mushroom_stem"));
			if (stem != null && stem != net.minecraft.init.Blocks.AIR)
			{
				drops.add(new ItemStack(net.minecraft.item.Item.getItemFromBlock(stem)));
			}
		}
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		ItemStack stack = playerIn.getHeldItem(hand);
		if (stack.getItem() == Items.DYE && stack.getMetadata() == 15)
		{
			BlockPos base = pos;
			while (worldIn.getBlockState(base.down()).getBlock() == this)
			{
				base = base.down();
			}
			if (worldIn.getBlockState(base).getValue(SHAPE) == TripleShape.BOTTOM && worldIn.isAirBlock(base.up(2)))
			{
				if (!worldIn.isRemote)
				{
					worldIn.setBlockState(base, this.getDefaultState().withProperty(SHAPE, TripleShape.BOTTOM), 3);
					worldIn.setBlockState(base.up(), this.getDefaultState().withProperty(SHAPE, TripleShape.MIDDLE), 3);
					worldIn.setBlockState(base.up(2), this.getDefaultState().withProperty(SHAPE, TripleShape.TOP), 3);
					if (!playerIn.isCreative()) stack.shrink(1);
				}
				return true;
			}
		}
		return false;
	}
}
