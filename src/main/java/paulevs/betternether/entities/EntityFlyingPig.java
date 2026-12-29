package paulevs.betternether.entities;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateFlying;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Flying pig ported from BetterNether 26.3.
 * Keeps the high-version warted/roosting flags, food seeking, breeding and sitting behaviour.
 */
public class EntityFlyingPig extends EntityAnimal
{
	private static final DataParameter<Byte> FLAGS = EntityDataManager.<Byte>createKey(EntityFlyingPig.class, DataSerializers.BYTE);
	private static final int BIT_ROOSTING = 0;
	private static final int BIT_WARTED = 1;

	private BlockPos roostTarget;
	private int sitTimer;

	public EntityFlyingPig(World worldIn)
	{
		super(worldIn);
		this.setSize(0.9F, 0.9F);
		this.setNoGravity(true);
		this.isImmuneToFire = true;
		this.experienceValue = 2;
	}

	@Override
	protected void entityInit()
	{
		super.entityInit();
		this.dataManager.register(FLAGS, (byte) (this.rand.nextInt(4) == 0 ? 1 << BIT_WARTED : 0));
	}

	@Override
	protected PathNavigate createNavigator(World worldIn)
	{
		PathNavigateFlying navigation = new PathNavigateFlying(this, worldIn);
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(true);
		return navigation;
	}

