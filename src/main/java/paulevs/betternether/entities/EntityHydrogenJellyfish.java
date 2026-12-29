package paulevs.betternether.entities;

import java.util.List;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Hydrogen jellyfish ported from BetterNether 26.3.
 * Drifts with smooth direction changes, damages on contact and explodes on death.
 */
public class EntityHydrogenJellyfish extends EntityBHFlying
{
	private Vec3d preVelocity = Vec3d.ZERO;
	private Vec3d newVelocity = Vec3d.ZERO;
	private int timer;
	private int timeOut;
	private float prewYaw;
	private float nextYaw;
	private float scale;

	public EntityHydrogenJellyfish(World worldIn)
	{
		super(worldIn);
		this.scale = 0.5F + this.rand.nextFloat();
		this.setSize(0.8F * this.scale, 0.8F * this.scale);
		this.isImmuneToFire = true;
		this.experienceValue = 2;
	}

	@Override
	protected void initEntityAI()
	{
		// Movement is handled by the high-version drift logic below.
	}

	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(0.5D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.5D);
		net.minecraft.entity.ai.attributes.IAttributeInstance attackDamage = this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		if (attackDamage == null) attackDamage = this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		attackDamage.setBaseValue(20.0D);
	}

	@Override
	public void onLivingUpdate()
	{
		this.timer++;
		if (this.timer > this.timeOut)
		{
			this.prewYaw = this.rotationYaw;
			this.nextYaw = this.rand.nextFloat() * 360.0F;

			double rads = Math.toRadians(this.nextYaw + 90.0F);
			double vx = Math.cos(rads) * 0.05D;
			double vz = Math.sin(rads) * 0.05D;

			BlockPos bp = new BlockPos(this.posX, this.posY, this.posZ);
			double vy = this.rand.nextDouble() * 0.05D * 0.75D;
			if (this.world.isAirBlock(bp) && this.world.isAirBlock(bp.down(2))
					&& this.world.isAirBlock(bp.down(3)) && this.world.isAirBlock(bp.down(4)))
			{
				vy = -vy;
			}

			this.preVelocity = this.newVelocity;
			this.newVelocity = new Vec3d(vx, vy, vz);
			this.timer = 0;
			this.timeOut = this.rand.nextInt(300) + 120;
		}

		if (this.timer <= 120)
		{
			if (this.rotationYaw != this.nextYaw)
			{
				float delta = this.timer / 120.0F;
				this.rotationYaw = lerpAngleDegrees(delta, this.prewYaw, this.nextYaw);
				this.motionX = this.preVelocity.x + (this.newVelocity.x - this.preVelocity.x) * delta;
				this.motionY = this.preVelocity.y + (this.newVelocity.y - this.preVelocity.y) * delta;
				this.motionZ = this.preVelocity.z + (this.newVelocity.z - this.preVelocity.z) * delta;
			}
		}
		else
		{
			this.motionX = this.newVelocity.x;
			this.motionY = this.newVelocity.y;
			this.motionZ = this.newVelocity.z;
		}

		super.onLivingUpdate();
	}

	public static float lerpAngleDegrees(float delta, float first, float second)
	{
		return first + delta * MathHelper.wrapDegrees(second - first);
	}

	@Override
	public void onCollideWithPlayer(EntityPlayer player)
	{
		if (!this.world.isRemote && player != null && player.isEntityAlive())
		{
			player.attackEntityFrom(DamageSource.causeMobDamage(this), 3.0F);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount)
	{
		if (source == DamageSource.WITHER || source == DamageSource.OUT_OF_WORLD
				|| source.getImmediateSource() != null || source.getTrueSource() != null)
		{
			return super.attackEntityFrom(source, amount);
		}
		return false;
	}

	@Override
	public void onDeath(DamageSource cause)
	{
		super.onDeath(cause);
		if (this.world.isRemote)
		{
			float s = this.scale * 3.0F;
			for (int i = 0; i < 20; i++)
			{
				this.world.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL,
						this.posX + this.rand.nextGaussian() * s,
						this.posY + this.height * 0.5F + this.rand.nextGaussian() * s,
						this.posZ + this.rand.nextGaussian() * s,
						0.0D, 0.0D, 0.0D);
			}
		}
		else if (cause != DamageSource.OUT_OF_WORLD)
		{
			this.world.newExplosion(this, this.posX, this.posY + this.height * 0.5F, this.posZ,
					7.0F * this.scale, false, this.world.getGameRules().getBoolean("mobGriefing"));
		}
	}

	@Override
	public void fall(float distance, float damageMultiplier)
	{
	}

	@Override
	public int getMaxSpawnedInChunk()
	{
		return 1;
	}

	@Override
	public boolean getCanSpawnHere()
	{
		BlockPos pos = new BlockPos(this.posX, this.posY, this.posZ);
		if (!this.world.provider.isNether() || !this.world.getBlockState(pos).getBlock().isAir(this.world.getBlockState(pos), this.world, pos))
		{
			return false;
		}
		try
		{
			AxisAlignedBB box = new AxisAlignedBB(pos).grow(64.0D, 256.0D, 64.0D);
			List<EntityHydrogenJellyfish> list = this.world.getEntitiesWithinAABB(EntityHydrogenJellyfish.class, box);
			return list.size() < 4;
		}
		catch (Exception e)
		{
			return true;
		}
	}

	@Override
	protected net.minecraft.util.SoundEvent getAmbientSound()
	{
		return paulevs.betternether.sounds.SoundRegister.MOB_JELLYFISH;
	}

	@Override
	protected float getSoundVolume()
	{
		return 0.1F;
	}
}
