package paulevs.betternether.compat;

import java.util.Arrays;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.items.BoatsFFDRegister;
import paulevs.betternether.items.SpearRegisterFFD;
import paulevs.betternether.loot.ModernBlockLoot;
import paulevs.betternether.loot.ModernLoot;
import xy177.farmersfuturedelight.api.WorkstationRecipes;
import xy177.farmersfuturedelight.common.block.BlockLightningRod;

/**
 * Farmer's Future Delight 提供方适配器（FFD 专用分支）。
 * FFD 是该分支唯一的现代内容提供方。
 */
public final class FarmerFutureProvider implements ModernProvider
{
	public static final FarmerFutureProvider INSTANCE = new FarmerFutureProvider();

	private FarmerFutureProvider() {}

	@Override
	public String id()
	{
		return ModernCompat.FFD_MODID;
	}

	@Override
	public boolean isLightningRod(Block block)
	{
		return BlockLightningRod.class.isInstance(block);
	}

	@Override
	public Block findBlock(String path)
	{
		String ffdPath = toFfdPath(path);
		Block block = lookupBlock(ffdPath);
		if (block == null && !ffdPath.equals(path))
		{
			block = lookupBlock(path);
		}
		return block;
	}

	@Override
	public Item findItem(String path)
	{
		String ffdPath = toFfdPath(path);
		Item item = lookupItem(ffdPath);
		if (item == null && !ffdPath.equals(path))
		{
			item = lookupItem(path);
		}
		return item;
	}

	private static String toFfdPath(String path)
	{
		return "chain".equals(path) ? "iron_chain" : path;
	}

	private static Block lookupBlock(String path)
	{
		try
		{
			Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ModernCompat.FFD_NAMESPACE, path));
			return block == null || block == Blocks.AIR ? null : block;
		}
		catch (Throwable ignored)
		{
			return null;
		}
	}

	private static Item lookupItem(String path)
	{
		try
		{
			Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(ModernCompat.FFD_NAMESPACE, path));
			return item == null || item == net.minecraft.init.Items.AIR ? null : item;
		}
		catch (Throwable ignored)
		{
			return null;
		}
	}

	@Override
	public CompatSignSet registerWoodSigns(String wood, String name, String wallName, MapColor planksColor, MapColor barkColor)
	{
		CompatSignSet signs = FarmerFutureSignCompat.createWoodSigns(wood, name, wallName);
		ForgeRegistries.BLOCKS.register(signs.primary);
		ForgeRegistries.BLOCKS.register(signs.secondary);
		ForgeRegistries.ITEMS.register(signs.item);
		return signs;
	}

	@Override
	public CompatSignSet registerHangingSigns(String wood, String name, String wallName)
	{
		CompatSignSet signs = FarmerFutureSignCompat.createHangingSigns(wood, name, wallName);
		ForgeRegistries.BLOCKS.register(signs.primary);
		ForgeRegistries.BLOCKS.register(signs.secondary);
		ForgeRegistries.ITEMS.register(signs.item);
		return signs;
	}

	@Override
	public boolean supportsChiseledBookshelf()
	{
		return true;
	}

	@Override
	public boolean supportsShelf()
	{
		return true;
	}

	@Override
	public boolean supportsSpears()
	{
		return true;
	}

	@Override
	public CompatBlockItem registerChiseledBookshelf(String name)
	{
		Block block = FarmerFutureFurnitureCompat.createChiseledBookshelf(name);
		ForgeRegistries.BLOCKS.register(block);
		ItemBlock item = new ItemBlock(block);
		item.setRegistryName(block.getRegistryName());
		item.setTranslationKey(name);
		item.setCreativeTab(BetterNether.BN_TAB);
		ForgeRegistries.ITEMS.register(item);
		return new CompatBlockItem(block, item);
	}

	@Override
	public CompatBlockItem registerShelf(String name, String wood, MapColor color)
	{
		CompatBlockItem entry = FarmerFutureFurnitureCompat.createShelf(name, wood, color);
		ForgeRegistries.BLOCKS.register(entry.block);
		ForgeRegistries.ITEMS.register(entry.item);
		return entry;
	}

	@Override
	public void registerSpears()
	{
		SpearRegisterFFD.registerSpears();
	}

	@Override
	public void registerBoats()
	{
		BoatsFFDRegister.register();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBoatRender()
	{
		BoatsFFDRegister.registerRender();
	}

	@Override
	public void registerArmorTrims()
	{
		FarmerFutureArmorTrimsCompat.register();
	}

	@Override
	public void registerLoot()
	{
		ModernLoot.register();
		ModernBlockLoot.register();
	}

	@Override
	public void addSmithingTransform(Ingredient template, Ingredient base, Ingredient addition, ItemStack result, String source)
	{
		if (template == null || base == null || addition == null || result == null || result.isEmpty()
				|| result.getItem().getRegistryName() == null)
		{
			return;
		}
		String namespace = source == null || source.isEmpty() ? BetterNether.MODID : source;
		ResourceLocation id = new ResourceLocation(namespace,
				result.getItem().getRegistryName().getPath() + "_smithing");
		if (WorkstationRecipes.get(WorkstationRecipes.Type.SMITHING, id) != null)
		{
			return;
		}
		List<Ingredient> ingredients = Arrays.asList(template, base, addition);
		ItemStack output = result.copy();
		WorkstationRecipes.register(WorkstationRecipes.Type.SMITHING, id, ingredients,
				inputs -> WorkstationRecipes.copySmithingData(inputs.get(1), output), 1, 0.0F);
	}

}
