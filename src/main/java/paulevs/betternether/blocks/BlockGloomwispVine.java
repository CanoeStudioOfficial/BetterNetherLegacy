package paulevs.betternether.blocks;

import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.advancements.AdvancementHelper;
import paulevs.betternether.sounds.SoundRegister;
import paulevs.betternether.world.NetherGameRules;

/**
 * Full 1.12.2 port of BetterNether 26.3 BlockGloomwispVine.
 */
public class BlockGloomwispVine extends Block
{
	public static final int MAX_HEIGHT = 6;
	public static final int MAX_NATURAL_HEIGHT = 4;
	public static final int MIN_HEIGHT = 1;
	private static final int GROW_CHANCE = 32;
	private static final int SMOKE_MOTES = 3;
	private static final int SHEAR_PARTICLES = 12;
	private static final int DISTURB_PARTICLES = 6;
	private static final double DISTURB_SPEED_SQR = 9.0E-6D;
	private static final double BOUNDARY_EPSILON = 1.0E-4D;
	private static final float CHIME_CHANCE = 0.5F;
	private static final float CHIME_VOLUME = 0.35F;
	private static final float CHIME_PITCH_MIN = 0.75F;
	private static final float CHIME_PITCH_SPREAD = 0.6F;
	private static final float BOON_VOLUME = 0.5F;
	private static final float BOON_PITCH_MIN = 0.92F;
	private static final float BOON_PITCH_SPREAD = 0.16F;
	private static final float EXPERIENCE_CHANCE = 0.035F;
	private static final int EXPERIENCE_MIN = 1;
	private static final int EXPERIENCE_SPREAD = 3;
	private static final int RECHARGE_TICKS = 1200;
	private static final int RECHARGE_SPREAD_TICKS = 1200;
	private static final double SCATTER_RADIUS = 0.75D;
	private static final double SHED_HEIGHT = 0.4D;

	private static final AxisAlignedBB STEM_SHAPE = new AxisAlignedBB(6.0D / 16.0D, 0.0D, 6.0D / 16.0D, 10.0D / 16.0D, 1.0D, 10.0D / 16.0D);
	private static final AxisAlignedBB HEAD_SHAPE = new AxisAlignedBB(3.0D / 16.0D, 0.0D, 3.0D / 16.0D, 13.0D / 16.0D, 15.0D / 16.0D, 13.0D / 16.0D);

	public enum TripleShape implements IStringSerializable
	{
		BOTTOM("bottom"),
		MIDDLE("middle"),
		TOP("top");

		private final String name;

		TripleShape(String name)
		{
			this.name = name;
		}

		@Override
		public String getName()
		{
			return this.name;
		}

		@Override
		public String toString()
		{
			return this.name;
		}
	}

	public enum WispRotation implements IStringSerializable
	{
		NORTH("north"),
		EAST("east"),
		SOUTH("south"),
		WEST("west"),
		RANDOM("random");

		private final String name;

		WispRotation(String name)
		{
			this.name = name;
		}

		@Override
		public String getName()
		{
			return this.name;
		}

		@Override
		public String toString()
		{
			return this.name;
		}

		public static WispRotation forHorizontal(EnumFacing facing)
		{
			switch (facing)
			{
				case EAST: return EAST;
				case SOUTH: return SOUTH;
				case WEST: return WEST;
				default: return NORTH;
			}
		}

		public static WispRotation byIndex(int index)
		{
			switch (MathHelper.clamp(index, 0, 3))
			{
				case 1: return EAST;
				case 2: return SOUTH;
				case 3: return WEST;
				default: return NORTH;
			}
		}
	}

	public static final PropertyEnum<TripleShape> SHAPE = PropertyEnum.<TripleShape>create("shape", TripleShape.class);
	public static final PropertyBool PERSISTENT = PropertyBool.create("persistent");
	public static final PropertyEnum<WispRotation> ROTATION = PropertyEnum.<WispRotation>create("rotation", WispRotation.class);
	public static final PropertyBool OFFSET = PropertyBool.create("offset");
	public static final PropertyBool SPENT = PropertyBool.create("spent");

