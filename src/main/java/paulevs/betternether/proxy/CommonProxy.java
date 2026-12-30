package paulevs.betternether.proxy;

import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import paulevs.betternether.biomes.BiomeRegister;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.blocks.BuildingBlocksRegister;
import paulevs.betternether.blocks.DecorBlocksRegister;
import paulevs.betternether.blocks.FunctionalBlocksRegister;
import paulevs.betternether.blocks.FurnitureBlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.QuartzGlassBlocksRegister;
import paulevs.betternether.blocks.RoofsBlocksRegister;
import paulevs.betternether.blocks.StructuresBlocksRegister;
import paulevs.betternether.blocks.StalagnateWartBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.blocks.WoodsBlocksRegister;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.entities.EntityRegister;
import paulevs.betternether.events.EventsHandler;
import paulevs.betternether.items.ItemsRegister;
import paulevs.betternether.enchantments.EnchantmentsRegister;
import paulevs.betternether.items.ArmorTrimsRegister;
import paulevs.betternether.items.BoatsRegister;
import paulevs.betternether.items.EquipmentRegister;
import paulevs.betternether.recipes.BrewingRecipes;
import paulevs.betternether.recipes.CraftingRecipesRegister;
import paulevs.betternether.recipes.RecipeRegister;
import paulevs.betternether.sounds.SoundRegister;
import paulevs.betternether.tileentities.TileEntityRegister;
import paulevs.betternether.world.BNWorldGenerator;

public class CommonProxy
{
	public void preInit(FMLPreInitializationEvent event)
	{
		paulevs.betternether.config.BNConfig.load(new java.io.File(event.getModConfigurationDirectory(), "betternether-client.cfg"));
		ConfigLoader.load(event.getSuggestedConfigurationFile(), event.getModConfigurationDirectory());
		EventsHandler.init();
		BlocksRegister.register();
		BlocksRegister.registerOreDictionary();
		ItemsRegister.register();
		BuildingBlocksRegister.register();
		WoodsBlocksRegister.register();
		DecorBlocksRegister.register();
		PlantsBlocksRegister.register();
		QuartzGlassBlocksRegister.register();
		RoofsBlocksRegister.register();
		FunctionalBlocksRegister.register();
		FurnitureBlocksRegister.register();
		VinesPlantsBlocksRegister.register();
		StructuresBlocksRegister.register();
		StalagnateWartBlocksRegister.register();
		ConfigLoader.loadBiomes();
		EquipmentRegister.register();
		BoatsRegister.register();
		EnchantmentsRegister.register();
		RecipeRegister.register();
		CraftingRecipesRegister.register();
		BrewingRecipes.register();
		ArmorTrimsRegister.register();
		SoundRegister.register();
		paulevs.betternether.tab.CreativeTabAssigner.assign();
		paulevs.betternether.loot.BNLootTables.register();
		MinecraftForge.EVENT_BUS.register(paulevs.betternether.world.NetherGameRules.class);
		MinecraftForge.EVENT_BUS.register(paulevs.betternether.portals.PortalEventHandler.class);
		EntityRegister.register();
		TileEntityRegister.register();
		MinecraftForge.EVENT_BUS.register(new EventsHandler());
	}

	public void init(FMLInitializationEvent event)
	{
		BiomeRegister.registerBiomes();
		ConfigLoader.init();
	}

	public void postInit(FMLPostInitializationEvent event)
	{
		BNWorldGenerator.updateGenSettings();
		EntityRegister.registerSpawns();
		BiomeRegister.registerPerBiomeSpawns();
		ConfigLoader.dispose();
	}

	public void spawnObsidianDrip(World world, double x, double y, double z, int variant)
	{
	}
}