package paulevs.betternether.tree.features;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.BlockWartSeed;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.tree.features.configs.NaturalTreeConfiguration;

/**
 * 高版本 WartTreeFeature 的 1.12.2 移植：
 * 在灵魂沙上方生成疣树（疣木、疣块树冠、向下的根与随机种子）。
 */
public class WartTreeFeature
{
	private static final IBlockState WART_BLOCK = Blocks.NETHER_WART_BLOCK.getDefaultState();

	/** 高版本 HorizontalDirectionalBlock.FACING 的水平朝向顺序：北、南、西、东。 */
	private static final EnumFacing[] HORIZONTAL = new EnumFacing[] {
			EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST
	};

	public final NaturalTreeConfiguration config;

	public WartTreeFeature()
	{
		this(NaturalTreeConfiguration.natural());
	}

	public WartTreeFeature(NaturalTreeConfiguration config)
	{
		this.config = config;
	}

	/** 高版本 NonOverlappingFeature#place：检查灵魂沙地面与周围是否有同结构。 */
	public boolean place(World world, BlockPos pos, Random random, int maxHeight)
	{
		if (isGround(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down())) && noObjNear(world, pos, config))
		{
			return grow(world, pos, random, config);
		}
		return false;
	}

	/** 高版本 GrowableFeature#grow：树苗生长时 natural=false，保留原距离。 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		return grow(world, pos, random, new NaturalTreeConfiguration(false, config.distance));
	}

	protected boolean grow(World world, BlockPos pos, Random random, NaturalTreeConfiguration config)
	{
		if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(1)) && paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(2)))
		{
			if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(2).north())
					&& paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(2).south())
					&& paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(2).east())
					&& paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(2).west()))
				if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(3).north(2))
						&& paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(3).south(2))
						&& paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(3).east(2))
						&& paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up(3).west(2)))
				{
					TreeGenContext context = new TreeGenContext();
					int height = 5 + random.nextInt(5);
					int h2 = height - 1;
					int width = (height >>> 2) + 1;
					int offset = width >>> 1;
					List<BlockPos> seedBlocks = new ArrayList<BlockPos>();
					for (int x = 0; x < width; x++)
					{
						int px = x + pos.getX() - offset;
						for (int z = 0; z < width; z++)
						{
							int pz = z + pos.getZ() - offset;
							for (int y = 0; y < height; y++)
							{
								int py = y + pos.getY();
								context.POS.setPos(px, py, pz);
								if (isReplaceable(world, context.POS))
								{
									if (y == 0 && !isReplaceable(world, context.POS.down()))
										TreeFeatureSupport.setWithUpdate(world, context.POS, wartRootState());
									else if (y < h2)
										TreeFeatureSupport.setWithUpdate(world, context.POS, wartLogState());
									else
										TreeFeatureSupport.setWithUpdate(world, context.POS, WART_BLOCK);
									if (random.nextInt(8) == 0)
									{
										EnumFacing dir = HORIZONTAL[random.nextInt(HORIZONTAL.length)];
										seedBlocks.add(context.POS.toImmutable().offset(dir));
									}
								}
							}
						}
					}

					for (int x = 0; x < width; x++)
					{
						int px = x + pos.getX() - offset;
						for (int z = 0; z < width; z++)
						{
							int pz = z + pos.getZ() - offset;
							for (int y = 1; y < height >> 1; y++)
							{
								int py = pos.getY() - y;
								context.POS.setPos(px, py, pz);
								if (isReplaceable(world, context.POS))
								{
									if (isReplaceable(world, context.POS.down()))
										TreeFeatureSupport.setWithUpdate(world, context.POS, wartLogState());
									else
									{
										TreeFeatureSupport.setWithUpdate(world, context.POS, wartRootState());
										break;
									}
								}
							}
						}
					}

					int headWidth = width + 2;
					offset++;
					height = height - width - 1 + pos.getY();
					for (int x = 0; x < headWidth; x++)
					{
						int px = x + pos.getX() - offset;
						for (int z = 0; z < headWidth; z++)
						{
							if (x != z && x != (headWidth - z - 1))
							{
								int pz = z + pos.getZ() - offset;
								for (int y = 0; y < width; y++)
								{
									int py = y + height;
									context.POS.setPos(px, py, pz);
									if (paulevs.betternether.world.WorldUtils.isAirBlock(world, context.POS))
									{
										TreeFeatureSupport.setWithUpdate(world, context.POS, WART_BLOCK);
										for (int i = 0; i < 4; i++)
											seedBlocks.add(context.POS.toImmutable().offset(
													EnumFacing.values()[random.nextInt(6)]));
									}
								}
							}
						}
					}
					for (BlockPos pos2 : seedBlocks)
						placeRandomSeed(world, pos2);
				}
			return true;
		}
		return false;
	}

	private void placeRandomSeed(World world, BlockPos pos)
	{
		IBlockState seed = BlocksRegister.BLOCK_WART_SEED.getDefaultState();
		if (isReplaceable(world, pos))
		{
			if (isWart(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.up())))
				seed = seed.withProperty(BlockWartSeed.FACING, EnumFacing.DOWN);
			else if (isWart(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down())))
				seed = seed.withProperty(BlockWartSeed.FACING, EnumFacing.UP);
			else if (isWart(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.north())))
				seed = seed.withProperty(BlockWartSeed.FACING, EnumFacing.SOUTH);
			else if (isWart(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.south())))
				seed = seed.withProperty(BlockWartSeed.FACING, EnumFacing.NORTH);
			else if (isWart(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.east())))
				seed = seed.withProperty(BlockWartSeed.FACING, EnumFacing.WEST);
			else if (isWart(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.west())))
				seed = seed.withProperty(BlockWartSeed.FACING, EnumFacing.EAST);
			TreeFeatureSupport.setWithUpdate(world, pos, seed);
		}
	}

	private boolean isReplaceable(World world, BlockPos pos)
	{
		IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, pos);
		Block block = state.getBlock();
		return TreeFeatureSupport.isReplaceable(world, pos)
				|| block == BlocksRegister.BLOCK_WART_SEED
				|| block == BlocksRegister.BLOCK_BLACK_BUSH
				|| block == VinesPlantsBlocksRegister.SOUL_VEIN
				|| block == VinesPlantsBlocksRegister.SOUL_LILY
				|| block == PlantsBlocksRegister.SOUL_LILY_SAPLING
				|| block == Blocks.NETHER_WART;
	}

	private boolean isWart(IBlockState state)
	{
		return state == WART_BLOCK || state.getBlock() == TreeFeatureSupport.block("wart_log");
	}

	protected boolean isStructure(IBlockState state)
	{
		return isWart(state);
	}

	protected boolean isGround(IBlockState state)
	{
		return TreeFeatureSupport.isSoulSand(state);
	}

	private boolean noObjNear(World world, BlockPos pos, NaturalTreeConfiguration config)
	{
		final BlockPos.MutableBlockPos POS = new BlockPos.MutableBlockPos();

		int x1 = pos.getX() - config.distance;
		int z1 = pos.getZ() - config.distance;
		int x2 = pos.getX() + config.distance;
		int z2 = pos.getZ() + config.distance;
		for (int x = x1; x <= x2; x++)
		{
			for (int z = z1; z <= z2; z++)
			{
				POS.setPos(x, pos.getY(), z);
				if (isInside(x - pos.getX(), z - pos.getZ(), config) && isStructure(paulevs.betternether.world.WorldUtils.getBlockState(world, POS)))
					return false;
			}
		}
		return true;
	}

	private boolean isInside(int x, int z, NaturalTreeConfiguration config)
	{
		return (Math.abs(x) + Math.abs(z)) <= config.manDist;
	}

	private static IBlockState wartLogState()
	{
		return TreeFeatureSupport.block("wart_log").getDefaultState();
	}

	private static IBlockState wartRootState()
	{
		// 高版本 MAT_WART.getRoot() 在 port 中注册名为 wart_roots，保留 wart_root 作为兼容回退。
		Block root = TreeFeatureSupport.block("wart_roots");
		if (root == Blocks.AIR)
			root = TreeFeatureSupport.block("wart_root");
		return root.getDefaultState();
	}
}
