package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.config.ConfigLoader;

public class BlockInkBush extends BlockCommonPlant
{
	public BlockInkBush()
	{
		super("ink_bush", Material.PLANTS, MapColor.BLACK, SoundType.WOOD, 1.0F);
	}

	@Override
	public boolean canSurvive(World world, BlockPos pos)
	{
		net.minecraft.block.Block under = world.getBlockState(pos.down()).getBlock();
		return ConfigLoader.isTerrain(under) || under == Blocks.SOUL_SAND;
	}

	@Override
	public EnumOffsetType getOffsetType()
	{
		return EnumOffsetType.XYZ;
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		return Item.getItemFromBlock(BlocksRegister.BLOCK_INK_BUSH_SEED);
	}

	@Override
	public int quantityDropped(Random random)
	{
		return 1 + random.nextInt(5);
	}
}