	@Override
	protected void initEntityAI()
	{
		this.tasks.addTask(1, new EntityAIAttackMelee(this, 1.0D, true));
		this.tasks.addTask(2, new EntityAIFindFood());
		this.tasks.addTask(3, new EntityAIMate(this, 1.0D));
		this.tasks.addTask(4, new EntityAIWanderFlying());
		this.tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
		this.tasks.addTask(6, new EntityAILookIdle(this));
		this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
	}

	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(6.0D);
		this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(12.0D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3D);
		net.minecraft.entity.ai.attributes.IAttributeInstance attackDamage = this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		if (attackDamage == null) attackDamage = this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		attackDamage.setBaseValue(3.0D);
		net.minecraft.entity.ai.attributes.IAttributeInstance armor = this.getEntityAttribute(SharedMonsterAttributes.ARMOR);
		if (armor == null) armor = this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ARMOR);
		armor.setBaseValue(1.0D);
	}

	public boolean isRoosting()
	{
		return (this.dataManager.get(FLAGS) & (1 << BIT_ROOSTING)) != 0;
	}

	public void setRoosting(boolean roosting)
	{
		byte flags = this.dataManager.get(FLAGS);
		if (roosting) flags |= 1 << BIT_ROOSTING;
		else flags &= ~(1 << BIT_ROOSTING);
		this.dataManager.set(FLAGS, flags);
	}

	public boolean isWarted()
	{
		return (this.dataManager.get(FLAGS) & (1 << BIT_WARTED)) != 0;
	}

	public void setWarted(boolean warted)
	{
		byte flags = this.dataManager.get(FLAGS);
		if (warted) flags |= 1 << BIT_WARTED;
		else flags &= ~(1 << BIT_WARTED);
		this.dataManager.set(FLAGS, flags);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound compound)
	{
		super.writeEntityToNBT(compound);
		compound.setByte("byteData", this.dataManager.get(FLAGS));
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound)
	{
		super.readEntityFromNBT(compound);
		if (compound.hasKey("byteData"))
		{
			this.dataManager.set(FLAGS, compound.getByte("byteData"));
		}
	}

	@Override
	public void onLivingUpdate()
	{
		if (this.isRoosting())
		{
			this.getNavigator().clearPath();
			this.motionX = 0.0D;
			this.motionY = 0.0D;
			this.motionZ = 0.0D;
			if (this.sitTimer-- <= 0)
			{
				this.setRoosting(false);
				this.motionY = -0.1D;
			}
		}
		else if (this.roostTarget != null)
		{
			double tx = this.roostTarget.getX() + 0.5D;
			double ty = this.roostTarget.getY() - 0.25D;
			double tz = this.roostTarget.getZ() + 0.5D;
			double dist = this.getDistanceSq(tx, ty, tz);
			if (dist < 0.55D)
			{
				this.setPosition(tx, ty, tz);
				this.setRoosting(true);
				this.sitTimer = 80 + this.rand.nextInt(81);
				this.rotationYaw = this.rand.nextFloat() * 360.0F;
				this.roostTarget = null;
				this.getNavigator().clearPath();
				this.motionX = 0.0D;
				this.motionY = 0.0D;
				this.motionZ = 0.0D;
			}
			else if (this.ticksExisted % 10 == 0)
			{
				this.getNavigator().tryMoveToXYZ(tx, ty, tz, 0.3D);
			}
		}
		else if (!this.world.isRemote && this.getNavigator().noPath() && this.rand.nextInt(200) == 0)
		{
			BlockPos pos = this.findRoostingLocation();
			if (pos != null)
			{
				this.roostTarget = pos;
				this.getNavigator().tryMoveToXYZ(pos.getX() + 0.5D, pos.getY() - 0.25D, pos.getZ() + 0.5D, 0.3D);
			}
		}
		super.onLivingUpdate();
	}

	private BlockPos findRoostingLocation()
	{
		BlockPos origin = new BlockPos(this.posX, this.posY, this.posZ);
		for (int i = 1; i <= 16; i++)
		{
			BlockPos pos = origin.up(i);
			if (this.world.getBlockState(pos.up()).getBlock() == Blocks.NETHER_WART_BLOCK)
			{
				if (this.world.isAirBlock(pos))
				{
					return pos;
				}
			}
		}
		return null;
	}

	@Override
	public void travel(float strafe, float vertical, float forward)
	{
		if (this.isInWater())
		{
			this.moveRelative(strafe, vertical, forward, 0.02F);
			this.move(net.minecraft.entity.MoverType.SELF, this.motionX, this.motionY, this.motionZ);
			this.motionX *= 0.8D;
			this.motionY *= 0.8D;
			this.motionZ *= 0.8D;
		}
		else if (this.isInLava())
		{
			this.moveRelative(strafe, vertical, forward, 0.02F);
			this.move(net.minecraft.entity.MoverType.SELF, this.motionX, this.motionY, this.motionZ);
			this.motionX *= 0.5D;
			this.motionY *= 0.5D;
			this.motionZ *= 0.5D;
		}
		else
		{
			this.moveRelative(strafe, vertical, forward, 0.02F);
			this.move(net.minecraft.entity.MoverType.SELF, this.motionX, this.motionY, this.motionZ);
			this.motionX *= 0.91D;
			this.motionY *= 0.91D;
			this.motionZ *= 0.91D;
		}
	}

	@Override
	public boolean canBePushed()
	{
		return false;
	}

	@Override
	public void applyEntityCollision(Entity entityIn)
	{
	}

	@Override
	public void fall(float distance, float damageMultiplier)
	{
	}

	@Override
	public boolean isOnLadder()
	{
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound()
	{
		return SoundEvents.ENTITY_PIG_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source)
	{
		return SoundEvents.ENTITY_PIG_HURT;
	}

	@Override
	protected SoundEvent getDeathSound()
	{
		return SoundEvents.ENTITY_PIG_DEATH;
	}

	@Override
	protected float getSoundVolume()
	{
		return 0.85F + this.rand.nextFloat() * 0.3F;
	}

	@Override
	protected float getSoundPitch()
	{
		return 0.3F + this.rand.nextFloat() * 0.1F;
	}

	@Override
	public void onDeath(DamageSource cause)
	{
		super.onDeath(cause);
		if (!this.world.isRemote && this.isWarted() && this.world.getGameRules().getBoolean("doMobLoot"))
		{
			this.entityDropItem(new ItemStack(Items.NETHER_WART, 1 + this.rand.nextInt(3)), 0.0F);
		}
	}

	@Override
	public int getMaxSpawnedInChunk()
	{
		return 5;
	}

	@Override
	public boolean getCanSpawnHere()
	{
		BlockPos pos = new BlockPos(this.posX, this.posY, this.posZ);
		return this.world.provider.isNether() && this.world.getBlockState(pos).getBlock().isAir(this.world.getBlockState(pos), this.world, pos);
	}

	@Override
	public boolean isBreedingItem(ItemStack stack)
	{
		return stack.getItem() == Items.NETHER_WART;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable ageable)
	{
		return new EntityFlyingPig(this.world);
	}

	@Override
	protected void dropLoot(boolean wasRecentlyHit, int lootingModifier, net.minecraft.util.DamageSource source)
	{
		paulevs.betternether.loot.BNLootTables.drop(this, paulevs.betternether.loot.BNLootTables.FLYING_PIG, lootingModifier, source);
	}

	@Override
	protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier)
	{
		int count = this.rand.nextInt(3) + this.rand.nextInt(1 + lootingModifier);
		for (int i = 0; i < count; i++)
		{
			this.entityDropItem(new ItemStack(Items.PORKCHOP), 0.0F);
		}
	}

	private class EntityAIWanderFlying extends EntityAIBase
	{
		private double targetX;
		private double targetY;
		private double targetZ;
		private int timer;

		EntityAIWanderFlying()
		{
			this.setMutexBits(1);
		}

		@Override
		public boolean shouldExecute()
		{
			if (EntityFlyingPig.this.isRoosting() || EntityFlyingPig.this.roostTarget != null)
			{
				return false;
			}
			if (!EntityFlyingPig.this.getNavigator().noPath() || EntityFlyingPig.this.rand.nextInt(40) != 0)
			{
				return false;
			}
			this.pickTarget();
			return true;
		}

		private void pickTarget()
		{
			for (int i = 0; i < 12; i++)
			{
				double x = EntityFlyingPig.this.posX + (EntityFlyingPig.this.rand.nextDouble() - 0.5D) * 16.0D;
				double y = EntityFlyingPig.this.posY + (EntityFlyingPig.this.rand.nextDouble() - 0.5D) * 8.0D;
				double z = EntityFlyingPig.this.posZ + (EntityFlyingPig.this.rand.nextDouble() - 0.5D) * 16.0D;
				BlockPos pos = new BlockPos(x, y, z);
				if (EntityFlyingPig.this.world.isAirBlock(pos))
				{
					this.targetX = x;
					this.targetY = y;
					this.targetZ = z;
					return;
				}
			}
			this.targetX = EntityFlyingPig.this.posX;
			this.targetY = EntityFlyingPig.this.posY + 1.0D;
			this.targetZ = EntityFlyingPig.this.posZ;
		}

		@Override
		public boolean shouldContinueExecuting()
		{
			return this.timer > 0 && !EntityFlyingPig.this.isRoosting() && EntityFlyingPig.this.roostTarget == null;
		}

		@Override
		public void startExecuting()
		{
			this.timer = 60 + EntityFlyingPig.this.rand.nextInt(80);
			EntityFlyingPig.this.getNavigator().tryMoveToXYZ(this.targetX, this.targetY, this.targetZ, 0.3D);
			EntityFlyingPig.this.setRoosting(false);
		}

		@Override
		public void updateTask()
		{
			this.timer--;
			if (this.timer % 20 == 0)
			{
				EntityFlyingPig.this.getNavigator().tryMoveToXYZ(this.targetX, this.targetY, this.targetZ, 0.3D);
			}
		}

		@Override
		public void resetTask()
		{
			this.timer = 0;
			EntityFlyingPig.this.getNavigator().clearPath();
		}
	}

	private class EntityAIFindFood extends EntityAIBase
	{
		private EntityItem target;
		private List<EntityItem> foods;

		EntityAIFindFood()
		{
			this.setMutexBits(1);
		}

		@Override
		public boolean shouldExecute()
		{
			if (EntityFlyingPig.this.isRoosting() || EntityFlyingPig.this.roostTarget != null)
			{
				return false;
			}
			AxisAlignedBB box = new AxisAlignedBB(
					EntityFlyingPig.this.posX - 16.0D, EntityFlyingPig.this.posY - 16.0D, EntityFlyingPig.this.posZ - 16.0D,
					EntityFlyingPig.this.posX + 16.0D, EntityFlyingPig.this.posY + 16.0D, EntityFlyingPig.this.posZ + 16.0D);
			this.foods = EntityFlyingPig.this.world.getEntitiesWithinAABB(EntityItem.class, box, item -> {
				return item != null && item.isEntityAlive() && item.getItem() != null && item.getItem().getItem() instanceof ItemFood;
			});
			return !this.foods.isEmpty();
		}

		@Override
		public void startExecuting()
		{
			this.target = this.foods.get(EntityFlyingPig.this.rand.nextInt(this.foods.size()));
			EntityFlyingPig.this.setRoosting(false);
			EntityFlyingPig.this.getNavigator().tryMoveToXYZ(this.target.posX, this.target.posY, this.target.posZ, 0.3D);
		}

		@Override
		public boolean shouldContinueExecuting()
		{
			return this.target != null && this.target.isEntityAlive() && !EntityFlyingPig.this.getNavigator().noPath();
		}

		@Override
		public void updateTask()
		{
			if (this.target == null || !this.target.isEntityAlive())
			{
				return;
			}
			if (EntityFlyingPig.this.getDistanceSq(this.target) < 1.69D)
			{
				this.eatFood();
				return;
			}
			if (EntityFlyingPig.this.ticksExisted % 10 == 0)
			{
				EntityFlyingPig.this.getNavigator().tryMoveToXYZ(this.target.posX, this.target.posY, this.target.posZ, 0.3D);
			}
		}

		private void eatFood()
		{
			if (this.target == null || !this.target.isEntityAlive())
			{
				return;
			}
			ItemStack stack = this.target.getItem();
			if (stack.isEmpty())
			{
				return;
			}
			if (!EntityFlyingPig.this.world.isRemote)
			{
				for (int i = 0; i < 8; i++)
				{
					EntityFlyingPig.this.world.spawnParticle(
							EnumParticleTypes.ITEM_CRACK,
							this.target.posX + (EntityFlyingPig.this.rand.nextDouble() - 0.5D) * 0.4D,
							this.target.posY + 0.2D + (EntityFlyingPig.this.rand.nextDouble() - 0.5D) * 0.4D,
							this.target.posZ + (EntityFlyingPig.this.rand.nextDouble() - 0.5D) * 0.4D,
							0.1D, 0.1D, 0.1D,
							net.minecraft.item.Item.getIdFromItem(stack.getItem()), stack.getMetadata());
				}
				EntityFlyingPig.this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0F, 1.0F);
			}
			EntityFlyingPig.this.heal(stack.getCount());
			EntityFlyingPig.this.motionY = 0.2D;
			this.target.setDead();
			this.target = null;
			EntityFlyingPig.this.getNavigator().clearPath();
		}

		@Override
		public void resetTask()
		{
			this.target = null;
			this.foods = null;
		}
	}
}
