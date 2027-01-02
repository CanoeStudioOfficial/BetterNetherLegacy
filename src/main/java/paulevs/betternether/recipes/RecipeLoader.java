package paulevs.betternether.recipes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import paulevs.betternether.compat.ModernCompat;

/**
 * Data-driven loader for the BetterNether 26.3 recipe tree.
 * The high-version JSON files are converted to a compact 1.12.2-friendly table in
 * assets/betternether/port_recipes.json; RetroFuture items are resolved by candidate namespace
 * so blocks that move between RetroFuture backports still work.
 */
public class RecipeLoader
{
	private static final Logger LOGGER = LogManager.getLogger("BetterNether");
	private static final Set<String> SIGNATURES = new HashSet<>();
	private static boolean oreDictionaryRegistered;

	public static void register()
	{
		registerOreDictionary();
		seedSignatures();
		int added = 0;
		int skipped = 0;
		try (InputStream stream = RecipeLoader.class.getResourceAsStream("/assets/betternether/port_recipes.json"))
		{
			if (stream == null)
			{
				LOGGER.warn("port_recipes.json not found, skipping high-version recipe loader");
				return;
			}
			JsonObject root = new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
			JsonArray recipes = root.getAsJsonArray("recipes");
			for (JsonElement element : recipes)
			{
				try
				{
					if (registerRecipe(element.getAsJsonObject()))
					{
						added++;
					}
					else
					{
						skipped++;
					}
				}
				catch (Exception e)
				{
					skipped++;
					LOGGER.warn("Failed to register ported recipe: " + e.getMessage());
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.error("Failed to load port_recipes.json", e);
		}
		LOGGER.info("Registered {} high-version recipes ({} skipped)", added, skipped);
	}

	public static void registerOreDictionary()
	{
		if (oreDictionaryRegistered)
		{
			return;
		}
		oreDictionaryRegistered = true;
		for (Item item : ForgeRegistries.ITEMS)
		{
			ResourceLocation id = item.getRegistryName();
			if (id == null || !"betternether".equals(id.getNamespace()))
			{
				continue;
			}
			String path = id.getPath();
			if (path.endsWith("_planks"))
			{
				OreDictionary.registerOre("plankWood", item);
			}
			if (path.endsWith("_log") || path.endsWith("_bark") || path.endsWith("_stripped_log") || path.endsWith("_stripped_bark"))
			{
				OreDictionary.registerOre("logWood", item);
			}
			if (path.endsWith("_slab"))
			{
				OreDictionary.registerOre("slabWood", item);
			}
			if (path.endsWith("_stairs") && isWoodStair(path))
			{
				OreDictionary.registerOre("stairWood", item);
			}
			if (path.equals("cincinnasite_ingot"))
			{
				OreDictionary.registerOre("ingotCincinnasite", item);
			}
			if (path.equals("nether_ruby"))
			{
				OreDictionary.registerOre("gemNetherRuby", item);
			}
			if (path.equals("cincinnasite_ore"))
			{
				OreDictionary.registerOre("oreCincinnasite", item);
			}
			if (path.equals("nether_ruby_ore"))
			{
				OreDictionary.registerOre("oreNetherRuby", item);
			}
			if (path.equals("nether_lapis_ore"))
			{
				OreDictionary.registerOre("oreNetherLapis", item);
				OreDictionary.registerOre("oreLapis", item);
			}
			if (path.equals("nether_redstone_ore"))
			{
				OreDictionary.registerOre("oreNetherRedstone", item);
				OreDictionary.registerOre("oreRedstone", item);
			}
			if (path.equals("nether_reed_stem") || path.equals("stalagnate_stick"))
			{
				OreDictionary.registerOre("stickWood", item);
			}
			if (path.endsWith("_fence"))
			{
				OreDictionary.registerOre("fenceWood", item);
			}
			if (path.endsWith("_fence_gate"))
			{
				OreDictionary.registerOre("fenceGateWood", item);
			}
			if (path.endsWith("_door"))
			{
				OreDictionary.registerOre("doorWood", item);
			}
			if (path.endsWith("_trapdoor"))
			{
				OreDictionary.registerOre("trapdoorWood", item);
			}
			if (path.endsWith("_button"))
			{
				OreDictionary.registerOre("buttonWood", item);
			}
			if (path.endsWith("_pressure_plate"))
			{
				OreDictionary.registerOre("pressurePlateWood", item);
			}
			if (path.endsWith("_sign"))
			{
				OreDictionary.registerOre("signWood", item);
			}
			if (path.endsWith("_boat") || path.endsWith("_chest_boat"))
			{
				OreDictionary.registerOre("boatWood", item);
			}
			if (path.endsWith("_sapling"))
			{
				OreDictionary.registerOre("treeSapling", item);
				OreDictionary.registerOre("saplingTree", item);
			}
			if (path.endsWith("_leaves"))
			{
				OreDictionary.registerOre("treeLeaves", item);
				OreDictionary.registerOre("leavesTree", item);
			}
			if (path.endsWith("_vine"))
			{
				OreDictionary.registerOre("vine", item);
			}
			if (path.equals("nether_mycelium") || path.equals("netherrack_moss"))
			{
				OreDictionary.registerOre("nether_nylium", item);
				OreDictionary.registerOre("netherNylium", item);
			}
			if (path.contains("farmland"))
			{
				OreDictionary.registerOre("nether_farmland", item);
				OreDictionary.registerOre("netherFarmland", item);
			}
			if (path.equals("veined_sand") || path.equals("soul_sand"))
			{
				OreDictionary.registerOre("nether_sand", item);
				OreDictionary.registerOre("netherSand", item);
			}
			if (path.contains("obsidian"))
			{
				OreDictionary.registerOre("obsidian_breaker_mineable", item);
				OreDictionary.registerOre("obsidianBreakerMineable", item);
			}
			if (path.equals("nether_grass") || path.equals("soul_grass") || path.equals("swamp_grass")
					|| path.equals("black_apple") || path.equals("magma_flower") || path.equals("soul_vein")
					|| path.equals("ink_bush") || path.equals("ink_bush_seed") || path.equals("potted_plant")
					|| path.equals("nether_wart"))
			{
				OreDictionary.registerOre("firefly_flowers", item);
			}
			if (path.equals("lumabus_seed"))
			{
				OreDictionary.registerOre("seedLumabus", item);
				OreDictionary.registerOre("seed_golden_lumabus", item);
			}
			if (path.equals("golden_lumabus_seed"))
			{
				OreDictionary.registerOre("seedGoldenLumabus", item);
			}
			if (path.equals("lumabus_bulb"))
			{
				OreDictionary.registerOre("cropLumabus", item);
			}
			if (path.equals("golden_lumabus_bulb"))
			{
				OreDictionary.registerOre("cropGoldenLumabus", item);
			}
			if (path.equals("whispering_gourd"))
			{
				OreDictionary.registerOre("cropWhisperingGourd", item);
			}
			if (path.equals("black_apple"))
			{
				OreDictionary.registerOre("cropBlackApple", item);
			}
			if (path.equals("cincinnasite_block"))
			{
				OreDictionary.registerOre("blockCincinnasite", item);
			}
			if (path.equals("nether_ruby_block"))
			{
				OreDictionary.registerOre("blockNetherRuby", item);
			}
			registerToolAndArmorTags(path, item);
		}
	}

	private static void registerToolAndArmorTags(String path, Item item)
	{
		String material = null;
		String suffix = null;
		String[] materials = new String[] { "cincinnasite", "nether_ruby", "flaming_ruby", "adamantium" };
		for (String mat : materials)
		{
			if (path.startsWith(mat + "_"))
			{
				material = mat;
				suffix = path.substring(mat.length() + 1);
				break;
			}
		}
		if (material == null || suffix == null)
		{
			return;
		}
		if (suffix.equals("sword") || suffix.equals("pickaxe") || suffix.equals("axe") || suffix.equals("shovel") || suffix.equals("hoe"))
		{
			OreDictionary.registerOre(material + "_tools", item);
			OreDictionary.registerOre("tool" + capitalize(suffix), item);
		}
		if (suffix.equals("helmet") || suffix.equals("chestplate") || suffix.equals("leggings") || suffix.equals("boots"))
		{
			OreDictionary.registerOre(material + "_armor", item);
			OreDictionary.registerOre("armor" + capitalize(suffix), item);
		}
	}

	private static String capitalize(String s)
	{
		return s.substring(0, 1).toUpperCase() + s.substring(1);
	}

	private static boolean isWoodStair(String path)
	{
		String[] woods = new String[] {
			"anchor_tree", "gloomwood", "gloomwood_dark", "gloomwood_transition",
			"mushroom_fir", "nether_mushroom", "nether_reed", "nether_sakura",
			"rubeus", "stalagnate", "wart", "willow", "crimson", "warped"
		};
		for (String wood : woods)
		{
			if (path.startsWith(wood + "_"))
			{
				return true;
			}
		}
		return false;
	}

	private static void seedSignatures()
	{
		for (IRecipe recipe : ForgeRegistries.RECIPES)
		{
			String signature = signature(recipe);
			if (signature != null)
			{
				SIGNATURES.add(signature);
			}
		}
	}

	private static boolean registerRecipe(JsonObject json)
	{
		String name = sanitize(json.get("name").getAsString());
		String type = json.get("type").getAsString();
		ItemStack result = resolveResult(json.getAsJsonObject("result"));
		if (result.isEmpty())
		{
			return false;
		}

		if ("shaped".equals(type))
		{
			JsonArray pattern = json.getAsJsonArray("pattern");
			JsonObject key = json.getAsJsonObject("key");
			int height = pattern.size();
			int width = 0;
			for (JsonElement row : pattern)
			{
				width = Math.max(width, row.getAsString().length());
			}
			if (width <= 0 || height <= 0 || width > 3 || height > 3)
			{
				return false;
			}
			NonNullList<Ingredient> input = NonNullList.withSize(width * height, Ingredient.EMPTY);
			for (int y = 0; y < height; y++)
			{
				String row = pattern.get(y).getAsString();
				for (int x = 0; x < width; x++)
				{
					char c = x < row.length() ? row.charAt(x) : ' ';
					if (c == ' ')
					{
						continue;
					}
					JsonElement keyElement = key.get(String.valueOf(c));
					if (keyElement == null)
					{
						return false;
					}
					Ingredient ingredient = resolveIngredient(keyElement);
					if (ingredient == null)
					{
						return false;
					}
					input.set(y * width + x, ingredient);
				}
			}
			return registerCrafting(new ShapedRecipes("betternether", width, height, input, result), name);
		}

		if ("shapeless".equals(type) || "stonecutting".equals(type))
		{
			JsonArray ingredients = json.getAsJsonArray("ingredients");
			NonNullList<Ingredient> input = NonNullList.create();
			for (JsonElement ingredientElement : ingredients)
			{
				Ingredient ingredient = resolveIngredient(ingredientElement);
				if (ingredient == null)
				{
					return false;
				}
				input.add(ingredient);
			}
			if (input.isEmpty())
			{
				return false;
			}
			return registerCrafting(new ShapelessRecipes("betternether", result, input), name);
		}

		if ("smelting".equals(type))
		{
			JsonArray inputs = json.getAsJsonArray("inputs");
			float exp = json.has("exp") ? json.get("exp").getAsFloat() : 0.1F;
			boolean any = false;
			for (JsonElement inputElement : inputs)
			{
				ItemStack input = resolveStack(inputElement.getAsJsonObject());
				if (input.isEmpty())
				{
					continue;
				}
				ItemStack existing = FurnaceRecipes.instance().getSmeltingResult(input);
				if (!existing.isEmpty() && ItemStack.areItemsEqual(existing, result) && existing.getCount() == result.getCount())
				{
					continue;
				}
				FurnaceRecipes.instance().addSmeltingRecipe(input, result.copy(), exp);
				any = true;
			}
			return any;
		}
		return false;
	}

	private static boolean registerCrafting(IRecipe recipe, String name)
	{
		String signature = signature(recipe);
		if (signature != null && !SIGNATURES.add(signature))
		{
			return false;
		}
		recipe.setRegistryName(new ResourceLocation("betternether", "bn_high_" + name));
		ForgeRegistries.RECIPES.register(recipe);
		return true;
	}

	private static Ingredient resolveIngredient(JsonElement element)
	{
		List<ItemStack> stacks = new ArrayList<>();
		if (element.isJsonArray())
		{
			for (JsonElement sub : element.getAsJsonArray())
			{
				ItemStack stack = resolveStack(sub.getAsJsonObject());
				if (!stack.isEmpty())
				{
					stacks.add(stack);
				}
			}
		}
		else if (element.isJsonObject())
		{
			ItemStack stack = resolveStack(element.getAsJsonObject());
			if (!stack.isEmpty())
			{
				stacks.add(stack);
			}
		}
		if (stacks.isEmpty())
		{
			return null;
		}
		return Ingredient.fromStacks(stacks.toArray(new ItemStack[0]));
	}

	private static ItemStack resolveResult(JsonObject result)
	{
		JsonArray items = result.getAsJsonArray("items");
		int count = result.has("count") ? result.get("count").getAsInt() : 1;
		for (JsonElement element : items)
		{
			ItemStack stack = resolveStack(element.getAsJsonObject());
			if (!stack.isEmpty())
			{
				stack.setCount(count);
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	private static ItemStack resolveStack(JsonObject object)
	{
		String id = object.get("item").getAsString();
		Item item = ModernCompat.findItem(id);
		if (item == null || item == net.minecraft.init.Items.AIR)
		{
			return ItemStack.EMPTY;
		}
		int data = object.has("data") ? object.get("data").getAsInt() : 0;
		return new ItemStack(item, 1, data);
	}

	private static String signature(IRecipe recipe)
	{
		ItemStack output = recipe.getRecipeOutput();
		if (output == null || output.isEmpty() || output.getItem().getRegistryName() == null)
		{
			return null;
		}
		StringBuilder builder = new StringBuilder();
		builder.append(recipe instanceof ShapedRecipes ? "S|" : "L|");
		builder.append(output.getItem().getRegistryName()).append(':').append(output.getMetadata()).append('x').append(output.getCount()).append('|');
		List<String> ingredientKeys = new ArrayList<>();
		for (Ingredient ingredient : recipe.getIngredients())
		{
			if (ingredient == null || ingredient == Ingredient.EMPTY)
			{
				continue;
			}
			ItemStack[] stacks = ingredient.getMatchingStacks();
			if (stacks == null || stacks.length == 0)
			{
				continue;
			}
			List<String> options = new ArrayList<>();
			for (ItemStack stack : stacks)
			{
				if (stack.isEmpty() || stack.getItem().getRegistryName() == null)
				{
					continue;
				}
				options.add(stack.getItem().getRegistryName() + ":" + stack.getMetadata());
			}
			Collections.sort(options);
			ingredientKeys.add(String.join(",", options));
		}
		Collections.sort(ingredientKeys);
		builder.append(String.join(";", ingredientKeys));
		return builder.toString();
	}

	private static String sanitize(String name)
	{
		return name.toLowerCase().replaceAll("[^a-z0-9_]", "_");
	}
}
