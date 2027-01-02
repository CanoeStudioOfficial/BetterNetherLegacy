package paulevs.betternether.compat;

import com.canoestudio.retrofuturecore.api.CoreApi;
import com.canoestudio.retrofuturecore.api.HangingSignItem;
import com.canoestudio.retrofuturecore.api.ModernContent;
import com.canoestudio.retrofuturecore.api.RetroFutureContent;
import com.canoestudio.retrofuturecore.api.ShelfItem;
import com.canoestudio.retrofuturecore.api.SpearItem;
import com.canoestudio.retrofuturecore.tag.TagRegistry;
import com.canoestudio.retrofuturecore.tag.Tags;
import com.canoestudio.retrofuturelushcave.copper.BlockLightningRod;
import com.canoestudio.retrofuturetrailsandtales.bookshelf.BlockChiseledBookshelf;
import com.canoestudio.retrofuturetrailsandtales.bookshelf.BookshelfContent;
import com.canoestudio.retrofuturetrailsandtales.hangingsign.BlockHangingSign;
import com.canoestudio.retrofuturetrailsandtales.hangingsign.HangingSignContent;
import com.canoestudio.retrofuturetrailsandtales.hangingsign.ItemHangingSign;
import com.canoestudio.retrofuturetrickytrials.shelf.BlockShelf;
import com.canoestudio.retrofuturetrickytrials.shelf.ShelfContent;
import com.google.gson.JsonObject;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.items.BoatsRegister;
import paulevs.betternether.items.SpearRegister;
import paulevs.betternether.loot.RetroFutureBlockLoot;

/**
 * RetroFuture 提供方适配器。所有反射/可选类都留在具体方法内部，只有选中 RF 路径时才会调用。
 */
public final class RetroFutureProvider implements ModernProvider
{
	public static final RetroFutureProvider INSTANCE = new RetroFutureProvider();

	private RetroFutureProvider() {}

	@Override
	public String id()
	{
		return "retrofuturecore";
	}

