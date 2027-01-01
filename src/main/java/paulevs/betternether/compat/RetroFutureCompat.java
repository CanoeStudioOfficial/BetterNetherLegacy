package paulevs.betternether.compat;

import java.lang.reflect.Method;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;

/**
 * Optional RetroFuture interoperability. All RetroFuture references are kept behind
 * reflection so the mod can load when RetroFuture is not installed.
 */
public final class RetroFutureCompat
{
	private RetroFutureCompat() {}

	public static boolean isModLoaded(String modid)
	{
		try
		{
			return Loader.isModLoaded(modid);
		}
		catch (Throwable ignored)
		{
			return false;
		}
	}

	public static boolean hasCore()
	{
		return isModLoaded("retrofuturecore");
	}

	public static boolean hasNetherUpdate()
	{
		return hasCore() && isModLoaded("retrofuturenetherupdate");
	}

	public static boolean hasTrailsAndTales()
	{
		return hasCore() && isModLoaded("retrofuturetrailsandtales");
	}

	public static boolean hasTrickyTrials()
	{
		return hasCore() && isModLoaded("retrofuturetrickytrials");
	}

	public static boolean hasLushCave()
	{
		return hasCore() && isModLoaded("retrofuturelushcave");
	}

	public static void addBiomeTag(String tag, String... ids)
	{
		if (!hasCore())
		{
			return;
		}
		try
		{
			Class<?> tagsClass = Class.forName("com.canoestudio.retrofuturecore.tag.Tags");
			Class<?> registryClass = Class.forName("com.canoestudio.retrofuturecore.tag.TagRegistry");
			Object biomeRegistry = registryClass.getField("BIOME").get(null);
			Method add = tagsClass.getMethod("add", registryClass, String.class, String[].class);
			add.invoke(null, biomeRegistry, tag, ids);
		}
		catch (Throwable ignored)
		{
		}
	}

	public static boolean isLightningRod(Block block)
	{
		if (block == null)
		{
			return false;
		}
		Class<?> type = block.getClass();
		while (type != null && type != Block.class)
		{
			String name = type.getName();
			if ("com.canoestudio.retrofuturelushcave.copper.BlockLightningRod".equals(name)
					|| "xy177.farmersfuturedelight.common.block.BlockLightningRod".equals(name))
			{
				return true;
			}
			type = type.getSuperclass();
		}
		return false;
	}

	public static boolean isPoweredLightningRod(IBlockState state)
	{
		if (state == null || !isLightningRod(state.getBlock()))
		{
			return false;
		}
		for (net.minecraft.block.properties.IProperty<?> property : state.getPropertyKeys())
		{
			if ("powered".equals(property.getName()) && property.getValueClass() == Boolean.class)
			{
				Object value = state.getValue(property);
				return Boolean.TRUE.equals(value);
			}
		}
		return false;
	}

	public static void spawnTear(World world, double x, double y, double z)
	{
		if (!hasNetherUpdate())
		{
			return;
		}
		try
		{
			Class<?> client = Class.forName("com.canoestudio.retrofuturenetherupdate.blocks.client.BlocksClient");
			Method tear = client.getMethod("tear", World.class, double.class, double.class, double.class);
			tear.invoke(null, world, x, y, z);
		}
		catch (Throwable ignored)
		{
		}
	}

	public static void addSmithingTransform(Ingredient template, Ingredient base, Ingredient addition,
			ItemStack result, String namespace)
	{
		if (!hasCore())
		{
			return;
		}
		try
		{
			Class<?> templates = Class.forName("com.canoestudio.retrofuturecore.smithing.SmithingTemplates");
			Method add = templates.getMethod("addTransform", Ingredient.class, Ingredient.class,
					Ingredient.class, ItemStack.class, String.class);
			add.invoke(null, template, base, addition, result, namespace);
		}
		catch (Throwable ignored)
		{
		}
	}
}
