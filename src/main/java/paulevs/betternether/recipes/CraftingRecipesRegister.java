package paulevs.betternether.recipes;

import com.canoestudio.retrofuturecore.smithing.SmithingTemplates;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import paulevs.betternether.blocks.WoodsBlocksRegister;

/**
 * Crafting recipes for ported wood sets and equipment (batch 14).
 */
public class CraftingRecipesRegister
{
	private static int recipeId = 0;

	public static void register()
	{
		registerWoodRecipes();
		registerEquipmentRecipes("cincinnasite_ingot", "cincinnasite");
		registerEquipmentRecipes("nether_ruby", "nether_ruby");
		registerSmithingUpgrades();
		RecipeLoader.register();
	}

	private static void registerSmithingUpgrades()
	{
		Item diamondTemplate = item("cincinnasite_diamond_upgrade_smithing_template");
		Item flamingTemplate = item("flaming_ruby_upgrade_smithing_template");
		if (diamondTemplate != null)
		{
			for (String piece : new String[] { "axe", "pickaxe", "hoe", "shovel", "sword", "spear", "hammer", "excavator" })
			{
				String baseName = "cincinnasite_" + piece;
				String resultName = baseName + "_diamond";
				registerSmithingUpgrade(baseName, resultName, net.minecraft.init.Items.DIAMOND, diamondTemplate);
			}
		}
		if (flamingTemplate != null)
		{
			for (String piece : new String[] { "axe", "pickaxe", "hoe", "shovel", "sword", "spear", "hammer", "excavator" })
			{
				registerSmithingUpgrade("nether_ruby_" + piece, "flaming_ruby_" + piece, net.minecraft.init.Items.BLAZE_POWDER, flamingTemplate);
			}
			for (String piece : new String[] { "helmet", "chestplate", "leggings", "boots" })
			{
				registerSmithingUpgrade("nether_ruby_" + piece, "flaming_ruby_" + piece, net.minecraft.init.Items.BLAZE_POWDER, flamingTemplate);
			}
		}
		Item bowlTemplate = item("bowl_upgrade_smithing_template");
		Item netheriteIngot = retroItem("netherite_ingot", "retrofuturenetherupdate", "retrofuturecore");
		if (bowlTemplate != null && netheriteIngot != null)
		{
			registerSmithingUpgrade("cincinnasite_fire_bowl", "netherite_fire_bowl", netheriteIngot, bowlTemplate);
			registerSmithingUpgrade("cincinnasite_fire_bowl_soul", "netherite_fire_bowl_soul", netheriteIngot, bowlTemplate);
		}
	}

