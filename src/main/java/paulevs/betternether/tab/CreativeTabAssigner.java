package paulevs.betternether.tab;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.BetterNether;

/**
 * Splits all BetterNether items into the high-version nature / terrain / equipment creative tabs.
 */
public final class CreativeTabAssigner
{
	public static void assign()
	{
		for (Item item : ForgeRegistries.ITEMS)
		{
			ResourceLocation id = item.getRegistryName();
			if (id == null || !"betternether".equals(id.getNamespace()))
			{
				continue;
			}
			String path = id.getPath();
			CreativeTabs target = BetterNether.BN_TAB;
			boolean blockItem = item instanceof ItemBlock;
			if (!blockItem && isEquipment(path))
			{
				target = BetterNether.BN_TAB_EQUIPMENT;
			}
			else if (blockItem && isTerrain(path))
			{
				target = BetterNether.BN_TAB_TERRAIN;
			}
			item.setCreativeTab(target);
		}
	}

	private static boolean isEquipment(String path)
	{
		return path.contains("pickaxe") || path.contains("axe") || path.contains("shovel")
				|| path.contains("sword") || path.contains("hoe") || path.contains("helmet")
				|| path.contains("chestplate") || path.contains("leggings") || path.contains("boots")
				|| path.contains("bow") || path.contains("arrow") || path.contains("record")
				|| path.contains("disc") || path.contains("boat") || path.contains("armor")
				|| path.contains("trim") || path.contains("shield");
	}

	private static boolean isTerrain(String path)
	{
		return path.contains("planks") || path.contains("log") || path.contains("bark")
				|| path.contains("stairs") || path.contains("slab") || path.contains("fence")
				|| path.contains("gate") || path.contains("wall") || path.contains("roof")
				|| path.contains("quartz") || path.contains("glass") || path.contains("brick")
				|| path.contains("basalt") || path.contains("obsidian") || path.contains("sandstone")
				|| path.contains("ore") || path.contains("block") || path.contains("chest")
				|| path.contains("barrel") || path.contains("composter") || path.contains("crafting")
				|| path.contains("furnace") || path.contains("anvil") || path.contains("lantern")
				|| path.contains("statue") || path.contains("portal") || path.contains("pillar");
	}
}
