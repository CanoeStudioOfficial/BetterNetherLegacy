package paulevs.betternether.entities;

import java.util.ArrayList;
import java.util.Comparator;

import javax.annotation.Nullable;

import elucent.albedo.event.GatherLightsEvent;
import elucent.albedo.lighting.ILightProvider;
import elucent.albedo.lighting.Light;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityFlyHelper;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateFlying;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.biomes.BiomeRegister;
import paulevs.betternether.biomes.NetherBiome;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.sounds.SoundRegister;
import paulevs.betternether.world.BNWorldGenerator;

@Optional.Interface(iface="elucent.albedo.lighting.ILightProvider", modid="albedo")
public class EntityFirefly extends EntityAnimal implements ILightProvider
{
	private static final DataParameter<Byte> R = EntityDataManager.<Byte>createKey(EntityFirefly.class, DataSerializers.BYTE);
	private static final DataParameter<Byte> G = EntityDataManager.<Byte>createKey(EntityFirefly.class, DataSerializers.BYTE);
	private static final DataParameter<Byte> B = EntityDataManager.<Byte>createKey(EntityFirefly.class, DataSerializers.BYTE);
	private static final DataParameter<Float> SIZE = EntityDataManager.<Float>createKey(EntityFirefly.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> OFFSET = EntityDataManager.<Float>createKey(EntityFirefly.class, DataSerializers.FLOAT);
	private static final Vec3i[] SEARCH;

	private boolean mustSit;

	public EntityFirefly(World worldIn)
	{
		super(worldIn);
		this.moveHelper = new EntityFlyHelper(this);
		this.setSize(0.5F, 0.5F);
		this.setNoGravity(true);
		this.isImmuneToFire = true;
		this.experienceValue = 1;
	}

	@Override
	protected void entityInit()
	{
		super.entityInit();
		int color = makeColor(this.rand.nextFloat(), this.rand.nextFloat() * 0.5F + 0.25F, 1.0F);
		this.dataManager.register(R, (byte) ((color >> 16) & 255));
		this.dataManager.register(G, (byte) ((color >> 8) & 255));
		this.dataManager.register(B, (byte) (color & 255));
		this.dataManager.register(SIZE, 0.5F);
		this.dataManager.register(OFFSET, 0.77F);
	}

	@Override
	protected void applyEntityAttributes()
	{
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(1.0D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
		this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48.0D);
		EntityBHFlying.ensureFlyingSpeed(this, 0.6D);
		this.experienceValue = 1;
	}

	@Override
	protected PathNavigate createNavigator(World worldIn)
	{
		PathNavigateFlying navigation = new PathNavigateFlying(this, worldIn)
		{
			@Override
			public boolean canEntityStandOnPos(BlockPos pos)
			{
				IBlockState below = this.world.getBlockState(pos.down());
				boolean valid = !below.getBlock().isAir(below, this.world, pos.down()) && !EntityBHFlying.isLava(below);
				if (valid)
				{
					IBlockState state = this.world.getBlockState(pos);
					valid = state.getBlock().isAir(state, this.world, pos) || !state.getMaterial().isSolid();
					valid = valid && state.getBlock() != BlocksRegister.BLOCK_EGG_PLANT;
					valid = valid && !state.getMaterial().isSolid();
				}
				return valid;
			}
		};
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(false);
		return navigation;
	}

	@Override
	protected void initEntityAI()
	{
		this.tasks.addTask(1, new EntityAISwimming(this));
		this.tasks.addTask(2, new EntityAIMate(this, 1.0D));
		this.tasks.addTask(3, new EntityAIFollowParent(this, 1.0D));
		this.tasks.addTask(4, new SittingGoal());
		this.tasks.addTask(5, new MoveToFlowersGoal());
		this.tasks.addTask(6, new WanderAroundGoal());
		this.tasks.addTask(7, new MoveRandomGoal());
	}

	@Override
	public boolean getCanSpawnHere()
	{
		NetherBiome biome = BNWorldGenerator.getBiome(this.world, this.getPosition());
		if (!(biome == BiomeRegister.BIOME_GRASSLANDS ||
				biome == BiomeRegister.BIOME_NETHER_JUNGLE ||
				biome == BiomeRegister.BIOME_MUSHROOM_FOREST ||
				biome == BiomeRegister.BIOME_MUSHROOM_FOREST_EDGE))
		{
			return false;
		}
		BlockPos pos = new BlockPos(this);
		int h = EntityBHFlying.downRay(this.world, pos, 10);
		if (h > 8)
		{
			return false;
		}
		for (int i = 1; i <= h; i++)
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
		return stack.getItem() == Items.GLOWSTONE_DUST;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable ageable)
	{
		return new EntityFirefly(this.world);
	}

	@Override
	public int getMaxSpawnedInChunk()
	{
		return 5;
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
	public boolean isOnLadder()
	{
		return false;
	}

	@Override
	public boolean canBePushed()
	{
		return false;
	}

	@Override
	protected void collideWithEntity(Entity entityIn) { }

	@Override
	protected void collideWithNearbyEntities() { }

	private boolean isFireflyFlower(IBlockState state)
	{
		if (state == null)
		{
			return false;
		}
		if (com.canoestudio.retrofuturecore.tag.Tags.block("betternether:firefly_flowers").contains(state))
		{
			return true;
		}
		Block block = state.getBlock();
		return block == Blocks.NETHER_WART
				|| block == BlocksRegister.BLOCK_NETHER_GRASS
				|| block == PlantsBlocksRegister.SOUL_GRASS
				|| block == PlantsBlocksRegister.SWAMP_GRASS
				|| block == BlocksRegister.BLOCK_BLACK_APPLE
				|| block == BlocksRegister.BLOCK_MAGMA_FLOWER
				|| block == VinesPlantsBlocksRegister.SOUL_VEIN
				|| block == BlocksRegister.BLOCK_NETHER_REED
				|| block == BlocksRegister.BLOCK_INK_BUSH
				|| block == BlocksRegister.BLOCK_INK_BUSH_SEED
				|| block instanceof paulevs.betternether.blocks.BlockPottedPlant;
	}

	private void checkMovement()
	{
		if (Math.abs(this.motionX) > 0.1D || Math.abs(this.motionZ) > 0.1D)
		{
			double d = Math.abs(this.prevPosX - this.posX) + Math.abs(this.prevPosZ - this.posZ);
			if (d < 0.1D)
			{
				this.getNavigator().clearPath();
			}
		}
	}

	private float getFlyingSpeed()
	{
		return EntityBHFlying.getFlyingSpeed(this, 0.6F);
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
			return EntityFirefly.this.getNavigator().noPath() && EntityFirefly.this.rand.nextInt(10) == 0;
		}

		@Override
		public boolean shouldContinueExecuting()
		{
			return !EntityFirefly.this.getNavigator().noPath();
		}

		@Override
		public void startExecuting()
		{
			BlockPos pos = this.getRandomLocation();
			Path path = EntityFirefly.this.getNavigator().getPathToPos(pos);
			if (path != null)
			{
				EntityFirefly.this.getNavigator().setPath(path, 1.0D);
			}
			else
			{
				EntityFirefly.this.motionY = -0.2D;
			}
		}

		private BlockPos getRandomLocation()
		{
			World world = EntityFirefly.this.world;
			BlockPos bpos = new BlockPos(EntityFirefly.this.posX, EntityFirefly.this.posY, EntityFirefly.this.posZ);

			if (world.isAirBlock(bpos.down(2)) && world.isAirBlock(bpos.down()))
			{
				int y = bpos.getY() - 1;
				while (world.isAirBlock(bpos.down(2)) && y > 0)
				{
					bpos = new BlockPos(bpos.getX(), y, bpos.getZ());
					y--;
				}
				return bpos;
			}

			Vec3d angle = EntityFirefly.this.getLook(0.0F);
			Vec3d airTarget = EntityBHFlying.hoverRandomPos(EntityFirefly.this, 8, 7, angle.x, angle.z, 1.5707964F, 2, 1);
			if (airTarget == null)
			{
				airTarget = EntityBHFlying.hoverRandomPos(EntityFirefly.this, 16, 10, angle.x, angle.z, 1.5707964F, 3, 1);
			}
			if (airTarget == null)
			{
				return new BlockPos(
						bpos.getX() + this.randomRange(8),
						bpos.getY() + this.randomRange(2),
						bpos.getZ() + this.randomRange(8));
			}
			return new BlockPos(airTarget.x, airTarget.y, airTarget.z);
		}

		private int randomRange(int side)
		{
			return EntityFirefly.this.rand.nextInt(side + 1) - (side >> 1);
		}

		@Override
		public void updateTask()
		{
			EntityFirefly.this.checkMovement();
		}
	}

	class MoveToFlowersGoal extends EntityAIBase
	{
		MoveToFlowersGoal()
		{
			this.setMutexBits(1);
		}

		@Override
		public boolean shouldExecute()
		{
			return EntityFirefly.this.getNavigator().noPath() && EntityFirefly.this.rand.nextInt(30) == 0;
		}

		@Override
		public boolean shouldContinueExecuting()
		{
			return !EntityFirefly.this.getNavigator().noPath();
		}

		@Override
		public void startExecuting()
		{
			BlockPos pos = this.getFlowerLocation();
			if (pos != null)
			{
				Path path = EntityFirefly.this.getNavigator().getPathToPos(pos);
				if (path != null)
				{
					EntityFirefly.this.getNavigator().setPath(path, 1.0D);
				}
			}
		}

		@Override
		public void resetTask()
		{
			BlockPos pos = new BlockPos(EntityFirefly.this);
			if (EntityFirefly.this.isFireflyFlower(EntityFirefly.this.world.getBlockState(pos)))
			{
				EntityFirefly.this.mustSit = true;
			}
		}

		private BlockPos getFlowerLocation()
		{
			World world = EntityFirefly.this.world;
			for (Vec3i offset : SEARCH)
			{
				BlockPos pos = new BlockPos(
						MathHelper.floor(EntityFirefly.this.posX) + offset.getX(),
						MathHelper.floor(EntityFirefly.this.posY) + offset.getY(),
						MathHelper.floor(EntityFirefly.this.posZ) + offset.getZ());
				if (EntityFirefly.this.isFireflyFlower(world.getBlockState(pos)))
				{
					return pos;
				}
			}
			return null;
		}

		@Override
		public void updateTask()
		{
			EntityFirefly.this.checkMovement();
		}
	}

	class SittingGoal extends EntityAIBase
	{
		private int timer;
		private int amount;

		@Override
		public boolean shouldExecute()
		{
			if (EntityFirefly.this.mustSit && EntityFirefly.this.getNavigator().noPath())
			{
				BlockPos pos = new BlockPos(
						(int) EntityFirefly.this.posX,
						(int) EntityFirefly.this.posY,
						(int) EntityFirefly.this.posZ);
				IBlockState state = EntityFirefly.this.world.getBlockState(pos.down());
				return !state.getBlock().isAir(state, EntityFirefly.this.world, pos.down()) && !state.getMaterial().isLiquid();
			}
			return false;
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
			this.amount = EntityFirefly.this.rand.nextInt(21) + 20;
			EntityFirefly.this.mustSit = false;
			EntityFirefly.this.motionX = 0.0D;
			EntityFirefly.this.motionY = -0.1D;
			EntityFirefly.this.motionZ = 0.0D;
		}

		@Override
		public void resetTask()
		{
			EntityFirefly.this.motionX = 0.0D;
			EntityFirefly.this.motionY = 0.1D;
			EntityFirefly.this.motionZ = 0.0D;
		}

		@Override
		public void updateTask()
		{
			this.timer++;
		}
	}

	class MoveRandomGoal extends EntityAIBase
	{
		private int timer;
		private int amount;

		@Override
		public boolean shouldExecute()
		{
			return EntityFirefly.this.getNavigator().noPath() && EntityFirefly.this.rand.nextInt(20) == 0;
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
			this.amount = EntityFirefly.this.rand.nextInt(30) + 10;
			double vx = EntityFirefly.this.rand.nextDouble();
			double vy = EntityFirefly.this.rand.nextDouble();
			double vz = EntityFirefly.this.rand.nextDouble();
			double lengthSq = vx * vx + vy * vy + vz * vz;
			if (lengthSq == 0.0D)
			{
				vx = 1.0D;
				vy = 0.0D;
				vz = 0.0D;
				lengthSq = 1.0D;
			}
			double length = Math.sqrt(lengthSq);
			float speed = EntityFirefly.this.getFlyingSpeed();
			EntityFirefly.this.motionX = vx / length * speed;
			EntityFirefly.this.motionY = vy / length * speed;
			EntityFirefly.this.motionZ = vz / length * speed;
		}

		@Override
		public void updateTask()
		{
			this.timer++;
		}
	}

	@Override
	public boolean doesEntityNotTriggerPressurePlate()
	{
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBrightnessForRender()
	{
		return 15728880;
	}

	@Override
	public float getBrightness()
	{
		return 1.0F;
	}

	@SideOnly(Side.CLIENT)
	public void bindColor()
	{
		GlStateManager.color(
				(this.dataManager.get(R) & 255) / 255.0F,
				(this.dataManager.get(G) & 255) / 255.0F,
				(this.dataManager.get(B) & 255) / 255.0F);
	}

	@SideOnly(Side.CLIENT)
	public int getRed()
	{
		return this.dataManager.get(R) & 255;
	}

	@SideOnly(Side.CLIENT)
	public int getGreen()
	{
		return this.dataManager.get(G) & 255;
	}

	@SideOnly(Side.CLIENT)
	public int getBlue()
	{
		return this.dataManager.get(B) & 255;
	}

	@SideOnly(Side.CLIENT)
	public void transform()
	{
		GlStateManager.translate(0, (Float) this.dataManager.get(OFFSET), 0);
		GlStateManager.scale(
				(Float) this.dataManager.get(SIZE),
				(Float) this.dataManager.get(SIZE),
				(Float) this.dataManager.get(SIZE));
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound compound)
	{
		super.writeEntityToNBT(compound);
		compound.setByte("R", ((Byte) this.dataManager.get(R)));
		compound.setByte("G", ((Byte) this.dataManager.get(G)));
		compound.setByte("B", ((Byte) this.dataManager.get(B)));
		compound.setFloat("Size", (Float) this.dataManager.get(SIZE));
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound)
	{
		super.readEntityFromNBT(compound);
		this.dataManager.set(R, compound.getByte("R"));
		this.dataManager.set(G, compound.getByte("G"));
		this.dataManager.set(B, compound.getByte("B"));
		this.dataManager.set(SIZE, compound.getFloat("Size"));
		updateOffset();
	}

	@Override
	@Optional.Method(modid="albedo")
	public Light provideLight()
	{
		return Light
				.builder()
				.pos(this)
				.color(
				(float) (((Byte) this.dataManager.get(R)) & 255) / 255F,
				(float) (((Byte) this.dataManager.get(G)) & 255) / 255F,
				(float) (((Byte) this.dataManager.get(B)) & 255) / 255F).radius(2F).build();
	}

	@Override
	@Optional.Method(modid="albedo")
	public void gatherLights(GatherLightsEvent event, Entity entity)
	{
		event.add(this.provideLight());
	}

	protected boolean canTriggerWalking()
	{
		return false;
	}

	@Override
	public void fall(float distance, float damageMultiplier)
	{
	}

	@Override
	protected void updateFallState(double y, boolean onGroundIn, IBlockState state, BlockPos pos)
	{
	}

	@Nullable
	@Override
	public SoundEvent getAmbientSound()
	{
		return SoundRegister.MOB_FIREFLY_FLY;
	}

	@Override
	protected SoundEvent getDeathSound()
	{
		return SoundEvents.ENTITY_BAT_DEATH;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource d)
	{
		return SoundEvents.ENTITY_BAT_HURT;
	}

	@Override
	public float getSoundVolume()
	{
		return 0.1F + this.rand.nextFloat() * 0.2F;
	}

	private void updateOffset()
	{
		this.dataManager.set(OFFSET, 1.3F - (Float) this.dataManager.get(SIZE) * 1.06F);
	}

	@Override
	protected void dropLoot(boolean wasRecentlyHit, int lootingModifier, DamageSource source)
	{
		paulevs.betternether.loot.BNLootTables.drop(this, paulevs.betternether.loot.BNLootTables.FIREFLY, lootingModifier, source);
	}

	@Override
	protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier)
	{
		int count = this.rand.nextInt(3) + this.rand.nextInt(1 + lootingModifier);
		for (int i = 0; i < count; i++)
		{
			this.entityDropItem(new ItemStack(Items.GLOWSTONE_DUST), 0.0F);
		}
	}

	private int makeColor(float hue, float saturation, float brightness)
	{
		float red = 0.0F;
		float green = 0.0F;
		float blue = 0.0F;
		float f3 = (hue - (float) Math.floor(hue)) * 6.0F;
		float f4 = f3 - (float) Math.floor(f3);
		float f5 = brightness * (1.0F - saturation);
		float f6 = brightness * (1.0F - saturation * f4);
		float f7 = brightness * (1.0F - saturation * (1.0F - f4));
		switch ((int) f3)
		{
			case 0:
				red = (int) (brightness * 255.0F + 0.5F);
				green = (int) (f7 * 255.0F + 0.5F);
				blue = (int) (f5 * 255.0F + 0.5F);
				break;
			case 1:
				red = (int) (f6 * 255.0F + 0.5F);
				green = (int) (brightness * 255.0F + 0.5F);
				blue = (int) (f5 * 255.0F + 0.5F);
				break;
			case 2:
				red = (int) (f5 * 255.0F + 0.5F);
				green = (int) (brightness * 255.0F + 0.5F);
				blue = (int) (f7 * 255.0F + 0.5F);
				break;
			case 3:
				red = (int) (f5 * 255.0F + 0.5F);
				green = (int) (f6 * 255.0F + 0.5F);
				blue = (int) (brightness * 255.0F + 0.5F);
				break;
			case 4:
				red = (int) (f7 * 255.0F + 0.5F);
				green = (int) (f5 * 255.0F + 0.5F);
				blue = (int) (brightness * 255.0F + 0.5F);
				break;
			case 5:
				red = (int) (brightness * 255.0F + 0.5F);
				green = (int) (f5 * 255.0F + 0.5F);
				blue = (int) (f6 * 255.0F + 0.5F);
				break;
		}
		return ((int) red << 16) | ((int) green << 8) | (int) blue;
	}

	static
	{
		ArrayList<Vec3i> points = new ArrayList<Vec3i>();
		int radius = 6;
		int r2 = radius * radius;
		for (int x = -radius; x <= radius; x++)
		{
			for (int y = -radius; y <= radius; y++)
			{
				for (int z = -radius; z <= radius; z++)
				{
					if (x * x + y * y + z * z <= r2)
					{
						points.add(new Vec3i(x, y, z));
					}
				}
			}
		}
		points.sort(new Comparator<Vec3i>()
		{
			@Override
			public int compare(Vec3i v1, Vec3i v2)
			{
				int d1 = v1.getX() * v1.getX() + v1.getY() * v1.getY() + v1.getZ() * v1.getZ();
				int d2 = v2.getX() * v2.getX() + v2.getY() * v2.getY() + v2.getZ() * v2.getZ();
				return d1 - d2;
			}
		});
		SEARCH = points.toArray(new Vec3i[points.size()]);
	}
}
