package paulevs.betternether.items;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BNItemPickaxe extends ItemPickaxe
{
	public BNItemPickaxe(String name, ToolMaterial material)
	{
		super(material);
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
