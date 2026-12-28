package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * High-version bonemeal features for BetterNether terrain blocks.
 */
public final class TerrainBonemeal
{
	public enum Feature
	{
		NETHERRACK_MOSS,
		NETHER_MYCELIUM,
		JUNGLE_GRASS,
		MUSHROOM_GRASS,
		SEPIA_MUSHROOM_GRASS,
		SWAMPLAND_GRASS,
		CEILING_MUSHROOMS,
		SOUL_SOIL
	}

	private static final class Entry
	{
		final String id;
		final int age;
		final boolean destructed;
		final int weight;

		Entry(String id, int weight)
		{
			this(id, -1, false, weight);
		}

		Entry(String id, int age, int weight)
		{
			this(id, age, false, weight);
		}

		Entry(String id, int age, boolean destructed, int weight)
		{
			this.id = id;
			this.age = age;
			this.destructed = destructed;
			this.weight = weight;
		}
	}

	private static final Entry[] NETHERRACK_MOSS = new Entry[] {
			new Entry("betternether:magma_flower", 0, 7),
			new Entry("betternether:magma_flower", 1, 7),
			new Entry("betternether:magma_flower", 2, 7),
			new Entry("betternether:magma_flower", 3, 7),
			new Entry("betternether:ink_bush", 0, 20),
			new Entry("betternether:ink_bush", 1, 20),
			new Entry("betternether:ink_bush", 2, 20),
			new Entry("betternether:ink_bush", 3, 20),
			new Entry("minecraft:nether_wart", 0, 10),
			new Entry("minecraft:nether_wart", 1, 10),
			new Entry("minecraft:nether_wart", 2, 10),
			new Entry("minecraft:nether_wart", 3, 10),
			new Entry("betternether:nether_grass", 200),
			new Entry("betternether:black_apple", 0, 12),
			new Entry("betternether:black_apple", 1, 12),
			new Entry("betternether:black_apple", 2, 12),
			new Entry("betternether:black_apple", 3, 12),
			new Entry("betternether:wart_seed", 60)
	};

	private static final Entry[] NETHER_MYCELIUM = new Entry[] {
			new Entry("betternether:gray_mold", 200),
			new Entry("betternether:red_mold", 180),
			new Entry("betternether:orange_mushroom", 0, 10),
			new Entry("betternether:orange_mushroom", 1, 10),
			new Entry("betternether:orange_mushroom", 2, 10),
			new Entry("betternether:orange_mushroom", 3, 10),
			new Entry("minecraft:red_mushroom", 60),
			new Entry("minecraft:brown_mushroom", 60),
			new Entry("minecraft:crimson_fungus", 80),
			new Entry("minecraft:warped_fungus", 80),
			new Entry("betternether:sepia_bone_grass", 30),
			new Entry("betternether:bone_grass", 30),
			new Entry("betternether:jungle_plant", 30)
	};

	private static final Entry[] JUNGLE_GRASS = new Entry[] {
			new Entry("betternether:egg_plant", 0, 20),
			new Entry("betternether:egg_plant", 1, 20),
			new Entry("betternether:egg_plant", 2, 20),
			new Entry("betternether:egg_plant", 3, 20),
			new Entry("betternether:jungle_plant", 80),
			new Entry("betternether:magma_flower", 0, 7),
			new Entry("betternether:magma_flower", 1, 7),
			new Entry("betternether:magma_flower", 2, 7),
			new Entry("betternether:magma_flower", 3, 7),
			new Entry("betternether:feather_fern", 0, 5),
			new Entry("betternether:feather_fern", 1, 5),
			new Entry("betternether:feather_fern", 2, 5),
			new Entry("betternether:feather_fern", 3, 5)
	};

	private static final Entry[] MUSHROOM_GRASS = new Entry[] {
			new Entry("betternether:bone_grass", 180),
			new Entry("betternether:feather_fern", 0, 5),
			new Entry("betternether:feather_fern", 1, 5),
			new Entry("betternether:feather_fern", 2, 5),
			new Entry("betternether:feather_fern", 3, 5)
	};

