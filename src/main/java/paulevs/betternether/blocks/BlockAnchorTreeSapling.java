package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.world.TreeGenerator;

/**
 * Anchor tree sapling ported from BetterNether 26.3.
 * Hanging saplings grow the small anchor branch; floor saplings need a 2x2 to grow the giant tree.
 */
public class BlockAnchorTreeSapling extends BlockBHSapling
{
	public static final PropertyBool HANGING = PropertyBool.create("hanging");
	private static final AxisAlignedBB STANDING_AABB = new AxisAlignedBB(0.25D, 0.0D, 0.25D, 0.75D, 0.875D, 0.75D);
	private static final AxisAlignedBB HANGING_AABB = new AxisAlignedBB(0.25D, 0.125D, 0.25D, 0.75D, 1.0D, 0.75D);

	public BlockAnchorTreeSapling(String name, Block log, Block leaves)
	{
		super(name, MapColor.ADOBE, log, leaves, 6, 9);
		this.setDefaultState(this.blockState.getBaseState().withProperty(STAGE, 0).withProperty(HANGING, Boolean.TRUE));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { STAGE, HANGING });
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(STAGE, meta & 1).withProperty(HANGING, (meta & 2) != 0);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(STAGE) | (state.getValue(HANGING) ? 2 : 0);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return state.getValue(HANGING) ? HANGING_AABB : STANDING_AABB;
	}

	private boolean supports(World world, BlockPos pos)
	{
		return this.canSustainBush(world.getBlockState(pos));
	}

	public boolean canSurviveState(World world, BlockPos pos, IBlockState state)
	{
		return state.getValue(HANGING) ? this.supports(world, pos.up()) : this.supports(world, pos.down());
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return this.supports(worldIn, pos.up()) || this.supports(worldIn, pos.down());
	}

	@Override
	public IBlockState getStateForPlacement(World worldIn, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand)
	{
		boolean canHang = this.supports(worldIn, pos.up());
		boolean canStand = this.supports(worldIn, pos.down());
		boolean hanging;
		if (facing == EnumFacing.DOWN && canHang)
		{
			hanging = true;
		}
		else if (canStand)
		{
			hanging = false;
		}
		else
		{
			hanging = canHang;
		}
		return this.getDefaultState().withProperty(HANGING, hanging).withProperty(STAGE, 0);
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack)
	{
		// Keep the orientation chosen in getStateForPlacement.
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canSurviveState(worldIn, pos, state))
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
		if (!this.canSurviveState(worldIn, pos, state))
		{
			worldIn.setBlockToAir(pos);
			return;
		}
		if (worldIn.getLightFromNeighbors(pos.up()) >= 9 && rand.nextInt(7) == 0)
		{
			this.grow(worldIn, rand, pos, state);
		}
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return true;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return worldIn.rand.nextFloat() < 0.45F;
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		if (state.getValue(STAGE) == 0)
		{
			worldIn.setBlockState(pos, state.cycleProperty(STAGE), 4);
			return;
		}
		if (state.getValue(HANGING))
		{
			this.growHangingBranch(worldIn, pos, rand);
			return;
		}

		// 地面树苗只在 2x2 且 gamerule grow_large_anchor_trees 开启时生成巨型锚树。
		if (!paulevs.betternether.world.NetherGameRules.growLargeAnchorTrees(worldIn))
		{
			return;
		}
		BlockPos corner = this.findStandingQuadCorner(worldIn, pos, state);
		if (corner == null)
		{
			return;
		}
		this.setQuad(worldIn, corner, Blocks.AIR.getDefaultState());
		if (!TreeGenerator.generateTree("anchor_tree", worldIn, corner.down(), rand))
		{
			this.setQuad(worldIn, corner, state.withProperty(STAGE, 1).withProperty(HANGING, Boolean.FALSE));
		}
	}

	private BlockPos findStandingQuadCorner(World world, BlockPos pos, IBlockState state)
	{
		Block block = state.getBlock();
		for (int dx = 0; dx >= -1; dx--)
		{
			for (int dz = 0; dz >= -1; dz--)
			{
				boolean ok = true;
				for (int ox = 0; ox <= 1 && ok; ox++)
				{
					for (int oz = 0; oz <= 1 && ok; oz++)
					{
						IBlockState s = world.getBlockState(pos.add(dx + ox, 0, dz + oz));
						ok = s.getBlock() == block && !s.getValue(HANGING);
					}
				}
				if (ok)
				{
					return pos.add(dx, 0, dz);
				}
			}
		}
		return null;
	}

	private void growHangingBranch(World world, BlockPos pos, Random rand)
	{
		Block log = this.log;
		Block leaf = this.leaves;
		if (log == null)
		{
			return;
		}
		IBlockState leafState = leaf.getDefaultState()
				.withProperty(BlockLeaves.DECAYABLE, Boolean.FALSE)
				.withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);

		world.setBlockToAir(pos);
		BlockPos current = pos;
		int length = 3 + rand.nextInt(3);
		for (int i = 0; i < length; i++)
		{
			if (i > 0)
			{
				current = current.down();
			}
			if (!world.getBlockState(current).getMaterial().isReplaceable())
			{
				break;
			}
			world.setBlockState(current, log.getDefaultState(), 2);
		}

		for (EnumFacing facing : EnumFacing.HORIZONTALS)
		{
			if (rand.nextBoolean())
			{
				BlockPos twig = current.offset(facing);
				if (world.getBlockState(twig).getMaterial().isReplaceable())
				{
					world.setBlockState(twig, log.getDefaultState(), 2);
				}
			}
		}

		for (int dx = -2; dx <= 2; dx++)
		{
			for (int dy = -2; dy <= 2; dy++)
			{
				for (int dz = -2; dz <= 2; dz++)
				{
					if (dx * dx + dy * dy + dz * dz <= 6)
					{
						BlockPos lp = current.add(dx, dy, dz);
						if (world.getBlockState(lp).getMaterial().isReplaceable())
						{
							world.setBlockState(lp, leafState, 2);
						}
					}
				}
			}
		}
		TreeGenerator.placeGiantLucis(world, current.down(), rand, 2);
	}
}
