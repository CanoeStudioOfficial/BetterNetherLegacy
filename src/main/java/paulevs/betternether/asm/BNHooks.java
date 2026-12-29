package paulevs.betternether.asm;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Random;

import com.canoestudio.retrofuturecore.structure.TemplateBlock;
import com.canoestudio.retrofuturecore.structure.TemplateProcessor;
import com.canoestudio.retrofuturenetherupdate.piglin.EntityPiglin;
import com.canoestudio.retrofuturenetherupdate.piglin.EntityPiglinBrute;
import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.blocks.BlockBHChest;
import paulevs.betternether.blocks.BlockBHStatueRespawner;
import paulevs.betternether.blocks.BlockFarmland;
import paulevs.betternether.blocks.BuildingBlocksRegister;
import paulevs.betternether.config.BNConfig;
import paulevs.betternether.items.BNItemArmor;
import paulevs.betternether.world.NetherGameRules;

public final class BNHooks
{
	private static final EntityEquipmentSlot[] ARMOR_SLOTS = new EntityEquipmentSlot[] {
			EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
	};

	private static Constructor<?> targetConstructor;
	private static Method isPickingUpItems;
	private static Field workbenchWorld;
	private static Field workbenchPos;

	private BNHooks()
	{
	}

	// ---- Copper Golem -> BetterNether wooden chests ----

	public static boolean isBNChest(World world, TileEntityChest te)
	{
		if (world == null || te == null)
		{
			return false;
		}
		return world.getBlockState(te.getPos()).getBlock() instanceof BlockBHChest;
	}

	public static Object createBNTarget(World world, TileEntityChest te)
	{
		if (world == null || te == null)
		{
			return null;
		}
		IBlockState state = world.getBlockState(te.getPos());
		try
		{
			Constructor<?> constructor = targetConstructor;
			if (constructor == null)
			{
				Class<?> targetClass = Class.forName(
						"com.canoestudio.retrofuturetrickytrials.coppergolem.CopperGolemTransport$Target");
				constructor = targetClass.getDeclaredConstructor(
						BlockPos.class, IInventory.class, TileEntityChest.class, IBlockState.class);
				constructor.setAccessible(true);
				targetConstructor = constructor;
			}
			return constructor.newInstance(te.getPos(), te, te, state);
		}
		catch (Throwable ignored)
		{
			return null;
		}
	}

	public static boolean isBNChestDestination(IBlockState state, Object transport)
	{
		if (state == null || !(state.getBlock() instanceof BlockBHChest))
		{
			return false;
		}
		try
		{
			Method method = isPickingUpItems;
			if (method == null)
			{
				method = transport.getClass().getDeclaredMethod("isPickingUpItems");
				method.setAccessible(true);
				isPickingUpItems = method;
			}
			return !(Boolean) method.invoke(transport);
		}
		catch (Throwable ignored)
		{
			return true;
		}
	}

	// ---- BetterNether crafting tables keep their GUI open ----

