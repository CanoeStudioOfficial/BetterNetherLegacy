package paulevs.betternether.items;

import net.minecraft.item.ItemFood;
import paulevs.betternether.BetterNether;

public class BNItemFood extends ItemFood
{
	public BNItemFood(String name, int amount, float saturation, boolean wolfFood)
	{
		super(amount, saturation, wolfFood);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}
}
