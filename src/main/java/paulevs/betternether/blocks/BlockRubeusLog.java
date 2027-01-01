package paulevs.betternether.blocks;

import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import paulevs.betternether.BetterNether;
import paulevs.betternether.blocks.BlockGloomwispVine.TripleShape;

/**
 * 26.3 RubeusLog / RubeusBark 的 1.12.2 移植：增加 BOTTOM/MIDDLE/TOP 形态。
 */
public class BlockRubeusLog extends BlockRotatedPillar
{
	public static final PropertyEnum<TripleShape> SHAPE = PropertyEnum.<TripleShape>create("shape", TripleShape.class);

	public BlockRubeusLog(MapColor color, SoundType sound)
	{
		super(Material.WOOD, color);
		this.setSoundType(sound == null ? SoundType.WOOD : sound);
		this.setHardness(2.0F);
		this.setResistance(3.0F);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setDefaultState(this.blockState.getBaseState()
				.withProperty(AXIS, EnumFacing.Axis.Y)
				.withProperty(SHAPE, TripleShape.BOTTOM));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, AXIS, SHAPE);
	}

	@Override
	@SuppressWarnings("deprecation")
	public IBlockState getStateFromMeta(int meta)
	{
		EnumFacing.Axis[] axes = EnumFacing.Axis.values();
		EnumFacing.Axis axis = axes[Math.min(axes.length - 1, Math.max(0, meta & 3))];
		TripleShape shape = TripleShape.values()[Math.min(2, Math.max(0, (meta >> 2) & 3))];
		return this.getDefaultState().withProperty(AXIS, axis).withProperty(SHAPE, shape);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(AXIS).ordinal() | (state.getValue(SHAPE).ordinal() << 2);
	}

	@Override
	public boolean isWood(IBlockAccess world, BlockPos pos)
	{
		return true;
	}

	@Override
	public boolean canSustainLeaves(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		return true;
	}
}
