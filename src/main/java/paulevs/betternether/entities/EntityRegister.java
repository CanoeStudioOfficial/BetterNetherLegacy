package paulevs.betternether.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import paulevs.betternether.BetterNether;

public class EntityRegister
{
	private static int id = 0;

	public static void register()
	{
		RegisterEntity("firefly_nether", EntityFirefly.class, 0x312138, 0x314005);
		RegisterEntity("flying_pig", EntityFlyingPig.class, 0xE8A0A0, 0xF0D0D0);
		RegisterEntity("hydrogen_jellyfish", EntityHydrogenJellyfish.class, 0x88CCFF, 0xDDF4FF);
		RegisterEntity("jungle_skeleton", EntityJungleSkeleton.class, 0x3A5F3A, 0xD8D0B0);
		RegisterEntity("naga", EntityNaga.class, 0x2E8B57, 0xFFD700);
		RegisterEntity("skull", EntitySkull.class, 0xD8D8D8, 0x555555);
		RegisterProjectile("naga_projectile", EntityNagaProjectile.class);
		RegisterProjectile("seat", EntitySeat.class);
	}

	/**
	 * Runs in post-init, after Nether API's BetterNetherHandler.init() has applied
	 * its legacy firefly/ghast spawn edits, so the final 26.3 spawn table wins.
	 */
	public static void registerSpawns()
	{
		removeManagedSpawns(Biomes.HELL, EnumCreatureType.AMBIENT);
		removeManagedSpawns(Biomes.HELL, EnumCreatureType.MONSTER);
		// 26.3 NetherBiomeModificationProvider: non-BN nether biomes receive
		// firefly, hydrogen jellyfish and naga with their KnownSpawnTypes defaults.
		EntityRegistry.addSpawn(EntityFirefly.class, 5, 1, 3, EnumCreatureType.AMBIENT, Biomes.HELL);
		EntityRegistry.addSpawn(EntityHydrogenJellyfish.class, 5, 2, 6, EnumCreatureType.AMBIENT, Biomes.HELL);
		EntityRegistry.addSpawn(EntityNaga.class, 8, 3, 5, EnumCreatureType.MONSTER, Biomes.HELL);
	}

	private static void removeManagedSpawns(Biome biome, EnumCreatureType type)
	{
		java.util.Iterator<Biome.SpawnListEntry> iterator = biome.getSpawnableList(type).iterator();
		while (iterator.hasNext())
		{
			Class<? extends net.minecraft.entity.EntityLiving> entityClass = iterator.next().entityClass;
			if (entityClass == EntityFirefly.class || entityClass == EntityFlyingPig.class
					|| entityClass == EntityHydrogenJellyfish.class || entityClass == EntityJungleSkeleton.class
					|| entityClass == EntityNaga.class || entityClass == EntitySkull.class)
			{
				iterator.remove();
			}
		}
	}

	private static void RegisterEntity(String name, Class<? extends Entity> entityClass, int eggPrimary, int eggSecondary)
	{
		EntityRegistry.registerModEntity(
				new ResourceLocation("betternether", name),
				entityClass,
				name,
				id++,
				BetterNether.getMod(),
				128,
				2,
				true,
				eggPrimary,
				eggSecondary);
	}

	private static void RegisterProjectile(String name, Class<? extends Entity> entityClass)
	{
		EntityRegistry.registerModEntity(
				new ResourceLocation("betternether", name),
				entityClass,
				name,
				id++,
				BetterNether.getMod(),
				128,
				1,
				true);
	}
}
