package paulevs.betternether.entities;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.MoverType;
import net.minecraft.world.World;

/**
 * Base flying creature for ported BetterNether entities.
 */
public abstract class EntityBHFlying extends EntityCreature
{
	protected EntityBHFlying(World worldIn)
	{
		super(worldIn);
		this.setNoGravity(true);
	}

	@Override
	public void travel(float strafe, float vertical, float forward)
	{
		if (this.isInWater())
		{
			this.moveRelative(strafe, vertical, forward, 0.02F);
			this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
			this.motionX *= 0.8D;
			this.motionY *= 0.8D;
			this.motionZ *= 0.8D;
		}
		else if (this.isInLava())
		{
			this.moveRelative(strafe, vertical, forward, 0.02F);
			this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
			this.motionX *= 0.5D;
			this.motionY *= 0.5D;
			this.motionZ *= 0.5D;
		}
		else
		{
			this.moveRelative(strafe, vertical, forward, 0.02F);
			this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
			this.motionX *= 0.91D;
			this.motionY *= 0.91D;
			this.motionZ *= 0.91D;
		}
	}
}
