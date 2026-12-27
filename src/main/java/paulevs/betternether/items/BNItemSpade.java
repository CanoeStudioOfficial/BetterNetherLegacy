package paulevs.betternether.items;

import net.minecraft.item.ItemSpade;
import paulevs.betternether.BetterNether;

public class BNItemSpade extends ItemSpade
{
	public BNItemSpade(String name, ToolMaterial material)
	{
		super(material);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}
}
