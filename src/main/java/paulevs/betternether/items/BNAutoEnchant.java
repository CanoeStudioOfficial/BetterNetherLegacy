package paulevs.betternether.items;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.enchantments.EnchantmentsRegister;

public final class BNAutoEnchant
{
	private static final String TAG = "bn_auto_enchanted";

	private BNAutoEnchant() {}

	public static void apply(ItemStack stack)
	{
		if (stack.isEmpty())
		{
			return;
		}
		NBTTagCompound tag = stack.getTagCompound();
		if (tag != null && tag.getBoolean(TAG))
		{
			return;
		}
		Item item = stack.getItem();
		ResourceLocation name = item.getRegistryName();
		if (name == null || !"betternether".equals(name.getNamespace()))
		{
			return;
		}
		String path = name.getPath();
		if (path.startsWith("flaming_ruby_"))
		{
			add(stack, EnchantmentsRegister.RUBY_FIRE, 1);
			if (path.endsWith("_pickaxe"))
			{
				add(stack, Enchantments.MENDING, 1);
				add(stack, EnchantmentsRegister.OBSIDIAN_BREAKER, 3);
			}
		}
		else if (path.equals("nether_ruby_pickaxe"))
		{
			add(stack, EnchantmentsRegister.OBSIDIAN_BREAKER, 1);
		}
		else if (path.equals("cincinnasite_pickaxe_diamond"))
		{
			add(stack, EnchantmentsRegister.OBSIDIAN_BREAKER, 2);
		}
		if (tag == null)
		{
			tag = new NBTTagCompound();
			stack.setTagCompound(tag);
		}
		tag.setBoolean(TAG, true);
	}

	private static void add(ItemStack stack, Enchantment enchantment, int level)
	{
		if (enchantment != null && EnchantmentHelper.getEnchantmentLevel(enchantment, stack) < level)
		{
			stack.addEnchantment(enchantment, level);
		}
	}
}
