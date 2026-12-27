package paulevs.betternether.items;

import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import paulevs.betternether.BetterNether;

public class BNItemArmor extends ItemArmor
{
	public BNItemArmor(String name, ArmorMaterial material, int renderIndex, EntityEquipmentSlot slot)
	{
		super(material, renderIndex, slot);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type)
	{
		String path = this.getRegistryName() == null ? "" : this.getRegistryName().getPath();
		String prefix = path.replace("_helmet", "").replace("_chestplate", "").replace("_leggings", "").replace("_boots", "");
		return "betternether:textures/models/armor/" + prefix + "_layer_" + (slot == EntityEquipmentSlot.LEGS ? "2" : "1") + ".png";
	}
}
