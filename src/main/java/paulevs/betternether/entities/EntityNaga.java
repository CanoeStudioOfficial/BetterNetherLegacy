package paulevs.betternether.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackRanged;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import paulevs.betternether.sounds.SoundRegister;

/**
 * Naga ported from BetterNether 26.3.
 * Uses the high-version ranged attack goal and water-avoiding stroll behaviour.
 */
public class EntityNaga extends EntityMob implements IRangedAttackMob
{
	public EntityNaga(World worldIn)
	{
		super(worldIn);
		this.setSize(0.625F, 2.75F);
		this.isImmuneToFire = true;
		this.experienceValue = 10;
	}

	@Override
	protected void initEntityAI()
	{
		this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
		this.tasks.addTask(2, new EntityAIAttackRanged(this, 1.0D, 40, 20.0F));
		this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
		this.tasks.addTask(4, new EntityAIWanderAvoidWater(this, 1.0D));
		this.tasks.addTask(5, new EntityAILookIdle(this));
	}

	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(10.0D);
		this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(35.0D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.23D);
		this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(3.0D);
		this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(2.0D);
	}

	@Override
	public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor)
	{
		EntityNagaProjectile projectile = new EntityNagaProjectile(this.world, this);
		projectile.setParams(this, target);
		this.world.spawnEntity(projectile);
		this.playSound(SoundRegister.MOB_NAGA_ATTACK, 3.0F + this.getRNG().nextFloat() * 2.0F, 0.75F + this.getRNG().nextFloat() * 0.5F);
	}

	@Override
	public void setSwingingArms(boolean swingingArms)
	{
	}

	@Override
	public boolean isPotionApplicable(PotionEffect potioneffectIn)
	{
		return potioneffectIn.getPotion() != MobEffects.WITHER && super.isPotionApplicable(potioneffectIn);
	}

	@Override
	public boolean getCanSpawnHere()
	{
		return this.world.getDifficulty() != EnumDifficulty.PEACEFUL
				&& this.world.getLightFromNeighbors(new BlockPos(this)) < 8;
	}

	@Override
	protected SoundEvent getAmbientSound()
	{
		return SoundRegister.MOB_NAGA_IDLE;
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
	protected void dropLoot(boolean wasRecentlyHit, int lootingModifier, DamageSource source)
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
	}
}
