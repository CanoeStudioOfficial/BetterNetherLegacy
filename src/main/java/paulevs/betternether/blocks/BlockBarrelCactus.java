package paulevs.betternether.blocks;

import javax.annotation.Nullable;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockBarrelCactus extends BlockCommonPlant
{
	private static final AxisAlignedBB[] SHAPES = new AxisAlignedBB[]
	{
		new AxisAlignedBB(5.0D / 16.0D, 0.0D, 5.0D / 16.0D, 11.0D / 16.0D, 5.0D / 16.0D, 11.0D / 16.0D),
		new AxisAlignedBB(3.0D / 16.0D, 0.0D, 3.0D / 16.0D, 13.0D / 16.0D, 9.0D / 16.0D, 13.0D / 16.0D),
		new AxisAlignedBB(2.0D / 16.0D, 0.0D, 2.0D / 16.0D, 14.0D / 16.0D, 12.0D / 16.0D, 14.0D / 16.0D),
		new AxisAlignedBB(1.0D / 16.0D, 0.0D, 1.0D / 16.0D, 15.0D / 16.0D, 14.0D / 16.0D, 15.0D / 16.0D)
	};

	public BlockBarrelCactus()
	{
		super("barrel_cactus", Material.CACTUS, MapColor.ORANGE_STAINED_HARDENED_CLAY, SoundType.CLOTH, 0.4F);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPES[state.getValue(AGE)];
	}

	@Override
	@Nullable
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		if (blockState.getValue(AGE) < 2)
		{
			return NULL_AABB;
		}
		return SHAPES[blockState.getValue(AGE)];
	}

	@Override
	public boolean canSurvive(World world, BlockPos pos)
	{
		return world.getBlockState(pos.down()).getBlock() == Blocks.GRAVEL;
	}

	@Override
	public void onEntityCollision(World worldIn, BlockPos pos, IBlockState state, Entity entityIn)
	{
		if (state.getValue(AGE) > 1)
		{
			entityIn.attackEntityFrom(DamageSource.CACTUS, 1.0F);
		}
	}

	@Override
	public EnumOffsetType getOffsetType()
	{
		return EnumOffsetType.XZ;
	}

	@Override
	protected void addPlantDrops(NonNullList<ItemStack> drops, IBlockState state, java.util.Random rand)
	{
		int count = state.getValue(AGE) >= 3 ? 1 + rand.nextInt(3) : 1;
		drops.add(new ItemStack(this, count));
	}
}
