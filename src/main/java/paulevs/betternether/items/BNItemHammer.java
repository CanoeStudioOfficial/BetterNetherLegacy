package paulevs.betternether.items;

import net.minecraft.item.ItemPickaxe;
import paulevs.betternether.BetterNether;

public class BNItemHammer extends ItemPickaxe
{
	public BNItemHammer(String name, ToolMaterial material)
	{
		super(material);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}
}
