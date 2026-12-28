package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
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
	protected void addPlantDrops(NonNullList<ItemStack> drops, IBlockState state, Random rand)
	{
		Item seed = Item.getItemFromBlock(BlocksRegister.BLOCK_INK_BUSH_SEED);
		drops.add(new ItemStack(seed));
		if (state.getValue(AGE) >= 3)
		{
			drops.add(new ItemStack(seed, 2 + rand.nextInt(3)));
		}
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
