package paulevs.betternether.structures.city.palette;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * 1.12.2 移植高版本 Palettes：EMPTY 与 RED 城市调色板。
 */
public class Palettes
{
	private static final HashMap<String, CityPalette> REGISTRY = new HashMap<String, CityPalette>();
	private static final ArrayList<CityPalette> PALETTES = new ArrayList<CityPalette>();

	public static final CityPalette EMPTY = register(new CityPalette("empty"));

	public static final CityPalette RED = register(new CityPalette("red")
			.addRoofBlocks(block("wart_roof"))
			.addRoofSlabs(block("wart_roof_slab_half"))
			.addRoofStairs(block("wart_roof_stairs"))
			.addPlanksBlocks(block("wart_planks"))
			.addPlanksSlabs(block("wart_slab"))
			.addPlanksStairs(block("wart_stairs"))
			.addFences(block("wart_fence"))
			.addGates(block("wart_gate"))
			.addWalls(block("nether_brick_wall"))
			.addLogs(block("wart_log"), block("willow_log"), block("wart_stripped_log"))
			.addBark(block("wart_bark"), block("willow_bark"), block("wart_stripped_bark"))
			.addStoneBlocks(
					Blocks.NETHER_BRICK,
					Blocks.NETHER_WART_BLOCK,
					block("nether_brick_tile_large"),
					block("nether_brick_tile_small"))
			.addStoneSlabs(
					block("minecraft:nether_brick_slab"),
					block("nether_brick_tile_slab_half"))
			.addStoneStairs(
					Blocks.NETHER_BRICK_STAIRS,
					block("nether_brick_tile_stairs"))
			.addGlowingBlocks(
					Blocks.GLOWSTONE,
					block("cincinnasite_lantern"))
			.addCeilingLights(block("cincinnasite_lantern_small"))
			.addWallLights(block("cincinnasite_lantern_small"))
			.addFloorLights(Blocks.TORCH, block("cincinnasite_lantern_small"))
			.addDoors(block("wart_door"))
			.addTrapdoors(block("wart_trapdoor"))
			.addGlassBlocks(
					block("quartz_glass_framed_red"),
					block("quartz_glass_red"),
					block("cincinnasite_frame"))
			.addGlassPanes(
					block("quartz_glass_framed_pane_red"),
					block("quartz_glass_pane_red"),
					block("cincinnasite_bars"))
			.addWoodPlates(block("wart_plate"))
			.addPotsPanes(block("brick_pot")));

	private static Block block(String id)
	{
		ResourceLocation loc;
		if (id.contains(":"))
		{
			loc = new ResourceLocation(id);
		}
		else
		{
			loc = new ResourceLocation("betternether", id);
		}
		return ForgeRegistries.BLOCKS.getValue(loc);
	}

	private static CityPalette register(CityPalette palette)
	{
		REGISTRY.put(palette.getName(), palette);
		PALETTES.add(palette);
		return palette;
	}

	public static CityPalette getPalette(String name)
	{
		CityPalette palette = REGISTRY.get(name);
		return palette == null ? EMPTY : palette;
	}

	public static CityPalette getRandom(Random random)
	{
		return random.nextBoolean() ? EMPTY : PALETTES.get(random.nextInt(PALETTES.size()));
	}
}
