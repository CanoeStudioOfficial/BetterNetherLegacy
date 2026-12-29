package paulevs.betternether.biomes;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import git.jbredwards.nether_api.mod.common.compat.betternether.BetterNetherHandler;
import git.jbredwards.nether_api.mod.common.compat.betternether.BiomeBetterNether;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import paulevs.betternether.BetterNether;

/**
 * Registers the ported BetterNether 26.3 biomes through Nether API's own
 * BiomeBetterNether wrapper, avoiding duplicate MC biomes and keeping
 * Nether API's BetterNether ASM hooks able to resolve them.
 */
@Mod.EventBusSubscriber(modid = BetterNether.MODID)
public class NetherAPIBiomes
{
	public static final Map<NetherBiome, Biome> WRAPPERS = new LinkedHashMap<NetherBiome, Biome>();

	@SuppressWarnings("unchecked")
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void registerBiomes(RegistryEvent.Register<Biome> event)
	{
		WRAPPERS.clear();
		try
		{
			Field lookupField = BetterNetherHandler.class.getDeclaredField("BIOME_LOOKUP");
			Field genField = BetterNetherHandler.class.getDeclaredField("GEN_BIOMES");
			lookupField.setAccessible(true);
			genField.setAccessible(true);

			Map<NetherBiome, BiomeBetterNether> lookup = (Map<NetherBiome, BiomeBetterNether>) lookupField.get(null);
			Set<NetherBiome> genBiomes = (Set<NetherBiome>) genField.get(null);

			// Nether API's own handler already registered the 10 legacy biomes.
			WRAPPERS.putAll(lookup);

			Constructor<BiomeBetterNether> ctor = BiomeBetterNether.class.getDeclaredConstructor(NetherBiome.class, int.class);
			ctor.setAccessible(true);

			int id = 100;
			for (Map.Entry<String, NetherBiome> entry : BiomeRegister.BIOME_REGISTRY.entrySet())
			{
				NetherBiome legacy = entry.getValue();
				if (!(legacy instanceof ConfigurableNetherBiome)) continue;
				if (WRAPPERS.containsKey(legacy)) continue;

				BiomeBetterNether wrapper = ctor.newInstance(legacy, id++);
				event.getRegistry().register(wrapper);
				lookup.put(legacy, wrapper);
				genBiomes.add(legacy);
				BiomeDictionary.addTypes(wrapper, BiomeDictionary.Type.NETHER, BiomeDictionary.Type.HOT, BiomeDictionary.Type.DRY);
				WRAPPERS.put(legacy, wrapper);
			}
		}
		catch (Exception e)
		{
			throw new RuntimeException("Failed to register BetterNether biomes through Nether API", e);
		}
	}

	public static Biome getWrapper(NetherBiome legacy)
	{
		return WRAPPERS.get(legacy);
	}

	public static Map<NetherBiome, Biome> getAllWrappers()
	{
		return WRAPPERS;
	}

	public static NetherBiome getNetherBiome(Biome biome)
	{
		if (biome == null)
		{
			return null;
		}
		if (biome instanceof git.jbredwards.nether_api.mod.common.compat.betternether.BiomeBetterNether)
		{
			return ((git.jbredwards.nether_api.mod.common.compat.betternether.BiomeBetterNether) biome).netherBiome;
		}
		for (Map.Entry<NetherBiome, Biome> entry : WRAPPERS.entrySet())
		{
			if (entry.getValue() == biome)
			{
				return entry.getKey();
			}
		}
		return null;
	}
}
