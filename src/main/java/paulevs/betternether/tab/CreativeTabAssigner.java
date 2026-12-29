package paulevs.betternether.tab;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.BetterNether;

/**
 * Splits all BetterNether items into the high-version nature / terrain / equipment creative tabs.
 */
public final class CreativeTabAssigner
{
	// Blocks that belong to the nature tab (plants, leaves, saplings, vines, seeds, small mushrooms, etc.).
	private static final Set<String> NATURE_BLOCKS = new HashSet<String>(Arrays.asList(
			"agave", "anchor_tree_leaves", "anchor_tree_sapling", "anchor_tree_vine",
			"barrel_cactus", "black_apple", "black_apple_seed", "black_bush", "black_vine",
			"block_eyeball", "block_eyeball_small", "blooming_vine", "bone_grass", "bone_mushroom",
			"egg_plant", "eye_seed", "eye_vine", "feather_fern", "giant_mold_sapling",
			"gloomgrass", "gloomsculk_vine", "gloomwisp_vine", "gloomwood_bleached_leaves",
			"gloomwood_leaves", "gloomwood_sapling", "golden_lumabus_seed", "golden_lumabus_vine",
			"golden_vine", "gray_mold", "hook_mushroom", "ink_bush", "ink_bush_seed",
			"jellyfish_mushroom_sapling", "jungle_moss", "jungle_plant", "lucis_spore",
			"lumabus_seed", "lumabus_vine", "magma_flower", "moss_cover", "mushroom_fir_sapling",
			"neon_equisetum", "nether_cactus", "nether_grass", "nether_reed", "nether_reed_stem",
			"nether_sakura_leaves", "nether_sakura_sapling", "orange_mushroom", "pale_gloomgrass",
			"potted_plant", "potted_plant_2", "red_mold", "rubeus_cone", "rubeus_leaves",
			"rubeus_sapling", "sepia_bone_grass", "soul_grass", "soul_lily", "soul_lily_sapling",
			"soul_vein", "stalagnate_seed", "stalagnate_seed_bottom", "swamp_grass", "wall_moss",
			"wall_mushroom_brown", "wall_mushroom_red", "wart_seed", "whispering_gourd",
			"whispering_gourd_vine", "willow_leaves", "willow_sapling", "willow_torch"
	));

	// Non-block items that belong to the nature tab.
	private static final Set<String> NATURE_ITEMS = new HashSet<String>(Arrays.asList(
			"agave_leaf", "black_apple"
	));

	private CreativeTabAssigner()
	{
	}

	public static void assign()
	{
		for (Item item : ForgeRegistries.ITEMS)
		{
			ResourceLocation id = item.getRegistryName();
			if (id == null || !"betternether".equals(id.getNamespace()))
			{
				continue;
			}
			String path = id.getPath();
			CreativeTabs target;
			if (NATURE_BLOCKS.contains(path) || NATURE_ITEMS.contains(path))
			{
				target = BetterNether.BN_TAB;
			}
			else if (item instanceof ItemBlock)
			{
				target = BetterNether.BN_TAB_TERRAIN;
			}
			else
			{
				target = BetterNether.BN_TAB_EQUIPMENT;
			}
			item.setCreativeTab(target);
		}
	}
}
