package paulevs.betternether.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockAgave extends BlockCommonPlant
{
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(2.0D / 16.0D, 0.0D, 2.0D / 16.0D, 14.0D / 16.0D, 14.0D / 16.0D, 14.0D / 16.0D);

	public BlockAgave()
	{
		super("agave", Material.CACTUS, MapColor.ORANGE_STAINED_HARDENED_CLAY, SoundType.CLOTH, 0.0F);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPE;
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
}
