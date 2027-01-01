package paulevs.betternether.blocks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.compat.ModernCompat;

/**
 * 结构模板与树形生成在缺少 RetroFuture（或对应模块）时的方块回退解析。
 * 解析顺序：原注册名可用 -> RetroFuture 回填命名空间 -> 1.12.2/本模组等价方块。
 */
public final class BlockFallback
{
	private static final Map<String, String> CACHE = new ConcurrentHashMap<String, String>();
	private static final String[] WOOD_PREFIXES = new String[] {
			"gloomwood_dark", "gloomwood_transition", "anchor_tree", "mushroom_fir",
			"nether_mushroom", "nether_reed", "nether_sakura", "stalagnate", "gloomwood",
			"rubeus", "wart", "willow"
	};

	private BlockFallback() {}

	public static Block get(String id)
	{
		String resolved = resolve(id);
		if (resolved == null)
		{
			return Blocks.AIR;
		}
		Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(resolved));
		return block == null ? Blocks.AIR : block;
	}

	public static String resolve(String id)
	{
		if (id == null || id.isEmpty())
		{
			return null;
		}
		String cached = CACHE.get(id);
		if (cached != null)
		{
			return cached.isEmpty() ? null : cached;
		}
		String result = resolveInternal(normalize(id), 0);
		CACHE.put(id, result == null ? "" : result);
		return result;
	}

	public static boolean exists(String id)
	{
		return id != null && isRegistered(normalize(id));
	}

	private static String normalize(String id)
	{
		return id.indexOf(':') >= 0 ? id : "minecraft:" + id;
	}

	private static boolean isRegistered(String id)
	{
		try
		{
			Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
			return block != null;
		}
		catch (Exception e)
		{
			return false;
		}
	}

	private static String resolveInternal(String id, int depth)
	{
		if (depth > 6 || id == null)
		{
			return null;
		}
		if (isRegistered(id))
		{
			return id;
		}
		int split = id.indexOf(':');
		String namespace = split > 0 ? id.substring(0, split) : "minecraft";
		String path = split > 0 ? id.substring(split + 1) : id;
		String mapped;
		if ("minecraft".equals(namespace))
		{
			mapped = mapMinecraft(path);
		}
		else if ("betternether".equals(namespace))
		{
			mapped = mapBetterNether(path);
		}
		else
		{
			mapped = null;
		}
		if (mapped == null)
		{
			return null;
		}
		mapped = normalize(mapped);
		if (mapped.equals(id))
		{
			return null;
		}
		return resolveInternal(mapped, depth + 1);
	}

	private static String firstRegistered(String first, String second)
	{
		if (first != null && isRegistered(first))
		{
			return first;
		}
		if (second != null && isRegistered(second))
		{
			return second;
		}
		return null;
	}

	private static String mapMinecraft(String path)
	{
		// 1.12.2 与高版本原版命名差异
		if ("nether_bricks".equals(path)) return "minecraft:nether_brick";
		if ("red_nether_bricks".equals(path)) return "minecraft:red_nether_brick";
		if ("spawner".equals(path)) return "minecraft:mob_spawner";
		if ("repeater".equals(path)) return "minecraft:unpowered_repeater";
		if ("cobweb".equals(path)) return "minecraft:web";
		if ("mushroom_stem".equals(path)) return "minecraft:brown_mushroom_block";
		if ("skeleton_skull".equals(path) || "wither_skeleton_skull".equals(path)
				|| "zombie_head".equals(path) || "player_head".equals(path)
				|| "creeper_head".equals(path) || "dragon_head".equals(path))
		{
			return "minecraft:skull";
		}
		// 高版本回填模组（RetroFuture 或 Farmer's Future Delight，二者只能二选一）
		Block modern = ModernCompat.findBlock("minecraft:" + path);
		if (modern != null && modern.getRegistryName() != null)
		{
			return modern.getRegistryName().toString();
		}

		if ("nether_brick_slab".equals(path) || "red_nether_brick_slab".equals(path))
		{
			return firstRegistered("betternether:nether_brick_tile_slab_half", "minecraft:stone_slab");
		}
		if ("red_nether_brick_stairs".equals(path))
		{
			return firstRegistered("betternether:nether_brick_tile_stairs", "minecraft:nether_brick_stairs");
		}
		if ("iron_chain".equals(path))
		{
			return firstRegistered("betternether:cincinnasite_chain", null);
		}

		// 无可用高版本回填模组时的等价回退
		if ("crimson_stem".equals(path) || "stripped_crimson_stem".equals(path)
				|| "crimson_hyphae".equals(path) || "stripped_crimson_hyphae".equals(path))
		{
			return firstRegistered("betternether:nether_mushroom_stem", "betternether:stalagnate_stem");
		}
		if ("warped_stem".equals(path) || "stripped_warped_stem".equals(path)
				|| "warped_hyphae".equals(path) || "stripped_warped_hyphae".equals(path))
		{
			return firstRegistered("betternether:stalagnate_stem", null);
		}
		if ("warped_wart_block".equals(path) || "crimson_wart_block".equals(path))
		{
			return "minecraft:nether_wart_block";
		}
		if ("shroomlight".equals(path)) return "minecraft:glowstone";
		if ("weeping_vines".equals(path) || "weeping_vines_plant".equals(path)
				|| "twisting_vines".equals(path) || "twisting_vines_plant".equals(path))
		{
			return firstRegistered("betternether:black_vine", "minecraft:vine");
		}
		if ("soul_soil".equals(path)) return "minecraft:soul_sand";
		if ("soul_fire".equals(path)) return "minecraft:fire";
		if ("soul_torch".equals(path)) return "minecraft:torch";
		if ("soul_lantern".equals(path))
		{
			return firstRegistered("betternether:cincinnasite_lantern_small", "minecraft:glowstone");
		}
		if ("crying_obsidian".equals(path) || "ancient_debris".equals(path) || "respawn_anchor".equals(path))
		{
			return "minecraft:obsidian";
		}
		if ("basalt".equals(path) || "polished_basalt".equals(path) || "smooth_basalt".equals(path)
				|| "blackstone".equals(path) || "polished_blackstone".equals(path)
				|| "chiseled_polished_blackstone".equals(path) || "polished_blackstone_bricks".equals(path)
				|| "polished_blackstone_brick".equals(path))
		{
			return firstRegistered("betternether:basalt_bricks", "minecraft:netherrack");
		}
		if ("blackstone_stairs".equals(path) || "polished_blackstone_stairs".equals(path)
				|| "polished_blackstone_brick_stairs".equals(path))
		{
			return firstRegistered("betternether:basalt_bricks_stairs", "minecraft:nether_brick_stairs");
		}
		if ("blackstone_slab".equals(path) || "polished_blackstone_slab".equals(path)
				|| "polished_blackstone_brick_slab".equals(path))
		{
			return firstRegistered("betternether:basalt_bricks_slab_half", "minecraft:stone_slab");
		}
		if ("blackstone_wall".equals(path) || "polished_blackstone_wall".equals(path)
				|| "polished_blackstone_brick_wall".equals(path))
		{
			return firstRegistered("betternether:basalt_bricks_wall", null);
		}
		if ("quartz_bricks".equals(path)) return "minecraft:quartz_block";
		if ("cracked_nether_bricks".equals(path) || "chiseled_nether_bricks".equals(path))
		{
			return "minecraft:nether_brick";
		}
		return null;
	}

	private static String mapBetterNether(String path)
	{
		if ("potted_plant_1".equals(path))
		{
			return firstRegistered("betternether:potted_plant_2", "betternether:potted_plant");
		}
		if ("stalagnate_bowl_placed".equals(path)) return "betternether:stalagnate_bowl";
		if ("quartz_stained_glass_framed".equals(path)) return "betternether:quartz_glass_framed";

		// 阴暗木深色树皮带与普通树皮区分，避免退化为同一种木头
		if ("gloomwood_dark_log".equals(path))
		{
			return firstRegistered("betternether:stalagnate_bark", "betternether:stalagnate_stem");
		}
		if ("gloomwood_log".equals(path)) return "betternether:stalagnate_stem";

		if ("chair_cincinnasite".equals(path) || "bar_stool_cincinnasite".equals(path))
		{
			return firstRegistered("betternether:cincinnasite_stairs", "minecraft:oak_stairs");
		}
		if ("taburet_cincinnasite".equals(path))
		{
			return firstRegistered("betternether:cincinnasite_slab_half", "minecraft:stone_slab");
		}

		for (String wood : WOOD_PREFIXES)
		{
			if (path.startsWith(wood + "_"))
			{
				String mapped = mapWoodSuffix(wood, path.substring(wood.length() + 1));
				if (mapped != null)
				{
					return mapped;
				}
			}
		}

		// 家具等通用后缀回退
		if (path.endsWith("_chest")) return "minecraft:chest";
		if (path.endsWith("_barrel")) return "minecraft:chest";
		if (path.endsWith("_shelf") || path.endsWith("_chiseled_bookshelf")) return "minecraft:bookshelf";
		if (path.endsWith("_crafting_table")) return "minecraft:crafting_table";
		if (path.endsWith("_composter")) return "minecraft:cauldron";
		if (path.endsWith("_chair") || path.endsWith("_bar_stool"))
		{
			return firstRegistered("betternether:stalagnate_planks_stairs", "minecraft:oak_stairs");
		}
		if (path.endsWith("_taburet"))
		{
			return firstRegistered("betternether:stalagnate_planks_slab_half", "minecraft:stone_slab");
		}
		return null;
	}

	private static String mapWoodSuffix(String wood, String suffix)
	{
		if ("nether_reed".equals(wood))
		{
			if ("planks".equals(suffix)) return "betternether:reeds_block";
			if ("stairs".equals(suffix)) return "betternether:reeds_stairs";
			if ("slab".equals(suffix)) return "betternether:reeds_slab_half";
			if ("double_slab".equals(suffix) || "slab_double".equals(suffix)) return "betternether:reeds_slab_double";
			if ("fence".equals(suffix)) return "betternether:reeds_fence";
			if ("gate".equals(suffix)) return "betternether:reeds_gate";
			if ("plate".equals(suffix)) return "betternether:reeds_plate";
			if ("button".equals(suffix)) return "betternether:reeds_button";
			if ("door".equals(suffix)) return firstRegistered("betternether:bone_reed_door", null);
			if ("trapdoor".equals(suffix)) return "minecraft:trapdoor";
			if ("ladder".equals(suffix)) return firstRegistered("betternether:reeds_ladder", "minecraft:ladder");
			if ("chest".equals(suffix)) return "minecraft:chest";
			if ("chair".equals(suffix) || "bar_stool".equals(suffix))
				return firstRegistered("betternether:stalagnate_planks_stairs", "minecraft:oak_stairs");
			if ("taburet".equals(suffix))
				return firstRegistered("betternether:stalagnate_planks_slab_half", "minecraft:stone_slab");
			if ("log".equals(suffix) || "stem".equals(suffix))
				return firstRegistered("betternether:stalagnate_stem", null);
			if ("stripped_log".equals(suffix) || "stripped_stem".equals(suffix)
					|| "bark".equals(suffix) || "stripped_bark".equals(suffix))
				return firstRegistered("betternether:stalagnate_bark", "betternether:stalagnate_stem");
			if ("roof".equals(suffix)) return firstRegistered("betternether:nether_reed_roof", "betternether:stalagnate_roof");
			if ("roof_stairs".equals(suffix)) return firstRegistered("betternether:nether_reed_roof_stairs", "betternether:stalagnate_roof_stairs");
			if ("roof_slab_half".equals(suffix)) return firstRegistered("betternether:nether_reed_roof_slab_half", "betternether:stalagnate_roof_slab_half");
			return null;
		}

		if ("planks".equals(suffix)) return "betternether:stalagnate_planks";
		if ("stairs".equals(suffix)) return "betternether:stalagnate_planks_stairs";
		if ("slab".equals(suffix)) return "betternether:stalagnate_planks_slab_half";
		if ("double_slab".equals(suffix) || "slab_double".equals(suffix)) return "betternether:stalagnate_planks_slab_double";
		if ("fence".equals(suffix)) return "betternether:stalagnate_planks_fence";
		if ("gate".equals(suffix)) return "betternether:stalagnate_planks_gate";
		if ("plate".equals(suffix)) return "betternether:stalagnate_planks_plate";
		if ("button".equals(suffix)) return "betternether:stalagnate_planks_button";
		if ("door".equals(suffix)) return firstRegistered("betternether:bone_reed_door", null);
		if ("trapdoor".equals(suffix)) return "minecraft:trapdoor";
		if ("ladder".equals(suffix)) return firstRegistered("betternether:reeds_ladder", "minecraft:ladder");
		if ("chest".equals(suffix)) return "minecraft:chest";
		if ("barrel".equals(suffix)) return "minecraft:chest";
		if ("shelf".equals(suffix) || "chiseled_bookshelf".equals(suffix)) return "minecraft:bookshelf";
		if ("crafting_table".equals(suffix)) return "minecraft:crafting_table";
		if ("composter".equals(suffix)) return "minecraft:cauldron";
		if ("chair".equals(suffix) || "bar_stool".equals(suffix))
			return firstRegistered("betternether:stalagnate_planks_stairs", "minecraft:oak_stairs");
		if ("taburet".equals(suffix))
			return firstRegistered("betternether:stalagnate_planks_slab_half", "minecraft:stone_slab");
		if ("log".equals(suffix) || "stem".equals(suffix))
			return firstRegistered("betternether:stalagnate_stem", null);
		if ("stripped_log".equals(suffix) || "stripped_stem".equals(suffix)
				|| "bark".equals(suffix) || "stripped_bark".equals(suffix)
				|| "hyphae".equals(suffix) || "stripped_hyphae".equals(suffix) || "wood".equals(suffix))
			return firstRegistered("betternether:stalagnate_bark", "betternether:stalagnate_stem");
		if ("roof".equals(suffix)) return firstRegistered("betternether:stalagnate_roof", null);
		if ("roof_stairs".equals(suffix)) return firstRegistered("betternether:stalagnate_roof_stairs", null);
		if ("roof_slab_half".equals(suffix)) return firstRegistered("betternether:stalagnate_roof_slab_half", null);
		return null;
	}
}
