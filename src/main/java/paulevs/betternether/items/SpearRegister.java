package paulevs.betternether.items;

import com.canoestudio.retrofuturecore.api.SpearItem;
import com.canoestudio.retrofuturetrickytrials.spear.ItemSpear;
import com.canoestudio.retrofuturetrickytrials.spear.SpearTier;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.BetterNether;
import paulevs.betternether.compat.ModernCompat;

/**
 * Registers BetterNether spears through RetroFuture's public SpearItem API.
 * This class is only loaded on the RetroFuture provider path.
 */
public final class SpearRegister
{
	private static final Class<?>[] TIER_PARAM_TYPES = new Class<?>[] {
			String.class, int.class, float.class, int.class, float.class, float.class,
			float.class, float.class, float.class, float.class, float.class, float.class, float.class
	};

	private static final SpearTier CINCINNASITE = addTier("BN_CINCINNASITE", "cincinnasite_spear",
			512, 2.5F, 16, 0.95F, 0.95F, 0.6F, 2.5F, 8.0F, 6.75F, 5.1F, 11.25F, 4.6F, SpearTier.IRON);
	private static final SpearTier CINCINNASITE_DIAMOND = addTier("BN_CINCINNASITE_DIAMOND", "cincinnasite_spear_diamond",
			2061, 3.7F, 14, 1.05F, 1.075F, 0.5F, 3.0F, 7.5F, 6.5F, 5.1F, 10.0F, 4.6F, SpearTier.DIAMOND);
	private static final SpearTier NETHER_RUBY = addTier("BN_NETHER_RUBY", "nether_ruby_spear",
			2561, 3.1F, 18, 1.05F, 1.075F, 0.5F, 3.0F, 7.5F, 6.5F, 5.1F, 10.0F, 4.6F, SpearTier.DIAMOND);
	private static final SpearTier FLAMING_RUBY = addTier("BN_FLAMING_RUBY", "flaming_ruby_spear",
			2861, 6.0F, 32, 1.15F, 1.2F, 0.4F, 2.5F, 7.0F, 5.5F, 5.1F, 8.75F, 4.6F, SpearTier.NETHERITE);

	private static boolean autoEnchantRegistered;

	private SpearRegister() {}

	public static void registerSpears()
	{
		RegistryEvent.Register<Item> event = ModernCompat.registerEvent(ForgeRegistries.ITEMS);
		registerSpear(event, "cincinnasite_spear", CINCINNASITE, BNToolMaterials.CINCINNASITE);
		registerSpear(event, "cincinnasite_spear_diamond", CINCINNASITE_DIAMOND, BNToolMaterials.CINCINNASITE_DIAMOND);
		registerSpear(event, "nether_ruby_spear", NETHER_RUBY, BNToolMaterials.NETHER_RUBY);
		registerSpear(event, "flaming_ruby_spear", FLAMING_RUBY, BNToolMaterials.FLAMING_RUBY);
		if (!autoEnchantRegistered)
		{
			autoEnchantRegistered = true;
			MinecraftForge.EVENT_BUS.register(AutoEnchant.class);
		}
	}

	private static void registerSpear(RegistryEvent.Register<Item> event, String name, SpearTier tier, Item.ToolMaterial material)
	{
		ItemSpear spear = SpearItem.register(event, new ResourceLocation(BetterNether.MODID, name), tier,
				() -> material.getRepairItemStack().getItem());
		if (spear != null)
		{
			spear.setTranslationKey(name);
			spear.setCreativeTab(BetterNether.BN_TAB);
		}
	}

	private static SpearTier addTier(String enumName, String itemName, int durability, float damageBonus,
			int enchantability, float swingSeconds, float damageMultiplier, float delaySeconds,
			float dismountSeconds, float dismountSpeed, float knockbackSeconds, float knockbackSpeed,
			float damageSeconds, float damageRelativeSpeed, SpearTier fallback)
	{
		try
		{
			SpearTier tier = EnumHelper.addEnum(SpearTier.class, enumName, TIER_PARAM_TYPES,
					itemName, durability, damageBonus, enchantability, swingSeconds, damageMultiplier,
					delaySeconds, dismountSeconds, dismountSpeed, knockbackSeconds, knockbackSpeed,
					damageSeconds, damageRelativeSpeed);
			if (tier != null)
			{
				return tier;
			}
		}
		catch (Throwable ignored)
		{
		}
		return fallback;
	}

	/** Keeps BN's automatic flaming-ruby enchant behavior for API-created spears. */
	public static final class AutoEnchant
	{
		@SubscribeEvent
		public static void onCrafted(PlayerEvent.ItemCraftedEvent event)
		{
			BNAutoEnchant.apply(event.crafting);
		}

		@SubscribeEvent
		public static void onPlayerTick(TickEvent.PlayerTickEvent event)
		{
			if (event.phase != TickEvent.Phase.END || event.player.world.isRemote || (event.player.ticksExisted & 15) != 0)
			{
				return;
			}
			apply(event.player.inventory.mainInventory);
			ItemStack offhand = event.player.getHeldItemOffhand();
			if (isBnSpear(offhand))
			{
				BNAutoEnchant.apply(offhand);
			}
		}

		private static void apply(NonNullList<ItemStack> stacks)
		{
			for (ItemStack stack : stacks)
			{
				if (isBnSpear(stack))
				{
					BNAutoEnchant.apply(stack);
				}
			}
		}

		private static boolean isBnSpear(ItemStack stack)
		{
			if (stack == null || stack.isEmpty() || stack.getItem().getRegistryName() == null)
			{
				return false;
			}
			ResourceLocation id = stack.getItem().getRegistryName();
			return "betternether".equals(id.getNamespace()) && SpearItem.isSpear(stack);
		}
	}
}
