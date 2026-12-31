package paulevs.betternether.items;

/**
 * Registers spears which require RetroFuture Tricky Trials' ItemSpear.
 * This class is only loaded when that module is present.
 */
public final class SpearRegister
{
	private SpearRegister()
	{
	}

	public static void registerSpears()
	{
		EquipmentRegister.registerItem(new BNItemSpear("cincinnasite_spear", BNToolMaterials.CINCINNASITE));
		EquipmentRegister.registerItem(new BNItemSpear("cincinnasite_spear_diamond", BNToolMaterials.CINCINNASITE_DIAMOND));
		EquipmentRegister.registerItem(new BNItemSpear("nether_ruby_spear", BNToolMaterials.NETHER_RUBY));
		EquipmentRegister.registerItem(new BNItemSpear("flaming_ruby_spear", BNToolMaterials.FLAMING_RUBY));
	}
}
