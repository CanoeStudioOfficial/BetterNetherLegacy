package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import paulevs.betternether.BetterNether;

public class BlockBHStalagnateTrunk extends Block
{
	public static final PropertyEnum<BlockBHGiantMold.TripleShape> SHAPE = BlockBHGiantMold.SHAPE;

	public BlockBHStalagnateTrunk(String name)
	{
		super(Material.WOOD, MapColor.WOOD);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.WOOD);
		this.setHardness(1.0F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, BlockBHGiantMold.TripleShape.MIDDLE));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, SHAPE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SHAPE, BlockBHGiantMold.TripleShape.values()[Math.min(2, Math.max(0, meta))]);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE).ordinal();
	}
}
