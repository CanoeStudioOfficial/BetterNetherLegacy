package paulevs.betternether.tree.features;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.BlockBHJellyfishMushroom;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;

/**
 * 高版本 JellyfishMushroomFeature 的 1.12.2 移植：
 * 在菌岩/菌丝上方生成单层或双层的海蜇蘑菇，颜色取决于下方菌丝类型。
 */
public class JellyfishMushroomFeature
{
	/** 高版本 ContextFeature#place：原点必须为空气且下方为菌岩类地面。 */
	public boolean place(World world, BlockPos pos, Random random, int maxHeight)
	{
		if (paulevs.betternether.world.WorldUtils.isAirBlock(world, pos) && isNylium(paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down())))
		{
			growHere(world, pos, random);
			return true;
		}
		return false;
	}

	public void growHere(World world, BlockPos pos, Random random)
	{
		if (random.nextBoolean() && paulevs.betternether.world.WorldUtils.isAirBlock(world, pos.up()))
			growMedium(world, pos);
		else
			growSmall(world, pos);
	}

	public void growSmall(World world, BlockPos pos)
	{
		Block down = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down()).getBlock();
		BlockBHJellyfishMushroom.JellyShape visual = down == PlantsBlocksRegister.MUSHROOM_GRASS
				? BlockBHJellyfishMushroom.JellyShape.NORMAL
				: down == PlantsBlocksRegister.SEPIA_MUSHROOM_GRASS
						? BlockBHJellyfishMushroom.JellyShape.SEPIA
						: BlockBHJellyfishMushroom.JellyShape.POOR;
		TreeFeatureSupport.setWithUpdate(world, pos, jellyState(BlockBHJellyfishMushroom.TripleShape.BOTTOM, visual));
	}

	public void growMedium(World world, BlockPos pos)
	{
		Block down = paulevs.betternether.world.WorldUtils.getBlockState(world, pos.down()).getBlock();
		BlockBHJellyfishMushroom.JellyShape visual = down == PlantsBlocksRegister.MUSHROOM_GRASS
				? BlockBHJellyfishMushroom.JellyShape.NORMAL
				: down == PlantsBlocksRegister.SEPIA_MUSHROOM_GRASS
						? BlockBHJellyfishMushroom.JellyShape.SEPIA
						: BlockBHJellyfishMushroom.JellyShape.POOR;
		TreeFeatureSupport.setWithUpdate(world, pos,
				jellyState(BlockBHJellyfishMushroom.TripleShape.MIDDLE, visual));
		TreeFeatureSupport.setWithUpdate(world, pos.up(),
				jellyState(BlockBHJellyfishMushroom.TripleShape.TOP, visual));
	}

	/** 高版本 GrowableFeature#grow：树苗生长直接执行 growHere 并返回 true。 */
	public boolean grow(World world, BlockPos pos, Random random)
	{
		growHere(world, pos, random);
		return true;
	}

	private static IBlockState jellyState(BlockBHJellyfishMushroom.TripleShape shape, BlockBHJellyfishMushroom.JellyShape visual)
	{
		return VinesPlantsBlocksRegister.JELLYFISH_MUSHROOM.getDefaultState()
				.withProperty(BlockBHJellyfishMushroom.SHAPE, shape)
				.withProperty(BlockBHJellyfishMushroom.VISUAL, visual);
	}

	/**
	 * 高版本 BlockTags.NYLIUM 的 1.12.2 对应：下界菌丝、port 的菌岩类地面（丛林/蘑菇/褐蘑菇/沼泽草），
	 * 以及 RetroFuture 的绯红/诡异菌岩。
	 */
	private static boolean isNylium(IBlockState state)
	{
		Block block = state.getBlock();
		if (TreeFeatureSupport.isMycelium(state)
				|| block == BlocksRegister.BLOCK_NETHER_MYCELIUM
				|| block == PlantsBlocksRegister.JUNGLE_GRASS
				|| block == PlantsBlocksRegister.MUSHROOM_GRASS
				|| block == PlantsBlocksRegister.SEPIA_MUSHROOM_GRASS
				|| block == PlantsBlocksRegister.SWAMPLAND_GRASS)
		{
			return true;
		}
		String id = block.getRegistryName() == null ? "" : block.getRegistryName().toString();
		return id.equals("retrofuturenetherupdate:crimson_nylium")
				|| id.equals("retrofuturenetherupdate:warped_nylium");
	}
}
