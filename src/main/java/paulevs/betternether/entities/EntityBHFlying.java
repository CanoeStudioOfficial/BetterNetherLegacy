package paulevs.betternether.entities;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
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

	public static void ensureFlyingSpeed(EntityLiving entity, double value)
	{
		IAttributeInstance attribute = entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED);
		if (attribute == null)
		{
			attribute = entity.getAttributeMap().registerAttribute(SharedMonsterAttributes.FLYING_SPEED);
		}
		attribute.setBaseValue(value);
	}

	public static float getFlyingSpeed(EntityLiving entity, float fallback)
	{
		IAttributeInstance attribute = entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED);
		return attribute != null ? (float) attribute.getAttributeValue() : fallback;
	}

	public static boolean isLava(IBlockState state)
	{
		return state != null && state.getMaterial() == net.minecraft.block.material.Material.LAVA;
	}

	public static int upRay(World world, BlockPos pos, int maxDist)
	{
		int length = 0;
		for (int j = 1; j < maxDist && world.isAirBlock(pos.up(j)); j++)
		{
			length++;
		}
		return length;
	}

	public static int downRay(World world, BlockPos pos, int maxDist)
	{
		int length = 0;
		for (int j = 1; j < maxDist && world.isAirBlock(pos.down(j)); j++)
		{
			length++;
		}
		return length;
	}

	/**
	 * 1.12.2 approximation of high-version HoverRandomPos.getPos: picks an air target
	 * inside a cone around the given horizontal direction.
	 */
	public static Vec3d hoverRandomPos(EntityLiving entity, int xz, int y, double dirX, double dirZ, float maxAngle, int minDist, int maxDist)
	{
		World world = entity.world;
		double dirLength = Math.sqrt(dirX * dirX + dirZ * dirZ);
		if (dirLength < 1.0E-4D)
		{
			dirX = entity.motionX;
			dirZ = entity.motionZ;
			dirLength = Math.sqrt(dirX * dirX + dirZ * dirZ);
			if (dirLength < 1.0E-4D)
			{
				dirX = 0.0D;
				dirZ = 1.0D;
				dirLength = 1.0D;
			}
		}
		dirX /= dirLength;
		dirZ /= dirLength;

		int maxDistXZ = Math.max(1, xz);
		int maxY = Math.max(0, y);
		for (int attempt = 0; attempt < 10; attempt++)
		{
			float angle = (entity.getRNG().nextFloat() * 2.0F - 1.0F) * maxAngle;
			double cos = Math.cos(angle);
			double sin = Math.sin(angle);
			double dx = dirX * cos - dirZ * sin;
			double dz = dirX * sin + dirZ * cos;
			double distance = Math.max(minDist, 1) + entity.getRNG().nextDouble() * Math.max(1, maxDistXZ - Math.max(minDist, 1));
			int x = MathHelper.floor(entity.posX + dx * distance);
			int z = MathHelper.floor(entity.posZ + dz * distance);
			int yy = MathHelper.floor(entity.posY) + (maxY == 0 ? 0 : entity.getRNG().nextInt(maxY * 2 + 1) - maxY);
			BlockPos pos = new BlockPos(x, yy, z);
			IBlockState state = world.getBlockState(pos);
			if (state.getBlock().isAir(state, world, pos) && !state.getMaterial().isLiquid())
			{
				return new Vec3d(x + 0.5D, yy, z + 0.5D);
			}
		}
		return null;
	}
}
