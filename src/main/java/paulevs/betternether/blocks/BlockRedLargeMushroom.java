package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlockRedLargeMushroom extends Block
{
	public static enum EnumShape implements IStringSerializable
	{
		TOP("top"),
		MIDDLE("middle"),
		BOTTOM("bottom");

		private final String name;
		private final int index;

		private EnumShape(String name)
		{
			this.name = name;
			this.index = this.ordinal();
		}

		public int getIndex()
		{
			return this.index;
		}
		
		public String toString()
		{
			return this.name;
		}

		public String getName()
		{
			return this.name;
		}
	}
	
	private static final EnumShape[] SHAPES = EnumShape.values();
	public static final PropertyEnum<EnumShape> SHAPE = PropertyEnum.<EnumShape>create("shape", EnumShape.class);
	private static final AxisAlignedBB BOTTOM_AABB = new AxisAlignedBB(0.3125, 0.0, 0.3125, 0.6875, 1.0, 0.6875);
	private static final AxisAlignedBB TOP_AABB = new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
	
	public BlockRedLargeMushroom()
	{
		super(Material.WOOD, MapColor.RED_STAINED_HARDENED_CLAY);
		this.setRegistryName("red_large_mushroom");
		this.setTranslationKey("red_large_mushroom");
		this.setHardness(0.25F);
		this.setSoundType(SoundType.WOOD);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, EnumShape.BOTTOM));
	}
	
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SHAPE, SHAPES[meta]);
	}
	
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE).getIndex();
	}

	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] {SHAPE});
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
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return state.getValue(SHAPE) == EnumShape.TOP ? TOP_AABB : BOTTOM_AABB;
	}
	
	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face)
	{
		if (face == EnumFacing.DOWN || face == EnumFacing.UP)
			return BlockFaceShape.MIDDLE_POLE;
		else
			return BlockFaceShape.UNDEFINED;
	}
	
	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		Random rand = world instanceof World ? ((World) world).rand : RANDOM;
		if (state.getValue(SHAPE) == EnumShape.TOP)
		{
			drops.add(new ItemStack(Blocks.RED_MUSHROOM, 2 + rand.nextInt(3)));
		}
		else
		{
			Block stem = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "nether_mushroom_stem"));
			if (stem != null && stem != Blocks.AIR)
			{
				drops.add(new ItemStack(Item.getItemFromBlock(stem)));
			}
		}
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}

	@Override
	public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state)
	{
		return new ItemStack(Blocks.RED_MUSHROOM);
	}
	
	@Override
	@SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer()
    {
        return BlockRenderLayer.CUTOUT;
    }
}
