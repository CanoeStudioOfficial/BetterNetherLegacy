package paulevs.betternether.compat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.canoestudio.retrofuturecore.tag.TagRegistry;
import com.canoestudio.retrofuturecore.tag.Tags;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Registers modern-style block/item/biome tags for BetterNether content through RetroFutureCore's tag API.
 */
public final class RetroFutureTags
{
	private static final String[] WOOD_PREFIXES = new String[] {
			"willow_", "stalagnate_", "rubeus_", "wart_", "mushroom_fir_", "anchor_tree_",
			"nether_sakura_", "gloomwood_", "nether_reed_", "nether_mushroom_"
	};

	private static final String[] NETHER_BIOMES = new String[] {
			"nether_api:betternether_NetherBiome",
			"nether_api:betternether_NetherBiomeGravelDesert",
			"nether_api:betternether_NetherBiomeJungle",
			"nether_api:betternether_NetherWartForest",
			"nether_api:betternether_NetherWartForestEdge",
			"nether_api:betternether_NetherBoneReef",
			"nether_api:betternether_NetherGrasslands",
			"nether_api:betternether_NetherMushroomForest",
			"nether_api:betternether_NetherMushroomForestEdge",
			"nether_api:betternether_NetherPoorGrasslands",
			"nether_api:betternether_CrimsonGlowingWoods",
			"nether_api:betternether_CrimsonPinewood",
			"nether_api:betternether_FloodedDeltas",
			"nether_api:betternether_Gloomwood",
			"nether_api:betternether_MagmaLand",
			"nether_api:betternether_NetherSwampland",
			"nether_api:betternether_NetherSwamplandTerraces",
			"nether_api:betternether_OldFungiwoods",
			"nether_api:betternether_OldSwampland",
			"nether_api:betternether_OldWarpedWoods",
			"nether_api:betternether_PoorNetherGrasslands",
			"nether_api:betternether_SoulPlain",
			"nether_api:betternether_SulfuricBoneReef",
			"nether_api:betternether_UpsideDownForest",
			"nether_api:betternether_UpsideDownForestCleared"
	};

