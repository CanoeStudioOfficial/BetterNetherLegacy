package paulevs.betternether.enchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;

public class ObsidianBreaker extends Enchantment
{
	public ObsidianBreaker()
	{
		super(Rarity.COMMON, EnumEnchantmentType.DIGGER, new EntityEquipmentSlot[] { EntityEquipmentSlot.MAINHAND, EntityEquipmentSlot.OFFHAND });
		this.setName("obsidian_breaker");
		this.setRegistryName("obsidian_breaker");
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
		return 5;
	}

	@Override
	public boolean canApply(ItemStack stack)
	{
		return stack.getItem() instanceof ItemTool
				|| stack.getItem() instanceof ItemHoe
				|| stack.getItem() instanceof ItemShears
				|| super.canApply(stack);
	}
}
