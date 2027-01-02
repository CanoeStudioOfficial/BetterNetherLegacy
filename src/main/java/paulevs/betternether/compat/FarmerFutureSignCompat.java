package paulevs.betternether.compat;

import net.minecraft.block.SoundType;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.BetterNether;
import xy177.farmersfuturedelight.common.block.BlockHangingSign;
import xy177.farmersfuturedelight.common.block.BlockWoodStandingSign;
import xy177.farmersfuturedelight.common.block.BlockWoodWallSign;
import xy177.farmersfuturedelight.common.item.ItemHangingSign;
import xy177.farmersfuturedelight.common.item.ItemWoodSign;

/**
 * Farmer's Future Delight 路径的完整告示牌实现（普通牌 + 悬挂牌，支持 FFD 的现代文字功能）。
 */
public final class FarmerFutureSignCompat
{
	private FarmerFutureSignCompat() {}

	public static CompatSignSet createWoodSigns(String wood, String name, String wallName)
	{
		ResourceLocation woodId = new ResourceLocation(BetterNether.MODID, wood);
		BlockWoodStandingSign standing = new BlockWoodStandingSign(woodId, SoundType.WOOD);
		BlockWoodWallSign wall = new BlockWoodWallSign(woodId, SoundType.WOOD);
		standing.setRegistryName(BetterNether.MODID, name);
		standing.setTranslationKey(name);
		standing.setCreativeTab(BetterNether.BN_TAB);
		wall.setRegistryName(BetterNether.MODID, wallName);
		wall.setTranslationKey(wallName);
		wall.setCreativeTab(BetterNether.BN_TAB);
		Item item = new ItemWoodSign(standing, wall);
		item.setRegistryName(BetterNether.MODID, name);
		item.setTranslationKey(name);
		item.setCreativeTab(BetterNether.BN_TAB);
		return new CompatSignSet(standing, wall, item);
	}

	public static CompatSignSet createHangingSigns(String wood, String name, String wallName)
	{
		ResourceLocation woodId = new ResourceLocation(BetterNether.MODID, wood);
		BlockHangingSign ceiling = new BlockHangingSign(woodId, SoundType.WOOD);
		BlockHangingSign wall = new BlockHangingSign.Wall(woodId, SoundType.WOOD);
		ceiling.setRegistryName(BetterNether.MODID, name);
		ceiling.setTranslationKey(name);
		ceiling.setCreativeTab(BetterNether.BN_TAB);
		wall.setRegistryName(BetterNether.MODID, wallName);
		wall.setTranslationKey(wallName);
		wall.setCreativeTab(BetterNether.BN_TAB);
		Item item = new ItemHangingSign(ceiling, wall);
		item.setRegistryName(BetterNether.MODID, name);
		item.setTranslationKey(name);
		item.setCreativeTab(BetterNether.BN_TAB);
		return new CompatSignSet(ceiling, wall, item);
	}
}
