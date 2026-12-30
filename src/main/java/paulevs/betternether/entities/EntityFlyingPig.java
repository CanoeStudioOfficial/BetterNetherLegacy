package paulevs.betternether.entities;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityFlyHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateFlying;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Flying pig ported from BetterNether 26.3.
 * Keeps the high-version warted/roosting flags, food seeking, breeding and sitting behaviour.
 */
public class EntityFlyingPig extends EntityAnimal
{
	private static final int MAX_PIGS_IN_CHUNK = 2;
	private static final int MAX_NEARBY_PIGS = 4;
	private static final double NEARBY_PIG_HORIZONTAL_RANGE = 24.0D;
	private static final double NEARBY_PIG_VERTICAL_RANGE = 12.0D;
	private static final DataParameter<Byte> FLAGS = EntityDataManager.<Byte>createKey(EntityFlyingPig.class, DataSerializers.BYTE);
	private static final int BIT_ROOSTING = 0;
	private static final int BIT_WARTED = 1;

	private EntityAIBase preGoal;

	public EntityFlyingPig(World worldIn)
	{
		super(worldIn);
		this.moveHelper = new EntityFlyHelper(this);
		this.setSize(1.0F, 1.25F);
		this.setNoGravity(true);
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
		PathNavigateFlying navigation = new PathNavigateFlying(this, worldIn)
		{
			@Override
			public boolean canEntityStandOnPos(BlockPos pos)
			{
				return this.world.isAirBlock(pos);
			}
		};
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(true);
		return navigation;
	}

