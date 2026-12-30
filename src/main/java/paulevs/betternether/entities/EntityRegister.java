package paulevs.betternether.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraft.util.ResourceLocation;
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

		EntityRegistry.addSpawn(EntityFirefly.class, 100, 5, 10, EnumCreatureType.AMBIENT, Biomes.HELL);
		// Keep the vanilla Nether fallback rare. BetterNether biomes register the
		// normal spawn entry in BiomeRegister.
		EntityRegistry.addSpawn(EntityFlyingPig.class, 2, 1, 1, EnumCreatureType.AMBIENT, Biomes.HELL);
		EntityRegistry.addSpawn(EntityHydrogenJellyfish.class, 10, 1, 2, EnumCreatureType.AMBIENT, Biomes.HELL);
		EntityRegistry.addSpawn(EntityJungleSkeleton.class, 20, 1, 3, EnumCreatureType.MONSTER, Biomes.HELL);
		EntityRegistry.addSpawn(EntityNaga.class, 4, 1, 1, EnumCreatureType.MONSTER, Biomes.HELL);
		EntityRegistry.addSpawn(EntitySkull.class, 8, 1, 2, EnumCreatureType.MONSTER, Biomes.HELL);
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
