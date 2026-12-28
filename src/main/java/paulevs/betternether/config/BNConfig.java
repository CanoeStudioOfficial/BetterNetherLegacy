package paulevs.betternether.config;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * 1.12.2 port of high-version ClientConfig / WorldConfig / DefaultWorldConfig options.
 */
public final class BNConfig
{
	public static Configuration config;

	public static boolean weepingParticles = true;
	public static boolean lavafallParticles = true;
	public static boolean thinArmor = true;
	public static float fogDensity = 0.75F;
	public static boolean cityInOverworld = false;
	public static boolean eggPlantMobDamage = true;
	public static boolean eggPlantPlayerDamage = true;

	public static void load(File file)
	{
		config = new Configuration(file);
		config.load();
		config.addCustomCategoryComment("client", "Client-side BetterNether settings");
		config.addCustomCategoryComment("world", "World BetterNether settings");
		config.addCustomCategoryComment("damage", "Damage settings");
		weepingParticles = config.getBoolean("weeping_obsidian_particles", "client", true,
				"Enables custom weeping obsidian drip particles");
		lavafallParticles = config.getBoolean("lavafall_particles", "client", true,
				"Enables lavafall particles");
		thinArmor = config.getBoolean("thin_armor", "client", true,
				"Use thin armor model");
		fogDensity = config.getFloat("fog_density", "client", 0.75F, 0.0F, 1.0F,
				"Legacy fog density value");
		cityInOverworld = config.getBoolean("city_in_overworld", "world", false,
				"Allow Nether cities to generate in the Overworld");
		eggPlantMobDamage = config.getBoolean("egg_plant_mob_damage", "damage", true,
				"Egg plant poisons mobs");
		eggPlantPlayerDamage = config.getBoolean("egg_plant_player_damage", "damage", true,
				"Egg plant poisons players");
		if (config.hasChanged())
		{
			config.save();
		}
	}

	public static void save()
	{
		if (config != null)
		{
			config.save();
		}
	}
}