	public BlockGloomwispVine()
	{
		super(Material.PLANTS, MapColor.PURPLE);
		this.setRegistryName("gloomwisp_vine");
		this.setTranslationKey("gloomwisp_vine");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.2F);
		this.setTickRandomly(true);
		this.setDefaultState(this.blockState.getBaseState()
				.withProperty(SHAPE, TripleShape.TOP)
				.withProperty(PERSISTENT, Boolean.FALSE)
				.withProperty(ROTATION, WispRotation.RANDOM)
				.withProperty(OFFSET, Boolean.TRUE)
				.withProperty(SPENT, Boolean.FALSE));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { SHAPE, PERSISTENT, ROTATION, OFFSET, SPENT });
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		TripleShape shape = TripleShape.values()[Math.min(2, Math.max(0, meta & 3))];
		WispRotation rotation = WispRotation.byIndex((meta >> 2) & 3);
		return this.getDefaultState().withProperty(SHAPE, shape).withProperty(ROTATION, rotation);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		int shape = state.getValue(SHAPE).ordinal();
		WispRotation rotation = state.getValue(ROTATION);
		int rot = rotation == WispRotation.RANDOM ? 0 : rotation.ordinal();
		return shape | (rot << 2);
	}

	@Override
	public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos)
	{
		WispRotation rotation = state.getValue(ROTATION);
		if (rotation == WispRotation.RANDOM)
		{
			rotation = WispRotation.byIndex(Math.abs(pos.hashCode()) & 3);
			state = state.withProperty(ROTATION, rotation);
		}
		return state;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		AxisAlignedBB shape = state.getValue(SHAPE) == TripleShape.TOP ? HEAD_SHAPE : STEM_SHAPE;
		if (state.getValue(OFFSET))
		{
			Vec3d offset = state.getOffset(source, pos);
			return shape.offset(offset.x, offset.y, offset.z);
		}
		return shape;
	}

	@Override
	@Nullable
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return NULL_AABB;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face)
	{
		return BlockFaceShape.UNDEFINED;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT;
	}

	@Override
	public EnumOffsetType getOffsetType()
	{
		return EnumOffsetType.XZ;
	}

	@Override
	public int getLightValue(IBlockState state)
	{
		return state.getValue(SHAPE) == TripleShape.TOP && !state.getValue(SPENT) ? 15 : 8;
	}

	@Override
	public IBlockState getStateForPlacement(World worldIn, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer, EnumHand hand)
	{
		IBlockState state = this.getDefaultState();
		if (placer != null)
		{
			state = state.withProperty(ROTATION, WispRotation.forHorizontal(placer.getHorizontalFacing()))
					.withProperty(OFFSET, !placer.isSneaking());
		}
		return state.withProperty(SHAPE, this.shapeAt(worldIn, pos));
	}

	public boolean canSurvive(World world, BlockPos pos)
	{
		BlockPos downPos = pos.down();
		IBlockState down = world.getBlockState(downPos);
		if (down.getBlock() == this)
		{
			return true;
		}
		return paulevs.betternether.config.ConfigLoader.isTerrain(down.getBlock())
				|| down.isSideSolid(world, downPos, EnumFacing.UP);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return this.canSurvive(worldIn, pos);
	}

	private TripleShape shapeAt(IBlockAccess world, BlockPos pos)
	{
		if (world.getBlockState(pos.up()).getBlock() != this)
		{
			return TripleShape.TOP;
		}
		return world.getBlockState(pos.up(2)).getBlock() == this ? TripleShape.BOTTOM : TripleShape.MIDDLE;
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canSurvive(worldIn, pos))
		{
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockToAir(pos);
			return;
		}
		TripleShape shape = this.shapeAt(worldIn, pos);
		if (shape != state.getValue(SHAPE))
		{
			worldIn.setBlockState(pos, state.withProperty(SHAPE, shape), 2);
		}
	}

	private BlockPos base(World world, BlockPos pos)
	{
		BlockPos p = pos;
		while (world.getBlockState(p.down()).getBlock() == this)
		{
			p = p.down();
		}
		return p;
	}

	private BlockPos head(World world, BlockPos pos)
	{
		BlockPos p = pos;
		while (world.getBlockState(p.up()).getBlock() == this)
		{
			p = p.up();
		}
		return p;
	}

	private int lengthDown(World world, BlockPos pos)
	{
		int count = 1;
		BlockPos p = pos.down();
		while (world.getBlockState(p).getBlock() == this)
		{
			count++;
			p = p.down();
		}
		return count;
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		ItemStack stack = playerIn.getHeldItem(hand);
		if (!this.isShear(stack) || state.getValue(PERSISTENT))
		{
			return super.onBlockActivated(worldIn, pos, state, playerIn, hand, facing, hitX, hitY, hitZ);
		}
		if (!worldIn.isRemote)
		{
			for (BlockPos p = this.base(worldIn, pos); worldIn.getBlockState(p).getBlock() == this; p = p.up())
			{
				worldIn.setBlockState(p, worldIn.getBlockState(p).withProperty(PERSISTENT, Boolean.TRUE), 2);
			}
			stack.damageItem(1, playerIn);
			Vec3d offset = state.getValue(OFFSET) ? state.getOffset(worldIn, pos) : Vec3d.ZERO;
			this.spawnParticles(worldIn, EnumParticleTypes.TOWN_AURA,
					pos.getX() + offset.x + 0.5D, pos.getY() + offset.y + 0.6D, pos.getZ() + offset.z + 0.5D,
					SHEAR_PARTICLES, 0.18D, 0.22D, 0.18D);
		}
		worldIn.playSound(null, pos, SoundEvents.ENTITY_SHEEP_SHEAR, SoundCategory.BLOCKS, 1.0F, 1.0F);
		return true;
	}

	private void spawnParticles(World world, EnumParticleTypes type, double x, double y, double z, int count, double dx, double dy, double dz)
	{
		if (world instanceof WorldServer)
		{
			((WorldServer) world).spawnParticle(type, false, x, y, z, count, dx, dy, dz, 0.0D);
		}
		else
		{
			for (int i = 0; i < count; i++)
			{
				world.spawnParticle(type,
						x + (world.rand.nextDouble() - 0.5D) * dx * 2.0D,
						y + (world.rand.nextDouble() - 0.5D) * dy * 2.0D,
						z + (world.rand.nextDouble() - 0.5D) * dz * 2.0D,
						0.0D, 0.02D, 0.0D);
			}
		}
	}

	private boolean isShear(ItemStack stack)
	{
		if (stack.isEmpty())
		{
			return false;
		}
		if (stack.getItem() instanceof ItemShears || stack.getItem() == Items.SHEARS)
		{
			return true;
		}
		return stack.getItem().getToolClasses(stack).contains("shears");
	}

	@Override
	public void onEntityCollision(World worldIn, BlockPos pos, IBlockState state, Entity entityIn)
	{
		if (worldIn.isRemote || !(entityIn instanceof EntityLivingBase) || state.getValue(SPENT))
		{
			return;
		}
		double dx = entityIn.posX - entityIn.prevPosX;
		double dy = entityIn.posY - entityIn.prevPosY;
		double dz = entityIn.posZ - entityIn.prevPosZ;
		if (dx * dx + dz * dz < DISTURB_SPEED_SQR)
		{
			return;
		}
		AxisAlignedBB previous = entityIn.getEntityBoundingBox().offset(-dx, -dy, -dz).grow(-BOUNDARY_EPSILON);
		if (previous.intersects(new AxisAlignedBB(pos)))
		{
			return;
		}

		Vec3d offset = state.getValue(OFFSET) ? state.getOffset(worldIn, pos) : Vec3d.ZERO;
		this.spawnParticles(worldIn, EnumParticleTypes.TOWN_AURA,
				pos.getX() + offset.x + 0.5D, pos.getY() + offset.y + 0.5D, pos.getZ() + offset.z + 0.5D,
				DISTURB_PARTICLES, 0.12D, 0.16D, 0.12D);

		if (entityIn instanceof EntityPlayerMP)
		{
			paulevs.betternether.advancements.BNCriterion.DISTURBED_WISP.trigger((EntityPlayerMP) entityIn);
		}

		Random rand = worldIn.rand;
		boolean shed = this.shedExperience(worldIn, state, pos, (EntityLivingBase) entityIn, rand);
		if (shed)
		{
			worldIn.playSound(null, pos, SoundRegister.BLOCK_GLOOMWISP_BOON, SoundCategory.BLOCKS,
					BOON_VOLUME, BOON_PITCH_MIN + rand.nextFloat() * BOON_PITCH_SPREAD);
		}
		else if (rand.nextFloat() < CHIME_CHANCE)
		{
			worldIn.playSound(null, pos, SoundRegister.BLOCK_GLOOMWISP_CHIME, SoundCategory.BLOCKS,
					CHIME_VOLUME, CHIME_PITCH_MIN + rand.nextFloat() * CHIME_PITCH_SPREAD);
		}
	}

	private boolean shedExperience(World world, IBlockState state, BlockPos pos, EntityLivingBase disturber, Random rand)
	{
		if (!NetherGameRules.gloomwispDropsExperience(world) || rand.nextFloat() >= EXPERIENCE_CHANCE)
		{
			return false;
		}
		Vec3d offset = state.getValue(OFFSET) ? state.getOffset(world, pos) : Vec3d.ZERO;
		BlockPos head = this.head(world, pos);
		double x = head.getX() + offset.x + 0.5D;
		double y = head.getY() + offset.y + SHED_HEIGHT;
		double z = head.getZ() + offset.z + 0.5D;
		int amount = EXPERIENCE_MIN + rand.nextInt(EXPERIENCE_SPREAD);
		for (int i = 0; i < amount; i++)
		{
			double angle = rand.nextDouble() * Math.PI * 2.0D;
			double distance = SCATTER_RADIUS * Math.sqrt(rand.nextDouble());
			double ox = Math.cos(angle);
			double oz = Math.sin(angle);
			EntityXPOrb orb = new EntityXPOrb(world, x + ox * distance, y, z + oz * distance, 1);
			orb.motionX = ox * 0.2D;
			orb.motionY = 0.15D;
			orb.motionZ = oz * 0.2D;
			world.spawnEntity(orb);
		}
		this.drain(world, pos, rand);
		if (disturber instanceof EntityPlayerMP)
		{
			paulevs.betternether.advancements.BNCriterion.WISP_SHED_EXPERIENCE.trigger((EntityPlayerMP) disturber);
		}
		return true;
	}

	private void drain(World world, BlockPos pos, Random rand)
	{
		int recharge = RECHARGE_TICKS + rand.nextInt(RECHARGE_SPREAD_TICKS);
		for (BlockPos p = this.base(world, pos); world.getBlockState(p).getBlock() == this; p = p.up())
		{
			world.setBlockState(p, world.getBlockState(p).withProperty(SPENT, Boolean.TRUE), 2);
			world.scheduleUpdate(p, this, recharge);
		}
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		if (!this.canSurvive(worldIn, pos))
		{
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockToAir(pos);
			return;
		}
		if (state.getValue(SPENT))
		{
			worldIn.setBlockState(pos, state.withProperty(SPENT, Boolean.FALSE), 2);
			return;
		}
		if (state.getValue(PERSISTENT))
		{
			return;
		}
		if (state.getValue(SHAPE) == TripleShape.TOP && rand.nextInt(GROW_CHANCE) == 0)
		{
			BlockPos up = pos.up();
			if (worldIn.isAirBlock(up) && this.lengthDown(worldIn, pos) < MAX_NATURAL_HEIGHT)
			{
				worldIn.setBlockState(up, this.getDefaultState()
						.withProperty(ROTATION, state.getValue(ROTATION))
						.withProperty(OFFSET, state.getValue(OFFSET)), 3);
				worldIn.setBlockState(pos, state.withProperty(SHAPE, TripleShape.MIDDLE), 3);
			}
		}
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		if (state.getValue(SHAPE) == TripleShape.TOP)
		{
			net.minecraft.item.Item item = net.minecraft.item.Item.getItemFromBlock(this);
			if (item != Items.AIR)
			{
				drops.add(new ItemStack(item));
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand)
	{
		if (stateIn.getValue(SHAPE) != TripleShape.TOP || stateIn.getValue(SPENT))
		{
			return;
		}
		Vec3d offset = stateIn.getValue(OFFSET) ? stateIn.getOffset(worldIn, pos) : Vec3d.ZERO;
		for (int i = 0; i < SMOKE_MOTES; i++)
		{
			worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL,
					pos.getX() + offset.x + 0.3D + rand.nextDouble() * 0.4D,
					pos.getY() + offset.y + 0.1D + rand.nextDouble() * 0.25D,
					pos.getZ() + offset.z + 0.3D + rand.nextDouble() * 0.4D,
					0.0D, 0.4D + rand.nextDouble() * 0.4D, 0.0D);
		}
	}
}