	public static boolean canUseWorkbench(ContainerWorkbench container, EntityPlayer player)
	{
		if (container == null || player == null)
		{
			return false;
		}
		try
		{
			if (workbenchWorld == null || workbenchPos == null)
			{
				for (Field field : ContainerWorkbench.class.getDeclaredFields())
				{
					if (field.getType() == World.class)
					{
						field.setAccessible(true);
						workbenchWorld = field;
					}
					else if (field.getType() == BlockPos.class)
					{
						field.setAccessible(true);
						workbenchPos = field;
					}
				}
			}
			if (workbenchWorld == null || workbenchPos == null)
			{
				return false;
			}
			World world = (World) workbenchWorld.get(container);
			BlockPos pos = (BlockPos) workbenchPos.get(container);
			Block block = world.getBlockState(pos).getBlock();
			if (block instanceof BlockWorkbench && block != Blocks.CRAFTING_TABLE)
			{
				return player.getDistanceSq((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D,
						(double) pos.getZ() + 0.5D) <= 64.0D;
			}
		}
		catch (Throwable ignored)
		{
		}
		return false;
	}

	// ---- Nether wart on BetterNether farmland ----

	public static boolean netherWartTick(World world, BlockPos pos, IBlockState state, Random rand)
	{
		if (world == null || pos == null || state == null || rand == null)
		{
			return true;
		}
		int age = state.getValue(BlockNetherWart.AGE);
		if (age < 3)
		{
			IBlockState below = world.getBlockState(pos.down());
			int chance = below.getBlock() instanceof BlockFarmland ? 3 : 10;
			if (rand.nextInt(chance) == 0 && ForgeHooks.onCropsGrowPre(world, pos, state, true))
			{
				IBlockState grown = state.withProperty(BlockNetherWart.AGE, age + 1);
				world.setBlockState(pos, grown, 2);
				ForgeHooks.onCropsGrowPost(world, pos, state, grown);
			}
		}
		return true;
	}

	// ---- Lavafall particles ----

	public static void lavaParticles(IBlockState state, World world, BlockPos pos, Random rand)
	{
		if (!BNConfig.lavafallParticles || state == null || world == null || pos == null || rand == null)
		{
			return;
		}
		if (state.getMaterial() != Material.LAVA || !(state.getBlock() instanceof BlockLiquid))
		{
			return;
		}
		if (state.getValue(BlockLiquid.LEVEL) == 0)
		{
			return;
		}
		IBlockState below = world.getBlockState(pos.down());
		boolean belowEmpty = below.getMaterial() == Material.AIR;
		boolean belowSource = below.getBlock() instanceof BlockLiquid
				&& below.getMaterial() == Material.LAVA
				&& below.getValue(BlockLiquid.LEVEL) == 0;
		if (!belowEmpty && !belowSource)
		{
			return;
		}
		IBlockState above = world.getBlockState(pos.up(3));
		if (!(above.getBlock() instanceof BlockLiquid) || above.getMaterial() != Material.LAVA
				|| above.getValue(BlockLiquid.LEVEL) == 0)
		{
			return;
		}
		for (int i = 0; i < 10; i++)
		{
			spawnLavafallParticle(EnumParticleTypes.SMOKE_LARGE, world, pos, rand);
			spawnLavafallParticle(EnumParticleTypes.SMOKE_NORMAL, world, pos, rand);
			spawnLavafallParticle(EnumParticleTypes.LAVA, world, pos, rand);
		}
	}

	private static void spawnLavafallParticle(EnumParticleTypes type, World world, BlockPos pos, Random rand)
	{
		double angle = rand.nextDouble() * Math.PI * 2.0D;
		world.spawnParticle(type,
				(double) pos.getX() + rand.nextDouble(),
				(double) pos.getY() + rand.nextDouble(),
				(double) pos.getZ() + rand.nextDouble(),
				Math.sin(angle) * 0.1D, 0.0D, Math.cos(angle) * 0.1D);
	}

	// ---- Maps rendered in the Nether ----

	public static boolean updateNetherMap(World world, Entity viewer, MapData data)
	{
		if (world == null || viewer == null || data == null)
		{
			return false;
		}
		if (!world.provider.isNether() || world.provider.getDimension() != data.dimension
				|| !(viewer instanceof EntityPlayer))
		{
			return false;
		}
		int scale = 1 << data.scale;
		int centerX = data.xCenter;
		int centerZ = data.zCenter;
		int px = MathHelper.floor(viewer.posX - (double) centerX) / scale + 64;
		int pz = MathHelper.floor(viewer.posZ - (double) centerZ) / scale + 64;
		int stepWidth = 128 / scale;
		if (world.provider.isNether())
		{
			stepWidth /= 2;
		}
		MapData.MapInfo info = data.getMapInfo((EntityPlayer) viewer);
		++info.step;
		boolean flag = false;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int xx = px - stepWidth + 1; xx < px + stepWidth; ++xx)
		{
			if ((xx & 15) != (info.step & 15) && !flag)
			{
				continue;
			}
			flag = false;
			double lastHeight = 0.0D;
			for (int zz = pz - stepWidth - 1; zz < pz + stepWidth; ++zz)
			{
				if (xx < 0 || zz < -1 || xx >= 128 || zz >= 128)
				{
					continue;
				}
				int dx = xx - px;
				int dz = zz - pz;
				boolean outside = dx * dx + dz * dz > (stepWidth - 2) * (stepWidth - 2);
				int blockX = (centerX / scale + xx - 64) * scale;
				int blockZ = (centerZ / scale + zz - 64) * scale;
				Multiset<MapColor> colors = LinkedHashMultiset.create();
				int liquid = 0;
				double height = 0.0D;
				for (int bx = 0; bx < scale; ++bx)
				{
					for (int bz = 0; bz < scale; ++bz)
					{
						int wx = blockX + bx;
						int wz = blockZ + bz;
						pos.setPos(wx, 0, wz);
						int testY = world.getChunk(wx >> 4, wz >> 4).getHeightValue(wx & 15, wz & 15) + 1;
						if (testY > 256)
						{
							testY = 256;
						}
						IBlockState state;
						if (testY <= 1)
						{
							state = Blocks.BEDROCK.getDefaultState();
						}
						else
						{
							do
							{
								pos.setY(--testY);
								state = world.getBlockState(pos);
							}
							while ((state.getBlock() == Blocks.BEDROCK
									|| state.getMapColor(world, pos) != MapColor.AIR) && testY > 0);

							if (testY > 0)
							{
								do
								{
									--testY;
									pos.setY(testY);
									state = world.getBlockState(pos);
								}
								while (state.getMapColor(world, pos) == MapColor.AIR && testY > 0);
							}

							if (testY > 0 && state.getMaterial().isLiquid())
							{
								int y = testY - 1;
								int lx = pos.getX();
								int lz = pos.getZ();
								IBlockState liquidState;
								do
								{
									pos.setPos(lx, y--, lz);
									liquidState = world.getBlockState(pos);
									++liquid;
								}
								while (y > 0 && liquidState.getMaterial().isLiquid());
								pos.setPos(lx, testY, lz);
							}
						}
						height += (double) testY / (double) (scale * scale);
						colors.add(state.getMapColor(world, pos));
					}
				}
				liquid /= scale * scale;
				MapColor mapColor = Iterables.getFirst(Multisets.copyHighestCountFirst(colors), MapColor.AIR);
				int brightness;
				if (mapColor == MapColor.WATER)
				{
					double f = (double) liquid * 0.1D + (double) ((xx + zz) & 1) * 0.2D;
					brightness = f < 0.5D ? 2 : (f > 0.9D ? 0 : 1);
				}
				else
				{
					double f = (height - lastHeight) * 4.0D / (double) (scale + 4)
							+ ((double) ((xx + zz) & 1) - 0.5D) * 0.4D;
					brightness = f > 0.6D ? 2 : (f < -0.6D ? 0 : 1);
				}
				lastHeight = height;
				if (zz >= 0 && dx * dx + dz * dz < stepWidth * stepWidth && (!outside || ((xx + zz) & 1) != 0))
				{
					byte oldColor = data.colors[xx + zz * 128];
					byte newColor = (byte) (mapColor.colorIndex * 4 + brightness);
					if (oldColor != newColor)
					{
						data.colors[xx + zz * 128] = newColor;
						data.updateMapData(xx, zz);
						flag = true;
					}
				}
			}
		}
		return true;
	}

