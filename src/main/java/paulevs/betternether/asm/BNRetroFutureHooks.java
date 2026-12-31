package paulevs.betternether.asm;

import java.util.Random;

import com.canoestudio.retrofuturecore.structure.TemplateBlock;
import com.canoestudio.retrofuturecore.structure.TemplateProcessor;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.config.BNConfig;
import paulevs.betternether.items.BNItemArmor;

/**
 * RetroFuture-only ASM hooks. This class is only loaded when a RetroFuture target
 * class is transformed/invoked, so RetroFuture remains an optional dependency.
 */
public final class BNRetroFutureHooks
{
	private static final EntityEquipmentSlot[] ARMOR_SLOTS = new EntityEquipmentSlot[] {
			EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
	};

	private BNRetroFutureHooks()
	{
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

	public static boolean tryApplyPiglinArmor(EntityLivingBase entity)
	{
		if (!BNConfig.piglinWearNetherArmor || entity == null || entity.world == null || entity.world.isRemote)
		{
			return false;
		}
		if (!isInstanceOf(entity, "com.canoestudio.retrofuturenetherupdate.piglin.EntityPiglin") || !isAdult(entity))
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

	public static void applyPiglinBruteArmor(EntityLivingBase entity)
	{
		if (!BNConfig.piglinWearNetherArmor || entity == null || entity.world == null || entity.world.isRemote)
		{
			return;
		}
		if (!isInstanceOf(entity, "com.canoestudio.retrofuturenetherupdate.piglin.EntityPiglinBrute"))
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

	private static boolean isInstanceOf(Object value, String className)
	{
		if (value == null)
		{
			return false;
		}
		Class<?> type = value.getClass();
		while (type != null)
		{
			if (className.equals(type.getName()))
			{
				return true;
			}
			type = type.getSuperclass();
		}
		return false;
	}

	private static boolean isAdult(EntityLivingBase entity)
	{
		try
		{
			java.lang.reflect.Method method = entity.getClass().getMethod("isAdult");
			Object result = method.invoke(entity);
			return Boolean.TRUE.equals(result);
		}
		catch (Throwable ignored)
		{
			return !entity.isChild();
		}
	}
}
