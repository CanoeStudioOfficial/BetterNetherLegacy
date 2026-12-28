package paulevs.betternether.items;

import java.util.UUID;

import com.google.common.collect.Multimap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BNItemArmor extends ItemArmor
{
	private final ArmorMaterial armorMaterial;
	private static final UUID[] TOUGHNESS_UUIDS = new UUID[] {
			UUID.fromString("8b3c1e6a-0b1f-4a15-9d2e-2f8e1c4a0001"),
			UUID.fromString("8b3c1e6a-0b1f-4a15-9d2e-2f8e1c4a0002"),
			UUID.fromString("8b3c1e6a-0b1f-4a15-9d2e-2f8e1c4a0003"),
			UUID.fromString("8b3c1e6a-0b1f-4a15-9d2e-2f8e1c4a0004")
	};
	private static final UUID[] KNOCKBACK_UUIDS = new UUID[] {
			UUID.fromString("8b3c1e6a-0b1f-4a15-9d2e-2f8e1c4a0011"),
			UUID.fromString("8b3c1e6a-0b1f-4a15-9d2e-2f8e1c4a0012"),
			UUID.fromString("8b3c1e6a-0b1f-4a15-9d2e-2f8e1c4a0013"),
			UUID.fromString("8b3c1e6a-0b1f-4a15-9d2e-2f8e1c4a0014")
	};

	public BNItemArmor(String name, ArmorMaterial material, int renderIndex, EntityEquipmentSlot slot)
	{
		super(material, renderIndex, slot);
		this.armorMaterial = material;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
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

	@Override
	public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack)
	{
		Multimap<String, AttributeModifier> modifiers = super.getAttributeModifiers(slot, stack);
		if (slot == this.armorType)
		{
			float toughness = this.armorMaterial.getToughness();
			if (toughness > 0.0F)
			{
				modifiers.put(
						SharedMonsterAttributes.ARMOR_TOUGHNESS.getName(),
						new AttributeModifier(TOUGHNESS_UUIDS[slot.getIndex()], "Armor toughness", toughness, 0));
			}
			float knockback = BNArmorMaterials.getKnockbackResistance(this.armorMaterial);
			if (knockback > 0.0F)
			{
				modifiers.put(
						SharedMonsterAttributes.KNOCKBACK_RESISTANCE.getName(),
						new AttributeModifier(KNOCKBACK_UUIDS[slot.getIndex()], "Armor knockback resistance", knockback, 0));
			}
		}
		return modifiers;
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type)
	{
		String path = this.getRegistryName() == null ? "" : this.getRegistryName().getPath();
		String prefix = path.replace("_helmet", "").replace("_chestplate", "").replace("_leggings", "").replace("_boots", "");
		return "betternether:textures/models/armor/" + prefix + "_layer_" + (slot == EntityEquipmentSlot.LEGS ? "2" : "1") + ".png";
	}
}