	// ---- Statue respawner: spawn one block in front ----

	public static boolean hasStatueSpawn(World world, BlockPos pos)
	{
		return getStatueSpawn(world, pos) != null;
	}

	public static BlockPos getStatueSpawn(World world, BlockPos pos)
	{
		if (world == null || pos == null)
		{
			return null;
		}
		IBlockState state = world.getBlockState(pos);
		if (!(state.getBlock() instanceof BlockBHStatueRespawner))
		{
			return null;
		}
		BlockPos base = state.getValue(BlockBHStatueRespawner.TOP) ? pos.down() : pos;
		IBlockState baseState = world.getBlockState(base);
		if (!(baseState.getBlock() instanceof BlockBHStatueRespawner))
		{
			return null;
		}
		BlockPos front = base.offset(baseState.getValue(BlockBHStatueRespawner.FACING));
		IBlockState frontState = world.getBlockState(front);
		net.minecraft.util.math.AxisAlignedBB box = frontState.getBlock().getCollisionBoundingBox(frontState, world, front);
		if (box == null || box == Block.NULL_AABB)
		{
			return front;
		}
		return null;
	}

	// ---- Blue ruined portals through RetroFutureCore's TemplateProcessor API ----

	public static TemplateProcessor wrapBlockAge(final TemplateProcessor original)
	{
		if (original == null)
		{
			return null;
		}
		return new TemplateProcessor()
		{
			@Override
			public TemplateBlock process(World world, BlockPos pos, TemplateBlock block, Random random)
			{
				TemplateBlock blue = BNBlueRuinedPortalProcessor.INSTANCE.process(world, pos, block, random);
				if (blue != block)
				{
					return blue;
				}
				return original.process(world, pos, block, random);
			}
		};
	}

