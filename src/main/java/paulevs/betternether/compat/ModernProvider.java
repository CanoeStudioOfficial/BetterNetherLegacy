package paulevs.betternether.compat;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Farmer's Future Delight content provider adapter interface (FFD-only branch).
 * BetterNether's business code calls this through the ModernCompat bridge.
 */
public interface ModernProvider
{
	/** Provider mod id. */
	String id();

	/** @return true when the block is FFD's lightning rod */
	boolean isLightningRod(Block block);

	/** Looks up a provider block by its registry path. */
	Block findBlock(String path);

	/** Looks up a provider item by its registry path. */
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

	/** Adds a smithing table transform (template + base + addition -> result). */
	void addSmithingTransform(Ingredient template, Ingredient base, Ingredient addition, ItemStack result, String source);
}