	public static void register()
	{
		Map<String, List<String>> blockTags = new HashMap<String, List<String>>();
		Map<String, List<String>> itemTags = new HashMap<String, List<String>>();
		Map<String, List<String>> biomeTags = new HashMap<String, List<String>>();

		for (Block block : ForgeRegistries.BLOCKS)
		{
			ResourceLocation id = block.getRegistryName();
			if (id == null || !"betternether".equals(id.getNamespace()))
			{
				continue;
			}
			addBlockTags(id.getPath(), id.toString(), blockTags, itemTags);
		}

		for (Item item : ForgeRegistries.ITEMS)
		{
			ResourceLocation id = item.getRegistryName();
			if (id == null || !"betternether".equals(id.getNamespace()))
			{
				continue;
			}
			addItemTags(id.getPath(), id.toString(), itemTags);
		}

		// Vanilla / cross-mod tag entries used by BetterNether content.
		addExistingBlock(blockTags, "minecraft:nylium", "retrofuturenetherupdate:crimson_nylium");
		addExistingBlock(blockTags, "minecraft:nylium", "retrofuturenetherupdate:warped_nylium");
		addExistingBlock(blockTags, "minecraft:nylium", "betternether:jungle_grass");
		addExistingBlock(blockTags, "minecraft:nylium", "betternether:mushroom_grass");
		addExistingBlock(blockTags, "minecraft:nylium", "betternether:sepia_mushroom_grass");
		addExistingBlock(blockTags, "minecraft:nylium", "betternether:swampland_grass");

		addExistingBlock(blockTags, "betternether:nether_nylium", "retrofuturenetherupdate:crimson_nylium");
		addExistingBlock(blockTags, "betternether:nether_nylium", "retrofuturenetherupdate:warped_nylium");
		addExistingBlock(blockTags, "betternether:nether_nylium", "betternether:jungle_grass");
		addExistingBlock(blockTags, "betternether:nether_nylium", "betternether:mushroom_grass");
		addExistingBlock(blockTags, "betternether:nether_nylium", "betternether:sepia_mushroom_grass");
		addExistingBlock(blockTags, "betternether:nether_nylium", "betternether:swampland_grass");
		addExistingBlock(blockTags, "betternether:nether_nylium", "betternether:nether_mycelium");
		addExistingBlock(blockTags, "betternether:nether_nylium", "betternether:netherrack_moss");

		addExistingItem(itemTags, "betternether:nether_nylium", "retrofuturenetherupdate:crimson_nylium");
		addExistingItem(itemTags, "betternether:nether_nylium", "retrofuturenetherupdate:warped_nylium");
		addExistingItem(itemTags, "betternether:nether_nylium", "betternether:jungle_grass");
		addExistingItem(itemTags, "betternether:nether_nylium", "betternether:mushroom_grass");
		addExistingItem(itemTags, "betternether:nether_nylium", "betternether:sepia_mushroom_grass");
		addExistingItem(itemTags, "betternether:nether_nylium", "betternether:swampland_grass");
		addExistingItem(itemTags, "betternether:nether_nylium", "betternether:nether_mycelium");
		addExistingItem(itemTags, "betternether:nether_nylium", "betternether:netherrack_moss");

		addExistingBlock(blockTags, "betternether:nether_sand", "betternether:veined_sand");
		addExistingBlock(blockTags, "betternether:nether_sand", "minecraft:soul_sand");
		addExistingItem(itemTags, "betternether:nether_sand", "betternether:veined_sand");
		addExistingItem(itemTags, "betternether:nether_sand", "minecraft:soul_sand");

		addExistingBlock(blockTags, "betternether:nether_farmland", "betternether:farmland");
		addExistingItem(itemTags, "betternether:nether_farmland", "betternether:farmland");
		addExistingBlock(blockTags, "minecraft:supports_crops", "betternether:farmland");
		addExistingBlock(blockTags, "minecraft:grows_crops", "betternether:farmland");

		// Obsidian breaker enchantment: high version uses #c:obsidian.
		addExistingBlock(blockTags, "c:obsidian", "minecraft:obsidian");
		addExistingBlock(blockTags, "c:obsidian", "retrofuturenetherupdate:crying_obsidian");
		addExistingBlock(blockTags, "c:obsidian", "retrofuturecore:crying_obsidian");
		addExistingBlock(blockTags, "c:obsidian", "betternether:blue_crying_obsidian");
		addExistingBlock(blockTags, "c:obsidian", "betternether:weeping_obsidian");
		addExistingBlock(blockTags, "c:obsidian", "betternether:blue_weeping_obsidian");
		addEntry(blockTags, "betternether:obsidian_breaker_mineable", "#c:obsidian");
		addExistingItem(itemTags, "c:obsidian", "minecraft:obsidian");
		addExistingItem(itemTags, "c:obsidian", "retrofuturenetherupdate:crying_obsidian");
		addExistingItem(itemTags, "c:obsidian", "retrofuturecore:crying_obsidian");
		addExistingItem(itemTags, "c:obsidian", "betternether:blue_crying_obsidian");
		addExistingItem(itemTags, "c:obsidian", "betternether:weeping_obsidian");
		addExistingItem(itemTags, "c:obsidian", "betternether:blue_weeping_obsidian");
		addEntry(itemTags, "betternether:obsidian_breaker_mineable", "#c:obsidian");

		String[] fireflyFlowers = new String[] {
				"betternether:nether_grass", "betternether:soul_grass", "betternether:swamp_grass",
				"betternether:black_apple", "betternether:magma_flower", "betternether:soul_vein",
				"betternether:nether_reed_stem", "betternether:ink_bush", "betternether:ink_bush_seed",
				"betternether:potted_plant", "betternether:potted_plant_2",
				"betternether:lumabus_vine", "betternether:golden_lumabus_vine",
				"betternether:whispering_gourd_vine", "betternether:soul_lily",
				"betternether:lumabus_seed", "betternether:golden_lumabus_seed",
				"minecraft:nether_wart"
		};
		for (String name : fireflyFlowers)
		{
			addExistingBlock(blockTags, "betternether:firefly_flowers", name);
			addExistingItem(itemTags, "betternether:firefly_flowers", name);
		}

		// Equipment and repair tags.
		addExistingItem(itemTags, "betternether:cincinnasite/repair", "betternether:cincinnasite_ingot");
		addExistingItem(itemTags, "betternether:cincinnasite_diamond/repair", "minecraft:diamond");
		addExistingItem(itemTags, "betternether:nether_ruby/repair", "betternether:nether_ruby");
		addExistingItem(itemTags, "betternether:flaming_ruby/repair", "betternether:gloomsculk_crystal");
		addExistingItem(itemTags, "betternether:flaming_ruby/repair", "betternether:gloomsculk_geode_crystal");

		String[] pickaxes = new String[] {
				"betternether:cincinnasite_pickaxe", "betternether:cincinnasite_pickaxe_diamond",
				"betternether:nether_ruby_pickaxe", "betternether:flaming_ruby_pickaxe"
		};
		for (String name : pickaxes)
		{
			addExistingItem(itemTags, "betternether:pickaxes", name);
		}
		addEntry(itemTags, "betternether:obsidian_breaker_enchantable", "#betternether:pickaxes");
		addEntry(itemTags, "betternether:obsidian_breaker_primary", "#betternether:pickaxes");

		String[] flamingRubyGear = new String[] {
				"betternether:flaming_ruby_pickaxe", "betternether:flaming_ruby_axe",
				"betternether:flaming_ruby_shovel", "betternether:flaming_ruby_hoe",
				"betternether:flaming_ruby_sword", "betternether:flaming_ruby_spear",
				"betternether:flaming_ruby_helmet", "betternether:flaming_ruby_chestplate",
				"betternether:flaming_ruby_leggings", "betternether:flaming_ruby_boots"
		};
		for (String name : flamingRubyGear)
		{
			addExistingItem(itemTags, "betternether:flaming_ruby_enchantable", name);
			addExistingItem(itemTags, "betternether:flaming_ruby_primary", name);
		}

		addExistingBlock(blockTags, "minecraft:beacon_base_blocks", "betternether:nether_ruby_block");

		for (String biome : NETHER_BIOMES)
		{
			addEntry(biomeTags, "betternether:biome", biome);
			addEntry(biomeTags, "betternether:nether_decorations", biome);
			addEntry(biomeTags, "waystones:has_structure/blackstone_waystone", biome);
		}

		push(TagRegistry.BLOCK, blockTags);
		push(TagRegistry.ITEM, itemTags);
		push(TagRegistry.BIOME, biomeTags);
	}

