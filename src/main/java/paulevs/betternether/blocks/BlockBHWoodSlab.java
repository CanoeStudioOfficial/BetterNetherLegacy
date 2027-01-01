package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.BlockSlab;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

/**
 * BetterNether 26.3 木质台阶的 1.12.2 自有实现（不依赖 RetroFuture / FFD 的方块类）。
 * 属性名保持 half / variant 以匹配已有资源文件。
 */
public abstract class BlockBHWoodSlab extends BlockSlab
{
	public static final PropertyEnum<Variant> VARIANT = PropertyEnum.<Variant>create("variant", Variant.class);
	private final MapColor mapColor;

	public BlockBHWoodSlab(String name, Material material, MapColor color, SoundType sound)
	{
		super(material, color);
		this.mapColor = color;
		this.setSoundType(sound);
		this.setHardness(2.0F);
		this.setResistance(3.0F);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		IBlockState state = this.blockState.getBaseState().withProperty(VARIANT, Variant.DEFAULT);
		if (!this.isDouble())
		{
			state = state.withProperty(HALF, EnumBlockHalf.BOTTOM);
		}
		this.setDefaultState(state);
		this.useNeighborBrightness = !this.isDouble();
	}

	@Override
	public MapColor getMapColor(IBlockState state, net.minecraft.world.IBlockAccess worldIn, BlockPos pos)
	{
		return this.mapColor;
	}

	@Override
	public String getTranslationKey(int meta)
	{
		return this.getTranslationKey();
	}

	@Override
	public IProperty<?> getVariantProperty()
	{
		return VARIANT;
	}

	@Override
	public Comparable<?> getTypeForItem(ItemStack stack)
	{
		return Variant.DEFAULT;
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		IBlockState state = this.getDefaultState().withProperty(VARIANT, Variant.DEFAULT);
		if (!this.isDouble())
		{
			state = state.withProperty(HALF, (meta & 8) == 0 ? EnumBlockHalf.BOTTOM : EnumBlockHalf.TOP);
		}
		return state;
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		if (!this.isDouble() && state.getValue(HALF) == EnumBlockHalf.TOP)
		{
			return 8;
		}
		return 0;
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return this.isDouble()
				? new BlockStateContainer(this, new IProperty[] { VARIANT })
				: new BlockStateContainer(this, new IProperty[] { HALF, VARIANT });
	}

	@Override
	public int damageDropped(IBlockState state)
	{
		return 0;
	}

	public enum Variant implements IStringSerializable
	{
		DEFAULT;

		@Override
		public String getName()
		{
			return "default";
		}

		@Override
		public String toString()
		{
			return "default";
		}
	}

	public static class Half extends BlockBHWoodSlab
	{
		public Half(String name, Material material, MapColor color, SoundType sound)
		{
			super(name, material, color, sound);
		}

		@Override
		public boolean isDouble()
		{
			return false;
		}

		@Override
		public Item getItemDropped(IBlockState state, Random rand, int fortune)
		{
			return Item.getItemFromBlock(this);
		}
	}

	public static class Double extends BlockBHWoodSlab
	{
		private final BlockSlab half;

		public Double(String name, Material material, MapColor color, SoundType sound, BlockSlab half)
		{
			super(name, material, color, sound);
			this.half = half;
		}

		@Override
		public boolean isDouble()
		{
			return true;
		}

		@Override
		public Item getItemDropped(IBlockState state, Random rand, int fortune)
		{
			return Item.getItemFromBlock(half);
		}

		@Override
		public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state)
		{
			return new ItemStack(Item.getItemFromBlock(half));
		}

		@Override
		public int quantityDropped(IBlockState state, int fortune, Random random)
		{
			return 2;
		}
	}
}
