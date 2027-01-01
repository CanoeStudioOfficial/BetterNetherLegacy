package paulevs.betternether.items;

import xy177.farmersfuturedelight.common.item.ItemSpear.Tier;

/**
 * Registers BetterNether spears on Farmer's Future Delight's ItemSpear.
 * This class is only loaded when FFD is the selected modern content provider.
 */
public final class SpearRegisterFFD
{
	private SpearRegisterFFD()
	{
	}

	public static void registerSpears()
	{
		EquipmentRegister.registerItem(new BNItemSpearFFD("cincinnasite_spear", BNToolMaterials.CINCINNASITE, Tier.IRON));
		EquipmentRegister.registerItem(new BNItemSpearFFD("cincinnasite_spear_diamond", BNToolMaterials.CINCINNASITE_DIAMOND, Tier.DIAMOND));
		EquipmentRegister.registerItem(new BNItemSpearFFD("nether_ruby_spear", BNToolMaterials.NETHER_RUBY, Tier.DIAMOND));
		EquipmentRegister.registerItem(new BNItemSpearFFD("flaming_ruby_spear", BNToolMaterials.FLAMING_RUBY, Tier.NETHERITE));
	}
}