	private static void addBlockTags(String path, String id, Map<String, List<String>> blockTags, Map<String, List<String>> itemTags)
	{
		boolean terrainGrass = path.equals("jungle_grass") || path.equals("mushroom_grass")
				|| path.equals("sepia_mushroom_grass") || path.equals("swampland_grass");
		boolean plantLike = isPlantLike(path) && !terrainGrass;
		boolean wood = isWoodPath(path) && !plantLike;

		if (path.endsWith("_planks"))
		{
			addBlockAndItem(blockTags, itemTags, "minecraft:planks", id);
			addBlock(blockTags, "minecraft:mineable/axe", id);
		}
		if (path.endsWith("_log") || path.endsWith("_bark") || path.endsWith("_stem") || path.endsWith("_trunk")
				|| path.contains("_stripped_"))
		{
			addBlockAndItem(blockTags, itemTags, "minecraft:logs", id);
			addBlock(blockTags, "minecraft:mineable/axe", id);
		}
		if (path.endsWith("_leaves"))
		{
			addBlockAndItem(blockTags, itemTags, "minecraft:leaves", id);
			addBlock(blockTags, "minecraft:mineable/hoe", id);
		}
		if (path.endsWith("_sapling") || path.endsWith("_seed"))
		{
			addBlockAndItem(blockTags, itemTags, "minecraft:saplings", id);
			addBlock(blockTags, "minecraft:mineable/hoe", id);
		}

		if (wood)
		{
			if (path.endsWith("_stairs") || path.endsWith("_roof_stairs"))
			{
				addBlockAndItem(blockTags, itemTags, "minecraft:stairs", id);
				addBlockAndItem(blockTags, itemTags, "minecraft:wooden_stairs", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else if (path.endsWith("_slab") || path.endsWith("_double_slab") || path.endsWith("_roof_slab")
					|| path.endsWith("_roof_slab_half"))
			{
				addBlockAndItem(blockTags, itemTags, "minecraft:slabs", id);
				addBlockAndItem(blockTags, itemTags, "minecraft:wooden_slabs", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else if (path.endsWith("_fence"))
			{
				addBlockAndItem(blockTags, itemTags, "minecraft:wooden_fences", id);
				addBlockAndItem(blockTags, itemTags, "minecraft:fences", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else if (path.endsWith("_fence_gate") || path.endsWith("_gate"))
			{
				addBlockAndItem(blockTags, itemTags, "minecraft:fence_gates", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else if (path.endsWith("_door"))
			{
				addBlockAndItem(blockTags, itemTags, "minecraft:wooden_doors", id);
				addBlockAndItem(blockTags, itemTags, "minecraft:doors", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else if (path.endsWith("_trapdoor"))
			{
				addBlockAndItem(blockTags, itemTags, "minecraft:wooden_trapdoors", id);
				addBlockAndItem(blockTags, itemTags, "minecraft:trapdoors", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else if (path.endsWith("_button"))
			{
				addBlockAndItem(blockTags, itemTags, "minecraft:buttons", id);
				addBlockAndItem(blockTags, itemTags, "minecraft:wooden_buttons", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else if (path.endsWith("_pressure_plate") || path.endsWith("_plate"))
			{
				addBlockAndItem(blockTags, itemTags, "minecraft:pressure_plates", id);
				addBlockAndItem(blockTags, itemTags, "minecraft:wooden_pressure_plates", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else if (path.endsWith("_sign") || path.endsWith("_wall_sign") || path.endsWith("_hanging_sign"))
			{
				addBlockAndItem(blockTags, itemTags, "minecraft:signs", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else if (path.endsWith("_wall"))
			{
				addBlock(blockTags, "minecraft:walls", id);
				addBlock(blockTags, "minecraft:wall_post_override", id);
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
			else
			{
				addBlock(blockTags, "minecraft:mineable/axe", id);
			}
		}

		if (terrainGrass)
		{
			addBlockAndItem(blockTags, itemTags, "betternether:nether_nylium", id);
			addBlock(blockTags, "minecraft:nylium", id);
			addBlock(blockTags, "minecraft:mineable/pickaxe", id);
		}

		if (path.equals("nether_mycelium") || path.equals("netherrack_moss"))
		{
			addBlockAndItem(blockTags, itemTags, "betternether:nether_nylium", id);
			addBlock(blockTags, "minecraft:mineable/pickaxe", id);
		}
		if (path.equals("veined_sand"))
		{
			addBlockAndItem(blockTags, itemTags, "betternether:nether_sand", id);
			addBlock(blockTags, "minecraft:mineable/shovel", id);
		}
		if (path.contains("farmland"))
		{
			addBlockAndItem(blockTags, itemTags, "betternether:nether_farmland", id);
			addBlock(blockTags, "minecraft:supports_crops", id);
			addBlock(blockTags, "minecraft:grows_crops", id);
			addBlock(blockTags, "minecraft:mineable/axe", id);
		}

		if (path.contains("obsidian") && !path.endsWith("_glass_pane") && !path.endsWith("_pane"))
		{
			addBlockAndItem(blockTags, itemTags, "c:obsidian", id);
			addBlock(blockTags, "minecraft:mineable/pickaxe", id);
			addBlock(blockTags, "minecraft:needs_diamond_tool", id);
		}
		if (path.contains("ore"))
		{
			addBlock(blockTags, "minecraft:mineable/pickaxe", id);
			if (path.contains("nether_ruby"))
			{
				addBlock(blockTags, "minecraft:needs_diamond_tool", id);
			}
			else
			{
				addBlock(blockTags, "minecraft:needs_iron_tool", id);
			}
		}
		if (isStoneLike(path) && !path.contains("obsidian"))
		{
			addBlock(blockTags, "minecraft:mineable/pickaxe", id);
		}
		if (path.startsWith("cincinnasite") || path.startsWith("nether_ruby") || path.startsWith("adamantium"))
		{
			addBlock(blockTags, "minecraft:mineable/pickaxe", id);
		}
		if (path.endsWith("_stairs") && !wood)
		{
			addBlockAndItem(blockTags, itemTags, "minecraft:stairs", id);
		}
		if (path.endsWith("_slab") && !wood)
		{
			addBlockAndItem(blockTags, itemTags, "minecraft:slabs", id);
		}
		if (path.endsWith("_wall"))
		{
			addBlock(blockTags, "minecraft:walls", id);
			addBlock(blockTags, "minecraft:wall_post_override", id);
			if (!wood)
			{
				addBlock(blockTags, "minecraft:mineable/pickaxe", id);
			}
		}
		if (!wood && path.endsWith("_button"))
		{
			addBlockAndItem(blockTags, itemTags, "minecraft:buttons", id);
			addBlockAndItem(blockTags, itemTags, "minecraft:stone_buttons", id);
		}
		if (!wood && (path.endsWith("_pressure_plate") || path.endsWith("_plate")))
		{
			addBlockAndItem(blockTags, itemTags, "minecraft:pressure_plates", id);
			addBlockAndItem(blockTags, itemTags, "minecraft:stone_pressure_plates", id);
		}
		if (plantLike)
		{
			addBlock(blockTags, "minecraft:mineable/hoe", id);
			addBlock(blockTags, "minecraft:mineable/shears", id);
			addBlock(blockTags, "minecraft:flowers", id);
			addBlockAndItem(blockTags, itemTags, "minecraft:small_flowers", id);
		}
	}

	private static boolean isWoodPath(String path)
	{
		if (path.endsWith("_leaves") || path.endsWith("_sapling") || path.endsWith("_seed") || path.endsWith("_vine"))
		{
			return false;
		}
		if (path.contains("obsidian") || path.contains("quartz") || path.contains("basalt")
				|| path.contains("blackstone") || path.contains("cincinnasite") || path.contains("nether_ruby")
				|| path.contains("adamantium") || path.contains("sandstone") || path.contains("netherrack")
				|| path.contains("farmland") || path.contains("veined_sand") || path.contains("mycelium"))
		{
			return false;
		}
		for (String prefix : WOOD_PREFIXES)
		{
			if (path.startsWith(prefix))
			{
				return true;
			}
		}
		return path.equals("stalagnate") || path.equals("wart") || path.equals("willow") || path.equals("rubeus");
	}

	private static boolean isPlantLike(String path)
	{
		if (path.equals("netherrack_moss") || path.equals("nether_mycelium") || path.equals("gloomwood_bleached_leaves")
				|| path.equals("gloomwood_leaves"))
		{
			return false;
		}
		if (path.startsWith("mushroom_fir_") || path.startsWith("nether_mushroom_") || path.startsWith("gloomwood_")
				&& !path.endsWith("_leaves") && !path.endsWith("_sapling"))
		{
			if (!path.equals("gloomwisp_vine") && !path.endsWith("_leaves") && !path.endsWith("_sapling"))
			{
				return false;
			}
		}
		return path.contains("grass") || path.contains("fern") || path.contains("flower") || path.contains("mushroom")
				|| path.contains("plant") || path.contains("bush") || path.contains("vine") || path.contains("seed")
				|| path.contains("cactus") || path.contains("agave") || path.contains("gourd")
				|| path.contains("lumabus") || path.contains("lily") || path.contains("apple")
				|| path.contains("soul_vein") || path.equals("nether_reed") || path.equals("nether_mushroom")
				|| path.equals("gloomsculk_vine") || path.equals("gloomwisp_vine")
				|| path.equals("anchor_tree_vine") || path.equals("willow_branch") || path.equals("rubeus_cone")
				|| path.equals("wart_roots") || path.equals("gloomgrass") || path.equals("pale_gloomgrass");
	}

	private static boolean isStoneLike(String path)
	{
		return path.contains("brick") || path.contains("quartz") || path.contains("basalt")
				|| path.contains("blackstone") || path.contains("glass") || path.contains("sandstone")
				|| path.contains("tile") || path.contains("netherrack") || path.contains("anvil")
				|| path.contains("lantern") || path.contains("forge") || path.contains("furnace")
				|| path.contains("chain") || path.contains("bars") || path.contains("pillar")
				|| path.contains("pedestal") || path.contains("frame") || path.contains("carved")
				|| path.contains("statue") || path.contains("fire_bowl") || path.endsWith("_pot")
				|| path.contains("stalactite") || path.contains("speleothem") || path.contains("eyeball")
				|| path.contains("gloomsculk") && !path.endsWith("_vine")
				|| path.equals("bone_block") || path.equals("bone_tile") || path.equals("bone_stairs")
				|| path.equals("bone_slab") || path.equals("bone_wall") || path.equals("bone_button")
				|| path.equals("bone_plate") || path.equals("bone_cincinnasite_door") || path.equals("bone_reed_door")
				|| path.equals("reeds_block") || path.equals("block_eyeball") || path.equals("block_eyeball_small");
	}

	private static void addItemTags(String path, String id, Map<String, List<String>> itemTags)
	{
		if (path.contains("sword"))
		{
			add(itemTags, "minecraft:swords", id);
			add(itemTags, "minecraft:tools", id);
			add(itemTags, "minecraft:enchantable/weapon", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("pickaxe") || path.contains("hammer"))
		{
			add(itemTags, "minecraft:pickaxes", id);
			add(itemTags, "minecraft:tools", id);
			add(itemTags, "minecraft:enchantable/mining", id);
			add(itemTags, "minecraft:enchantable/mining_loot", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("axe"))
		{
			add(itemTags, "minecraft:axes", id);
			add(itemTags, "minecraft:tools", id);
			add(itemTags, "minecraft:enchantable/mining", id);
			add(itemTags, "minecraft:enchantable/mining_loot", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("shovel") || path.contains("excavator"))
		{
			add(itemTags, "minecraft:shovels", id);
			add(itemTags, "minecraft:tools", id);
			add(itemTags, "minecraft:enchantable/mining", id);
			add(itemTags, "minecraft:enchantable/mining_loot", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("hoe"))
		{
			add(itemTags, "minecraft:hoes", id);
			add(itemTags, "minecraft:tools", id);
			add(itemTags, "minecraft:enchantable/mining", id);
			add(itemTags, "minecraft:enchantable/mining_loot", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("spear"))
		{
			add(itemTags, "minecraft:spears", id);
			add(itemTags, "minecraft:tools", id);
			add(itemTags, "minecraft:enchantable/weapon", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("shears"))
		{
			add(itemTags, "minecraft:shears", id);
			add(itemTags, "minecraft:tools", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("helmet"))
		{
			add(itemTags, "minecraft:head_armor", id);
			add(itemTags, "minecraft:armor", id);
			add(itemTags, "minecraft:enchantable/armor", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("chestplate"))
		{
			add(itemTags, "minecraft:chest_armor", id);
			add(itemTags, "minecraft:armor", id);
			add(itemTags, "minecraft:enchantable/armor", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("leggings"))
		{
			add(itemTags, "minecraft:leg_armor", id);
			add(itemTags, "minecraft:armor", id);
			add(itemTags, "minecraft:enchantable/armor", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.contains("boots"))
		{
			add(itemTags, "minecraft:foot_armor", id);
			add(itemTags, "minecraft:armor", id);
			add(itemTags, "minecraft:enchantable/armor", id);
			add(itemTags, "minecraft:enchantable/durability", id);
		}
		if (path.endsWith("_bow") || path.contains("_bow_"))
		{
			add(itemTags, "minecraft:bows", id);
			add(itemTags, "minecraft:enchantable/bow", id);
		}
	}

	private static boolean exists(TagRegistry registry, String entry)
	{
		if (entry.startsWith("#"))
		{
			return true;
		}
		ResourceLocation id = new ResourceLocation(entry);
		if (registry == TagRegistry.BLOCK)
		{
			return ForgeRegistries.BLOCKS.containsKey(id);
		}
		if (registry == TagRegistry.ITEM)
		{
			return ForgeRegistries.ITEMS.containsKey(id);
		}
		return true;
	}

	private static void addExistingBlock(Map<String, List<String>> map, String tag, String id)
	{
		if (exists(TagRegistry.BLOCK, id))
		{
			add(map, tag, id);
		}
	}

	private static void addExistingItem(Map<String, List<String>> map, String tag, String id)
	{
		if (exists(TagRegistry.ITEM, id))
		{
			add(map, tag, id);
		}
	}

	private static void addBlock(Map<String, List<String>> map, String tag, String id)
	{
		add(map, tag, id);
	}

	private static void addBlockAndItem(Map<String, List<String>> blockTags, Map<String, List<String>> itemTags, String tag, String id)
	{
		add(blockTags, tag, id);
		add(itemTags, tag, id);
	}

	private static void addEntry(Map<String, List<String>> map, String tag, String entry)
	{
		add(map, tag, entry);
	}

	private static void add(Map<String, List<String>> map, String tag, String entry)
	{
		List<String> list = map.get(tag);
		if (list == null)
		{
			list = new ArrayList<String>();
			map.put(tag, list);
		}
		if (!list.contains(entry))
		{
			list.add(entry);
		}
	}

	private static void push(TagRegistry registry, Map<String, List<String>> tags)
	{
		for (Map.Entry<String, List<String>> e : tags.entrySet())
		{
			Tags.add(registry, e.getKey(), e.getValue().toArray(new String[e.getValue().size()]));
		}
	}
}
