package paulevs.betternether.items;

import net.minecraft.item.ItemShears;
import paulevs.betternether.BetterNether;

public class BNItemShears extends ItemShears
{
	public BNItemShears(String name)
	{
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setMaxDamage(384);
	}
}
