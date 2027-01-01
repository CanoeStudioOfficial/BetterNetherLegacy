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
		boolean retroFuture = paulevs.betternether.BetterNether.hasRetroFuture();
		boolean modernProvider = paulevs.betternether.compat.ModernCompat.hasModernProvider();
		if (modernProvider)
		{
			WoodsBlocksRegister.register();
		}
		DecorBlocksRegister.register();
		PlantsBlocksRegister.register();
		QuartzGlassBlocksRegister.register();
		RoofsBlocksRegister.register();
		FunctionalBlocksRegister.register();
		if (paulevs.betternether.compat.ModernCompat.hasFurnitureProvider())
		{
			FurnitureBlocksRegister.register();
		}
		VinesPlantsBlocksRegister.register();
		StructuresBlocksRegister.register();
		if (modernProvider)
		{
			StalagnateWartBlocksRegister.register();
		}
		EquipmentRegister.register();
		if (retroFuture)
		{
			BoatsRegister.register();
		}
		else if (paulevs.betternether.compat.ModernCompat.isFarmerFutureDelight())
		{
			paulevs.betternether.items.BoatsFFDRegister.register();
		}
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
		// 延迟到注册表事件之后再初始化群系，确保 RetroFuture / Farmer's Future Delight
		// 提供的高版本方块已经注册，群系表层状态能解析到正确方块。
		ConfigLoader.loadBiomes();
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