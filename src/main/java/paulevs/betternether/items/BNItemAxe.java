package paulevs.betternether.items;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BNItemAxe extends ItemAxe
{
	public BNItemAxe(String name, ToolMaterial material)
	{
		// 1.12's single-argument ItemAxe constructor indexes fixed vanilla ordinal arrays,
		// so custom EnumHelper ToolMaterial constants with ordinal >= 5 would throw.
		super(material, 6.0F + material.getAttackDamage(), -3.0F);
		this.setTranslationKey(name);
		this.setRegistryName(name);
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
}
