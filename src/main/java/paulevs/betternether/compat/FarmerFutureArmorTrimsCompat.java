package paulevs.betternether.compat;

import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.items.EquipmentRegister;
import xy177.farmersfuturedelight.api.ArmorTrims;

/**
 * Farmer's Future Delight 护甲纹饰兼容入口：把 BN 护甲注册到 FFD ArmorTrims。
 */
public final class FarmerFutureArmorTrimsCompat
{
	private FarmerFutureArmorTrimsCompat() {}

	public static void register()
	{
		List<Item> armorItems = EquipmentRegister.getArmorItems();
		for (Item item : armorItems)
		{
			if (!(item instanceof ItemArmor))
			{
				continue;
			}
			ItemArmor armor = (ItemArmor) item;
			String path = armor.getRegistryName() == null ? "netherite" : armor.getRegistryName().getPath();
			String materialName = path.endsWith("_helmet") ? path.substring(0, path.length() - "_helmet".length())
					: path.endsWith("_chestplate") ? path.substring(0, path.length() - "_chestplate".length())
					: path.endsWith("_leggings") ? path.substring(0, path.length() - "_leggings".length())
					: path.endsWith("_boots") ? path.substring(0, path.length() - "_boots".length())
					: path;
			ArmorTrims.registerArmor(armor, armor.armorType, new ResourceLocation("betternether", materialName));
		}
	}
}