	private static final Entry[] SEPIA_MUSHROOM_GRASS = new Entry[] {
			new Entry("betternether:sepia_bone_grass", 180)
	};

	private static final Entry[] SWAMPLAND_GRASS = new Entry[] {
			new Entry("betternether:soul_vein", 80),
			new Entry("betternether:swamp_grass", 200),
			new Entry("betternether:feather_fern", 80)
	};

	private static final Entry[] CEILING_MUSHROOMS = new Entry[] {
			new Entry("betternether:nether_grass", 80)
	};

	private static final Entry[] SOUL_SOIL = new Entry[] {
			new Entry("betternether:soul_vein", 150),
			new Entry("betternether:soul_grass", 200)
	};

	private TerrainBonemeal()
	{
	}

	public static void grow(World world, Random rand, BlockPos pos, Feature feature)
	{
		BlockPos origin = pos.up();
		switch (feature)
		{
			case MUSHROOM_GRASS:
			case SEPIA_MUSHROOM_GRASS:
				overlay(world, rand, origin, feature);
				break;
			default:
				randomPatch(world, rand, origin, feature);
				break;
		}
	}

	public static boolean spreadNetherrack(World world, Random rand, BlockPos pos)
	{
		if (!world.isAirBlock(pos.up()))
		{
			return false;
		}
		Map<Block, Integer> sources = new HashMap<Block, Integer>();
		int total = 0;
		for (int dx = -1; dx <= 1; dx++)
		{
			for (int dy = -1; dy <= 1; dy++)
			{
				for (int dz = -1; dz <= 1; dz++)
				{
					BlockPos check = pos.add(dx, dy, dz);
					Block block = world.getBlockState(check).getBlock();
					if (isNetherrackBoneSource(block))
					{
						sources.put(block, sources.getOrDefault(block, 0) + 1);
						total++;
					}
				}
			}
		}
		if (total == 0)
		{
			return false;
		}
		int pick = rand.nextInt(total);
		for (Map.Entry<Block, Integer> entry : sources.entrySet())
		{
			pick -= entry.getValue();
			if (pick < 0)
			{
				world.setBlockState(pos, entry.getKey().getDefaultState(), 3);
				return true;
			}
		}
		return false;
	}

	public static boolean isSoulSoil(Block block)
	{
		ResourceLocation name = block.getRegistryName();
		return name != null && "soul_soil".equals(name.getPath());
	}

	private static boolean isNetherrackBoneSource(Block block)
	{
		if (block instanceof BlockNetherMycelium)
		{
			return true;
		}
		if (block instanceof BlockTerrain)
		{
			Feature feature = ((BlockTerrain) block).getFeature();
			return feature == Feature.NETHERRACK_MOSS
					|| feature == Feature.JUNGLE_GRASS
					|| feature == Feature.MUSHROOM_GRASS
					|| feature == Feature.SEPIA_MUSHROOM_GRASS
					|| feature == Feature.SWAMPLAND_GRASS;
		}
		return false;
	}

	private static void randomPatch(World world, Random rand, BlockPos origin, Feature feature)
	{
		for (int i = 0; i < 9; i++)
		{
			int x = origin.getX() + rand.nextInt(7) - 3;
			int y = origin.getY() + rand.nextInt(3) - 1;
			int z = origin.getZ() + rand.nextInt(7) - 3;
			place(world, rand, new BlockPos(x, y, z), feature);
		}
	}

	private static void overlay(World world, Random rand, BlockPos origin, Feature feature)
	{
		for (int i = 0; i < 9; i++)
		{
			int x = origin.getX() + rand.nextInt(5) - 2;
			int z = origin.getZ() + rand.nextInt(5) - 2;
			place(world, rand, new BlockPos(x, origin.getY(), z), feature);
		}
	}

