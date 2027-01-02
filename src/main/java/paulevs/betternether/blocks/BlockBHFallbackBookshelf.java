package paulevs.betternether.blocks;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Fallback chiseled bookshelf used when RetroFuture's chiseled bookshelf stream is disabled.
 * Exposes the same facing/slot properties as BN's multipart blockstate so the model still bakes.
 */
public class BlockBHFallbackBookshelf extends BlockSimple
{
	public static final PropertyDirection FACING = BlockHorizontal.FACING;
	private static final PropertyBool[] OCCUPIED = {
			PropertyBool.create("slot_0_occupied"), PropertyBool.create("slot_1_occupied"),
			PropertyBool.create("slot_2_occupied"), PropertyBool.create("slot_3_occupied"),
			PropertyBool.create("slot_4_occupied"), PropertyBool.create("slot_5_occupied")
	};

	public BlockBHFallbackBookshelf(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance)
	{
		super(name, material, color, sound, hardness, resistance);
		IBlockState state = this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH);
		for (PropertyBool occupied : OCCUPIED)
		{
			state = state.withProperty(occupied, Boolean.FALSE);
		}
		this.setDefaultState(state);
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		IProperty<?>[] properties = new IProperty<?>[OCCUPIED.length + 1];
		properties[0] = FACING;
		System.arraycopy(OCCUPIED, 0, properties, 1, OCCUPIED.length);
		return new BlockStateContainer(this, properties);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3));
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(FACING).getHorizontalIndex();
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand)
	{
		return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
	}

	@Override
	public IBlockState withRotation(IBlockState state, Rotation rotation)
	{
		return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public IBlockState withMirror(IBlockState state, Mirror mirror)
	{
		return state.withRotation(mirror.toRotation(state.getValue(FACING)));
	}
}
