package paulevs.betternether.entities;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlockBHSeat;

public class EntitySeat extends Entity
{
	public EntitySeat(World worldIn)
	{
		super(worldIn);
		this.setSize(0.1F, 0.1F);
		this.noClip = true;
	}

	@Override
	protected void entityInit()
	{
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound)
	{
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound)
	{
	}

	@Override
	public void onUpdate()
	{
		super.onUpdate();
		if (!this.world.isRemote)
		{
			if (this.getPassengers().isEmpty())
			{
				this.setDead();
				return;
			}
			BlockPos pos = new BlockPos(this.posX, this.posY - 0.5D, this.posZ);
			Block block = this.world.getBlockState(pos).getBlock();
			if (!(block instanceof BlockBHSeat))
			{
				this.removePassengers();
				this.setDead();
			}
		}
	}

	@Override
	public boolean canBeCollidedWith()
	{
		return false;
	}

	@Override
	public boolean canBePushed()
	{
		return false;
	}
}
