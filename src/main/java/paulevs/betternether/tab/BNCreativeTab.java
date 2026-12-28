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
		Comparator<? super ItemStack> comparator = new ItemComparator();
		itemList.sort(comparator);
	}

	class ItemComparator implements Comparator<ItemStack>
	{
		@Override
		public int compare(ItemStack stack1, ItemStack stack2)
		{
			return stack1.getTranslationKey().compareTo(stack2.getTranslationKey());
		}
	}
}
