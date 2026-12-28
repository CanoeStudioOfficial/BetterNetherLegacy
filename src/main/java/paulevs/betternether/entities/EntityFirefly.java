package paulevs.betternether.entities;

import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

import elucent.albedo.event.GatherLightsEvent;
import elucent.albedo.lighting.ILightProvider;
import elucent.albedo.lighting.Light;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.biomes.BiomeRegister;
import paulevs.betternether.biomes.NetherBiome;
import paulevs.betternether.sounds.SoundRegister;
import paulevs.betternether.world.BNWorldGenerator;

@Optional.Interface(iface="elucent.albedo.lighting.ILightProvider", modid="albedo")
public class EntityFirefly extends EntityAmbientCreature implements ILightProvider
{
	private static final DataParameter<Byte> R = EntityDataManager.<Byte>createKey(EntityFirefly.class, DataSerializers.BYTE);
	private static final DataParameter<Byte> G = EntityDataManager.<Byte>createKey(EntityFirefly.class, DataSerializers.BYTE);
	private static final DataParameter<Byte> B = EntityDataManager.<Byte>createKey(EntityFirefly.class, DataSerializers.BYTE);
	private static final DataParameter<Float> SIZE = EntityDataManager.<Float>createKey(EntityFirefly.class, DataSerializers.FLOAT);
	private static final DataParameter<Float> OFFSET = EntityDataManager.<Float>createKey(EntityFirefly.class, DataSerializers.FLOAT);

	private Random random;
	private boolean sitting;
	private boolean wantToSit;
	private float sitY;
	private BlockPos flowerTarget;
	private int breedCooldown;

	public EntityFirefly(World worldIn)
	{
		super(worldIn);
		this.setSize(0.25F, 0.25F);
		this.setNoGravity(true);
		this.isImmuneToFire = true;
		//@SideOnly(Side.CLIENT)
		//this.setRenderDistanceWeight(4);
		random = new Random();
	}

	public boolean getCanSpawnHere() {
		NetherBiome biome = BNWorldGenerator.getBiome(this.world, this.getPosition());

		return (biome == BiomeRegister.BIOME_GRASSLANDS ||
				biome == BiomeRegister.BIOME_NETHER_JUNGLE ||
				biome == BiomeRegister.BIOME_MUSHROOM_FOREST ||
				biome == BiomeRegister.BIOME_MUSHROOM_FOREST_EDGE);
	}

	public int getSpawnWeight(EnumCreatureType type, World world) {
		return 30; // Set a higher spawn weight (default is 5)
	}

