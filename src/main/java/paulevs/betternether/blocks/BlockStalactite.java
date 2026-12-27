package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BlockStalactite extends Block
{
	public static final PropertyInteger SIZE = PropertyInteger.create("size", 0, 7);
	private static final AxisAlignedBB[] SHAPES = new AxisAlignedBB[8];

	static
	{
		for (int i = 0; i < 8; i++)
		{
			SHAPES[i] = new AxisAlignedBB((7 - i) / 16.0D, 0.0D, (7 - i) / 16.0D, (9 + i) / 16.0D, 1.0D, (9 + i) / 16.0D);
		}
	}

	public BlockStalactite(String name, MapColor color, SoundType sound, float hardness, float resistance)
	{
		super(Material.ROCK, color);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SIZE, 0));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, SIZE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SIZE, meta & 7);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SIZE);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPES[state.getValue(SIZE)];
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return SHAPES[blockState.getValue(SIZE)];
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return this.canBlockStay(worldIn, pos);
	}

	private boolean canBlockStay(World world, BlockPos pos)
	{
		return this.canPlace(world, pos, EnumFacing.UP) || this.canPlace(world, pos, EnumFacing.DOWN);
	}

	private boolean canPlace(World world, BlockPos pos, EnumFacing dir)
	{
		BlockPos neighbor = pos.offset(dir);
		Block block = world.getBlockState(neighbor).getBlock();
		if (block instanceof BlockStalactite)
		{
			return true;
		}
		return world.isSideSolid(neighbor, dir.getOpposite());
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canBlockStay(worldIn, pos))
		{
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack)
	{
		if (worldIn.getBlockState(pos.down()).getBlock() instanceof BlockStalactite)
		{
			for (int i = 1; i < 8; i++)
			{
				BlockPos pos2 = pos.down(i);
				if (worldIn.getBlockState(pos2).getBlock() instanceof BlockStalactite)
				{
					IBlockState state2 = worldIn.getBlockState(pos2);
					int size = state2.getValue(SIZE);
					if (size < i)
					{
						worldIn.setBlockState(pos2, state2.withProperty(SIZE, i));
					}
					else
					{
						break;
					}
				}
				else
				{
					break;
				}
			}
		}
		if (worldIn.getBlockState(pos.up()).getBlock() instanceof BlockStalactite)
		{
			for (int i = 1; i < 8; i++)
			{
				BlockPos pos2 = pos.up(i);
				if (worldIn.getBlockState(pos2).getBlock() instanceof BlockStalactite)
				{
					IBlockState state2 = worldIn.getBlockState(pos2);
					int size = state2.getValue(SIZE);
					if (size < i)
					{
						worldIn.setBlockState(pos2, state2.withProperty(SIZE, i));
					}
					else
					{
						break;
					}
				}
				else
				{
					break;
				}
			}
		}
	}

	@Override
	public void breakBlock(World worldIn, BlockPos pos, IBlockState state)
	{
		int size = state.getValue(SIZE);
		BlockPos pos2 = pos.up();
		IBlockState state2 = worldIn.getBlockState(pos2);
		if (state2.getBlock() instanceof BlockStalactite && state2.getValue(SIZE) < size)
		{
			worldIn.destroyBlock(pos2, true);
		}
		pos2 = pos.down();
		state2 = worldIn.getBlockState(pos2);
		if (state2.getBlock() instanceof BlockStalactite && state2.getValue(SIZE) < size)
		{
			worldIn.destroyBlock(pos2, true);
		}
		super.breakBlock(worldIn, pos, state);
	}
}
