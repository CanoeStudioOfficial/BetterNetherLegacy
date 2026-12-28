package paulevs.betternether.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.config.ConfigLoader;

public class BlockFeatherFern extends BlockCommonPlant
{
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(2.0D / 16.0D, 0.0D, 2.0D / 16.0D, 14.0D / 16.0D, 14.0D / 16.0D, 14.0D / 16.0D);

	public BlockFeatherFern()
	{
		super("feather_fern", Material.PLANTS, MapColor.LIGHT_BLUE, SoundType.PLANT, 0.0F);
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
	protected void addRipeDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, java.util.Random rand)
	{
		drops.add(new net.minecraft.item.ItemStack(net.minecraft.init.Items.FEATHER, 1 + rand.nextInt(4)));
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