	// ---- Piglin compatibility with BetterNether armor ----

	public static boolean isPiglinSafeArmor(EntityLivingBase entity)
	{
		if (!BNConfig.piglinIgnoreNetherArmor || entity == null)
		{
			return false;
		}
		for (EntityEquipmentSlot slot : ARMOR_SLOTS)
		{
			ItemStack stack = entity.getItemStackFromSlot(slot);
			if (!stack.isEmpty() && stack.getItem() instanceof BNItemArmor)
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * High-version PiglinMixin: injected at the head of the armor population block
	 * (before vanilla golden armor and before difficulty enchantments). Returns true
	 * when a BetterNether set was selected so the vanilla armor block is skipped.
	 */
	public static boolean tryApplyPiglinArmor(EntityLivingBase entity)
	{
		if (!BNConfig.piglinWearNetherArmor || entity == null || entity.world == null || entity.world.isRemote)
		{
			return false;
		}
		if (!(entity instanceof EntityPiglin) || !((EntityPiglin) entity).isAdult())
		{
			return false;
		}
		Random rand = entity.world.rand;
		int roll = rand.nextInt(100);
		String prefix = roll < 2 ? "flaming_ruby" : (roll < 10 ? "nether_ruby" : (roll < 30 ? "cincinnasite" : null));
		if (prefix == null)
		{
			return false;
		}
		String[] pieces = new String[] { "helmet", "chestplate", "leggings", "boots" };
		for (int i = 0; i < ARMOR_SLOTS.length; i++)
		{
			if (rand.nextFloat() < 0.1F)
			{
				Item item = getItem(prefix + "_" + pieces[i]);
				if (item != null)
				{
					entity.setItemStackToSlot(ARMOR_SLOTS[i], new ItemStack(item));
				}
			}
		}
		return true;
	}

	/**
	 * High-version PiglinBruteMixin: 2/10/30 roll, always wears the matching helmet.
	 */
	public static void applyPiglinBruteArmor(EntityLivingBase entity)
	{
		if (!BNConfig.piglinWearNetherArmor || entity == null || entity.world == null || entity.world.isRemote)
		{
			return;
		}
		if (!(entity instanceof EntityPiglinBrute))
		{
			return;
		}
		Random rand = entity.world.rand;
		int roll = rand.nextInt(100);
		String prefix = roll < 2 ? "flaming_ruby" : (roll < 10 ? "nether_ruby" : (roll < 30 ? "cincinnasite" : null));
		if (prefix == null)
		{
			return;
		}
		Item helmet = getItem(prefix + "_helmet");
		if (helmet != null)
		{
			entity.setItemStackToSlot(EntityEquipmentSlot.HEAD, new ItemStack(helmet));
		}
	}

	private static Item getItem(String path)
	{
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation("betternether", path));
	}

	// ---- Crystal fuel advancement (TileEntityFurnace.update hook) ----

	public static void onFurnaceFuelConsumed(net.minecraft.tileentity.TileEntityFurnace furnace)
	{
		paulevs.betternether.advancements.AdvancementEvents.creditCrystalFuel(furnace);
	}

	// ---- Thin armor client model ----

	public static boolean useThinArmor()
	{
		return BNConfig.thinArmor;
	}

	// ---- BetterNether fog density (client EntityRenderer.setupFog hook) ----

	private static Method applyFogRange;

	public static void applyNetherFogRange(float farPlaneDistance)
	{
		try
		{
			Method method = applyFogRange;
			if (method == null)
			{
				Class<?> cls = Class.forName("paulevs.betternether.client.AmbienceHandler");
				method = cls.getMethod("applyFogRange", float.class);
				applyFogRange = method;
			}
			method.invoke(null, Float.valueOf(farPlaneDistance));
		}
		catch (Throwable ignored)
		{
		}
	}
}
