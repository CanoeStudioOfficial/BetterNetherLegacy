package paulevs.betternether.items;

import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvent;
import paulevs.betternether.BetterNether;

public class BNItemRecord extends ItemRecord
{
	public BNItemRecord(String name, SoundEvent sound)
	{
		super(name, sound);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	@Override
	public EnumRarity getRarity(ItemStack stack)
	{
		return EnumRarity.UNCOMMON;
	}
}
