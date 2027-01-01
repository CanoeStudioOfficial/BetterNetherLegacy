package paulevs.betternether;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import paulevs.betternether.proxy.CommonProxy;
import paulevs.betternether.tab.BNCreativeTab;

@Mod(
		modid = BetterNether.MODID,
		name = BetterNether.NAME,
		version = BetterNether.VERSION,
		guiFactory = "paulevs.betternether.config.BNGuiFactory",
		dependencies = "after:retrofuturecore;after:retrofuturenetherupdate;after:retrofuturethewildupdate;after:retrofuturevillageandpillage;after:retrofuturetrailsandtales;after:retrofuturelushcave;after:retrofuturetrickytrials;after:farmers_future_delight"
)
public class BetterNether
{
	public static final String MODID = "betternether";
	public static final String NAME = "BetterNether: RotN Edition";
	public static final String VERSION = "0.1.9.4";
	
	public static final CreativeTabs BN_TAB = new BNCreativeTab("nature", "black_apple");
	public static final CreativeTabs BN_TAB_TERRAIN = new BNCreativeTab("blocks", "jungle_grass");
	public static final CreativeTabs BN_TAB_EQUIPMENT = new BNCreativeTab("items", "flaming_ruby_pickaxe");
	
	@SidedProxy(clientSide = "paulevs.betternether.proxy.ClientProxy", serverSide = "paulevs.betternether.proxy.CommonProxy")
	public static CommonProxy proxy;
	private static Object mod;
	
	@EventHandler
	public void preInit(FMLPreInitializationEvent event)
	{
		mod = this;
		proxy.preInit(event);
	}

	@EventHandler
	public void init(FMLInitializationEvent event)
	{
	    proxy.init(event);
	}

	@EventHandler
	public void postInit(FMLPostInitializationEvent event)
	{
	    proxy.postInit(event);
	}

	public static Object getMod()
	{
		return mod;
	}

	public static boolean hasRetroFuture()
	{
		return paulevs.betternether.compat.RetroFutureCompat.hasCore();
	}

	public static boolean hasRetroFutureModule(String modid)
	{
		return paulevs.betternether.compat.RetroFutureCompat.isModLoaded(modid);
	}
}
