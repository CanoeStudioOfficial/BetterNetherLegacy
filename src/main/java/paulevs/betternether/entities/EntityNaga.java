package paulevs.betternether.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EntityNaga extends EntityMob implements IRangedAttackMob
{
	public EntityNaga(World worldIn)
	{
		super(worldIn);
		this.setSize(1.2F, 2.4F);
		this.isImmuneToFire = true;
		this.experienceValue = 10;
	}

	@Override
	protected void initEntityAI()
	{
		this.tasks.addTask(0, new EntityAISwimming(this));
		this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.0D, false));
		this.tasks.addTask(3, new EntityAIWander(this, 1.0D));
		this.tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
		this.tasks.addTask(5, new EntityAILookIdle(this));
		this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
		this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
	}

	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40.0D);
		net.minecraft.entity.ai.attributes.IAttributeInstance attackDamage = this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		if (attackDamage == null) attackDamage = this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		attackDamage.setBaseValue(5.0D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
		this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(24.0D);
	}

	@Override
	public void onUpdate()
	{
		super.onUpdate();
		if (!this.world.isRemote)
		{
			EntityLivingBase target = this.getAttackTarget();
			if (target != null && this.ticksExisted % 45 == 0 && this.getDistanceSq(target) < 144.0D)
			{
				this.attackEntityWithRangedAttack(target, 1.0F);
			}
		}
	}

	@Override
	public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor)
	{
		EntityNagaProjectile projectile = new EntityNagaProjectile(this.world, this);
		projectile.setParams(this, target);
		this.world.spawnEntity(projectile);
		this.playSound(paulevs.betternether.sounds.SoundRegister.MOB_NAGA_ATTACK, 3.0F + this.getRNG().nextFloat() * 2.0F, 0.75F + this.getRNG().nextFloat() * 0.5F);
	}

	@Override
	public void setSwingingArms(boolean swingingArms)
	{
	}

	@Override
	protected SoundEvent getAmbientSound()
	{
		return paulevs.betternether.sounds.SoundRegister.MOB_NAGA_IDLE;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSourceIn)
	{
		return SoundEvents.ENTITY_SKELETON_HURT;
	}

	@Override
	protected SoundEvent getDeathSound()
	{
		return SoundEvents.ENTITY_SKELETON_DEATH;
	}

	@Override
	protected void dropLoot(boolean wasRecentlyHit, int lootingModifier, net.minecraft.util.DamageSource source)
	{
		paulevs.betternether.loot.BNLootTables.drop(this, paulevs.betternether.loot.BNLootTables.NAGA, lootingModifier, source);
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
	}}
