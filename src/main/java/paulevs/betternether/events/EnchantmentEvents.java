package paulevs.betternether.events;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockObsidian;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import paulevs.betternether.BetterNether;
import paulevs.betternether.enchantments.EnchantmentsRegister;

@Mod.EventBusSubscriber(modid = BetterNether.MODID)
public class EnchantmentEvents
{
	@SubscribeEvent
	public static void onBreakSpeed(PlayerEvent.BreakSpeed event)
	{
		ItemStack stack = event.getEntityPlayer().getHeldItemMainhand();
		int level = EnchantmentHelper.getEnchantmentLevel(EnchantmentsRegister.OBSIDIAN_BREAKER, stack);
		if (level > 0 && isObsidian(event.getState().getBlock()))
		{
			float multiplier = level <= 3 ? 1.0F + level * 6.0F : 1.0F + level * level + 9.0F;
			event.setNewSpeed(event.getOriginalSpeed() * multiplier);
		}
	}

	@SubscribeEvent
	public static void onHarvestDrops(BlockEvent.HarvestDropsEvent event)
	{
		if (event.getHarvester() == null || event.isSilkTouching())
		{
			return;
		}
		ItemStack tool = event.getHarvester().getHeldItemMainhand();
		int level = EnchantmentHelper.getEnchantmentLevel(EnchantmentsRegister.RUBY_FIRE, tool);
		if (level <= 0 || isObsidian(event.getState().getBlock()))
		{
			return;
		}

		List<ItemStack> drops = event.getDrops();
		List<ItemStack> converted = new ArrayList<ItemStack>();
		boolean didConvert = false;
		float xp = 0.0F;

		for (ItemStack drop : drops)
		{
			if (drop.isEmpty())
			{
				continue;
			}
			ItemStack smelted = FurnaceRecipes.instance().getSmeltingResult(drop);
			if (!smelted.isEmpty())
			{
				didConvert = true;
				xp += FurnaceRecipes.instance().getSmeltingExperience(drop) * drop.getCount();
				ItemStack result = smelted.copy();
				result.setCount(smelted.getCount() * drop.getCount());
				converted.add(result);
			}
			else
			{
				converted.add(drop);
			}
		}

		Block block = event.getState().getBlock();
		if (!didConvert && !drops.isEmpty() && isOre(block))
		{
			ItemStack blockStack = new ItemStack(Item.getItemFromBlock(block));
			ItemStack smelted = FurnaceRecipes.instance().getSmeltingResult(blockStack);
			if (!smelted.isEmpty() && !containsItem(drops, smelted.getItem()))
			{
				didConvert = true;
				xp = FurnaceRecipes.instance().getSmeltingExperience(blockStack);
				converted.clear();
				converted.add(smelted.copy());
			}
		}

		if (didConvert)
		{
			event.getDrops().clear();
			event.getDrops().addAll(converted);
			if (xp > 0.0F)
			{
				int amount = (int) xp;
				if (event.getWorld().rand.nextFloat() < xp - amount)
				{
					amount++;
				}
				BlockPos pos = event.getPos();
				while (amount > 0)
				{
					int split = EntityXPOrb.getXPSplit(amount);
					amount -= split;
					event.getWorld().spawnEntity(new EntityXPOrb(event.getWorld(), pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, split));
				}
			}
		}
	}

	private static final ThreadLocal<Boolean> RUBY_FIRE_ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

	@SubscribeEvent
	public static void onLivingHurt(LivingHurtEvent event)
	{
		if (RUBY_FIRE_ACTIVE.get())
		{
			return;
		}
		Entity trueSource = event.getSource().getTrueSource();
		if (!(trueSource instanceof EntityLivingBase))
		{
			return;
		}
		EntityLivingBase attacker = (EntityLivingBase) trueSource;
		EntityLivingBase victim = event.getEntityLiving();
		if (victim == null)
		{
			return;
		}

		ItemStack tool = attacker.getHeldItemMainhand();
		int level = EnchantmentHelper.getEnchantmentLevel(EnchantmentsRegister.RUBY_FIRE, tool);
		if (level > 0 && attacker.world.rand.nextFloat() < 0.5F * level)
		{
			float extra = applyRubyFireStatus(victim, attacker, level, tool, true);
			event.setAmount(event.getAmount() + extra);
		}

		for (ItemStack armor : victim.getArmorInventoryList())
		{
			int armorLevel = EnchantmentHelper.getEnchantmentLevel(EnchantmentsRegister.RUBY_FIRE, armor);
			if (armorLevel > 0 && victim.world.rand.nextFloat() < 0.5F * armorLevel)
			{
				RUBY_FIRE_ACTIVE.set(Boolean.TRUE);
				try
				{
					float extra = applyRubyFireStatus(attacker, victim, armorLevel, armor, false);
					attacker.attackEntityFrom(DamageSource.causeIndirectMagicDamage(victim, victim), extra);
				}
				finally
				{
					RUBY_FIRE_ACTIVE.set(Boolean.FALSE);
				}
			}
		}
	}

	private static float applyRubyFireStatus(EntityLivingBase target, EntityLivingBase source, int level, ItemStack enchanted, boolean damageTool)
	{
		if (target == null || source == null || target == source)
		{
			return 0.0F;
		}
		float extra = 2.0F + target.world.rand.nextInt(6);
		target.setFire(5);

		double dx = target.posX - source.posX;
		double dz = target.posZ - source.posZ;
		double length = Math.sqrt(dx * dx + dz * dz);
		if (length > 0.0001D)
		{
			dx /= length;
			dz /= length;
		}
		target.knockBack(source, 1.0F + (level - 1) * 2.0F, dx, dz);
		double impulse = 0.6D + 0.3D * (level - 1);
		target.motionX += dx * impulse;
		target.motionZ += dz * impulse;
		target.velocityChanged = true;

		if (damageTool && !enchanted.isEmpty() && enchanted.isItemStackDamageable())
		{
			if (!(source instanceof EntityPlayer && ((EntityPlayer) source).isCreative()))
			{
				enchanted.damageItem(1, source);
			}
		}
		return extra;
	}

	private static boolean isObsidian(Block block)
	{
		if (block instanceof BlockObsidian)
		{
			return true;
		}
		ResourceLocation name = block.getRegistryName();
		return name != null && name.getPath().contains("obsidian");
	}

	private static boolean isOre(Block block)
	{
		ResourceLocation name = block.getRegistryName();
		if (name != null && name.getPath().contains("_ore"))
		{
			return true;
		}
		int[] ids = OreDictionary.getOreIDs(new ItemStack(Item.getItemFromBlock(block)));
		for (int id : ids)
		{
			if (OreDictionary.getOreName(id).startsWith("ore"))
			{
				return true;
			}
		}
		return false;
	}

	private static boolean containsItem(List<ItemStack> stacks, Item item)
	{
		for (ItemStack stack : stacks)
		{
			if (stack.getItem() == item)
			{
				return true;
			}
		}
		return false;
	}
}
