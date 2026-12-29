package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

public class BlockBHGiantMold extends Block
{
	public enum TripleShape implements IStringSerializable
	{
		TOP("top"), MIDDLE("middle"), BOTTOM("bottom");
		private final String name;
		TripleShape(String name) { this.name = name; }
		@Override public String getName() { return this.name; }
	}

	public static final PropertyEnum<TripleShape> SHAPE = PropertyEnum.create("shape", TripleShape.class);
	private static final AxisAlignedBB TOP_BOX = new AxisAlignedBB(2/16.0, 2/16.0, 2/16.0, 14/16.0, 14/16.0, 14/16.0);
	private static final AxisAlignedBB MIDDLE_BOX = new AxisAlignedBB(5/16.0, 0, 5/16.0, 11/16.0, 1, 11/16.0);

	public BlockBHGiantMold(String name)
	{
		super(Material.WOOD, MapColor.RED);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.WOOD);
		this.setHardness(0.5F);
		this.setLightLevel(7.0F / 15.0F);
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
		return this.getDefaultState().withProperty(SHAPE, TripleShape.values()[Math.min(2, Math.max(0, meta))]);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE).ordinal();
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
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		TripleShape shape = state.getValue(SHAPE);
		if (shape != TripleShape.BOTTOM)
		{
			if (worldIn.getBlockState(pos.down()).getBlock() != this)
			{
				worldIn.setBlockToAir(pos);
			}
		}
		else if (!worldIn.getBlockState(pos.down()).isSideSolid(worldIn, pos.down(), EnumFacing.UP))
		{
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		java.util.Random rand = world instanceof World ? ((World) world).rand : RANDOM;
		if (state.getValue(SHAPE) == TripleShape.TOP)
		{
			drops.add(new ItemStack(net.minecraft.item.Item.getItemFromBlock(PlantsBlocksRegister.GIANT_MOLD_SAPLING), 1 + rand.nextInt(3)));
			drops.add(new ItemStack(net.minecraft.init.Items.STRING, 2 + rand.nextInt(7)));
		}
		else
		{
			Block stem = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "nether_mushroom_stem"));
			if (stem != null && stem != Blocks.AIR)
			{
				drops.add(new ItemStack(net.minecraft.item.Item.getItemFromBlock(stem)));
			}
		}
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		ItemStack stack = playerIn.getHeldItem(hand);
		if (stack.getItem() == net.minecraft.init.Items.DYE && stack.getMetadata() == 15)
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

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT_MIPPED;
	}
}
