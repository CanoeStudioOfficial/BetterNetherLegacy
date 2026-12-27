package paulevs.betternether.items;

import net.minecraft.item.ItemHoe;
import paulevs.betternether.BetterNether;

public class BNItemHoe extends ItemHoe
{
	public BNItemHoe(String name, ToolMaterial material)
	{
		super(material);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}
}