	/*@Nullable
	public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData livingdata) {
		// Spawn additional fireflies nearby
		int count = 2 + random.nextInt(4);
		for (int i = 0; i < count; i++) {
			float dx = random.nextFloat() * 4 - 2;
			float dy = random.nextFloat() * 2;
			float dz = random.nextFloat() * 4 - 2;
			EntityFirefly firefly = new EntityFirefly(world);
			firefly.setLocationAndAngles(posX + dx, posY + dy, posZ + dz, rotationYaw, 0.0F);
			world.spawnEntity(firefly);
		}
		return livingdata;
	}

	 */
	@Nullable
	public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData livingdata) {
		// Spawn one firefly nearby
		float dx = random.nextFloat() * 4 - 2;
		float dy = random.nextFloat() * 2;
		float dz = random.nextFloat() * 4 - 2;
		EntityFirefly firefly = new EntityFirefly(world);
		firefly.setLocationAndAngles(posX + dx, posY + dy, posZ + dz, rotationYaw, 0.0F);
		world.spawnEntity(firefly);
		return livingdata;
	}

	protected void entityInit()
    {
        super.entityInit();
        this.dataManager.register(R, (byte) 255);
        this.dataManager.register(G, (byte) 255);
        this.dataManager.register(B, (byte) 255);
        this.dataManager.register(SIZE, 0.5F);
        this.dataManager.register(OFFSET, 0.77F);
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

	@Override
    public void onUpdate()
    {
    	super.onUpdate();
    	if (this.dead && this.hasNoGravity())
    		this.setNoGravity(false);
    	if (sitting)
    	{
    		this.posY = sitY;
    	}
    	if (this.breedCooldown > 0)
    	{
    		this.breedCooldown--;
    	}
    }

	@Override
	public boolean processInteract(EntityPlayer player, EnumHand hand)
	{
		ItemStack stack = player.getHeldItem(hand);
		if (stack.getItem() == Items.GLOWSTONE_DUST && this.breedCooldown <= 0)
		{
			if (!player.capabilities.isCreativeMode)
			{
				stack.shrink(1);
			}
			if (!this.world.isRemote)
			{
				EntityFirefly child = new EntityFirefly(this.world);
				child.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rand.nextFloat() * 360.0F, 0.0F);
				this.world.spawnEntity(child);
				this.breedCooldown = 6000;
			}
			this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 0.5F, 1.0F);
			return true;
		}
		return super.processInteract(player, hand);
	}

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
		net.minecraft.block.Block block = state.getBlock();
		return block == Blocks.NETHER_WART
				|| block == paulevs.betternether.blocks.BlocksRegister.BLOCK_NETHER_GRASS
				|| block == paulevs.betternether.blocks.PlantsBlocksRegister.SOUL_GRASS
				|| block == paulevs.betternether.blocks.PlantsBlocksRegister.SWAMP_GRASS
				|| block == paulevs.betternether.blocks.BlocksRegister.BLOCK_BLACK_APPLE
				|| block == paulevs.betternether.blocks.BlocksRegister.BLOCK_MAGMA_FLOWER
				|| block == paulevs.betternether.blocks.VinesPlantsBlocksRegister.SOUL_VEIN
				|| block == paulevs.betternether.blocks.BlocksRegister.BLOCK_INK_BUSH
				|| block == paulevs.betternether.blocks.BlocksRegister.BLOCK_INK_BUSH_SEED
				|| block == paulevs.betternether.blocks.BlocksRegister.BLOCK_POTTED_PLANT;
	}

	private BlockPos findNearbyFlower()
	{
		BlockPos origin = new BlockPos(this.posX, this.posY, this.posZ);
		for (int y = -4; y <= 4; y++)
		{
			for (int x = -8; x <= 8; x++)
			{
				for (int z = -8; z <= 8; z++)
				{
					BlockPos pos = origin.add(x, y, z);
					if (this.isFireflyFlower(this.world.getBlockState(pos)))
					{
						return pos;
					}
				}
			}
		}
		return null;
	}

	@Override
	protected void updateAITasks()
	{
		super.updateAITasks();
		if (this.flowerTarget != null && !this.sitting && !this.wantToSit)
		{
			if (!this.isFireflyFlower(this.world.getBlockState(this.flowerTarget)))
			{
				this.flowerTarget = null;
			}
			else
			{
				double dx = this.flowerTarget.getX() + 0.5D - this.posX;
				double dy = this.flowerTarget.getY() + 0.5D - this.posY;
				double dz = this.flowerTarget.getZ() + 0.5D - this.posZ;
				double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
				if (dist < 1.0D)
				{
					this.wantToSit = true;
					this.flowerTarget = null;
				}
				else
				{
					this.motionX = dx / dist * 0.05D;
					this.motionY = dy / dist * 0.03D;
					this.motionZ = dz / dist * 0.05D;
					float yaw = (float) (Math.atan2(this.motionZ, this.motionX) * (180D / Math.PI)) - 90.0F;
					this.rotationYaw += MathHelper.wrapDegrees(yaw - this.rotationYaw);
					this.moveForward = 0.5F;
					return;
				}
			}
		}
		if (this.flowerTarget == null && !this.sitting && !this.wantToSit && this.random.nextInt(30) == 0)
		{
			this.flowerTarget = this.findNearbyFlower();
		}
		//offset = 1.3F - (Float) this.dataManager.get(SIZE) * 1.06F;
		//System.out.println(offset);
		if (wantToSit)
		{
			if (sitting)
			{
				this.motionX = 0;
				this.motionY = 0;
				this.motionZ = 0;
				if (random.nextInt(320) == 0)
				{
					wantToSit = false;
					//write("Not want to sit");
				}
			}
			else
			{
				this.motionX *= 0.5;
				this.motionY = -0.02;
				this.motionZ *= 0.5;
				BlockPos under = new BlockPos(this).add(0, - 0.5, 0);
				if (this.world.getBlockState(under).isSideSolid(world, under, EnumFacing.UP))
				{
					this.motionX = 0;
					this.motionY = 0;
					this.motionZ = 0;
					//this.posY = Math.floor(this.posY - 0.1) + this.world.getBlockState(under).getCollisionBoundingBox(this.world, under).maxY - 1;
					//this.posY = under.getY();
					sitY = under.getY() + (float) this.world.getBlockState(under).getCollisionBoundingBox(this.world, under).maxY;
					//write("Sitting now, Y: " + this.posY);
					sitting = true;
				}
			}
		}
		else
		{
			if (sitting)
			{
				this.motionY = 0.05;
				this.motionX = 0.05 - random.nextDouble() * 0.1;
				this.motionZ = 0.05 - random.nextDouble() * 0.1;
				//write("Not sitting");
				sitting = false;
			}
			else
			{
				if (random.nextInt(3) == 0)
				{
					this.motionX += 0.01 - random.nextDouble() * 0.02;
					this.motionY += 0.02 - random.nextDouble() * 0.04;
					this.motionZ += 0.01 - random.nextDouble() * 0.02;
					// Don't fly to high
					BlockPos under = new BlockPos(this).down(8);
					if (this.world.getBlockState(under).getBlock() == Blocks.AIR
					&& this.world.getBlockState(under.up(7)).getBlock() == Blocks.AIR)
					{
						this.motionY = -Math.abs(this.motionY);
					}
					double l = motionX * motionX + motionY * motionY + motionZ * motionZ;
					if (l > 0)
					{
						l = Math.sqrt(l);
						this.motionX /= l;
						this.motionY /= l;
						this.motionZ /= l;
					}
					else
					{
						switch (random.nextInt(6))
						{
						case 0:
							this.motionX = 1;
							this.motionY = 0;
							this.motionZ = 0;
							break;
						case 1:
							this.motionX = -1;
							this.motionY = 0;
							this.motionZ = 0;
							break;
						case 2:
							this.motionY = 1;
							this.motionX = 0;
							this.motionZ = 0;
							break;
						case 3:
							this.motionY = -1;
							this.motionX = 0;
							this.motionZ = 0;
							break;
						case 4:
							this.motionZ = 1;
							this.motionX = 0;
							this.motionY = 0;
							break;
						default:
							this.motionZ = -1;
							this.motionX = 0;
							this.motionY = 0;
							break;
						}
					}
					this.motionX *= 0.05;
					this.motionY *= 0.02;
					this.motionZ *= 0.05;
					float f = (float)(MathHelper.atan2(this.motionZ, this.motionX) * (180D / Math.PI)) - 90.0F;
					float f1 = MathHelper.wrapDegrees(f - this.rotationYaw);
					this.moveForward = 0.5F;
					this.rotationYaw += f1;
				}
				if (random.nextInt(320) == 0)
				{
					wantToSit = true;
					//write("Want to sit");
				}
			}
		}
	}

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
    	GL11.glColor3ub(
    			(Byte) this.dataManager.get(R),
    			(Byte) this.dataManager.get(G),
    			(Byte) this.dataManager.get(B));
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
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(1.0D);
		this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
		this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48.0D);
		this.experienceValue = 1;
	}

    @Override
    @Optional.Method(modid="albedo")
	public void gatherLights(GatherLightsEvent event, Entity entity) {
		event.add(this.provideLight());
	}

	protected boolean canTriggerWalking()
    {
        return false;
    }

    public void fall(float distance, float damageMultiplier)
    {
    }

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
    	return net.minecraft.init.SoundEvents.ENTITY_BAT_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource d)
    {
    	return net.minecraft.init.SoundEvents.ENTITY_BAT_HURT;
    }

    @Override
    public float getSoundVolume()
    {
        return 0.1F + random.nextFloat() * 0.2F;
    }

    private void updateOffset()
    {
    	//offset = 1.3F - (Float) this.dataManager.get(SIZE) * 1.06F;
    	this.dataManager.set(OFFSET, 1.3F - (Float) this.dataManager.get(SIZE) * 1.06F);
    }

	@Override
	protected void dropLoot(boolean wasRecentlyHit, int lootingModifier, net.minecraft.util.DamageSource source)
	{
		paulevs.betternether.loot.BNLootTables.drop(this, paulevs.betternether.loot.BNLootTables.FIREFLY, lootingModifier, source);
	}

	@Override
	protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier)
	{
		int count = this.rand.nextInt(3) + this.rand.nextInt(1 + lootingModifier);
		for (int i = 0; i < count; i++)
		{
			this.entityDropItem(new net.minecraft.item.ItemStack(net.minecraft.init.Items.GLOWSTONE_DUST), 0.0F);
		}
	}}
