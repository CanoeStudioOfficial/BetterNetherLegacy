package paulevs.betternether.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/**
 * Naga projectile ported from BetterNether 26.3.
 * Flies without gravity, withers targets on hit and leaves smoke trails.
 */
public class EntityNagaProjectile extends EntityThrowable
{
	private int lifeTime;

	public EntityNagaProjectile(World worldIn)
	{
		super(worldIn);
	}

	public EntityNagaProjectile(World worldIn, EntityLivingBase throwerIn)
	{
		super(worldIn, throwerIn);
	}

	public EntityNagaProjectile(World worldIn, double x, double y, double z)
	{
		super(worldIn, x, y, z);
	}

	public void setParams(EntityLivingBase owner, Entity target)
	{
		double sx = owner.posX;
		double sy = owner.posY + owner.getEyeHeight() - this.height;
		double sz = owner.posZ;
		this.setPosition(sx, sy, sz);

		double dx = target.posX - this.posX;
		double dy = target.posY + target.height * 0.25D - this.posY;
		double dz = target.posZ - this.posZ;
		double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (len > 0.0D)
		{
			dx /= len;
			dy /= len;
			dz /= len;
		}
		this.motionX = dx * 2.0D;
		this.motionY = dy * 2.0D;
		this.motionZ = dz * 2.0D;
		this.prevPosX = this.posX - this.motionX;
		this.prevPosY = this.posY - this.motionY;
		this.prevPosZ = this.posZ - this.motionZ;
	}

	@Override
	protected float getGravityVelocity()
	{
		return 0.0F;
	}

	@Override
	public void onUpdate()
	{
		if (this.world.isRemote)
		{
			this.world.spawnParticle(EnumParticleTypes.SMOKE_LARGE,
					this.posX + this.rand.nextGaussian() * 0.2D,
					this.posY + this.rand.nextGaussian() * 0.2D,
					this.posZ + this.rand.nextGaussian() * 0.2D,
					0.0D, 0.0D, 0.0D);
			this.world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL,
					this.posX + this.rand.nextGaussian() * 0.2D,
					this.posY + this.rand.nextGaussian() * 0.2D,
					this.posZ + this.rand.nextGaussian() * 0.2D,
					0.0D, 0.0D, 0.0D);
		}

		super.onUpdate();
		if (this.isDead)
		{
			return;
		}

		this.lifeTime++;
		if (this.lifeTime > 60)
		{
			this.effectKill();
		}
		else if (this.lifeTime > 5
				&& this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ < 0.0001D)
		{
			this.effectKill();
		}
	}

	@Override
	protected void onImpact(RayTraceResult result)
	{
		if (result == null || this.isDead)
		{
			return;
		}
		if (result.entityHit != null)
		{
			Entity entity = result.entityHit;
			if (entity != this && entity != this.getThrower() && !(entity instanceof EntityNaga))
			{
				if (entity instanceof EntityLivingBase)
				{
					EntityLivingBase living = (EntityLivingBase) entity;
					if (!living.isPotionActive(MobEffects.WITHER))
					{
						living.addPotionEffect(new PotionEffect(MobEffects.WITHER, 200, 1));
						living.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 1.0F);
					}
				}
				this.effectKill();
			}
		}
		else if (result.typeOfHit == RayTraceResult.Type.BLOCK)
		{
			for (int i = 0; i < 10; i++)
			{
				this.world.spawnParticle(EnumParticleTypes.SMOKE_LARGE,
						this.posX + this.rand.nextGaussian() * 0.5D,
						this.posY + this.rand.nextGaussian() * 0.5D,
						this.posZ + this.rand.nextGaussian() * 0.5D,
						this.rand.nextGaussian() * 0.2D,
						this.rand.nextGaussian() * 0.2D,
						this.rand.nextGaussian() * 0.2D);
			}
			this.effectKill();
		}
	}

	private void effectKill()
	{
		if (!this.world.isRemote)
		{
			for (int i = 0; i < 10; i++)
			{
				this.world.spawnParticle(EnumParticleTypes.SPELL_INSTANT,
						this.posX + this.rand.nextGaussian() * 0.5D,
						this.posY + this.rand.nextGaussian() * 0.5D,
						this.posZ + this.rand.nextGaussian() * 0.5D,
						0.1D, 0.1D, 0.1D);
			}
		}
		else
		{
			for (int i = 0; i < 10; i++)
			{
				this.world.spawnParticle(EnumParticleTypes.SPELL_INSTANT,
						this.posX + this.rand.nextGaussian() * 0.5D,
						this.posY + this.rand.nextGaussian() * 0.5D,
						this.posZ + this.rand.nextGaussian() * 0.5D,
						0.1D, 0.1D, 0.1D);
			}
		}
		this.setDead();
	}

	@Override
	public boolean isSilent()
	{
		return true;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount)
	{
		return false;
	}

	@Override
	public void fall(float distance, float damageMultiplier)
	{
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound compound)
	{
		super.writeEntityToNBT(compound);
		compound.setInteger("life", this.lifeTime);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound)
	{
		super.readEntityFromNBT(compound);
		this.lifeTime = compound.getInteger("life");
	}
}
