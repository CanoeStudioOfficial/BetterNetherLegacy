package paulevs.betternether.items;

import com.google.common.collect.Multimap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import paulevs.betternether.BetterNether;
import xy177.farmersfuturedelight.common.item.ItemSpear;

/**
 * Farmer's Future Delight 版本的长矛实现，复用 FFD ItemSpear 的蓄力/突刺机制。
 */
public class BNItemSpearFFD extends ItemSpear implements BNSpearItem
{
	private final ToolMaterial material;

	public BNItemSpearFFD(String name, ToolMaterial material, ItemSpear.Tier tier)
	{
		super(new ResourceLocation(BetterNether.MODID, name), tier);
		this.material = material;
		this.setMaxDamage(material.getMaxUses());
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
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
