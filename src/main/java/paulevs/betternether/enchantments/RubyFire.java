package paulevs.betternether.enchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;

public class RubyFire extends Enchantment
{
	public RubyFire()
	{
		super(Rarity.COMMON, EnumEnchantmentType.ALL, new EntityEquipmentSlot[] {
				EntityEquipmentSlot.MAINHAND, EntityEquipmentSlot.OFFHAND, EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
		});
		this.setName("ruby_fire");
		this.setRegistryName("ruby_fire");
	}

	@Override
	public int getMinEnchantability(int enchantmentLevel)
	{
		return 20 + (enchantmentLevel - 1) * 20;
	}

	@Override
	public int getMaxEnchantability(int enchantmentLevel)
	{
		return 120 + (enchantmentLevel - 1) * 20;
	}

	@Override
	public int getMaxLevel()
	{
		return 1;
	}

	@Override
	public boolean canApply(ItemStack stack)
	{
		return stack.getItem().getRegistryName() != null
				&& "betternether".equals(stack.getItem().getRegistryName().getNamespace())
				&& stack.getItem().getRegistryName().getPath().startsWith("flaming_ruby_");
	}

	@Override
	public boolean isAllowedOnBooks()
	{
		return false;
	}
}
