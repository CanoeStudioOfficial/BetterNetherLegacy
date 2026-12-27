package paulevs.betternether.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.entities.EntitySeat;

public class BlockBHSeat extends BlockBHHorizontal
{
	private static final AxisAlignedBB SEAT_BOX = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.625D, 1.0D);

	public BlockBHSeat(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, int light)
	{
		super(name, material, color, sound, hardness, resistance, light);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SEAT_BOX;
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		if (playerIn.isSneaking() || playerIn.getRidingEntity() != null)
		{
			return false;
		}
		if (worldIn.isRemote)
		{
			return true;
		}
		EntitySeat seat = new EntitySeat(worldIn);
		seat.setPosition(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
		seat.rotationYaw = state.getValue(FACING).getHorizontalAngle();
		worldIn.spawnEntity(seat);
		playerIn.startRiding(seat, true);
		return true;
	}
}
