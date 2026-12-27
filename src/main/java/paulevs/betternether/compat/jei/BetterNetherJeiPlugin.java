package paulevs.betternether.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.DecorBlocksRegister;
import paulevs.betternether.blocks.StructuresBlocksRegister;

@JEIPlugin
public class BetterNetherJeiPlugin implements IModPlugin
{
	@Override
	public void register(IModRegistry registry)
	{
		// Smelting catalysts: Cincinnasite Forge and the ported BetterNether furnaces
		addSmeltingCatalyst(registry, BlocksRegister.BLOCK_CINCINNASITE_FORGE);
		addSmeltingCatalyst(registry, BlocksRegister.BLOCK_CINCINNASITE_FORGED);
		addSmeltingCatalyst(registry, BlocksRegister.BLOCK_NETHERRACK_FURNACE);
		addSmeltingCatalyst(registry, DecorBlocksRegister.BASALT_FURNACE);
		addSmeltingCatalyst(registry, DecorBlocksRegister.BLACKSTONE_FURNACE);

		// Brewing catalyst: Nether Brewing Stand
		if (StructuresBlocksRegister.NETHER_BREWING_STAND != null)
		{
			registry.addRecipeCatalyst(new ItemStack(StructuresBlocksRegister.NETHER_BREWING_STAND), VanillaRecipeCategoryUid.BREWING);
		}

		// Ingredient descriptions
		addInfo(registry, "cincinnasite_forge", "jei.betternether.cincinnasite_forge.desc");
		addInfo(registry, "bowl_upgrade_smithing_template", "jei.betternether.bowl_upgrade_smithing_template.desc");
		addInfo(registry, "cincinnasite_diamond_upgrade_smithing_template", "jei.betternether.cincinnasite_diamond_upgrade_smithing_template.desc");
		addInfo(registry, "flaming_ruby_upgrade_smithing_template", "jei.betternether.flaming_ruby_upgrade_smithing_template.desc");
		addInfo(registry, "agave_medicine", "jei.betternether.agave_medicine.desc");
		addInfo(registry, "herbal_medicine", "jei.betternether.herbal_medicine.desc");
		addInfo(registry, "music_disc_gloom_woods", "jei.betternether.music_disc.desc");
		addInfo(registry, "music_disc_gloom_wisps", "jei.betternether.music_disc.desc");
		addInfo(registry, "music_disc_gloomsculk", "jei.betternether.music_disc.desc");
	}

	private static void addSmeltingCatalyst(IModRegistry registry, Block block)
	{
		if (block != null && Item.getItemFromBlock(block) != Items.AIR)
		{
			registry.addRecipeCatalyst(new ItemStack(block), VanillaRecipeCategoryUid.SMELTING);
		}
	}

	private static void addInfo(IModRegistry registry, String itemName, String translationKey)
	{
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("betternether", itemName));
		if (item != null && item != Items.AIR)
		{
			registry.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM, translationKey);
		}
	}
}
