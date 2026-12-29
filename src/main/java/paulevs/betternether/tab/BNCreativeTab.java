package paulevs.betternether.tab;

import java.util.Comparator;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class BNCreativeTab extends CreativeTabs
{
	private final String iconName;

	public BNCreativeTab(String label, String iconName)
	{
		super(label);
		this.iconName = iconName;
	}

	@Override
	public ItemStack createIcon()
	{
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("betternether", this.iconName));
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	@Override
	public void displayAllRelevantItems(NonNullList<ItemStack> itemList)
	{
		for (Item item : ForgeRegistries.ITEMS)
		{
			if (item.getCreativeTab() == this)
			{
				item.getSubItems(this, itemList);
			}
		}
		itemList.sort(new ItemComparator(this));
	}

	static class ItemComparator implements Comparator<ItemStack>
	{
		private final CreativeTabs tab;

		ItemComparator(CreativeTabs tab)
		{
			this.tab = tab;
		}

		@Override
		public int compare(ItemStack stack1, ItemStack stack2)
		{
			int rank1 = categoryRank(stack1, tab);
			int rank2 = categoryRank(stack2, tab);
			if (rank1 != rank2)
			{
				return Integer.compare(rank1, rank2);
			}
			return stack1.getTranslationKey().compareTo(stack2.getTranslationKey());
		}

		private static int categoryRank(ItemStack stack, CreativeTabs tab)
		{
			if (tab == null || !"items".equals(tab.getTabLabel()))
			{
				return 0;
			}
			Item item = stack.getItem();
			ResourceLocation id = item.getRegistryName();
			String path = id == null ? "" : id.getPath();
			if (path.endsWith("_boat") || path.endsWith("_raft") || path.endsWith("_chest_boat") || path.endsWith("_chest_raft"))
			{
				return 1;
			}
			if (path.contains("upgrade_smithing_template"))
			{
				return 2;
			}
			if (path.contains("medicine") || path.contains("bowl") || path.contains("cooked") || path.contains("apple") || path.contains("leaf"))
			{
				return 3;
			}
			if (path.contains("music_disc") || path.contains("record"))
			{
				return 4;
			}
			if (path.contains("spawn_egg"))
			{
				return 5;
			}
			if (path.endsWith("_pickaxe") || path.endsWith("_axe") || path.endsWith("_shovel")
					|| path.endsWith("_hoe") || path.endsWith("_sword") || path.endsWith("_spear")
					|| path.endsWith("_hammer") || path.endsWith("_excavator") || path.endsWith("_shears")
					|| path.endsWith("_helmet") || path.endsWith("_chestplate")
					|| path.endsWith("_leggings") || path.endsWith("_boots")
					|| path.endsWith("_bow") || path.endsWith("_arrow") || path.endsWith("_shield"))
			{
				return 0;
			}
			return 6;
		}
	}
}