	private static void place(World world, Random rand, BlockPos target, Feature feature)
	{
		if (!world.isAirBlock(target))
		{
			return;
		}
		if (!matchesGround(world, target.down(), feature))
		{
			return;
		}
		Entry[] entries = entriesFor(feature);
		List<Entry> valid = new ArrayList<Entry>();
		int total = 0;
		for (Entry entry : entries)
		{
			Block block = resolve(entry.id);
			if (block != Blocks.AIR)
			{
				valid.add(entry);
				total += entry.weight;
			}
		}
		if (total <= 0)
		{
			return;
		}
		int pick = rand.nextInt(total);
		Entry selected = null;
		for (Entry entry : valid)
		{
			pick -= entry.weight;
			if (pick < 0)
			{
				selected = entry;
				break;
			}
		}
		if (selected == null)
		{
			return;
		}
		Block block = resolve(selected.id);
		IBlockState state = makeState(block, selected);
		if (!block.canPlaceBlockAt(world, target))
		{
			return;
		}
		if (block instanceof BlockBush && !((BlockBush) block).canBlockStay(world, target, state))
		{
			return;
		}
		world.setBlockState(target, state, 3);
	}

	private static Entry[] entriesFor(Feature feature)
	{
		switch (feature)
		{
			case NETHERRACK_MOSS:
				return NETHERRACK_MOSS;
			case NETHER_MYCELIUM:
				return NETHER_MYCELIUM;
			case JUNGLE_GRASS:
				return JUNGLE_GRASS;
			case MUSHROOM_GRASS:
				return MUSHROOM_GRASS;
			case SEPIA_MUSHROOM_GRASS:
				return SEPIA_MUSHROOM_GRASS;
			case SWAMPLAND_GRASS:
				return SWAMPLAND_GRASS;
			case CEILING_MUSHROOMS:
				return CEILING_MUSHROOMS;
			case SOUL_SOIL:
				return SOUL_SOIL;
			default:
				return new Entry[0];
		}
	}

	private static boolean matchesGround(World world, BlockPos belowPos, Feature feature)
	{
		switch (feature)
		{
			case NETHER_MYCELIUM:
			{
				Block below = world.getBlockState(belowPos).getBlock();
				return below instanceof BlockNetherMycelium || below == Blocks.MYCELIUM;
			}
			case MUSHROOM_GRASS:
			case SEPIA_MUSHROOM_GRASS:
				return isNylium(world.getBlockState(belowPos).getBlock());
			case SOUL_SOIL:
				return isSoulGround(world.getBlockState(belowPos).getBlock());
			default:
				return true;
		}
	}

	private static boolean isNylium(Block block)
	{
		if (block instanceof BlockTerrain && ((BlockTerrain) block).isNylium())
		{
			return true;
		}
		ResourceLocation name = block.getRegistryName();
		return name != null && ("crimson_nylium".equals(name.getPath()) || "warped_nylium".equals(name.getPath()));
	}

	private static boolean isSoulGround(Block block)
	{
		return block == Blocks.SOUL_SAND
				|| isSoulSoil(block)
				|| block == FunctionalBlocksRegister.VEINED_SAND
				|| block == FunctionalBlocksRegister.BLEACHED_GLOOMSCULK;
	}

	private static Block resolve(String id)
	{
		ResourceLocation name = new ResourceLocation(id);
		Block block = ForgeRegistries.BLOCKS.getValue(name);
		if ((block == null || block == Blocks.AIR)
				&& "minecraft".equals(name.getNamespace())
				&& ("crimson_fungus".equals(name.getPath()) || "warped_fungus".equals(name.getPath())))
		{
			block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("retrofuturenetherupdate", name.getPath()));
		}
		return block == null ? Blocks.AIR : block;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static IBlockState makeState(Block block, Entry entry)
	{
		IBlockState state = block.getDefaultState();
		for (IProperty property : state.getPropertyKeys())
		{
			if (entry.age >= 0 && "age".equals(property.getName()) && property instanceof PropertyInteger)
			{
				if (((PropertyInteger) property).getAllowedValues().contains(Integer.valueOf(entry.age)))
				{
					state = state.withProperty(property, Integer.valueOf(entry.age));
				}
			}
			else if (entry.destructed && "destructed".equals(property.getName()) && property instanceof PropertyBool)
			{
				if (((PropertyBool) property).getAllowedValues().contains(Boolean.FALSE))
				{
					state = state.withProperty(property, Boolean.FALSE);
				}
			}
		}
		return state;
	}
}
