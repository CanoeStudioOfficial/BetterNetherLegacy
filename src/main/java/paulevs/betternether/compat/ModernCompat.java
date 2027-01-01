package paulevs.betternether.compat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * 高版本内容回填模组兼容层。
 * <p>
 * RetroFuture（retrofuture* 命名空间）与 Farmer's Future Delight（farmers_future_delight）
 * 提供的高版本方块/物品高度重合，玩家只能二选一安装。这里提供统一的解析入口：
 * 先使用原 id（若已注册），然后优先 RetroFuture 各模块命名空间，最后回退到
 * Farmer's Future Delight 命名空间。找不到时返回 null，由调用方决定降级方块。
 */
public final class ModernCompat
{
	public static final String FFD_MODID = "farmers_future_delight";
	public static final String FFD_NAMESPACE = "farmers_future_delight";
	private static final String[] RF_NAMESPACES = new String[] {
			"retrofuturecore",
			"retrofuturenetherupdate",
			"retrofuturethewildupdate",
			"retrofuturelushcave",
			"retrofuturevillageandpillage",
			"retrofuturetrailsandtales",
			"retrofuturetrickytrials"
	};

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

	/**
	 * RetroFuture 或 Farmer's Future Delight 至少有一个可用。
	 */
	public static boolean hasModernProvider()
	{
		return RetroFutureCompat.hasCore() || isFarmerFutureDelight();
	}

	public static boolean hasFurnitureProvider()
	{
		return isFarmerFutureDelight()
				|| (RetroFutureCompat.hasTrailsAndTales() && RetroFutureCompat.hasTrickyTrials());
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
		for (String ns : RF_NAMESPACES)
		{
			Block block = lookupBlock(ns + ":" + path);
			if (block != null)
			{
				return block;
			}
			if ("iron_chain".equals(path))
			{
				block = lookupBlock(ns + ":chain");
				if (block != null)
				{
					return block;
				}
			}
		}
		String ffdPath = toFfdPath(path);
		Block block = lookupBlock(FFD_NAMESPACE + ":" + ffdPath);
		if (block == null && !ffdPath.equals(path))
		{
			block = lookupBlock(FFD_NAMESPACE + ":" + path);
		}
		return block;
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
		for (String ns : RF_NAMESPACES)
		{
			Item item = lookupItem(ns + ":" + path);
			if (item != null)
			{
				return item;
			}
			if ("iron_chain".equals(path))
			{
				item = lookupItem(ns + ":chain");
				if (item != null)
				{
					return item;
				}
			}
		}
		String ffdPath = toFfdPath(path);
		Item item = lookupItem(FFD_NAMESPACE + ":" + ffdPath);
		if (item == null && !ffdPath.equals(path))
		{
			item = lookupItem(FFD_NAMESPACE + ":" + path);
		}
		return item;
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
		return "minecraft".equals(namespace) || namespace.startsWith("retrofuture")
				|| FFD_NAMESPACE.equals(namespace);
	}

	private static String toFfdPath(String path)
	{
		return "chain".equals(path) ? "iron_chain" : path;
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
			return item == null || item == net.minecraft.init.Items.AIR ? null : item;
		}
		catch (Throwable ignored)
		{
			return null;
		}
	}
}
