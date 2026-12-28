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
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.items.ItemsRegister;

public class BlockBlackApple extends BlockCommonPlant
{
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(4.0D / 16.0D, 0.0D, 4.0D / 16.0D, 12.0D / 16.0D, 1.0D, 12.0D / 16.0D);

	public BlockBlackApple()
	{
		super("black_apple", Material.PLANTS, MapColor.WHITE_STAINED_HARDENED_CLAY, SoundType.PLANT, 1.0F);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPE;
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
		return EnumOffsetType.XZ;
	}

	@Override
	protected void addPlantDrops(NonNullList<ItemStack> drops, IBlockState state, Random rand)
	{
		drops.add(new ItemStack(Item.getItemFromBlock(BlocksRegister.BLOCK_BLACK_APPLE_SEED)));
		if (state.getValue(AGE) >= 3)
		{
			drops.add(new ItemStack(ItemsRegister.BLACK_APPLE));
		}
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
