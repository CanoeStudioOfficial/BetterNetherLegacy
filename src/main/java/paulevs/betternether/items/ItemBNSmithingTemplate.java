package paulevs.betternether.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

/**
 * Smithing template with the high-version SmithingTemplateItem tooltip
 * (Applies to / Ingredients).
 */
public class ItemBNSmithingTemplate extends Item
{
	private final String template;

	public ItemBNSmithingTemplate(String name, String template)
	{
		this.template = template;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn)
	{
		tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("item.smithing_template.applies_to.name"));
		tooltip.add(TextFormatting.BLUE + I18n.translateToLocal("item.smithing_template." + template + ".applies_to.name"));
		tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("item.smithing_template.ingredients.name"));
		tooltip.add(TextFormatting.BLUE + I18n.translateToLocal("item.smithing_template." + template + ".ingredients.name"));
	}
}
