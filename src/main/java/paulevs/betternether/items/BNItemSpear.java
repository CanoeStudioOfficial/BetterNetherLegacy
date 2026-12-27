package paulevs.betternether.items;

import net.minecraft.item.ItemSword;
import paulevs.betternether.BetterNether;

public class BNItemSpear extends ItemSword
{
	public BNItemSpear(String name, ToolMaterial material)
	{
		super(material);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}
}
