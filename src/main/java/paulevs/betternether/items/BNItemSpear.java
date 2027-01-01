package paulevs.betternether.items;

import com.canoestudio.retrofuturetrickytrials.spear.ItemSpear;
import com.canoestudio.retrofuturetrickytrials.spear.SpearTier;
import com.google.common.collect.Multimap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.OreDictionary;
import paulevs.betternether.BetterNether;

public class BNItemSpear extends ItemSpear implements BNSpearItem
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

	private final ToolMaterial material;

	public BNItemSpear(String name, ToolMaterial material)
	{
		super(tierFor(material), () -> material.getRepairItemStack().getItem());
		this.material = material;
		this.setMaxDamage(material.getMaxUses());
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	private static SpearTier tierFor(ToolMaterial material)
	{
		if (material == BNToolMaterials.CINCINNASITE)
		{
			return CINCINNASITE;
		}
		if (material == BNToolMaterials.CINCINNASITE_DIAMOND)
		{
			return CINCINNASITE_DIAMOND;
		}
		if (material == BNToolMaterials.NETHER_RUBY)
		{
			return NETHER_RUBY;
		}
		if (material == BNToolMaterials.FLAMING_RUBY)
		{
			return FLAMING_RUBY;
		}
		return SpearTier.IRON;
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

	@Override
	public int getItemEnchantability()
	{
		return material.getEnchantability();
	}

	@Override
	public boolean getIsRepairable(ItemStack toRepair, ItemStack with)
	{
		ItemStack repair = material.getRepairItemStack();
		return !repair.isEmpty() && OreDictionary.itemMatches(repair, with, false);
	}

	@Override
	public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack)
	{
		Multimap<String, AttributeModifier> modifiers = super.getAttributeModifiers(slot, stack);
		if (slot == EntityEquipmentSlot.MAINHAND)
		{
			modifiers.removeAll(SharedMonsterAttributes.ATTACK_DAMAGE.getName());
			modifiers.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
					new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", (double) material.getAttackDamage(), 0));
		}
		return modifiers;
	}

	@Override
	public void onCreated(ItemStack stack, World worldIn, EntityPlayer playerIn)
	{
		BNAutoEnchant.apply(stack);
	}

	@Override
	public void onUpdate(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected)
	{
		BNAutoEnchant.apply(stack);
	}
}