	@Override
	protected void initEntityAI()
	{
		this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
		this.tasks.addTask(2, new FindFoodGoal());
		this.tasks.addTask(3, new EntityAIMate(this, 1.0D));
		this.tasks.addTask(4, new SittingGoal());
		this.tasks.addTask(5, new RoostingGoal());
		this.tasks.addTask(6, new WanderAroundGoal());
		this.tasks.addTask(7, new EntityAILookIdle(this));
		this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
	}

	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(6.0D);
		this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(12.0D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3D);
		EntityBHFlying.ensureFlyingSpeed(this, 0.3D);
		net.minecraft.entity.ai.attributes.IAttributeInstance attackDamage = this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		if (attackDamage == null) attackDamage = this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE);
		attackDamage.setBaseValue(3.0D);
		net.minecraft.entity.ai.attributes.IAttributeInstance armor = this.getEntityAttribute(SharedMonsterAttributes.ARMOR);
		if (armor == null) armor = this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ARMOR);
		armor.setBaseValue(1.0D);
	}

	private float getFlyingSpeed()
	{
		return EntityBHFlying.getFlyingSpeed(this, 0.3F);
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
		return MAX_PIGS_IN_CHUNK;
	}

	@Override
	public boolean getCanSpawnHere()
	{
		if (!this.world.provider.isNether())
		{
			return false;
		}
		BlockPos pos = new BlockPos(this);
		IBlockState state = this.world.getBlockState(pos);
		if (!state.getBlock().isAir(state, this.world, pos))
		{
			return false;
		}
		IBlockState headState = this.world.getBlockState(pos.up());
		if (!headState.getBlock().isAir(headState, this.world, pos.up()))
		{
			return false;
		}
		List<EntityFlyingPig> nearby = this.world.getEntitiesWithinAABB(
				EntityFlyingPig.class,
				this.getEntityBoundingBox().grow(NEARBY_PIG_HORIZONTAL_RANGE, NEARBY_PIG_VERTICAL_RANGE, NEARBY_PIG_HORIZONTAL_RANGE));
		if (nearby.size() >= MAX_NEARBY_PIGS)
		{
			return false;
		}
		int h = EntityBHFlying.downRay(this.world, pos, 9);
		if (h > 7)
		{
			return false;
		}
		for (int i = 1; i <= h + 1; i++)
		{
			if (EntityBHFlying.isLava(this.world.getBlockState(pos.down(i))))
			{
				return false;
			}
		}
		return true;
	}

	@Override
	protected boolean canDespawn()
	{
		return true;
	}

	@Override
	public boolean isBreedingItem(ItemStack stack)
	{
		return stack.getItem() == Items.NETHER_WART;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable ageable)
	{
		EntityFlyingPig pig = new EntityFlyingPig(this.world);
		pig.setWarted(pig.isWarted());
		return pig;
	}

	@Override
	protected void dropLoot(boolean wasRecentlyHit, int lootingModifier, DamageSource source)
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

	private int randomRange(int side)
	{
		return this.rand.nextInt(side + 1) - (side >> 1);
	}

	class WanderAroundGoal extends EntityAIBase
	{
		WanderAroundGoal()
		{
			this.setMutexBits(1);
		}

		@Override
		public boolean shouldExecute()
		{
			return EntityFlyingPig.this.getNavigator().noPath() && !EntityFlyingPig.this.isRoosting();
		}

		@Override
		public boolean shouldContinueExecuting()
		{
			return !EntityFlyingPig.this.getNavigator().noPath() && EntityFlyingPig.this.rand.nextInt(32) > 0;
		}

		@Override
		public void startExecuting()
		{
			BlockPos current = new BlockPos(EntityFlyingPig.this);
			IBlockState state = EntityFlyingPig.this.world.getBlockState(current);
			if (!state.getMaterial().isLiquid())
			{
				BlockPos pos = this.getRandomLocation();
				Path path = EntityFlyingPig.this.getNavigator().getPathToPos(pos);
				if (path != null)
				{
					EntityFlyingPig.this.getNavigator().setPath(path, EntityFlyingPig.this.getFlyingSpeed());
				}
				else
				{
					EntityFlyingPig.this.motionY = -0.2D;
				}
				EntityFlyingPig.this.setRoosting(false);
			}
			else
			{
				EntityFlyingPig.this.motionY = 1.0D;
			}
		}

		private BlockPos getRandomLocation()
		{
			BlockPos bpos = new BlockPos(EntityFlyingPig.this.posX, EntityFlyingPig.this.posY, EntityFlyingPig.this.posZ);
			Vec3d angle = EntityFlyingPig.this.getLook(0.0F);
			Vec3d airTarget = EntityBHFlying.hoverRandomPos(EntityFlyingPig.this, 8, 7, angle.x, angle.z, 1.5707964F, 2, 1);
			if (airTarget == null)
			{
				airTarget = EntityBHFlying.hoverRandomPos(EntityFlyingPig.this, 32, 10, angle.x, angle.z, 1.5707964F, 3, 1);
			}
			if (airTarget == null)
			{
				return new BlockPos(
						bpos.getX() + EntityFlyingPig.this.randomRange(32),
						bpos.getY() + EntityFlyingPig.this.randomRange(32),
						bpos.getZ() + EntityFlyingPig.this.randomRange(32));
			}
			bpos = new BlockPos(airTarget.x, airTarget.y, airTarget.z);
			BlockPos down = bpos.down();
			if (EntityFlyingPig.this.world.getBlockState(down).isFullBlock())
			{
				bpos = bpos.up();
			}
			while (EntityFlyingPig.this.world.getBlockState(bpos).getMaterial().isLiquid())
			{
				bpos = bpos.up();
			}
			return bpos;
		}

		@Override
		public void resetTask()
		{
			EntityFlyingPig.this.preGoal = this;
		}
	}

	class RoostingGoal extends EntityAIBase
	{
		private BlockPos roosting;

		@Override
		public boolean shouldExecute()
		{
			return !(EntityFlyingPig.this.preGoal instanceof SittingGoal) &&
					EntityFlyingPig.this.getNavigator().noPath() &&
					!EntityFlyingPig.this.isRoosting() &&
					EntityFlyingPig.this.rand.nextInt(4) == 0;
		}

		@Override
		public boolean shouldContinueExecuting()
		{
			return !EntityFlyingPig.this.getNavigator().noPath();
		}

		@Override
		public void startExecuting()
		{
			BlockPos pos = this.getRoostingLocation();
			if (pos != null)
			{
				Path path = EntityFlyingPig.this.getNavigator().getPathToPos(pos);
				if (path != null)
				{
					EntityFlyingPig.this.getNavigator().setPath(path, EntityFlyingPig.this.getFlyingSpeed());
					this.roosting = pos;
				}
			}
		}

		@Override
		public void resetTask()
		{
			if (this.roosting != null)
			{
				EntityFlyingPig.this.setPosition(this.roosting.getX() + 0.5D, this.roosting.getY() - 0.25D, this.roosting.getZ() + 0.5D);
				EntityFlyingPig.this.setRoosting(true);
				EntityFlyingPig.this.preGoal = this;
			}
		}

		private BlockPos getRoostingLocation()
		{
			BlockPos pos = new BlockPos(EntityFlyingPig.this);
			int up = EntityBHFlying.upRay(EntityFlyingPig.this.world, pos, 16);
			pos = pos.up(up);
			if (EntityFlyingPig.this.world.getBlockState(pos.up()).getBlock() == Blocks.NETHER_WART_BLOCK)
			{
				return pos;
			}
			return null;
		}
	}

	class SittingGoal extends EntityAIBase
	{
		private int timer;
		private int amount;

		@Override
		public boolean shouldExecute()
		{
			return EntityFlyingPig.this.isRoosting();
		}

		@Override
		public boolean shouldContinueExecuting()
		{
			return this.timer < this.amount;
		}

		@Override
		public void startExecuting()
		{
			this.timer = 0;
			this.amount = 80 + EntityFlyingPig.this.rand.nextInt(81);
			EntityFlyingPig.this.motionX = 0.0D;
			EntityFlyingPig.this.motionY = 0.0D;
			EntityFlyingPig.this.motionZ = 0.0D;
			EntityFlyingPig.this.renderYawOffset = EntityFlyingPig.this.rand.nextFloat() * 360.0F;
		}

		@Override
		public void resetTask()
		{
			EntityFlyingPig.this.setRoosting(false);
			EntityFlyingPig.this.motionY = -0.1D;
			EntityFlyingPig.this.preGoal = this;
		}

		@Override
		public void updateTask()
		{
			this.timer++;
		}
	}

	class FindFoodGoal extends EntityAIBase
	{
		private List<EntityItem> foods;
		private EntityItem target;

		FindFoodGoal()
		{
			this.setMutexBits(1);
		}

		@Override
		public boolean shouldExecute()
		{
			return this.hasNearFood();
		}

		@Override
		public void startExecuting()
		{
			BlockPos pos = this.getFood();
			Path path = EntityFlyingPig.this.getNavigator().getPathToPos(pos);
			if (path != null)
			{
				EntityFlyingPig.this.getNavigator().setPath(path, EntityFlyingPig.this.getFlyingSpeed());
				EntityFlyingPig.this.setRoosting(false);
			}
		}

		@Override
		public boolean shouldContinueExecuting()
		{
			return this.target != null && this.target.isEntityAlive() && !EntityFlyingPig.this.getNavigator().noPath();
		}

		@Override
		public void resetTask()
		{
			if (this.target != null && this.target.isEntityAlive() && this.target.getDistance(EntityFlyingPig.this) < 1.3F)
			{
				ItemStack stack = this.target.getItem();
				if (!stack.isEmpty())
				{
					for (int i = 0; i < 16; i++)
					{
						EntityFlyingPig.this.world.spawnParticle(
								EnumParticleTypes.ITEM_CRACK,
								this.target.posX + (EntityFlyingPig.this.rand.nextDouble() - 0.5D) * 0.4D,
								this.target.posY + 0.2D + (EntityFlyingPig.this.rand.nextDouble() - 0.5D) * 0.4D,
								this.target.posZ + (EntityFlyingPig.this.rand.nextDouble() - 0.5D) * 0.4D,
								0.0D, 0.0D, 0.0D,
								Item.getIdFromItem(stack.getItem()), stack.getMetadata());
					}
					EntityFlyingPig.this.heal(stack.getCount());
				}
				this.target.setDead();
				EntityFlyingPig.this.motionY = 0.2D;
			}
			EntityFlyingPig.this.preGoal = this;
			this.target = null;
			this.foods = null;
		}

		private BlockPos getFood()
		{
			this.target = this.foods.get(EntityFlyingPig.this.rand.nextInt(this.foods.size()));
			return new BlockPos(this.target);
		}

		private boolean hasNearFood()
		{
			AxisAlignedBB box = new AxisAlignedBB(new BlockPos(EntityFlyingPig.this)).grow(16.0D);
			this.foods = EntityFlyingPig.this.world.getEntitiesWithinAABB(EntityItem.class, box, item -> {
				return item != null && item.isEntityAlive() && !item.getItem().isEmpty() && item.getItem().getItem() instanceof ItemFood;
			});
			return !this.foods.isEmpty();
		}
	}
}