	private static Item retroItem(String name, String... namespaces)
	{
		for (String namespace : namespaces)
		{
			Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace, name));
			if (item != null)
			{
				return item;
			}
		}
		return null;
	}

	private static void registerSmithingUpgrade(String baseName, String resultName, Item material, Item template)
	{
		Item base = item(baseName);
		Item result = item(resultName);
		if (base == null || result == null || material == null || template == null)
		{
			return;
		}
		GameRegistry.addShapelessRecipe(nextId("smithing"), null, new ItemStack(result),
				Ingredient.fromStacks(new ItemStack(base)),
				Ingredient.fromStacks(new ItemStack(material)),
				Ingredient.fromStacks(new ItemStack(template)));
		SmithingTemplates.addTransform(
				Ingredient.fromStacks(new ItemStack(template)),
				Ingredient.fromStacks(new ItemStack(base)),
				Ingredient.fromStacks(new ItemStack(material)),
				new ItemStack(result),
				"betternether");
	}

	private static Item item(String name)
	{
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation("betternether", name));
	}

	private static void registerWoodRecipes()
	{
		for (WoodsBlocksRegister.WoodBundle bundle : WoodsBlocksRegister.WOODS.values())
		{
			if (bundle.planks == null)
			{
				continue;
			}
			ItemStack planks = new ItemStack(bundle.planks);
			if (bundle.log != null)
			{
				GameRegistry.addShapelessRecipe(nextId("planks"), null, new ItemStack(bundle.planks, 4), Ingredient.fromStacks(new ItemStack(bundle.log)));
			}
			if (bundle.stairs != null)
			{
				addShaped(new ItemStack(bundle.stairs, 4), "P  ", "PP ", "PPP", 'P', planks);
			}
			if (bundle.slab != null)
			{
				addShaped(new ItemStack(bundle.slab, 6), "PPP", 'P', planks);
			}
			if (bundle.fence != null)
			{
				addShaped(new ItemStack(bundle.fence, 3), "PSP", "PSP", 'P', planks, 'S', Items.STICK);
			}
			if (bundle.gate != null)
			{
				addShaped(new ItemStack(bundle.gate), "SPS", "SPS", 'P', planks, 'S', Items.STICK);
			}
			if (bundle.door != null)
			{
				addShaped(new ItemStack(bundle.door, 3), "PP", "PP", "PP", 'P', planks);
			}
			if (bundle.trapdoor != null)
			{
				addShaped(new ItemStack(bundle.trapdoor, 2), "PPP", "PPP", 'P', planks);
			}
			if (bundle.plate != null)
			{
				addShaped(new ItemStack(bundle.plate), "PP", 'P', planks);
			}
			if (bundle.button != null)
			{
				GameRegistry.addShapelessRecipe(nextId("button"), null, new ItemStack(bundle.button), Ingredient.fromStacks(planks));
			}
			if (bundle.sign != null)
			{
				addShaped(new ItemStack(bundle.sign, 3), "PPP", "PPP", " S ", 'P', planks, 'S', Items.STICK);
			}
			if (bundle.ladder != null)
			{
				addShaped(new ItemStack(bundle.ladder, 3), "P P", "PPP", "P P", 'P', planks);
			}
			if (bundle.bookshelf != null)
			{
				addShaped(new ItemStack(bundle.bookshelf), "PPP", "BBB", "PPP", 'P', planks, 'B', Items.BOOK);
			}
			if (bundle.craftingTable != null)
			{
				addShaped(new ItemStack(bundle.craftingTable), "PP", "PP", 'P', planks);
			}
		}
	}

	private static void registerEquipmentRecipes(String materialName, String prefix)
	{
		Item material = item(materialName);
		if (material == null)
		{
			return;
		}
		registerToolSet(prefix, material);
		registerArmorSet(prefix, material);
	}

	private static void registerToolSet(String prefix, Item material)
	{
		Item axe = item(prefix + "_axe");
		Item pickaxe = item(prefix + "_pickaxe");
		Item hoe = item(prefix + "_hoe");
		Item shovel = item(prefix + "_shovel");
		Item sword = item(prefix + "_sword");
		Item spear = item(prefix + "_spear");
		Item hammer = item(prefix + "_hammer");
		Item excavator = item(prefix + "_excavator");
		if (axe != null) addShaped(new ItemStack(axe), "MM", "MS", " S", 'M', material, 'S', Items.STICK);
		if (pickaxe != null) addShaped(new ItemStack(pickaxe), "MMM", " S ", " S ", 'M', material, 'S', Items.STICK);
		if (hoe != null) addShaped(new ItemStack(hoe), "MM", " S", " S", 'M', material, 'S', Items.STICK);
		if (shovel != null) addShaped(new ItemStack(shovel), "M", "S", "S", 'M', material, 'S', Items.STICK);
		if (sword != null) addShaped(new ItemStack(sword), "M", "M", "S", 'M', material, 'S', Items.STICK);
		if (spear != null) addShaped(new ItemStack(spear), " M ", " S ", " S ", 'M', material, 'S', Items.STICK);
		if (hammer != null) addShaped(new ItemStack(hammer), "MMM", "MMM", " S ", 'M', material, 'S', Items.STICK);
		if (excavator != null) addShaped(new ItemStack(excavator), "M M", " M ", " S ", 'M', material, 'S', Items.STICK);
	}

	private static void registerArmorSet(String prefix, Item material)
	{
		Item helmet = item(prefix + "_helmet");
		Item chestplate = item(prefix + "_chestplate");
		Item leggings = item(prefix + "_leggings");
		Item boots = item(prefix + "_boots");
		if (helmet != null) addShaped(new ItemStack(helmet), "MMM", "M M", 'M', material);
		if (chestplate != null) addShaped(new ItemStack(chestplate), "M M", "MMM", "MMM", 'M', material);
		if (leggings != null) addShaped(new ItemStack(leggings), "MMM", "M M", "M M", 'M', material);
		if (boots != null) addShaped(new ItemStack(boots), "M M", "M M", 'M', material);
	}

	private static ResourceLocation nextId(String suffix)
	{
		return new ResourceLocation("betternether", "bn_" + suffix + "_" + (recipeId++));
	}

	private static void addShaped(ItemStack result, Object... components)
	{
		GameRegistry.addShapedRecipe(nextId("shaped"), null, result, components);
	}
}
