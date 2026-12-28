package paulevs.betternether.items;

import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemArmor;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.util.EnumHelper;

public final class BNArmorMaterials
{
	public static final ItemArmor.ArmorMaterial CINCINNASITE = add("CINCINNASITE", 16, new int[] { 3, 5, 6, 3 }, 20, SoundEvents.ITEM_ARMOR_EQUIP_GOLD, 1.0F);
	public static final ItemArmor.ArmorMaterial NETHER_RUBY = add("NETHER_RUBY", 36, new int[] { 3, 5, 7, 3 }, 25, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 1.4F);
	public static final ItemArmor.ArmorMaterial FLAMING_RUBY = add("FLAMING_RUBY", 42, new int[] { 3, 6, 8, 3 }, 30, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 2.6F);

	private BNArmorMaterials() {}

	public static float getKnockbackResistance(ItemArmor.ArmorMaterial material)
	{
		if (material == CINCINNASITE)
		{
			return 0.05F;
		}
		if (material == NETHER_RUBY)
		{
			return 0.2F;
		}
		if (material == FLAMING_RUBY)
		{
			return 0.3F;
		}
		return 0.0F;
	}

	private static ItemArmor.ArmorMaterial add(String name, int durabilityFactor, int[] defense, int enchantability, SoundEvent sound, float toughness)
	{
		try
		{
			ItemArmor.ArmorMaterial material = EnumHelper.addEnum(
					ItemArmor.ArmorMaterial.class,
					name,
					new Class[] { int.class, int[].class, int.class, SoundEvent.class, float.class },
					durabilityFactor,
					defense,
					enchantability,
					sound,
					toughness);
			if (material != null)
			{
				return material;
			}
		}
		catch (Throwable ignored)
		{
		}
		return durabilityFactor >= 30 ? ItemArmor.ArmorMaterial.DIAMOND : ItemArmor.ArmorMaterial.IRON;
	}
}
