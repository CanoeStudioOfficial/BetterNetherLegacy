package paulevs.betternether.compat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Farmer's Future Delight compatibility layer (FFD-only branch).
 * FFD is the sole modern content provider; this class contains no RetroFuture
 * dependency or compatibility code. Legacy namespaces are no longer handled here.
 */
public final class ModernCompat
{
	public static final String FFD_MODID = "farmers_future_delight";
	public static final String FFD_NAMESPACE = "farmers_future_delight";

	private static final Map<String, Block> BLOCK_CACHE = new ConcurrentHashMap<String, Block>();
	private static final Map<String, Item> ITEM_CACHE = new ConcurrentHashMap<String, Item>();

	private ModernCompat() {}

	public static boolean isFarmerFutureDelight()
	{
		try
		{
			return Loader.isModLoaded(FFD_MODID);
		}
		catch (Throwable ignored)
		{
			return false;
		}
	}

	public static boolean hasModernProvider()
	{
		return isFarmerFutureDelight();
	}

	public static boolean hasFurnitureProvider()
	{
		return isFarmerFutureDelight();
	}

	public static ModernProvider getProvider()
	{
		return isFarmerFutureDelight() ? FarmerFutureProvider.INSTANCE : null;
	}

	private static ModernProvider generalProvider()
	{
		return getProvider();
	}

	public static CompatSignSet registerWoodSigns(String wood, String name, String wallName,
			MapColor planksColor, MapColor barkColor)
	{
		ModernProvider provider = generalProvider();
		return provider == null ? null : provider.registerWoodSigns(wood, name, wallName, planksColor, barkColor);
	}

	public static CompatSignSet registerHangingSigns(String wood, String name, String wallName)
	{
		ModernProvider provider = generalProvider();
		return provider == null ? null : provider.registerHangingSigns(wood, name, wallName);
	}

	public static CompatBlockItem registerChiseledBookshelf(String name)
	{
		ModernProvider provider = generalProvider();
		if (provider != null && provider.supportsChiseledBookshelf())
		{
			return provider.registerChiseledBookshelf(name);
		}
		return null;
	}

	public static CompatBlockItem registerShelf(String name, String wood, MapColor color)
	{
		ModernProvider provider = generalProvider();
		if (provider != null && provider.supportsShelf())
		{
			return provider.registerShelf(name, wood, color);
		}
		return null;
	}

	public static void registerSpears()
	{
		ModernProvider provider = generalProvider();
		if (provider != null && provider.supportsSpears())
		{
			provider.registerSpears();
		}
	}

	public static void registerBoats()
	{
		ModernProvider provider = generalProvider();
		if (provider != null)
		{
			provider.registerBoats();
		}
	}

	public static void registerBoatRender()
	{
		ModernProvider provider = generalProvider();
		if (provider != null)
		{
			provider.registerBoatRender();
		}
	}

	public static void registerArmorTrims()
	{
		ModernProvider provider = generalProvider();
		if (provider != null)
		{
			provider.registerArmorTrims();
		}
	}

	public static void registerLoot()
	{
		ModernProvider provider = generalProvider();
		if (provider != null)
		{
			provider.registerLoot();
		}
	}

	public static boolean isLightningRod(Block block)
	{
		return block != null && isFarmerFutureDelight() && FarmerFutureProvider.INSTANCE.isLightningRod(block);
	}

	public static boolean isPoweredLightningRod(IBlockState state)
	{
		if (state == null || !isLightningRod(state.getBlock()))
		{
			return false;
		}
		for (IProperty<?> property : state.getPropertyKeys())
		{
			if ("powered".equals(property.getName()) && property.getValueClass() == Boolean.class)
			{
				return Boolean.TRUE.equals(state.getValue(property));
			}
		}
		return false;
	}

	public static void addSmithingTransform(Ingredient template, Ingredient base, Ingredient addition,
			ItemStack result, String source)
	{
		ModernProvider provider = generalProvider();
		if (provider != null)
		{
			provider.addSmithingTransform(template, base, addition, result, source);
		}
	}

	public static Block findBlock(String id)
	{
		if (id == null || id.isEmpty())
		{
			return null;
		}
		Block cached = BLOCK_CACHE.get(id);
		if (cached != null)
		{
			return cached;
		}
		Block resolved = resolveBlock(id);
		if (resolved != null)
		{
			BLOCK_CACHE.put(id, resolved);
		}
		return resolved;
	}

	private static Block resolveBlock(String id)
	{
		String normalized = id.indexOf(':') < 0 ? "minecraft:" + id : id;
		int split = normalized.indexOf(':');
		String namespace = normalized.substring(0, split);
		String path = normalized.substring(split + 1);

		Block exact = lookupBlock(normalized);
		if (exact != null)
		{
			return exact;
		}
		if (!isProviderNamespace(namespace))
		{
			return null;
		}
		ModernProvider provider = generalProvider();
		if (provider == null)
		{
			return null;
		}
		return provider.findBlock(path);
	}

	public static Item findItem(String id)
	{
		if (id == null || id.isEmpty())
		{
			return null;
		}
		Item cached = ITEM_CACHE.get(id);
		if (cached != null)
		{
			return cached;
		}
		Item resolved = resolveItem(id);
		if (resolved != null)
		{
			ITEM_CACHE.put(id, resolved);
		}
		return resolved;
	}

	private static Item resolveItem(String id)
	{
		String normalized = id.indexOf(':') < 0 ? "minecraft:" + id : id;
		int split = normalized.indexOf(':');
		String namespace = normalized.substring(0, split);
		String path = normalized.substring(split + 1);

		Item exact = lookupItem(normalized);
		if (exact != null)
		{
			return exact;
		}
		if (!isProviderNamespace(namespace))
		{
			return null;
		}
		ModernProvider provider = generalProvider();
		if (provider == null)
		{
			return null;
		}
		return provider.findItem(path);
	}

	public static IBlockState getStateOr(String id, IBlockState fallback)
	{
		Block block = findBlock(id);
		return block == null ? fallback : block.getDefaultState();
	}

	public static boolean isModernBlock(Block block, String path)
	{
		if (block == null || block == Blocks.AIR || path == null)
		{
			return false;
		}
		ResourceLocation id = block.getRegistryName();
		if (id == null || !isProviderNamespace(id.getNamespace()))
		{
			return false;
		}
		String blockPath = id.getPath();
		if (path.equals(blockPath))
		{
			return true;
		}
		return ("chain".equals(path) && "iron_chain".equals(blockPath))
				|| ("iron_chain".equals(path) && "chain".equals(blockPath));
	}

	private static boolean isProviderNamespace(String namespace)
	{
		return "minecraft".equals(namespace) || FFD_NAMESPACE.equals(namespace);
	}

	private static Block lookupBlock(String id)
	{
		try
		{
			Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
			return block == null || block == Blocks.AIR ? null : block;
		}
		catch (Throwable ignored)
		{
			return null;
		}
	}

	private static Item lookupItem(String id)
	{
		try
		{
			Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
			return item == null || item == Items.AIR ? null : item;
		}
		catch (Throwable ignored)
		{
			return null;
		}
	}
}
