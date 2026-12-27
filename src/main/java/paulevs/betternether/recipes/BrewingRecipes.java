package paulevs.betternether.recipes;

import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * High-version BetterNether brewing recipes:
 * - glass bottle + barrel cactus -> water bottle
 * - awkward potion + hook mushroom -> healing potion
 */
public class BrewingRecipes
{
	public static void register()
	{
		Item barrelCactus = ForgeRegistries.ITEMS.getValue(new ResourceLocation("betternether", "barrel_cactus"));
		if (barrelCactus != null && barrelCactus != Items.AIR)
		{
			BrewingRecipeRegistry.addRecipe(new BrewingRecipe(
					new ItemStack(Items.GLASS_BOTTLE),
					new ItemStack(barrelCactus),
					PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.WATER)));
		}

		Item hookMushroom = ForgeRegistries.ITEMS.getValue(new ResourceLocation("betternether", "hook_mushroom"));
		if (hookMushroom != null && hookMushroom != Items.AIR)
		{
			BrewingRecipeRegistry.addRecipe(new BrewingRecipe(
					PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.AWKWARD),
					new ItemStack(hookMushroom),
					PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.HEALING)));
		}
	}
}
