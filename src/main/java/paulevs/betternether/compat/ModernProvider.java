package paulevs.betternether.compat;

import com.google.gson.JsonObject;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 高版本内容提供方适配器接口：RetroFuture 实现，
 * BetterNether 的业务代码只通过 ModernCompat 桥接层调用，不直接分支到具体模组。
 */
public interface ModernProvider
{
	/** Provider mod id (farmers_future_delight on the FFD branch). */
	String id();

	/** @return true when the block is this provider's lightning rod */
	boolean isLightningRod(Block block);

	/** Client-only particle hook; returns true when a provider particle handled the spawn. */
	@SideOnly(Side.CLIENT)
	boolean spawnTear(World world, double x, double y, double z);

	/** Looks up a provider block by its registry path (uses RetroFutureContent on the RF path). */
	Block findBlock(String path);

	/** Looks up a provider item by its registry path (uses RetroFutureContent on the RF path). */
	Item findItem(String path);

	CompatSignSet registerWoodSigns(String wood, String name, String wallName, MapColor planksColor, MapColor barkColor);

	CompatSignSet registerHangingSigns(String wood, String name, String wallName);

	CompatBlockItem registerChiseledBookshelf(String name);

	CompatBlockItem registerShelf(String name, String wood, MapColor color);

	boolean supportsChiseledBookshelf();

	boolean supportsShelf();

	boolean supportsSpears();

	void registerSpears();

	void registerBoats();

	@SideOnly(Side.CLIENT)
	void registerBoatRender();

	void registerArmorTrims();

	void registerLoot();

	/** Returns a modern JSON loot table by id when the provider offers a modern loot table API. */
	JsonObject getLootTableJson(String id);

	/** Adds biome ids to a provider's biome tag (RetroFuture tag API on RF path). */
	void addBiomeTag(String tag, String... ids);

	/** Adds a smithing table transform (template + base + addition -> result). */
	void addSmithingTransform(Ingredient template, Ingredient base, Ingredient addition, ItemStack result, String source);

	@SideOnly(Side.CLIENT)
	void registerClientPreInit();

	@SideOnly(Side.CLIENT)
	void registerClientInit();
}