	@Override
	public boolean isLightningRod(Block block)
	{
		return BlockLightningRod.class.isInstance(block);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean spawnTear(World world, double x, double y, double z)
	{
		try
		{
			Class<?> type = Class.forName("paulevs.betternether.client.RetroFutureClientCompat");
			return Boolean.TRUE.equals(type.getMethod("spawnTear", World.class, double.class, double.class, double.class)
					.invoke(null, world, x, y, z));
		}
		catch (Throwable ignored)
		{
			return false;
		}
	}

	@Override
	public Block findBlock(String path)
	{
		Block block = RetroFutureContent.block("retrofuturecore", path);
		return block == Blocks.AIR ? null : block;
	}

	@Override
	public Item findItem(String path)
	{
		Item item = RetroFutureContent.item("retrofuturecore", path);
		return item == Items.AIR ? null : item;
	}

	@Override
	public CompatSignSet registerWoodSigns(String wood, String name, String wallName, MapColor planksColor, MapColor barkColor)
	{
		return RetroFutureSignCompat.registerWoodSigns(wood, name, wallName, planksColor, barkColor);
	}

	@Override
	public CompatSignSet registerHangingSigns(String wood, String name, String wallName)
	{
		if (!HangingSignContent.enabled())
		{
			return null;
		}
		RegistryEvent.Register<Block> blockEvent = ModernCompat.registerEvent(ForgeRegistries.BLOCKS);
		RegistryEvent.Register<Item> itemEvent = ModernCompat.registerEvent(ForgeRegistries.ITEMS);
		ResourceLocation signId = new ResourceLocation(BetterNether.MODID, name);
		ResourceLocation wallId = new ResourceLocation(BetterNether.MODID, wallName);
		BlockHangingSign.Ceiling ceiling = HangingSignItem.ceiling(wood, BetterNether.MODID, SoundType.WOOD);
		BlockHangingSign.Wall wall = HangingSignItem.wall(wood, BetterNether.MODID, SoundType.WOOD);
		ceiling.setRegistryName(signId);
		wall.setRegistryName(wallId);
		blockEvent.getRegistry().register(ceiling);
		blockEvent.getRegistry().register(wall);
		ItemHangingSign item = HangingSignItem.register(itemEvent, signId, ceiling, wall);
		ceiling.setTranslationKey(name);
		wall.setTranslationKey(wallName);
		ceiling.setCreativeTab(BetterNether.BN_TAB);
		wall.setCreativeTab(BetterNether.BN_TAB);
		item.setTranslationKey(name);
		item.setCreativeTab(BetterNether.BN_TAB);
		return new CompatSignSet(ceiling, wall, item);
	}

	@Override
	public boolean supportsChiseledBookshelf()
	{
		try
		{
			return BookshelfContent.enabled();
		}
		catch (Throwable ignored)
		{
			return true;
		}
	}

	@Override
	public boolean supportsShelf()
	{
		try
		{
			return ShelfContent.enabled();
		}
		catch (Throwable ignored)
		{
			return true;
		}
	}

	@Override
	public boolean supportsSpears()
	{
		try
		{
			return SpearItem.enabled();
		}
		catch (Throwable ignored)
		{
			return true;
		}
	}

	@Override
	public CompatBlockItem registerChiseledBookshelf(String name)
	{
		ResourceLocation id = new ResourceLocation(BetterNether.MODID, name);
		BlockChiseledBookshelf block = ModernContent.block(ForgeRegistries.BLOCKS, id,
				RetroFutureFurnitureCompat.createChiseledBookshelfBlock(), "axe");
		ModernContent.multipart(block);
		ItemBlock item = ModernContent.blockItem(ForgeRegistries.ITEMS, block, new ItemBlock(block));
		// Keep BN's legacy translation keys and creative tab after RF's public registration.
		block.setTranslationKey(name);
		item.setTranslationKey(name);
		block.setCreativeTab(BetterNether.BN_TAB);
		item.setCreativeTab(BetterNether.BN_TAB);
		return new CompatBlockItem(block, item);
	}

	@Override
	public CompatBlockItem registerShelf(String name, String wood, MapColor color)
	{
		ResourceLocation id = new ResourceLocation(BetterNether.MODID, name);
		BlockShelf block = ShelfItem.registerBlock(ModernCompat.registerEvent(ForgeRegistries.BLOCKS), id,
				RetroFutureFurnitureCompat.createShelfBlock(wood, color));
		ModernContent.multipart(block);
		ShelfContent.ItemShelf item = ShelfItem.register(ModernCompat.registerEvent(ForgeRegistries.ITEMS), id, block);
		block.setTranslationKey(name);
		item.setTranslationKey(name);
		block.setCreativeTab(BetterNether.BN_TAB);
		item.setCreativeTab(BetterNether.BN_TAB);
		return new CompatBlockItem(block, item);
	}

	@Override
	public void registerSpears()
	{
		SpearRegister.registerSpears();
	}

	@Override
	public void registerBoats()
	{
		BoatsRegister.register();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBoatRender()
	{
		BoatsRegister.registerRender();
	}

	@Override
	public void registerArmorTrims()
	{
		RetroFutureArmorTrimsCompat.register();
	}

	@Override
	public JsonObject getLootTableJson(String id)
	{
		return CoreApi.modernLootTable(id);
	}

	@Override
	public void registerLoot()
	{
		// Expose BN's modern block loot tables through RetroFuture's public loot API so data
		// packs and CoreApi loot edits can see/tweak them on the RF path.
		CoreApi.registerLootTableSource(id -> {
			if (id != null && id.startsWith("betternether:blocks/"))
			{
				return RetroFutureBlockLoot.loadRawTableJson(id.substring("betternether:blocks/".length()));
			}
			return null;
		});
		RetroFutureLegacyLoot.register();
		RetroFutureBlockLoot.register();
	}

	@Override
	public void addBiomeTag(String tag, String... ids)
	{
		Tags.add(TagRegistry.BIOME, tag, ids);
	}

	@Override
	public void addSmithingTransform(Ingredient template, Ingredient base, Ingredient addition, ItemStack result, String source)
	{
		CoreApi.addSmithingTransform(template, base, addition, result, source);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClientPreInit()
	{
		invokeClientCompat("registerCore");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerClientInit()
	{
		// Unified RetroFuture binds its own shelf/sign renderers; BN only binds its custom BF Sign tile in preInit.
	}

	private static void invokeClientCompat(String method)
	{
		try
		{
			Class<?> type = Class.forName("paulevs.betternether.client.RetroFutureClientCompat");
			type.getMethod(method).invoke(null);
		}
		catch (Throwable ignored)
		{
		}
	}
}
