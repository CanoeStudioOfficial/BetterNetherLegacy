package paulevs.betternether.entities;

import java.util.List;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import paulevs.betternether.sounds.SoundRegister;

/**
 * Skull ported from BetterNether 26.3.
 * Flies in random directions, homes in on nearby players and burns on contact.
 */
public class EntitySkull extends EntityBHFlying
{
	private double particleX;
	private double particleY;
	private double particleZ;
	private int attackTick;
	private int dirTickTick;
	private int collideTick;

	public EntitySkull(World worldIn)
	{
		super(worldIn);
		this.setSize(0.625F, 0.625F);
		this.isImmuneToFire = true;
		this.experienceValue = 1;
	}

	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(4.0D);
		this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(20.0D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.5D);
		EntityBHFlying.ensureFlyingSpeed(this, 0.5D);
		net.minecraft.entity.ai.attributes.IAttributeInstance attackDamage = this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		if (attackDamage == null) attackDamage = this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		attackDamage.setBaseValue(1.0D);
	}

	private float getFlyingSpeed()
	{
		return EntityBHFlying.getFlyingSpeed(this, 0.5F);
	}

	private float getAttackDamage()
	{
		return (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
	}

	@Override
	public void onUpdate()
	{
		if (!this.world.isRemote && this.world.getDifficulty() == EnumDifficulty.PEACEFUL)
		{
			this.setDead();
			return;
		}
		super.onUpdate();

		if (this.world.isRemote)
		{
			if (this.rand.nextInt(3) == 0)
			{
				this.updateParticlePos();
				this.world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, this.particleX, this.particleY, this.particleZ, 0.0D, 0.0D, 0.0D);
			}
			if (this.rand.nextInt(3) == 0)
			{
				this.updateParticlePos();
				this.world.spawnParticle(EnumParticleTypes.DRIP_LAVA, this.particleX, this.particleY, this.particleZ, 0.0D, 0.0D, 0.0D);
			}
			if (this.rand.nextInt(3) == 0)
			{
				this.updateParticlePos();
				this.world.spawnParticle(EnumParticleTypes.FLAME, this.particleX, this.particleY, this.particleZ, 0.0D, 0.0D, 0.0D);
			}
		}

		if (!this.world.isRemote)
		{
			if (this.attackTick > 40 && this.isEntityAlive())
			{
				EntityPlayer target = this.world.getClosestPlayer(this.posX, this.posY, this.posZ, 20.0D, false);
				if (target != null && this.canEntityBeSeen(target))
				{
					this.attackTick = 0;
					double dx = target.posX - this.posX;
					double dy = target.posY + target.height * 0.5D - this.posY;
					double dz = target.posZ - this.posZ;
					double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
					if (len > 0.0D)
					{
						double speed = this.getFlyingSpeed() / len;
						this.motionX = dx * speed;
						this.motionY = dy * speed;
						this.motionZ = dz * speed;
					}
					this.lookAt(new Vec3d(target.posX, target.posY + target.height * 0.5D, target.posZ));
					this.playSound(SoundRegister.MOB_SKULL_FLIGHT, 0.15F + this.rand.nextFloat() * 0.15F, 0.9F + this.rand.nextFloat() * 0.6F);
				}
				else if (this.dirTickTick < 0)
				{
					this.dirTickTick = 20 + this.rand.nextInt(41);
					this.moveRandomDir();
				}
			}
			else
			{
				if (this.dirTickTick < 0)
				{
					this.dirTickTick = 20 + this.rand.nextInt(41);
					this.moveRandomDir();
				}
			}

			this.attackTick++;
			this.dirTickTick--;
		}
	}

	private void moveRandomDir()
	{
		double dx = this.rand.nextDouble() - 0.5D;
		double dy = this.rand.nextDouble() - 0.5D;
		double dz = this.rand.nextDouble() - 0.5D;
		double len = dx * dx + dy * dy + dz * dz;
		if (len == 0.0D)
		{
			len = 1.0D;
		}
		else
		{
			len = Math.sqrt(len);
		}
		len /= this.getFlyingSpeed();
		dx /= len;
		dy /= len;
		dz /= len;
		this.motionX = dx;
		this.motionY = dy;
		this.motionZ = dz;
		this.lookAt(new Vec3d(this.posX + dx, this.posY + dy, this.posZ + dz));
		if (!this.world.isRemote)
		{
			this.playSound(SoundRegister.MOB_SKULL_FLIGHT, 0.15F + this.rand.nextFloat() * 0.15F, 0.75F + this.rand.nextFloat() * 0.5F);
		}
	}

	private void lookAt(Vec3d target)
	{
		double dx = target.x - this.posX;
		double dz = target.z - this.posZ;
		double dy = target.y - this.posY;
		double horizontal = Math.sqrt(dx * dx + dz * dz);
		this.rotationYaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
		this.rotationPitch = (float) (-(Math.atan2(dy, horizontal) * 180.0D / Math.PI));
	}

	private void updateParticlePos()
	{
		this.particleX = this.rand.nextDouble() - 0.5D;
		this.particleY = this.rand.nextDouble() - 0.5D;
		this.particleZ = this.rand.nextDouble() - 0.5D;
		double len = this.particleX * this.particleX + this.particleY * this.particleY + this.particleZ * this.particleZ;
		if (len == 0.0D)
		{
			len = 1.0D;
		}
		else
		{
			len = Math.sqrt(len);
		}
		this.particleX = this.particleX * 0.5D / len + this.posX;
		this.particleY = this.particleY * 0.5D / len + this.posY;
		this.particleZ = this.particleZ * 0.5D / len + this.posZ;
	}

	@Override
	public void onCollideWithPlayer(EntityPlayer player)
	{
		if (this.world.isRemote || player == null)
		{
			return;
		}
		this.collideTick++;
		if (this.isEntityAlive() && this.collideTick > 25)
		{
			this.collideTick = 0;
			if (player.attackEntityFrom(DamageSource.causeMobDamage(this), this.getAttackDamage()))
			{
				this.playSound(SoundEvents.ENTITY_SLIME_ATTACK, 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
			}
			if (this.rand.nextInt(16) == 0)
			{
				player.setFire(3);
			}
		}
	}

	@Override
	public boolean canBePushed()
	{
		return false;
	}

	@Override
	public void applyEntityCollision(net.minecraft.entity.Entity entityIn)
	{
	}

	@Override
	public void fall(float distance, float damageMultiplier)
	{
	}

	@Override
	public boolean getCanSpawnHere()
	{
		BlockPos pos = new BlockPos(this.posX, this.posY, this.posZ);
		if (!this.world.provider.isNether() || this.world.getDifficulty() == EnumDifficulty.PEACEFUL
				|| this.world.getLightFromNeighbors(pos) > 7
				|| !this.world.getBlockState(pos).getBlock().isAir(this.world.getBlockState(pos), this.world, pos))
		{
			return false;
		}
		try
		{
			AxisAlignedBB box = new AxisAlignedBB(pos).grow(256.0D, 256.0D, 256.0D);
			List<EntitySkull> list = this.world.getEntitiesWithinAABB(EntitySkull.class, box);
			return list.size() < 4;
		}
		catch (Exception e)
		{
			return true;
		}
	}

	@Override
	protected SoundEvent getAmbientSound()
	{
		return SoundEvents.ENTITY_SKELETON_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source)
	{
		return SoundEvents.ENTITY_SKELETON_HURT;
	}

	@Override
	protected SoundEvent getDeathSound()
	{
		return SoundEvents.ENTITY_SKELETON_DEATH;
	}

	@Override
	protected void dropLoot(boolean wasRecentlyHit, int lootingModifier, DamageSource source)
	{
		paulevs.betternether.loot.BNLootTables.drop(this, paulevs.betternether.loot.BNLootTables.SKULL, lootingModifier, source);
	}

	@Override
	protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier)
	{
		int coal = this.rand.nextInt(2) + this.rand.nextInt(1 + lootingModifier);
		for (int i = 0; i < coal; i++) this.entityDropItem(new net.minecraft.item.ItemStack(net.minecraft.init.Items.COAL), 0.0F);
		int bones = this.rand.nextInt(3) + this.rand.nextInt(1 + lootingModifier * 2);
		for (int i = 0; i < bones; i++) this.entityDropItem(new net.minecraft.item.ItemStack(net.minecraft.init.Items.BONE), 0.0F);
		if (wasRecentlyHit && this.rand.nextFloat() < 0.05F + 0.01F * lootingModifier)
		{
			this.entityDropItem(new net.minecraft.item.ItemStack(net.minecraft.init.Items.SKULL, 1, 1), 0.0F);
		}
	}
}
